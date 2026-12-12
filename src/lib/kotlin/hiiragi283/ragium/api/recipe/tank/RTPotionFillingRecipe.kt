package hiiragi283.ragium.api.recipe.tank

import hiiragi283.lib.item.alchemy.HTBottleType
import hiiragi283.lib.item.alchemy.HTPotionHelper
import hiiragi283.ragium.api.recipe.RagiumRecipeSerializers
import net.minecraft.world.item.crafting.RecipeSerializer
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.FluidStackTemplate
import net.neoforged.neoforge.transfer.item.ItemResource

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
@JvmRecord
data class RTPotionFillingRecipe(val bottleType: HTBottleType) : HTTankFillingRecipe {
    companion object {
        @JvmField
        val SERIALIZER: RecipeSerializer<RTPotionFillingRecipe> = RecipeSerializer(
            HTBottleType.FIELD_CODEC.xmap(::RTPotionFillingRecipe, RTPotionFillingRecipe::bottleType),
            HTBottleType.STREAM_CODEC.map(::RTPotionFillingRecipe, RTPotionFillingRecipe::bottleType).cast(),
        )
    }

    override fun fillContainerFromSlot(container: ItemResource): HTTankFillingRecipe.FilledResult = when {
        isValidContainer(container) -> HTTankFillingRecipe.FilledResult(
            HTPotionHelper.createFluid(container, HTPotionHelper.BOTTLE_AMOUNT).mapOrElse(FluidStackTemplate::create) { FluidStack.EMPTY },
            bottleType.emptyItem.asResourceOrEmpty(),
        )

        else -> HTTankFillingRecipe.FilledResult.EMPTY
    }

    override fun isValidContainer(container: ItemResource): Boolean = bottleType.filledItem.isOf(container) && HTPotionHelper.hasAnyEffect(container)

    override fun getSerializer(): RecipeSerializer<RTPotionFillingRecipe> = RagiumRecipeSerializers.POTION_FILLING
}
