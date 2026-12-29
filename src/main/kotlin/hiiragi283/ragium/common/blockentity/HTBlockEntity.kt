package hiiragi283.ragium.common.blockentity

import hiiragi283.lib.blockentity.HTOwnedBlockEntity
import hiiragi283.lib.blockentity.HTSoundPlayerBlockEntity
import hiiragi283.lib.blockentity.component.HTBlockEntityComponent
import hiiragi283.lib.blockentity.component.HTNameBEComponent
import hiiragi283.lib.blockentity.component.HTOwnerBEComponent
import hiiragi283.lib.item.HTItemDropHelper
import hiiragi283.lib.multiblock.HTMultiblockAcceptor
import hiiragi283.lib.multiblock.HTMultiblockValidator
import hiiragi283.lib.text.Text
import hiiragi283.lib.transfer.HTHandlerProvider
import hiiragi283.lib.transfer.energy.HTEnergyStorage
import hiiragi283.lib.transfer.fluid.FluidResourceHandler
import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.transfer.holder.HTEnergyStorageHolder
import hiiragi283.lib.transfer.holder.HTResourceSlotHolder
import hiiragi283.lib.transfer.item.HTItemSlot
import hiiragi283.lib.transfer.item.ItemResourceHandler
import hiiragi283.lib.transfer.item.getItemStack
import hiiragi283.lib.transfer.resolver.HTEnergyCapabilityManager
import hiiragi283.lib.transfer.resolver.HTResourceCapabilityManager
import hiiragi283.ragium.common.transfer.codec.HTCapabilityCodec
import hiiragi283.ragium.common.transfer.codec.HTEnergyCapabilityCodec
import hiiragi283.ragium.common.transfer.codec.HTSlottedCapabilityCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.TriState
import net.minecraft.world.Nameable
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.neoforged.neoforge.transfer.energy.EnergyHandler
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource
import java.util.UUID

