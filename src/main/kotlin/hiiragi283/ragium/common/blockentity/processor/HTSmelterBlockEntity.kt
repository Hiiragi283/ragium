package hiiragi283.ragium.common.blockentity.processor

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.recipe.base.HTItemToItemRecipe
import hiiragi283.lib.recipe.base.HTProgressData
import hiiragi283.lib.recipe.handler.output.HTOutputHandler
import hiiragi283.lib.recipe.handler.output.HTOutputHandlerHelper
import hiiragi283.lib.recipe.ingredient.HTItemIngredient
import hiiragi283.lib.recipe.lookup.HTCompoundRecipeLookup
import hiiragi283.lib.recipe.lookup.HTRecipeLookup
import hiiragi283.lib.recipe.lookup.HTVanillaRecipeLookup
import hiiragi283.lib.recipe.lookup.map
import hiiragi283.lib.transfer.item.HTBasicItemSlot
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.blockentity.processor.base.HTItemToBlockEntity
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import hiiragi283.ragium.config.HTEnergyConfig
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.world.item.ItemInstance
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.AbstractCookingRecipe
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.item.ItemResource

class HTSmelterBlockEntity(pos: BlockPos, state: BlockState) :
    HTItemToBlockEntity.SingleOutput<ItemStack, HTItemToItemRecipe>(RagiumBlockEntityTypes.SMELTER.get(), pos, state) {
    companion object {
        @JvmStatic
        private val FAKE_INPUT = SingleRecipeInput(ItemStack.EMPTY)
    }

    private lateinit var typeSlot: HTBasicItemSlot
    private lateinit var outputSlot: HTBasicItemSlot

    override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
        createInputSlot(builder, listener)
        typeSlot = builder.addSlot(HTSlotInfo.NONE, HTBasicItemSlot.catalyst(listener))
        outputSlot = builder.addSlot(HTSlotInfo.OUTPUT, HTBasicItemSlot.output(listener))
    }

    override fun setupMenu(widgetHolder: HTWidgetHolder) {
        super.setupMenu(widgetHolder)
        addEnergySlot(widgetHolder, HTSlotHelper.getSlotPosX(2.5), HTSlotHelper.getSlotPosY(1))
        // progress
        addProgressBar(widgetHolder)
        // inputs
        widgetHolder += HTItemWidget.Container(
            inputSlot,
            HTSlotHelper.getSlotPosX(2.5),
            HTSlotHelper.getSlotPosY(0),
            HTBackgroundType.INPUT,
        )
        widgetHolder.track(inputSlot)
        widgetHolder += HTItemWidget.Container(
            typeSlot,
            HTSlotHelper.getSlotPosX(2.5),
            HTSlotHelper.getSlotPosY(2),
            HTBackgroundType.NONE,
        )
        widgetHolder.track(typeSlot)
        // output
        widgetHolder += HTItemWidget.Container(
            outputSlot,
            HTSlotHelper.getSlotPosX(6),
            HTSlotHelper.getSlotPosY(1),
            HTBackgroundType.OUTPUT,
        )
        widgetHolder.track(outputSlot)
    }

    //    HTItemToBlockEntity    //

    private val blastingLookup: HTRecipeLookup<HTItemToItemRecipe> = fromRecipeType(RecipeType.BLASTING)
    private val smokingLookup: HTRecipeLookup<HTItemToItemRecipe> = fromRecipeType(RecipeType.SMOKING)
    private val smeltingLookup: HTRecipeLookup<HTItemToItemRecipe> = fromRecipeType(RecipeType.SMELTING)

    private fun fromRecipeType(recipeType: RecipeType<out AbstractCookingRecipe>): HTRecipeLookup<HTItemToItemRecipe> =
        HTVanillaRecipeLookup(recipeType).map {
            it.let(::wrapRecipe)
        }

    override fun getLookup(): HTRecipeLookup<HTItemToItemRecipe> {
        val resourceIn: ItemResource = typeSlot.resource
        return when {
            resourceIn.`is`(Items.BLAST_FURNACE) -> blastingLookup
            resourceIn.`is`(Items.SMOKER) -> smokingLookup
            else -> HTCompoundRecipeLookup(smeltingLookup, RagiumRecipeLookups.SMELTING)
        }
    }

    private fun wrapRecipe(recipe: AbstractCookingRecipe): HTItemToItemRecipe = object : HTItemToItemRecipe {
        override val progressData: HTProgressData = HTProgressData(recipe.cookingTime())

        override val ingredient = HTItemIngredient(recipe.input(), 1)

        override fun apply(input: ItemInstance): ItemStack = recipe.assemble(FAKE_INPUT)
    }

    override fun createOutputHandler(): HTOutputHandler<ItemStack> = HTOutputHandlerHelper.forItem(outputSlot)

    override fun getConfig(): HTEnergyConfig = RagiumConfig.SERVER.processor.smelter
}
