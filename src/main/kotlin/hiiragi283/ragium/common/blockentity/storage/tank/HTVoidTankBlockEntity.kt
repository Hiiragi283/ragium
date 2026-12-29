package hiiragi283.ragium.common.blockentity.storage.tank

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.fluid.HTVoidingFluidTank
import hiiragi283.lib.transfer.item.HTFluidItemSlot
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.transaction.Transaction

class HTVoidTankBlockEntity(pos: BlockPos, state: BlockState) : HTBaseTankBlockEntity(RagiumBlockEntityTypes.VOID_TANK.get(), pos, state) {
    override lateinit var tank: HTVoidingFluidTank
        private set

    override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
        tank = builder.addSlot(HTSlotInfo.INPUT, HTVoidingFluidTank)
    }

    private lateinit var fillSlot: HTFluidItemSlot.Fill

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        fillSlot = builder.addSlot(HTSlotInfo.BOTH, HTFluidItemSlot.Fill(tank, listener))
    }

    override fun setupMenu(widgetHolder: HTWidgetHolder) {
        widgetHolder += createTankWidget(HTSlotHelper.getSlotPosX(4), HTSlotHelper.getSlotPosY(0))
        // progress
        widgetHolder += HTArrowWidget.Right({ 0f }, HTSlotHelper.getSlotPosX(2.25), HTSlotHelper.getSlotPosY(1))
        // inputs
        widgetHolder += HTItemWidget.Container(
            fillSlot,
            HTSlotHelper.getSlotPosX(1),
            HTSlotHelper.getSlotPosY(1),
            HTBackgroundType.BOTH,
        )
        widgetHolder.track(fillSlot)
    }

    override fun fillContainerFromSlot(transaction: Transaction): Boolean = fillSlot.fillContainerFromSlot(transaction)

    override fun drainContainerToSlot(transaction: Transaction): Boolean = false

    override fun getFluidSlotInfo(side: Direction): HTSlotInfo = HTSlotInfo.INPUT
}
