package hiiragi283.ragium.common.blockentity.misc

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.item.HTBasicItemSlot
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.gui.widget.HTFluidWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.Transaction

class HTNuclearReactorBlockEntity(pos: BlockPos, state: BlockState) : HTBoilerBlockEntity(RagiumBlockEntityTypes.NUCLEAR_REACTOR.get(), pos, state) {
    override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
        createTanks(builder, listener)
    }

    private lateinit var fuelSlot: HTBasicItemSlot

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        fuelSlot = builder.addSlot(
            HTSlotInfo.BOTH,
            HTBasicItemSlot.create(
                listener,
                limit = 1,
                canInsert = { resource: ItemResource, _ -> RagiumItems.URANIUM_FUEL_ROD.isOf(resource) },
                canExtract = { resource: ItemResource, access ->
                    if (access == HTTransferAccess.EXTERNAL) {
                        RagiumItems.DEPLETED_URANIUM_FUEL_ROD.isOf(resource)
                    } else {
                        true
                    }
                },
            ),
        )
    }

    override fun setupMenu(widgetHolder: HTWidgetHolder) {
        // inputs
        widgetHolder += HTItemWidget.Container(
            fuelSlot,
            HTSlotHelper.getSlotPosX(2.5),
            HTSlotHelper.getSlotPosY(0.5),
            HTBackgroundType.BOTH,
        )
        widgetHolder.track(fuelSlot)
        widgetHolder += HTFluidWidget.Tank(
            waterTank,
            HTSlotHelper.getSlotPosX(1),
            HTSlotHelper.getSlotPosY(0),
            HTBackgroundType.INPUT,
        )
        widgetHolder.track(waterTank)
        // output
        widgetHolder += HTFluidWidget.Tank(
            steamTank,
            HTSlotHelper.getSlotPosX(7),
            HTSlotHelper.getSlotPosY(0),
            HTBackgroundType.OUTPUT,
        )
        widgetHolder.track(steamTank)
    }

    // Boiler
    private var overheat: Int = 0

    override fun isBurning(level: ServerLevel, transaction: Transaction): Boolean {
        // 空のスロットはスキップ
        if (fuelSlot.isEmpty) return false
        val stackIn: ItemStack = fuelSlot.getStackCopy()
        // 耐久値のない場合（不可壊も含む）もスキップ
        if (!stackIn.isDamageableItem) return false
        stackIn.damageValue++
        // 耐久値を減らして壊れた場合，劣化した燃料棒と入れ替える
        val remainder: ItemResource = if (stackIn.isBroken) {
            RagiumItems.DEPLETED_URANIUM_FUEL_ROD.asResourceOrEmpty()
        } else {
            ItemResource.of(stackIn)
        }
        // 正常に新しいものと入れ替えられたらカウント
        if (fuelSlot.itemAccess.exchange(remainder, 1, transaction) == 1) {
            transaction.commit()
            return true
        }
        return false
    }

    override fun onWaterInsufficient(level: ServerLevel) {
        overheat++
        if (overheat >= 200) {
            val owner: ServerPlayer? = getOwnerPlayer(level)
            level.explode(
                owner,
                Explosion.getDefaultDamageSource(level, owner),
                null,
                Vec3.atCenterOf(this.blockPos),
                overheat / 5f,
                true,
                Level.ExplosionInteraction.BLOCK,
            )
        }
    }

    override fun onWaterNotBoiled(level: ServerLevel) {
        overheat++
    }
}
