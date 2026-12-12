package hiiragi283.ragium.api.recipe.tank

import hiiragi283.lib.item.alchemy.HTBottleType
import hiiragi283.lib.item.alchemy.HTPotionHelper
import hiiragi283.ragium.api.recipe.RagiumRecipeSerializers
import net.minecraft.world.item.crafting.RecipeSerializer
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
@JvmRecord
data class RTPotionDrainingRecipe(val bottleType: HTBottleType) : HTTankDrainingRecipe {
    companion object {
        @JvmField
        val SERIALIZER: RecipeSerializer<RTPotionDrainingRecipe> = RecipeSerializer(
            HTBottleType.FIELD_CODEC.xmap(::RTPotionDrainingRecipe, RTPotionDrainingRecipe::bottleType),
            HTBottleType.STREAM_CODEC.map(::RTPotionDrainingRecipe, RTPotionDrainingRecipe::bottleType).cast(),
        )
    }

    override fun drainContainerToSlot(container: ItemResource, fluid: FluidResource, amount: Int): HTTankDrainingRecipe.DrainedResult =
        if (isValidContainer(container) && HTPotionHelper.hasAnyEffect(fluid) && amount >= HTPotionHelper.BOTTLE_AMOUNT) {
            HTTankDrainingRecipe.DrainedResult(
                bottleType.filledItem.asResourceOrEmpty(patch = HTPotionHelper.createPotionPatch(fluid)),
                fluid.toStack(HTPotionHelper.BOTTLE_AMOUNT),
            )
        } else {
            HTTankDrainingRecipe.DrainedResult.EMPTY
        }

    override fun isValidContainer(container: ItemResource): Boolean = bottleType.emptyItem.isOf(container)

    override fun getSerializer(): RecipeSerializer<RTPotionDrainingRecipe> = RagiumRecipeSerializers.POTION_DRAINING
}
