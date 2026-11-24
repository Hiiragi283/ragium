package hiiragi283.ragium.common.block.entity.processor

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.item.HTBasicItemSlot
import hiiragi283.lib.transfer.useTransaction
import hiiragi283.ragium.api.data.HTMemoryDiscData
import hiiragi283.ragium.api.data.RagiumDataComponents
import hiiragi283.ragium.common.block.entity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.block.entity.processor.base.HTProcessorBlockEntity
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import hiiragi283.ragium.config.HTEnergyConfig
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.TypedInstance
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.Transaction

class HTScannerBlockEntity(pos: BlockPos, state: BlockState) : HTProcessorBlockEntity.Energized(RagiumBlockEntityTypes.SCANNER.get(), pos, state) {
    override fun getConfig(): HTEnergyConfig = RagiumConfig.SERVER.processor.scanner

    private lateinit var targetSlot: HTBasicItemSlot
    private lateinit var discSlot: HTBasicItemSlot
    private lateinit var outputSlot: HTBasicItemSlot

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        targetSlot = builder.addSlot(HTSlotInfo.INPUT, HTBasicItemSlot.input(listener, filter = ::isNotDisc))
        discSlot = builder.addSlot(HTSlotInfo.EXTRA_INPUT, HTBasicItemSlot.input(listener, filter = ::isBlankDisc))
        outputSlot = builder.addSlot(HTSlotInfo.OUTPUT, HTBasicItemSlot.output(listener))
    }

    private fun <T> isNotDisc(instance: T): Boolean where T : TypedInstance<Item>, T : DataComponentGetter = !RagiumItems.MEMORY_DISC.isOf(instance)

    private fun <T> isBlankDisc(instance: T): Boolean where T : TypedInstance<Item>, T : DataComponentGetter =
        RagiumItems.MEMORY_DISC.isOf(instance) && !instance.has(RagiumDataComponents.MEMORY_DISC_DATA)

    override fun setupMenu(widgetHolder: HTWidgetHolder) {
        super.setupMenu(widgetHolder)
        addEnergySlot(widgetHolder, HTSlotHelper.getSlotPosX(2.5), HTSlotHelper.getSlotPosY(1))
        // progress
        addProgressBar(widgetHolder)
        // inputs
        widgetHolder += HTItemWidget.Container(
            targetSlot,
            HTSlotHelper.getSlotPosX(2.5),
            HTSlotHelper.getSlotPosY(0),
            HTBackgroundType.INPUT,
        )
        widgetHolder.track(targetSlot)
        widgetHolder += HTItemWidget.Container(
            discSlot,
            HTSlotHelper.getSlotPosX(2.5),
            HTSlotHelper.getSlotPosY(2),
            HTBackgroundType.EXTRA_INPUT,
        )
        widgetHolder.track(discSlot)
        // output
        widgetHolder += HTItemWidget.Container(
            outputSlot,
            HTSlotHelper.getSlotPosX(6),
            HTSlotHelper.getSlotPosY(1),
            HTBackgroundType.OUTPUT,
        )
        widgetHolder.track(outputSlot)
    }

    // Ticking
    override fun onUpdateMachine(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean {
        if (!shouldCheck) return false
        // インプットに一致するレシピを探索する
        if (targetSlot.isEmpty || discSlot.isEmpty) {
            return run {
                shouldCheck = false
                updateProgress(-1)
                false
            }
        }
        // アウトプットに完成品を搬出できるか判定する
        val targetStack: ItemStack = targetSlot.getStackCopy()
        val discStack: ItemStack = discSlot.getStackCopy().copyWithCount(1)
        discStack[RagiumDataComponents.MEMORY_DISC_DATA] = HTMemoryDiscData.from(targetStack)
        val discResource: ItemResource = ItemResource.of(discStack)
        if (!canProgress) {
            val canComplete: Boolean = useTransaction { transaction: Transaction ->
                when {
                    targetSlot.extractSelf(1, transaction, HTTransferAccess.INTERNAL) != 1 -> false
                    discSlot.extractSelf(1, transaction, HTTransferAccess.INTERNAL) != 1 -> false
                    else -> outputSlot.insert(discResource, 1, transaction, HTTransferAccess.INTERNAL) == 1
                }
            }
            if (canComplete) {
                canProgress = true
            } else {
                return false
            }
        }
        // レシピの最大進捗量を更新する
        val maxProgress: Int = 20 * 30 * (targetStack.rarity.ordinal + 1)
        if (this.maxProgress != maxProgress) {
            updateProgress(maxProgress)
        }
        // 進捗を更新する
        if (progress < maxProgress) {
            progress += getRecipeProgress()
        }
        // 進捗が最大量を超えたらレシピを実行する
        if (progress >= maxProgress) {
            progress -= maxProgress
            canProgress = false
            useTransaction { transaction: Transaction ->
                targetSlot.extractSelf(1, transaction, HTTransferAccess.INTERNAL)
                discSlot.extractSelf(1, transaction, HTTransferAccess.INTERNAL)
                outputSlot.insert(discResource, 1, transaction, HTTransferAccess.INTERNAL)
                transaction.commit()
            }
            playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE)
        }
        return true
    }
}
