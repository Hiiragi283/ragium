package hiiragi283.ragium.api.recipe

import hiiragi283.lib.recipe.HTSerializableRecipe
import hiiragi283.lib.recipe.base.HTItemToRecipe
import hiiragi283.lib.recipe.base.HTProgressData
import hiiragi283.lib.recipe.ingredient.HTItemIngredient
import hiiragi283.lib.recipe.result.HTFluidResult
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleRecipeInput

class RTFluidMiningRecipe(ingredient: HTItemIngredient, result: HTFluidResult, progressData: HTProgressData) :
    HTItemToRecipe.BasicFluid(ingredient, result, progressData),
    HTSerializableRecipe<SingleRecipeInput> {
    companion object {
        @JvmField
        val SERIALIZER: RecipeSerializer<RTFluidMiningRecipe> = RecipeSerializer(codec(::RTFluidMiningRecipe), streamCodec(::RTFluidMiningRecipe))
    }

    override fun getSerializer(): RecipeSerializer<RTFluidMiningRecipe> = RagiumRecipeSerializers.FLUID_MINING

    override fun getType(): RecipeType<RTFluidMiningRecipe> = RagiumRecipeTypes.FLUID_MINING
}
