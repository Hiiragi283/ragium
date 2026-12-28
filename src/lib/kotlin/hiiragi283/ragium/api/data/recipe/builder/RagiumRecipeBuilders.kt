@file:OptIn(ExperimentalContracts::class)

package hiiragi283.ragium.api.data.recipe.builder

import hiiragi283.lib.HTConstants
import hiiragi283.lib.data.recipe.builder.HTFluidSeparatingRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTFluidToItemAndFluidRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTItemAndFluidToFluidRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTItemAndFluidToItemRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTItemCombineRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTItemToFluidRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTItemToItemAndFluidRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTItemToItemRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTItemToMultiItemRecipeBuilder
import hiiragi283.lib.data.recipe.builder.HTSingleRecipeBuilder
import hiiragi283.lib.recipe.ingredient.HTFluidIngredient
import hiiragi283.lib.recipe.ingredient.HTItemIngredient
import hiiragi283.lib.recipe.result.HTItemResult
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.recipe.RTAlloyingRecipe
import hiiragi283.ragium.api.recipe.RTAssemblingRecipe
import hiiragi283.ragium.api.recipe.RTAutoclavingRecipe
import hiiragi283.ragium.api.recipe.RTBathingRecipe
import hiiragi283.ragium.api.recipe.RTBrewingRecipe
import hiiragi283.ragium.api.recipe.RTCompressingRecipe
import hiiragi283.ragium.api.recipe.RTCrushingRecipe
import hiiragi283.ragium.api.recipe.RTCuttingRecipe
import hiiragi283.ragium.api.recipe.RTDryingRecipe
import hiiragi283.ragium.api.recipe.RTElectrolyzingRecipe
import hiiragi283.ragium.api.recipe.RTEnchantingRecipe
import hiiragi283.ragium.api.recipe.RTExtractingRecipe
import hiiragi283.ragium.api.recipe.RTFluidMiningRecipe
import hiiragi283.ragium.api.recipe.RTFreezingRecipe
import hiiragi283.ragium.api.recipe.RTItemMiningRecipe
import hiiragi283.ragium.api.recipe.RTMeltingRecipe
import hiiragi283.ragium.api.recipe.RTMixingRecipe
import hiiragi283.ragium.api.recipe.RTPlantingRecipe
import hiiragi283.ragium.api.recipe.RTPressingRecipe
import hiiragi283.ragium.api.recipe.RTPyrolyzingRecipe
import hiiragi283.ragium.api.recipe.RTReconstructingRecipe
import hiiragi283.ragium.api.recipe.RTRefiningRecipe
import hiiragi283.ragium.api.recipe.RTSiftingRecipe
import hiiragi283.ragium.api.recipe.RTSmeltingRecipe
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * Ragiumで使用されるレシピビルダーをまとめたクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object RagiumRecipeBuilders {
    // Tank Interaction
    @JvmStatic
    inline fun tankDraining(builderAction: HTTankDrainingRecipeBuilder.() -> Unit): HTTankDrainingRecipeBuilder {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTTankDrainingRecipeBuilder().apply(builderAction)
    }

    @JvmStatic
    inline fun tankFilling(builderAction: HTTankFillingRecipeBuilder.() -> Unit): HTTankFillingRecipeBuilder {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTTankFillingRecipeBuilder().apply(builderAction)
    }

    // Mechanical
    @JvmStatic
    inline fun assembling(builderAction: HTItemCombineRecipeBuilder<RTAssemblingRecipe>.() -> Unit): HTItemCombineRecipeBuilder<RTAssemblingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemCombineRecipeBuilder(RagiumConstants.ASSEMBLING, ::RTAssemblingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun compressing(builderAction: HTItemToItemRecipeBuilder<RTCompressingRecipe>.() -> Unit): HTItemToItemRecipeBuilder<RTCompressingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Basic(RagiumConstants.COMPRESSING, ::RTCompressingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun crushing(
        builderAction: HTItemToMultiItemRecipeBuilder<RTCrushingRecipe>.() -> Unit,
    ): HTItemToMultiItemRecipeBuilder<RTCrushingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemToMultiItemRecipeBuilder(RagiumConstants.CRUSHING, ::RTCrushingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun cutting(builderAction: HTItemToMultiItemRecipeBuilder<RTCuttingRecipe>.() -> Unit): HTItemToMultiItemRecipeBuilder<RTCuttingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemToMultiItemRecipeBuilder(RagiumConstants.CUTTING, ::RTCuttingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun extracting(
        builderAction: HTItemToItemAndFluidRecipeBuilder<RTExtractingRecipe>.() -> Unit,
    ): HTItemToItemAndFluidRecipeBuilder<RTExtractingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemToItemAndFluidRecipeBuilder(RagiumConstants.EXTRACTING, ::RTExtractingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun pressing(
        builderAction: HTSingleRecipeBuilder.Catalysed<HTItemIngredient, HTItemResult, RTPressingRecipe>.() -> Unit,
    ): HTSingleRecipeBuilder.Catalysed<HTItemIngredient, HTItemResult, RTPressingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Catalysed(RagiumConstants.PRESSING, ::RTPressingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun sifting(builderAction: HTItemToMultiItemRecipeBuilder<RTSiftingRecipe>.() -> Unit): HTItemToMultiItemRecipeBuilder<RTSiftingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemToMultiItemRecipeBuilder(RagiumConstants.SIFTING, ::RTSiftingRecipe).apply(builderAction)
    }

    // Heat
    @JvmStatic
    inline fun alloying(builderAction: HTItemCombineRecipeBuilder<RTAlloyingRecipe>.() -> Unit): HTItemCombineRecipeBuilder<RTAlloyingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemCombineRecipeBuilder(RagiumConstants.ALLOYING, ::RTAlloyingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun drying(
        builderAction: HTFluidToItemAndFluidRecipeBuilder<RTDryingRecipe>.() -> Unit,
    ): HTFluidToItemAndFluidRecipeBuilder<RTDryingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTFluidToItemAndFluidRecipeBuilder(RagiumConstants.DRYING, ::RTDryingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun freezing(
        builderAction: HTSingleRecipeBuilder.Catalysed<HTFluidIngredient, HTItemResult, RTFreezingRecipe>.() -> Unit,
    ): HTSingleRecipeBuilder.Catalysed<HTFluidIngredient, HTItemResult, RTFreezingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Catalysed(RagiumConstants.FREEZING, ::RTFreezingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun melting(builderAction: HTItemToFluidRecipeBuilder<RTMeltingRecipe>.() -> Unit): HTItemToFluidRecipeBuilder<RTMeltingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Basic(RagiumConstants.MELTING, ::RTMeltingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun pyrolyzing(
        builderAction: HTItemToItemAndFluidRecipeBuilder<RTPyrolyzingRecipe>.() -> Unit,
    ): HTItemToItemAndFluidRecipeBuilder<RTPyrolyzingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemToItemAndFluidRecipeBuilder(RagiumConstants.PYROLYZING, ::RTPyrolyzingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun refining(
        builderAction: HTFluidSeparatingRecipeBuilder<RTRefiningRecipe>.() -> Unit,
    ): HTFluidSeparatingRecipeBuilder<RTRefiningRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTFluidSeparatingRecipeBuilder(RagiumConstants.REFINING, ::RTRefiningRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun smelting(builderAction: HTItemToItemRecipeBuilder<RTSmeltingRecipe>.() -> Unit): HTItemToItemRecipeBuilder<RTSmeltingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Basic(HTConstants.SMELTING, ::RTSmeltingRecipe).apply(builderAction)
    }

    // Chemical
    @JvmStatic
    inline fun autoclaving(
        builderAction: HTItemAndFluidToItemRecipeBuilder<RTAutoclavingRecipe>.() -> Unit,
    ): HTItemAndFluidToItemRecipeBuilder<RTAutoclavingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemAndFluidToItemRecipeBuilder(RagiumConstants.AUTOCLAVING, ::RTAutoclavingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun bathing(
        builderAction: HTItemAndFluidToItemRecipeBuilder<RTBathingRecipe>.() -> Unit,
    ): HTItemAndFluidToItemRecipeBuilder<RTBathingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemAndFluidToItemRecipeBuilder(RagiumConstants.BATHING, ::RTBathingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun mixing(
        builderAction: HTItemAndFluidToFluidRecipeBuilder<RTMixingRecipe>.() -> Unit,
    ): HTItemAndFluidToFluidRecipeBuilder<RTMixingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemAndFluidToFluidRecipeBuilder(RagiumConstants.MIXING, ::RTMixingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun fluidReacting(builderAction: RTFluidReactingRecipeBuilder.() -> Unit): RTFluidReactingRecipeBuilder {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return RTFluidReactingRecipeBuilder().apply(builderAction)
    }

    @JvmStatic
    inline fun itemReacting(builderAction: RTItemReactingRecipeBuilder.() -> Unit): RTItemReactingRecipeBuilder {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return RTItemReactingRecipeBuilder().apply(builderAction)
    }

    // Resource
    @JvmStatic
    inline fun brewing(
        builderAction: HTItemAndFluidToFluidRecipeBuilder<RTBrewingRecipe>.() -> Unit,
    ): HTItemAndFluidToFluidRecipeBuilder<RTBrewingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemAndFluidToFluidRecipeBuilder(RagiumConstants.BREWING, ::RTBrewingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun planting(builderAction: HTItemToItemRecipeBuilder<RTPlantingRecipe>.() -> Unit): HTItemToItemRecipeBuilder<RTPlantingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Basic(RagiumConstants.PLANTING, ::RTPlantingRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun fluidMining(
        builderAction: HTItemToFluidRecipeBuilder<RTFluidMiningRecipe>.() -> Unit,
    ): HTItemToFluidRecipeBuilder<RTFluidMiningRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Basic(RagiumConstants.MINING, ::RTFluidMiningRecipe).apply(builderAction)
    }

    @JvmStatic
    inline fun itemMining(
        builderAction: HTItemToMultiItemRecipeBuilder<RTItemMiningRecipe>.() -> Unit,
    ): HTItemToMultiItemRecipeBuilder<RTItemMiningRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTItemToMultiItemRecipeBuilder(RagiumConstants.MINING, ::RTItemMiningRecipe).apply(builderAction)
    }

    // Electronics
    @JvmStatic
    inline fun electrolyzing(
        builderAction: HTFluidSeparatingRecipeBuilder<RTElectrolyzingRecipe>.() -> Unit,
    ): HTFluidSeparatingRecipeBuilder<RTElectrolyzingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTFluidSeparatingRecipeBuilder(
            RagiumConstants.ELECTROLYZING,
            ::RTElectrolyzingRecipe,
        ).apply(builderAction)
    }

    @JvmStatic
    inline fun printing(builderAction: RTPrintingRecipeBuilder.() -> Unit): RTPrintingRecipeBuilder {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return RTPrintingRecipeBuilder().apply(builderAction)
    }

    @JvmStatic
    inline fun reconstructing(
        builderAction: HTSingleRecipeBuilder.Catalysed<HTItemIngredient, HTItemResult, RTReconstructingRecipe>.() -> Unit,
    ): HTSingleRecipeBuilder.Catalysed<HTItemIngredient, HTItemResult, RTReconstructingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Catalysed(RagiumConstants.RECONSTRUCTING, ::RTReconstructingRecipe).apply(builderAction)
    }

    // Arcane
    @JvmStatic
    inline fun enchanting(builderAction: HTItemToItemRecipeBuilder<RTEnchantingRecipe>.() -> Unit): HTItemToItemRecipeBuilder<RTEnchantingRecipe> {
        contract {
            callsInPlace(builderAction, InvocationKind.EXACTLY_ONCE)
        }
        return HTSingleRecipeBuilder.Basic(RagiumConstants.ENCHANTING, ::RTEnchantingRecipe).apply(builderAction)
    }
}
