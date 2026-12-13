package hiiragi283.ragium.common.blockentity.storage.battery

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.energy.HTEnergyStorageUtil
import hiiragi283.lib.transfer.energy.HTVariableEnergyStorage
import hiiragi283.lib.transfer.item.HTEnergyItemSlot
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import hiiragi283.ragium.common.gui.widget.HTEnergySlotWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.transaction.Transaction

class HTBatteryBlockEntity(pos: BlockPos, state: BlockState) : HTBaseBatteryBlockEntity(RagiumBlockEntityTypes.BATTERY.get(), pos, state) {
    override lateinit var storage: HTVariableEnergyStorage

    override fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable) {
        storage = builder.addStorage(HTSlotInfo.BOTH, HTVariableEnergyStorage.create(::getBatteryCapacity, listener))
    }

    private lateinit var fillSlot: HTEnergyItemSlot.Fill
    private lateinit var drainSlot: HTEnergyItemSlot.Drain

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        fillSlot = builder.addSlot(HTSlotInfo.BOTH, HTEnergyItemSlot.Fill(storage, listener))
        drainSlot = builder.addSlot(HTSlotInfo.BOTH, HTEnergyItemSlot.Drain(storage, listener))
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

    override fun fillContainerFromSlot(transaction: Transaction): Boolean = fillSlot.fillContainerFromSlot(transaction)

    override fun drainContainerToSlot(transaction: Transaction): Boolean = drainSlot.drainContainerToSlot(transaction)

    //    Sync    //

    override fun applyImplicitComponents(components: DataComponentGetter) {
        super.applyImplicitComponents(components)
        storage.setAmount(HTEnergyStorageUtil.getEnergy(components))
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        HTEnergyStorageUtil.updateEnergy(components, storage.amount)
    }
}
