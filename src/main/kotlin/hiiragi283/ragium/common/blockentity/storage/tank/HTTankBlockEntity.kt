package hiiragi283.ragium.common.blockentity.storage.tank

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.fluid.HTFluidTankUtil
import hiiragi283.lib.transfer.fluid.HTVariableFluidTank
import hiiragi283.lib.transfer.item.HTFluidItemSlot
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.transaction.Transaction

class HTTankBlockEntity(pos: BlockPos, state: BlockState) : HTBaseTankBlockEntity(RagiumBlockEntityTypes.TANK.get(), pos, state) {
    override lateinit var tank: HTVariableFluidTank
        private set

    override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
        tank = builder.addSlot(HTSlotInfo.BOTH, HTVariableFluidTank.create(::getTankCapacity, listener))
    }

    private lateinit var fillSlot: HTFluidItemSlot.Fill
    private lateinit var drainSlot: HTFluidItemSlot.Drain

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        fillSlot = builder.addSlot(HTSlotInfo.BOTH, HTFluidItemSlot.Fill(tank, listener))
        drainSlot = builder.addSlot(HTSlotInfo.BOTH, HTFluidItemSlot.Drain(tank, listener))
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

    override fun fillContainerFromSlot(transaction: Transaction): Boolean = fillSlot.fillContainerFromSlot(transaction)

    override fun drainContainerToSlot(transaction: Transaction): Boolean = drainSlot.drainContainerToSlot(transaction)

    //    Sync    //

    override fun applyImplicitComponents(components: DataComponentGetter) {
        super.applyImplicitComponents(components)
        tank.setStack(HTFluidTankUtil.getFluid(components))
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        HTFluidTankUtil.updateFluid(components, tank.getStackCopy())
    }
}
