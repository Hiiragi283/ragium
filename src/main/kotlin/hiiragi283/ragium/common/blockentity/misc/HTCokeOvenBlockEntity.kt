package hiiragi283.ragium.common.blockentity.misc

import hiiragi283.lib.HTConstants
import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.sync.HTIntSyncSlot
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.multiblock.HTMultiblockAcceptor
import hiiragi283.lib.multiblock.HTMultiblockPart
import hiiragi283.lib.recipe.base.HTItemToItemAndFluidRecipe
import hiiragi283.lib.recipe.base.HTProgressData
import hiiragi283.lib.recipe.base.HTProgressRecipe
import hiiragi283.lib.recipe.handler.cache.HTRecipeCacheHelper
import hiiragi283.lib.recipe.handler.input.HTInputHandlerHelper
import hiiragi283.lib.recipe.handler.input.HTInputSlot
import hiiragi283.lib.recipe.handler.lookup.HTSingleRecipeLookupHandler
import hiiragi283.lib.recipe.handler.output.HTOutputHandler
import hiiragi283.lib.recipe.handler.output.HTOutputHandlerHelper
import hiiragi283.lib.recipe.result.HTItemAndFluidStack
import hiiragi283.lib.transfer.fluid.HTVariableFluidTank
import hiiragi283.lib.transfer.item.HTBasicItemSlot
import hiiragi283.lib.transfer.useTransaction
import hiiragi283.lib.util.fixedFraction
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.common.block.HTHorizontalEntityBlock
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.blockentity.HTBaseMachineBlockEntity
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import hiiragi283.ragium.common.gui.widget.HTFluidWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.ItemInstance
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.transfer.transaction.Transaction

