package hiiragi283.ragium.common.block.entity.storage.battery

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.energy.HTEnergyStorage
import hiiragi283.lib.transfer.energy.HTEnergyStorageUtil
import hiiragi283.lib.transfer.item.HTEnergyItemSlot
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.block.entity.storage.HTBaseStorageBlockEntity
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import hiiragi283.ragium.common.gui.widget.HTEnergySlotWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

abstract class HTBaseBatteryBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTBaseStorageBlockEntity(type, pos, state) {
    abstract val storage: HTEnergyStorage

    abstract override fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable)

    protected fun getBatteryCapacity(): Int = HTMachineUpgradeHelper.modifyCapacity(components(), RagiumConfig.SERVER.batteryCapacity)

    final override lateinit var fillSlot: HTEnergyItemSlot
        private set
    final override lateinit var drainSlot: HTEnergyItemSlot
        private set

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        fillSlot = builder.addSlot(HTSlotInfo.BOTH, HTEnergyItemSlot.fill(storage, listener))
        drainSlot = builder.addSlot(HTSlotInfo.BOTH, HTEnergyItemSlot.drain(storage, listener))
    }

    override fun setupMenu(widgetHolder: HTWidgetHolder) {
        widgetHolder += HTEnergySlotWidget(storage, HTSlotHelper.getSlotPosX(4), HTSlotHelper.getSlotPosY(1))
        // progress
        widgetHolder += HTArrowWidget.Right({ 0f }, HTSlotHelper.getSlotPosX(2.25), HTSlotHelper.getSlotPosY(1))
        widgetHolder += HTArrowWidget.Right({ 0f }, HTSlotHelper.getSlotPosX(5.25), HTSlotHelper.getSlotPosY(1))
        // inputs
        widgetHolder += HTItemWidget.Container(
            fillSlot,
            HTSlotHelper.getSlotPosX(1),
            HTSlotHelper.getSlotPosY(1),
            HTBackgroundType.BOTH,
        )
        widgetHolder.track(fillSlot)
        widgetHolder += HTItemWidget.Container(
            drainSlot,
            HTSlotHelper.getSlotPosX(7),
            HTSlotHelper.getSlotPosY(1),
            HTBackgroundType.BOTH,
        )
        widgetHolder.track(drainSlot)
    }

    final override fun getComparatorOutput(state: BlockState, level: Level, pos: BlockPos): Int = HTEnergyStorageUtil.calculateRedstoneLevel(storage)

    //    Sync    //

    override fun writeReducedUpdateTag(output: ValueOutput) {
        super.writeReducedUpdateTag(output)
        storage.serialize(output)
    }

    override fun readUpdateTag(input: ValueInput) {
        super.readUpdateTag(input)
        storage.deserialize(input)
    }

    //    Ticking    //

    override fun getFilledLevel(): Float = storage.filledLevel
}
