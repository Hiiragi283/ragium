package hiiragi283.ragium.common.block.entity.storage.tank

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.HTResourceSlotUtil
import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.transfer.item.HTFluidItemSlot
import hiiragi283.lib.transfer.useTransaction
import hiiragi283.lib.util.right
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.block.entity.storage.HTBaseStorageBlockEntity
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import hiiragi283.ragium.common.gui.widget.HTFluidWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.neoforged.neoforge.transfer.transaction.Transaction

abstract class HTBaseTankBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTBaseStorageBlockEntity(type, pos, state) {
    abstract val tank: HTFluidTank

    abstract override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable)

    protected fun getTankCapacity(): Int = HTMachineUpgradeHelper.modifyCapacity(components(), RagiumConfig.SERVER.tankCapacity)

    private lateinit var fillSlot: HTFluidItemSlot
    private lateinit var drainSlot: HTFluidItemSlot

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        fillSlot = builder.addSlot(HTSlotInfo.BOTH, HTFluidItemSlot.fill(tank, listener))
        drainSlot = builder.addSlot(HTSlotInfo.BOTH, HTFluidItemSlot.drain(tank, listener))
    }

    override fun setupMenu(widgetHolder: HTWidgetHolder) {
        widgetHolder += createTankWidget(HTSlotHelper.getSlotPosX(4), HTSlotHelper.getSlotPosY(0))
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

    protected open fun createTankWidget(x: Int, y: Int): HTFluidWidget = HTFluidWidget.Tank(tank, tank.right(), x, y, HTBackgroundType.BOTH)

    final override fun getComparatorOutput(state: BlockState, level: Level, pos: BlockPos): Int = HTResourceSlotUtil.calculateRedstoneLevel(tank)

    //    Sync    //

    override fun writeReducedUpdateTag(output: ValueOutput) {
        super.writeReducedUpdateTag(output)
        tank.serialize(output)
    }

    override fun readUpdateTag(input: ValueInput) {
        super.readUpdateTag(input)
        tank.deserialize(input)
    }

    //    Ticking    //

    override fun onUpdateServer(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean = moveFluidInSlots() || updateScale()

    // スロット内のアイテムとタンクのストレージ間で液体を移動する
    protected fun moveFluidInSlots(): Boolean = useTransaction { transaction: Transaction ->
        val hasFilled: Boolean = fillSlot.fillContainerFromSlot(transaction)
        val hasDrained: Boolean = drainSlot.drainContainerToSlot(transaction)
        val moved: Boolean = hasDrained || hasFilled
        if (moved) transaction.commit()
        moved
    }

    final override fun getFilledLevel(): Float = tank.currentFilledLevel
}
