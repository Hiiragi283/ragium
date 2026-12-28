package hiiragi283.ragium.integration.jei

import hiiragi283.lib.HTConstants
import hiiragi283.lib.integration.jei.IRecipeType
import hiiragi283.lib.recipe.viewer.HTCatalysedSingleToSingleViewerRecipe
import hiiragi283.lib.recipe.viewer.HTDoubleToSingleViewerRecipe
import hiiragi283.lib.recipe.viewer.HTFluidSeparatingViewerRecipe
import hiiragi283.lib.recipe.viewer.HTSingleToItemAndFluidViewerRecipe
import hiiragi283.lib.recipe.viewer.HTSingleToMultiViewerRecipe
import hiiragi283.lib.recipe.viewer.HTSingleToSingleViewerRecipe
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.recipe.viewer.RTFluidReactingViewerRecipe
import hiiragi283.ragium.recipe.viewer.RTItemReactingViewerRecipe
import mezz.jei.api.recipe.types.IRecipeType

data object RagiumJeiRecipeTypes {
    @JvmStatic
    private inline fun <reified T : Any> create(name: String): IRecipeType<T> = IRecipeType<T>(RagiumAPI.id(name))

    // Tank Interaction
    @JvmField
    val TANK_DRAINING: IRecipeType<HTDoubleToSingleViewerRecipe> = create(RagiumConstants.TANK_DRAINING)

    @JvmField
    val TANK_FILLING: IRecipeType<HTSingleToItemAndFluidViewerRecipe> = create(RagiumConstants.TANK_FILLING)

    // Mechanical
    @JvmField
    val ASSEMBLING: IRecipeType<HTDoubleToSingleViewerRecipe> = create(RagiumConstants.ASSEMBLING)

    @JvmField
    val COMPRESSING: IRecipeType<HTSingleToSingleViewerRecipe> = create(RagiumConstants.COMPRESSING)

    @JvmField
    val CRUSHING: IRecipeType<HTSingleToMultiViewerRecipe> = create(RagiumConstants.CRUSHING)

    @JvmField
    val CUTTING: IRecipeType<HTSingleToMultiViewerRecipe> = create(RagiumConstants.CUTTING)

    @JvmField
    val EXTRACTING: IRecipeType<HTSingleToItemAndFluidViewerRecipe> = create(RagiumConstants.EXTRACTING)

    @JvmField
    val PRESSING: IRecipeType<HTCatalysedSingleToSingleViewerRecipe> = create(RagiumConstants.PRESSING)

    @JvmField
    val SIFTING: IRecipeType<HTSingleToMultiViewerRecipe> = create(RagiumConstants.SIFTING)

    // Heat
    @JvmField
    val ALLOYING: IRecipeType<HTDoubleToSingleViewerRecipe> = create(RagiumConstants.ALLOYING)

    @JvmField
    val DRYING: IRecipeType<HTSingleToItemAndFluidViewerRecipe> = create(RagiumConstants.DRYING)

    @JvmField
    val FREEZING: IRecipeType<HTCatalysedSingleToSingleViewerRecipe> = create(RagiumConstants.FREEZING)

    @JvmField
    val MELTING: IRecipeType<HTSingleToSingleViewerRecipe> = create(RagiumConstants.MELTING)

    @JvmField
    val PYROLYZING: IRecipeType<HTSingleToItemAndFluidViewerRecipe> = create(RagiumConstants.PYROLYZING)

    @JvmField
    val REFINING: IRecipeType<HTFluidSeparatingViewerRecipe> = create(RagiumConstants.REFINING)

    @JvmField
    val SMELTING: IRecipeType<HTSingleToSingleViewerRecipe> = create(HTConstants.SMELTING)

    // Chemical
    @JvmField
    val AUTOCLAVING: IRecipeType<HTDoubleToSingleViewerRecipe> = create(RagiumConstants.AUTOCLAVING)

    @JvmField
    val BATHING: IRecipeType<HTDoubleToSingleViewerRecipe> = create(RagiumConstants.BATHING)

    @JvmField
    val MIXING: IRecipeType<HTDoubleToSingleViewerRecipe> = create(RagiumConstants.MIXING)

    @JvmField
    val FLUID_REACTING: IRecipeType<RTFluidReactingViewerRecipe> = create(RagiumConstants.FLUID_REACTING)

    @JvmField
    val ITEM_REACTING: IRecipeType<RTItemReactingViewerRecipe> = create(RagiumConstants.ITEM_REACTING)

    // Resource
    @JvmField
    val BREWING: IRecipeType<HTDoubleToSingleViewerRecipe> = create(RagiumConstants.BREWING)

    @JvmField
    val PLANTING: IRecipeType<HTSingleToSingleViewerRecipe> = create(RagiumConstants.PLANTING)

    @JvmField
    val FLUID_MINING: IRecipeType<HTSingleToSingleViewerRecipe> = create(RagiumConstants.FLUID_MINING)

    @JvmField
    val ITEM_MINING: IRecipeType<HTSingleToMultiViewerRecipe> = create(RagiumConstants.ITEM_MINING)

    // Electronics
    @JvmField
    val ELECTROLYZING: IRecipeType<HTFluidSeparatingViewerRecipe> = create(RagiumConstants.ELECTROLYZING)

    @JvmField
    val PRINTING: IRecipeType<HTCatalysedSingleToSingleViewerRecipe> = create(RagiumConstants.PRINTING)

    @JvmField
    val RECONSTRUCTING: IRecipeType<HTCatalysedSingleToSingleViewerRecipe> = create(RagiumConstants.RECONSTRUCTING)

    // Arcane
    @JvmField
    val ENCHANTING: IRecipeType<HTDoubleToSingleViewerRecipe> = create(RagiumConstants.ENCHANTING)
}
