package hiiragi283.ragium.common.blockentity.storage.battery

import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.serialization.value.EmptyValueIOSerializable
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.energy.HTEnergyStorage
import hiiragi283.lib.transfer.item.HTEnergyItemSlot
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import hiiragi283.ragium.common.gui.widget.HTEnergySlotWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.BlockCapabilityCache
import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.energy.EnergyHandler
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil
import net.neoforged.neoforge.transfer.transaction.Transaction
import net.neoforged.neoforge.transfer.transaction.TransactionContext

class HTCreativeBatteryBlockEntity(worldPosition: BlockPos, blockState: BlockState) :
    HTBaseBatteryBlockEntity(RagiumBlockEntityTypes.CREATIVE_BATTERY.get(), worldPosition, blockState) {
    override lateinit var storage: HTEnergyStorage

    override fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable) {
        storage = builder.addStorage(
            HTSlotInfo.BOTH,
            object : HTEnergyStorage, EmptyValueIOSerializable {
                override fun insert(amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
                    TransferPreconditions.checkNonNegative(amount)
                    return 0
                }

                override fun extract(amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
                    TransferPreconditions.checkNonNegative(amount)
                    return amount
                }

                override val amount: Int = Int.MAX_VALUE
                override val capacity: Int = Int.MAX_VALUE
            },
        )
    }

    private lateinit var drainSlot: HTEnergyItemSlot.Drain

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        drainSlot = builder.addSlot(HTSlotInfo.BOTH, HTEnergyItemSlot.Drain(storage, listener))
    }

    override fun setupMenu(widgetHolder: HTWidgetHolder) {
        widgetHolder += HTEnergySlotWidget(storage, HTSlotHelper.getSlotPosX(4), HTSlotHelper.getSlotPosY(1))
        // progress
        widgetHolder += HTArrowWidget.Right({ 0f }, HTSlotHelper.getSlotPosX(5.25), HTSlotHelper.getSlotPosY(1))
        // inputs
        widgetHolder += HTItemWidget.Container(
            drainSlot,
            HTSlotHelper.getSlotPosX(7),
            HTSlotHelper.getSlotPosY(1),
            HTBackgroundType.BOTH,
        )
        widgetHolder.track(drainSlot)
    }

    override fun fillContainerFromSlot(transaction: Transaction): Boolean = false

    override fun drainContainerToSlot(transaction: Transaction): Boolean = drainSlot.drainContainerToSlot(transaction)

    override fun getEnergySlotInfo(side: Direction): HTSlotInfo = HTSlotInfo.OUTPUT

    // Energy Cache
    private var neighborEnergyCaches: Map<Direction, BlockCapabilityCache<EnergyHandler, Direction?>>? = null

    override fun setRemoved() {
        neighborEnergyCaches = null
        super.setRemoved()
    }

    override fun onUpdateServer(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean {
        val caches: Map<Direction, BlockCapabilityCache<EnergyHandler, Direction?>> = neighborEnergyCaches ?: Direction.entries
            .associateWith { direction: Direction -> HTEnergyCapabilities.createCache(level, pos.relative(direction), direction.opposite) }
            .also { neighborEnergyCaches = it }

        for ((direction: Direction, cache: BlockCapabilityCache<EnergyHandler, Direction?>) in caches) {
            val handler: EnergyHandler = cache.capability ?: continue
            EnergyHandlerUtil.move(
                getEnergyHandler(direction.opposite),
                handler,
                Int.MAX_VALUE,
                null,
            )
        }

        return super.onUpdateServer(level, pos, state)
    }
}
