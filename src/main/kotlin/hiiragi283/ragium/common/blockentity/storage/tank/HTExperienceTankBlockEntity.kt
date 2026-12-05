package hiiragi283.ragium.common.blockentity.storage.tank

import com.google.common.primitives.Ints
import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.player.HTExperienceHelper
import hiiragi283.lib.serialization.value.EmptyValueIOSerializable
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.transfer.item.HTFluidItemSlot
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal
import net.neoforged.neoforge.transfer.transaction.Transaction
import net.neoforged.neoforge.transfer.transaction.TransactionContext

class HTExperienceTankBlockEntity(pos: BlockPos, state: BlockState) :
    HTBaseTankBlockEntity(RagiumBlockEntityTypes.EXPERIENCE_TANK.get(), pos, state) {
    override lateinit var tank: HTFluidTank
        private set

    override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
        tank = builder.addSlot(HTSlotInfo.BOTH, ExpTank())
    }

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

    override fun fillContainerFromSlot(transaction: Transaction): Boolean = fillSlot.fillContainerFromSlot(transaction)

    override fun drainContainerToSlot(transaction: Transaction): Boolean = drainSlot.drainContainerToSlot(transaction)

    //    ExpTank    //

    inner class ExpTank :
        SnapshotJournal<Long>(),
        HTFluidTank,
        EmptyValueIOSerializable {
        private val player: Player?
            get() {
                val level: Level = this@HTExperienceTankBlockEntity.level ?: return null
                return if (level is ServerLevel) {
                    getOwnerPlayer(level)
                } else {
                    Minecraft.getInstance().player?.takeIf { it.uuid == this@HTExperienceTankBlockEntity.ownerId }
                }
            }
        private val playerExp: Long get() = player?.let(HTExperienceHelper::getPlayerExp) ?: 0

        override fun createSnapshot(): Long = playerExp

        override fun revertToSnapshot(snapshot: Long) {
            player?.let { HTExperienceHelper.setPlayerExp(it, snapshot) }
        }

        override fun isValid(resource: FluidResource): Boolean = RagiumFluids.EXPERIENCE.isOfTag(resource)

        override fun insert(resource: FluidResource, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount)
            val amountIn: Int = this.amount
            if (amountIn == 0 || isValid(resource)) {
                val needed: Int = getNeeded(resource)
                val inserted: Int = minOf(amount, needed)
                val inserted1: Int = inserted - (inserted % HTExperienceHelper.getExpRatio())
                if (inserted1 > 0) {
                    updateSnapshots(transaction)
                    player?.let { HTExperienceHelper.setPlayerExp(it, playerExp + HTExperienceHelper.expAmountFromFluid(inserted1)) }
                    return inserted1
                }
            }
            return 0
        }

        override fun extract(resource: FluidResource, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount)
            if (isValid(resource)) {
                val amountIn: Int = this.amount
                val extracted: Int = minOf(amount, amountIn)
                val extracted1: Int = extracted - (extracted % HTExperienceHelper.getExpRatio())
                if (extracted1 > 0) {
                    updateSnapshots(transaction)
                    player?.let { HTExperienceHelper.setPlayerExp(it, playerExp - HTExperienceHelper.expAmountFromFluid(extracted1)) }
                    return extracted1
                }
            }
            return 0
        }

        override val resource: FluidResource
            get() = if (playerExp > 0) RagiumFluids.EXPERIENCE.asResourceOrEmpty() else FluidResource.EMPTY
        override val amount: Int
            get() = playerExp.let(HTExperienceHelper::fluidAmountFromExp).let(Ints::saturatedCast)

        override fun getCapacity(resource: FluidResource): Int = Int.MAX_VALUE
    }
}
