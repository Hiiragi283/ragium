package hiiragi283.ragium.common.blockentity.processor.base

import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.recipe.base.HTProgressData
import hiiragi283.lib.recipe.base.HTProgressRecipe
import hiiragi283.lib.recipe.handler.lookup.HTRecipeLookupHandler
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.energy.HTVariableEnergyStorage
import hiiragi283.lib.transfer.useTransaction
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.block.HTHorizontalEntityBlock
import hiiragi283.ragium.common.blockentity.HTElectricMachineBlockEntity
import hiiragi283.ragium.common.blockentity.component.HTProgressBEComponent
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.BlockCapabilityCache
import net.neoforged.neoforge.transfer.energy.EnergyHandler
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil
import net.neoforged.neoforge.transfer.transaction.Transaction

abstract class HTProcessorBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    HTElectricMachineBlockEntity(type, pos, state),
    HTRecipeLookupHandler {
    override fun getFront(): Direction = blockState.getValue(HTHorizontalEntityBlock.FACING)

    override fun getEnergySlotInfo(side: Direction): HTSlotInfo = when (side) {
        getFront() -> HTSlotInfo.NONE
        else -> HTSlotInfo.BOTH
    }

    override fun getFluidSlotInfo(side: Direction): HTSlotInfo = when (side) {
        getFront() -> HTSlotInfo.NONE
        else -> HTSlotInfo.BOTH
    }

    override fun getItemSlotInfo(side: Direction): HTSlotInfo = when (side) {
        getFront() -> HTSlotInfo.NONE
        else -> HTSlotInfo.BOTH
    }

    // Progression
    protected lateinit var progressComponent: HTProgressBEComponent
        private set

    override fun collectComponent(collector: Collector) {
        super.collectComponent(collector)
        progressComponent = collector.collect(HTProgressBEComponent())
    }

    fun addProgressBar(widgetHolder: HTWidgetHolder, x: Int = HTSlotHelper.getSlotPosX(3.75), y: Int = HTSlotHelper.getSlotPosY(1)) {
        progressComponent.addProgressBar(widgetHolder, x, y)
    }

    protected inline fun updateProgress(recipe: HTProgressRecipe, onComplete: () -> Unit) {
        updateProgress(recipe.progressData, onComplete)
    }

    protected inline fun updateProgress(data: HTProgressData, onComplete: () -> Unit) {
        updateProgress(data.time, onComplete)
    }

    protected inline fun updateProgress(time: Int, onComplete: () -> Unit) {
        // レシピの最大進捗量を更新する
        val maxProgress: Int = getMaxRecipeProgress(time)
        if (progressComponent.maxProgress != maxProgress) {
            progressComponent.maxProgress = maxProgress
            progressComponent.progress = 0
        }
        // 進捗を更新する
        if (progressComponent.progress < maxProgress) {
            progressComponent.progress += getRecipeProgress()
        }
        // 進捗が最大量を超えたらレシピを実行する
        if (progressComponent.progress >= maxProgress) {
            progressComponent.progress -= maxProgress
            canProgress = false
            onComplete()
        }
    }

    protected var shouldCheck: Boolean = true
    protected var canProgress: Boolean = false

    override fun setOnlySave() {
        super.setOnlySave()
        shouldCheck = true
    }

    protected fun getRecipeProgress(): Int = useTransaction { transaction: Transaction ->
        val extracted: Int = storage.extract(currentEnergyPerTick, transaction, HTTransferAccess.INTERNAL)
        if (extracted > 0) {
            transaction.commit()
        }
        extracted
    }

    protected open fun getMaxRecipeProgress(time: Int): Int = HTMachineUpgradeHelper.modifyEnergy(combinedUpgrade, time * this.baseEnergyPerTick)

    // Energy
    final override fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable) {
        storage = builder.addStorage(
            HTSlotInfo.INPUT,
            HTVariableEnergyStorage.input({ HTMachineUpgradeHelper.modifyCapacity(combinedUpgrade, getConfig().capacity) }, listener),
        )
    }

    protected fun importEnergy(level: ServerLevel, pos: BlockPos) {
        for ((direction: Direction, cache: BlockCapabilityCache<EnergyHandler, Direction?>) in updateEnergyCache(level, pos)) {
            val handler: EnergyHandler = cache.capability ?: continue
            EnergyHandlerUtil.move(
                handler,
                getEnergyHandler(direction.opposite),
                Int.MAX_VALUE,
                null,
            )
        }
    }
}
