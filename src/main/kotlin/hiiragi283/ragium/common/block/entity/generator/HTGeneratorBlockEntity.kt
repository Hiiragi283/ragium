package hiiragi283.ragium.common.block.entity.generator

import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.energy.HTEnergyHandler
import hiiragi283.lib.transfer.energy.HTVariableEnergyStorage
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.block.entity.HTBaseMachineBlockEntity
import hiiragi283.ragium.common.gui.widget.HTEnergySlotWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import hiiragi283.ragium.config.HTEnergyConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.BlockCapabilityCache
import net.neoforged.neoforge.transfer.energy.EnergyHandler
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil
import net.neoforged.neoforge.transfer.transaction.TransactionContext

abstract class HTGeneratorBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTBaseMachineBlockEntity(type, pos, state) {
    // Energy
    protected lateinit var storage: HTVariableEnergyStorage
        private set
    private lateinit var fakeHandler: HTEnergyHandler

    final override fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable) {
        storage = builder.addStorage(
            HTSlotInfo.OUTPUT,
            HTVariableEnergyStorage.output({ HTMachineUpgradeHelper.modifyCapacity(components(), getConfig().capacity) }, listener),
        )
        fakeHandler = HTEnergyHandler(storage)
    }

    protected abstract fun getConfig(): HTEnergyConfig

    protected val baseEnergyPerTick: Int
        get() = getConfig().rate.asInt
    protected val currentEnergyPerTick: Int
        get() = HTMachineUpgradeHelper.modifySpeed(components(), this.baseEnergyPerTick)

    protected fun generateEnergy(transaction: TransactionContext): Int = storage.insert(currentEnergyPerTick, transaction, HTTransferAccess.INTERNAL)

    protected fun generateEnergy(transaction: TransactionContext, multiplier: Int): Int =
        storage.insert(currentEnergyPerTick * multiplier, transaction, HTTransferAccess.INTERNAL)

    protected fun addEnergySlot(widgetHolder: HTWidgetHolder, x: Int, y: Int) {
        widgetHolder += HTEnergySlotWidget(storage, x, y)
        widgetHolder.track(storage)
    }

    private var neighborEnergyCaches: List<BlockCapabilityCache<EnergyHandler, Direction?>>? = null

    override fun setRemoved() {
        neighborEnergyCaches = null
        super.setRemoved()
    }

    protected fun exportEnergy(level: ServerLevel, pos: BlockPos) {
        val caches: List<BlockCapabilityCache<EnergyHandler, Direction?>> = neighborEnergyCaches ?: Direction.entries
            .map { direction: Direction -> HTEnergyCapabilities.createCache(level, pos.relative(direction), direction.opposite) }
            .also { neighborEnergyCaches = it }

        for (cache: BlockCapabilityCache<EnergyHandler, Direction?> in caches) {
            val handler: EnergyHandler = cache.capability ?: continue
            EnergyHandlerUtil.move(
                fakeHandler,
                handler,
                Int.MAX_VALUE,
                null,
            )
        }
    }
}