/**
 * [HTExtendedBlockEntity]の拡張クラスです。
 *
 * 参考 : [Mekanism - TileEntityMekanism](https://github.com/mekanism/Mekanism/blob/26.3/src/main/java/mekanism/common/tile/base/TileEntityMekanism.java)
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
abstract class HTBlockEntity(type: BlockEntityType<*>, worldPosition: BlockPos, blockState: BlockState) :
    HTExtendedBlockEntity(type, worldPosition, blockState),
    Nameable,
    HTHandlerProvider,
    HTOwnedBlockEntity,
    HTSoundPlayerBlockEntity {
    //    Ticking    //

    companion object {
        @JvmStatic
        fun tickClient(level: Level, pos: BlockPos, state: BlockState, blockEntity: HTBlockEntity) {
            blockEntity.onUpdateClient(level, pos, state)
            blockEntity.ticks++
        }

        @JvmStatic
        fun tickServer(level: Level, pos: BlockPos, state: BlockState, blockEntity: HTBlockEntity) {
            val serverLevel: ServerLevel = level as? ServerLevel ?: return
            val oldValidation: TriState = blockEntity.validStructure
            if (blockEntity.hasMultiblock() && serverLevel.gameTime % 10 == 0L) {
                blockEntity.updateMultiblock(serverLevel)
            }
            val newValidation: TriState = blockEntity.validStructure
            val updateValidation: Boolean = newValidation != oldValidation
            val shouldUpdate: Boolean = if (!newValidation.isFalse) blockEntity.onUpdateServer(serverLevel, pos, state) else false
            if (shouldUpdate || updateValidation) {
                blockEntity.sendUpdatePacket(serverLevel)
            }
            blockEntity.ticks++
        }

        @JvmField
        val CAPABILITY_CODECS: List<HTCapabilityCodec> = listOf(
            HTEnergyCapabilityCodec,
            HTSlottedCapabilityCodec.FLUID,
            HTSlottedCapabilityCodec.ITEM,
        )
    }

    var ticks: Int = 0
        protected set

    /**
     * クライアント側でのティック処理を行います。
     */
    protected open fun onUpdateClient(level: Level, pos: BlockPos, state: BlockState) {}

    /**
     * サーバー側でのティック処理を行います。
     * @return クライアント側へ更新を同期する場合は`true`
     */
    protected abstract fun onUpdateServer(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean

    //    Components    //

    private val blockEntityComponents: MutableList<HTBlockEntityComponent>

    protected open fun collectComponent(collector: Collector) {
        nameComponent = collector.collect(HTNameBEComponent())
        ownerComponent = collector.collect(HTOwnerBEComponent())
    }

    protected interface Collector {
        fun <T : HTBlockEntityComponent> collect(component: T): T
    }

    //    Save & Read    //

    // Persistent
    override fun writeValue(output: ValueOutput) {
        super.writeValue(output)
        // Component
        for (component: HTBlockEntityComponent in blockEntityComponents) {
            component.serialize(output)
        }
        // Capability
        for (codec: HTCapabilityCodec in CAPABILITY_CODECS) {
            if (codec.canHandle(this)) {
                codec.saveTo(output, this)
            }
        }
    }

    override fun readValue(input: ValueInput) {
        super.readValue(input)
        // Component
        for (component: HTBlockEntityComponent in blockEntityComponents) {
            component.deserialize(input)
        }
        // Capability
        for (codec: HTCapabilityCodec in CAPABILITY_CODECS) {
            if (codec.canHandle(this)) {
                codec.loadFrom(input, this)
            }
        }
    }

    // Network
    override fun writeReducedUpdateTag(output: ValueOutput) {
        super.writeReducedUpdateTag(output)
        // Component
        for (component: HTBlockEntityComponent in blockEntityComponents) {
            component.writeReducedUpdateTag(output)
        }
    }

    override fun readUpdateTag(input: ValueInput) {
        super.readUpdateTag(input)
        // Component
        for (component: HTBlockEntityComponent in blockEntityComponents) {
            component.readUpdateTag(input)
        }
    }

    // Component
    override fun applyImplicitComponents(components: DataComponentGetter) {
        super.applyImplicitComponents(components)
        // Component
        for (component: HTBlockEntityComponent in blockEntityComponents) {
            component.applyImplicitComponents(components)
        }
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        // Component
        for (component: HTBlockEntityComponent in blockEntityComponents) {
            component.collectImplicitComponents(components)
        }
    }

    //    Multiblock    //

    var validStructure: TriState = TriState.DEFAULT
        private set

    private fun updateMultiblock(getter: BlockGetter) {
        if (!hasMultiblock()) {
            return
        }
        val validator = HTMultiblockValidator(getter, blockPos)
        writeMultiblock(validator.rotate(getFrontOrNorth()))
        validStructure = TriState.from(validator.isValid)
    }

    open fun hasMultiblock(): Boolean = false

    open fun writeMultiblock(acceptor: HTMultiblockAcceptor) {}

    open fun getFront(): Direction? = null

    fun getFrontOrNorth(): Direction = getFront() ?: Direction.NORTH

    //    Nameable    //

    private lateinit var nameComponent: HTNameBEComponent

    final override fun getName(): Text = customName ?: blockState.block.name

    final override fun getCustomName(): Text? = nameComponent.customName

    //    HTOwnedBlockEntity    //

    private lateinit var ownerComponent: HTOwnerBEComponent

    final override var ownerId: UUID?
        get() = ownerComponent.ownerId
        set(value) {
            ownerComponent.ownerId = value
        }

    //    Capability    //

    protected val energyHandlerManager: HTEnergyCapabilityManager?
    protected val fluidHandlerManager: HTResourceCapabilityManager<FluidResource, HTFluidTank>?
    protected val itemHandlerManager: HTResourceCapabilityManager<ItemResource, HTItemSlot>?

    init {
        initializeVariables(::setOnlySave)
        energyHandlerManager = createEnergyStorage(::setOnlySave)?.let(::HTEnergyCapabilityManager)
        fluidHandlerManager = createFluidHandler(::setOnlySave)?.let(::HTResourceCapabilityManager)
        itemHandlerManager = createItemHandler(::setOnlySave)?.let(::HTResourceCapabilityManager)
        blockEntityComponents = mutableListOf()
        collectComponent(object : Collector {
            override fun <T : HTBlockEntityComponent> collect(component: T): T {
                blockEntityComponents += component
                return component
            }
        })
    }

    /**
     * [fluidHandlerManager]や[itemHandlerManager]が初期化される前に変数を初期化します。
     */
    protected open fun initializeVariables(listener: Runnable) {}

    // Energy
    fun hasEnergyStorage(): Boolean = energyHandlerManager != null

    protected open fun createEnergyStorage(listener: Runnable): HTEnergyStorageHolder? = null

    fun getEnergyStorage(side: Direction?): HTEnergyStorage? = energyHandlerManager?.getStorage(side)

    fun getEnergyHandler(side: Direction?): EnergyHandler? = energyHandlerManager?.resolve(side)

    // Fluid
    fun hasFluidHandler(): Boolean = fluidHandlerManager != null

    protected open fun createFluidHandler(listener: Runnable): HTResourceSlotHolder<HTFluidTank>? = null

    fun getFluidTanks(side: Direction?): List<HTFluidTank> = fluidHandlerManager?.getContainers(side) ?: emptyList()

    fun getFluidTank(side: Direction?, index: Int): HTFluidTank? = getFluidTanks(side).getOrNull(index)

    final override fun getFluidHandler(direction: Direction?): FluidResourceHandler? = fluidHandlerManager?.resolve(direction)

    // Item
    fun hasItemHandler(): Boolean = itemHandlerManager != null

    protected open fun createItemHandler(listener: Runnable): HTResourceSlotHolder<HTItemSlot>? = null

    fun getItemSlots(side: Direction?): List<HTItemSlot> = itemHandlerManager?.getContainers(side) ?: emptyList()

    fun getItemSlot(side: Direction?, index: Int): HTItemSlot? = getItemSlots(side).getOrNull(index)

    final override fun getItemHandler(direction: Direction?): ItemResourceHandler? = itemHandlerManager?.resolve(direction)

    override fun preRemoveSideEffects(pos: BlockPos, state: BlockState) {
        val level: Level = this.level ?: return
        onBlockRemoved(state, level, pos)
    }

    /**
     * ブロックが削除されたときに呼び出されます。
     */
    open fun onBlockRemoved(state: BlockState, level: Level, pos: BlockPos) {
        if (shouldDrop(state, level, pos)) {
            for (slot: HTItemSlot in getItemSlots(null)) {
                HTItemDropHelper.dropStackAt(level, pos, slot.getItemStack())
            }
        }
    }

    /**
     * アイテムをドロップするかどうか判定します。
     */
    protected open fun shouldDrop(state: BlockState, level: Level, pos: BlockPos): Boolean = true
}
