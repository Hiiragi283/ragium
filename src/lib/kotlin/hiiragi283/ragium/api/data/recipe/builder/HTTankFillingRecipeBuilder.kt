@file:OptIn(ExperimentalContracts::class)

package hiiragi283.ragium.api.data.recipe.builder

import hiiragi283.lib.data.recipe.builder.HTRecipeBuilder
import hiiragi283.lib.data.recipe.ingredient.IngredientBuilder
import hiiragi283.lib.data.recipe.result.HTFluidResultBuilder
import hiiragi283.lib.data.recipe.result.HTItemResultBuilder
import hiiragi283.lib.recipe.result.HTFluidResult
import hiiragi283.lib.recipe.result.HTItemResult
import hiiragi283.lib.util.HTDelegates
import hiiragi283.lib.util.toOptional
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.recipe.tank.HTTankFillingRecipe
import net.minecraft.resources.Identifier
import net.minecraft.world.item.crafting.Ingredient
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

class HTTankFillingRecipeBuilder : HTRecipeBuilder<HTTankFillingRecipe.Simple>(RagiumConstants.TANK_FILLING) {
    override fun getRecipeId(): Identifier? = result.getId()

    override fun createRecipe(): HTTankFillingRecipe.Simple = HTTankFillingRecipe.Simple(ingredient, result, remainder.toOptional())

    // Ingredient
    @PublishedApi internal var ingredient: Ingredient by HTDelegates.onceInitialize()

    operator fun Ingredient.unaryPlus() {
        ingredient = this
    }

    inline fun ingredient(builderAction: IngredientBuilder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        +IngredientBuilder.build(builderAction)
    }

    // Results
    @PublishedApi internal var remainder: HTItemResult? by HTDelegates.onceOrNull()

    @PublishedApi internal var result: HTFluidResult by HTDelegates.onceInitialize()

    operator fun HTItemResult.unaryPlus() {
        remainder = this
    }

    operator fun HTFluidResult.unaryPlus() {
        result = this
    }

    inline fun remainder(builderAction: HTItemResultBuilder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        +HTItemResultBuilder.build(builderAction)
    }

    inline fun result(builderAction: HTFluidResultBuilder.() -> Unit) {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        +HTFluidResultBuilder.build(builderAction)
    }
}
