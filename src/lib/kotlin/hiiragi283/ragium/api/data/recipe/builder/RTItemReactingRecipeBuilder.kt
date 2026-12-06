package hiiragi283.ragium.api.data.recipe.builder

import hiiragi283.lib.data.recipe.builder.HTItemOrFluidIngredientAcceptor
import hiiragi283.lib.data.recipe.builder.HTProgressRecipeBuilder
import hiiragi283.lib.data.recipe.result.HTItemOrFluidResultBuilder
import hiiragi283.lib.recipe.ingredient.HTFluidIngredient
import hiiragi283.lib.recipe.ingredient.HTItemIngredient
import hiiragi283.lib.recipe.result.HTItemOrFluidResult
import hiiragi283.lib.util.HTDelegates
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.recipe.RTItemReactingRecipe

class RTItemReactingRecipeBuilder :
    HTProgressRecipeBuilder.SingleResult<RTItemReactingRecipe>(RagiumConstants.REACTING),
    HTItemOrFluidIngredientAcceptor,
    HTItemOrFluidResultBuilder.Holder {
    override fun createRecipe(): RTItemReactingRecipe = RTItemReactingRecipe(itemIngredient, fluidIngredient, result, progressData)

    // Ingredients
    @PublishedApi internal var itemIngredient: HTItemIngredient by HTDelegates.onceInitialize()

    @PublishedApi internal var fluidIngredient: HTFluidIngredient by HTDelegates.onceInitialize()

    override operator fun HTItemIngredient.unaryPlus() {
        itemIngredient = this
    }

    override operator fun HTFluidIngredient.unaryPlus() {
        fluidIngredient = this
    }

    // Results
    override val builder: HTItemOrFluidResultBuilder = HTItemOrFluidResultBuilder()

    override val result: HTItemOrFluidResult by lazy(builder::build)
}