class HTCokeOvenBlockEntity(pos: BlockPos, state: BlockState) :
    HTBaseMachineBlockEntity(RagiumBlockEntityTypes.COKE_OVEN.get(), pos, state),
    HTSingleRecipeLookupHandler.ForItem<HTItemToItemAndFluidRecipe> {
    private lateinit var outputTank: HTVariableFluidTank

    override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
        outputTank = builder.addSlot(HTSlotInfo.OUTPUT, HTVariableFluidTank.output(::getTankCapacity, listener))
    }

    private lateinit var inputSlot: HTBasicItemSlot
    private lateinit var outputSlot: HTBasicItemSlot

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        inputSlot = builder.addSlot(HTSlotInfo.INPUT, HTBasicItemSlot.input(listener, canInsert = ::hasRecipe))
        outputSlot = builder.addSlot(HTSlotInfo.OUTPUT, HTBasicItemSlot.output(listener))
    }

    override fun getFront(): Direction = blockState.getValue(HTHorizontalEntityBlock.FACING)

    override fun setupMenu(widgetHolder: HTWidgetHolder) {
        super.setupMenu(widgetHolder)
        // progress
        addProgressBar(widgetHolder, y = HTSlotHelper.getSlotPosY(1.5))
        // inputs
        widgetHolder += HTItemWidget.Container(
            inputSlot,
            HTSlotHelper.getSlotPosX(2),
            HTSlotHelper.getSlotPosY(1),
            HTBackgroundType.INPUT,
        )
        widgetHolder.track(inputSlot)
        // output
        widgetHolder += HTItemWidget.Container(
            outputSlot,
            HTSlotHelper.getSlotPosX(5.5),
            HTSlotHelper.getSlotPosY(1),
            HTBackgroundType.OUTPUT,
        )
        widgetHolder.track(outputSlot)
        widgetHolder += HTFluidWidget.Tank(
            outputTank,
            HTSlotHelper.getSlotPosX(7),
            HTSlotHelper.getSlotPosY(0),
            HTBackgroundType.OUTPUT,
        )
        widgetHolder.track(outputTank)
    }

    // Processing
    private var progress: Int = 0
    private var maxProgress: Int = 0
    val progression: Float get() = fixedFraction(progress, maxProgress)

    private var shouldCheck: Boolean = true
    private var canProgress: Boolean = false
    private var inputCache: ItemInstance? = null
    private var outputCache: HTItemAndFluidStack? = null
    override val recipeCache: HTRecipeCacheHelper.SingleItem<HTItemToItemAndFluidRecipe> =
        HTRecipeCacheHelper.SingleItem(RagiumRecipeLookups.PYROLYZING)

    private fun addProgressBar(widgetHolder: HTWidgetHolder, x: Int = HTSlotHelper.getSlotPosX(3.75), y: Int = HTSlotHelper.getSlotPosY(1)) {
        widgetHolder += HTArrowWidget.Right(::progression, x, y)
        widgetHolder += HTIntSyncSlot.create(::progress)
        widgetHolder += HTIntSyncSlot.create(::maxProgress)
    }

    private fun resetProgress() {
        this.maxProgress = -1
        progress = 0
    }

    private inline fun updateProgress(recipe: HTProgressRecipe, onComplete: () -> Unit) {
        updateProgress(recipe.progressData, onComplete)
    }

    private inline fun updateProgress(data: HTProgressData, onComplete: () -> Unit) {
        updateProgress(data.time, onComplete)
    }

    private inline fun updateProgress(time: Int, onComplete: () -> Unit) {
        // レシピの最大進捗量を更新する
        val maxProgress: Int = time * 4
        if (this.maxProgress != maxProgress) {
            this.maxProgress = maxProgress
            this.progress = 0
        }
        // 進捗を更新する
        if (progress < maxProgress) {
            progress++
        }
        // 進捗が最大量を超えたらレシピを実行する
        if (progress >= maxProgress) {
            progress -= maxProgress
            canProgress = false
            onComplete()
        }
    }

    override fun setOnlySave() {
        super.setOnlySave()
        shouldCheck = true
        inputCache = null
        outputCache = null
    }

    override fun writeValue(output: ValueOutput) {
        super.writeValue(output)
        output.putInt(HTConstants.PROGRESS, progress)
        output.putInt(HTConstants.MAX_PROGRESS, maxProgress)
        output.putChild(HTConstants.LAST_RECIPE, recipeCache)
    }

    override fun readValue(input: ValueInput) {
        super.readValue(input)
        input.getInt(HTConstants.MAX_PROGRESS).ifPresent(::maxProgress::set)
        input.getInt(HTConstants.PROGRESS).ifPresent(::progress::set)
        input.readChild(HTConstants.LAST_RECIPE, recipeCache)
    }

    private val inputHandler: HTInputSlot<ItemInstance> = HTInputHandlerHelper.forItem(inputSlot)
    private val outputFluidHandler: HTOutputHandler<FluidStack> = HTOutputHandlerHelper.forFluid(outputTank)
    private val outputItemHandler: HTOutputHandler<ItemStack> = HTOutputHandlerHelper.forItem(outputSlot)

    override fun onUpdateMachine(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean {
        if (!shouldCheck) return false
        // インプットに一致するレシピを探索する
        val input: ItemInstance = inputCache ?: inputHandler.getStoredInput()
        inputCache = input
        val recipe: HTItemToItemAndFluidRecipe = findFirstRecipe(input) ?: return run {
            shouldCheck = false
            inputCache = null
            resetProgress()
            false
        }
        // アウトプットに完成品を搬出できるか判定する
        val output: HTItemAndFluidStack = outputCache ?: recipe.apply(input)
        outputCache = output
        if (!canProgress) {
            if (canComplete(recipe, input, output)) {
                canProgress = true
            } else {
                return false
            }
        }
        // 進捗を更新し，最大量を超えたらレシピを実行する
        updateProgress(recipe) {
            useTransaction { transaction: Transaction ->
                val (itemOutput: ItemStack, fluidOutput: FluidStack) = output
                inputHandler.use(recipe.getMatchingStack(input), transaction)
                outputItemHandler.take(itemOutput, transaction)
                outputFluidHandler.take(fluidOutput, transaction)
                transaction.commit()
            }
            playSound(SoundEvents.BLAZE_DEATH)
            inputCache = null
            outputCache = null
        }
        return true
    }

    private fun canComplete(recipe: HTItemToItemAndFluidRecipe, input: ItemInstance, output: HTItemAndFluidStack): Boolean =
        useTransaction { transaction: Transaction ->
            val (itemOutput: ItemStack, fluidOutput: FluidStack) = output
            when {
                inputHandler.use(recipe.getMatchingStack(input), transaction).failed -> false
                !outputItemHandler.take(itemOutput, transaction).fullOrNoneTaken -> false
                else -> outputFluidHandler.take(fluidOutput, transaction).fullOrNoneTaken
            }
        }

    // Multiblock
    override fun hasMultiblock(): Boolean = true

    override fun writeMultiblock(acceptor: HTMultiblockAcceptor) {
        acceptor
            .translate(-2, -1, 0)
            .fill(-1..1, 0..0, -1..1, HTMultiblockPart.single(RagiumBlocks.SANDY_BRICKS))
            .ringY(-1..1, 1, -1..1, HTMultiblockPart.single(RagiumBlocks.SANDY_BRICKS), HTMultiblockPart.Any)
            .fill(-1..1, 2..2, -1..1, HTMultiblockPart.single(RagiumBlocks.SANDY_BRICKS))
    }
}
