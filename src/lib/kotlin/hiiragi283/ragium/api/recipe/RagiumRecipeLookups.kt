package hiiragi283.ragium.api.recipe

import hiiragi283.lib.HTConstants
import hiiragi283.lib.recipe.lookup.HTCompoundRecipeLookup
import hiiragi283.lib.recipe.lookup.HTRecipeLookup
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.recipe.tank.HTTankDrainingRecipe
import hiiragi283.ragium.api.recipe.tank.HTTankFillingRecipe

/**
 * Ragiumで使用される[HTRecipeLookup]をまとめたクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object RagiumRecipeLookups {
    @JvmStatic
    private fun <RECIPE : Any> create(path: String): HTCompoundRecipeLookup<RECIPE> = HTCompoundRecipeLookup.create(RagiumAPI.id(path))

    // Tank Interaction
    @JvmField
    val TANK_DRAINING: HTCompoundRecipeLookup<HTTankDrainingRecipe> = create("${HTConstants.TANK}/draining")

    @JvmField
    val TANK_FILLING: HTCompoundRecipeLookup<HTTankFillingRecipe> = create("${HTConstants.TANK}/filling")

    // Mechanical
    @JvmField
    val ASSEMBLING: HTCompoundRecipeLookup<RTAssemblingRecipe> = create(RagiumConstants.ASSEMBLING)

    @JvmField
    val COMPRESSING: HTCompoundRecipeLookup<RTCompressingRecipe> = create(RagiumConstants.COMPRESSING)

    @JvmField
    val CRUSHING: HTCompoundRecipeLookup<RTCrushingRecipe> = create(RagiumConstants.CRUSHING)

    @JvmField
    val CUTTING: HTCompoundRecipeLookup<RTCuttingRecipe> = create(RagiumConstants.CUTTING)

    @JvmField
    val EXTRACTING: HTCompoundRecipeLookup<RTExtractingRecipe> = create(RagiumConstants.EXTRACTING)

    @JvmField
    val PRESSING: HTCompoundRecipeLookup<RTPressingRecipe> = create(RagiumConstants.PRESSING)

    @JvmField
    val SIFTING: HTCompoundRecipeLookup<RTSiftingRecipe> = create(RagiumConstants.SIFTING)

    // Heat
    @JvmField
    val ALLOYING: HTCompoundRecipeLookup<RTAlloyingRecipe> = create(RagiumConstants.ALLOYING)

    @JvmField
    val DRYING: HTCompoundRecipeLookup<RTDryingRecipe> = create(RagiumConstants.DRYING)

    @JvmField
    val FREEZING: HTCompoundRecipeLookup<RTFreezingRecipe> = create(RagiumConstants.FREEZING)

    @JvmField
    val MELTING: HTCompoundRecipeLookup<RTMeltingRecipe> = create(RagiumConstants.MELTING)

    @JvmField
    val PYROLYZING: HTCompoundRecipeLookup<RTPyrolyzingRecipe> = create(RagiumConstants.PYROLYZING)

    @JvmField
    val REFINING: HTCompoundRecipeLookup<RTRefiningRecipe> = create(RagiumConstants.REFINING)

    // Chemical
    @JvmField
    val AUTOCLAVING: HTCompoundRecipeLookup<RTAutoclavingRecipe> = create(RagiumConstants.AUTOCLAVING)

    @JvmField
    val BATHING: HTCompoundRecipeLookup<RTBathingRecipe> = create(RagiumConstants.BATHING)

    @JvmField
    val MIXING: HTCompoundRecipeLookup<RTMixingRecipe> = create(RagiumConstants.MIXING)

    @JvmField
    val FLUID_REACTING: HTCompoundRecipeLookup<RTFluidReactingRecipe> = create(RagiumConstants.FLUID_REACTING)

    @JvmField
    val ITEM_REACTING: HTCompoundRecipeLookup<RTItemReactingRecipe> = create(RagiumConstants.ITEM_REACTING)

    // Resource
    @JvmField
    val BREWING: HTCompoundRecipeLookup<RTBrewingRecipe> = create(RagiumConstants.BREWING)

    @JvmField
    val PLANTING: HTCompoundRecipeLookup<RTPlantingRecipe> = create(RagiumConstants.PLANTING)

    @JvmField
    val FLUID_MINING: HTCompoundRecipeLookup<RTFluidMiningRecipe> = create(RagiumConstants.FLUID_MINING)

    @JvmField
    val ITEM_MINING: HTCompoundRecipeLookup<RTItemMiningRecipe> = create(RagiumConstants.ITEM_MINING)

    // Electronics
    @JvmField
    val ELECTROLYZING: HTCompoundRecipeLookup<RTElectrolyzingRecipe> = create(RagiumConstants.ELECTROLYZING)

    @JvmField
    val PRINTING: HTCompoundRecipeLookup<RTPrintingRecipe> = create(RagiumConstants.PRINTING)

    @JvmField
    val RECONSTRUCTING: HTCompoundRecipeLookup<RTReconstructingRecipe> = create(RagiumConstants.RECONSTRUCTING)

    // Arcane
    @JvmField
    val ENCHANTING: HTCompoundRecipeLookup<RTEnchantingRecipe> = create(RagiumConstants.ENCHANTING)
}
