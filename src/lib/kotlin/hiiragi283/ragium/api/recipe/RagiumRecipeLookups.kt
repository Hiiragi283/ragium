package hiiragi283.ragium.api.recipe

import hiiragi283.lib.HTConstants
import hiiragi283.lib.recipe.lookup.HTMutableRecipeLookup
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
    private fun <RECIPE : Any> create(path: String): HTMutableRecipeLookup<RECIPE> = HTMutableRecipeLookup.create(RagiumAPI.id(path))

    // Tank Interaction
    @JvmField
    val TANK_DRAINING: HTMutableRecipeLookup<HTTankDrainingRecipe> = create("${HTConstants.TANK}/draining")

    @JvmField
    val TANK_FILLING: HTMutableRecipeLookup<HTTankFillingRecipe> = create("${HTConstants.TANK}/filling")

    // Mechanical
    @JvmField
    val ASSEMBLING: HTMutableRecipeLookup<RTAssemblingRecipe> = create(RagiumConstants.ASSEMBLING)

    @JvmField
    val COMPRESSING: HTMutableRecipeLookup<RTCompressingRecipe> = create(RagiumConstants.COMPRESSING)

    @JvmField
    val CRUSHING: HTMutableRecipeLookup<RTCrushingRecipe> = create(RagiumConstants.CRUSHING)

    @JvmField
    val CUTTING: HTMutableRecipeLookup<RTCuttingRecipe> = create(RagiumConstants.CUTTING)

    @JvmField
    val EXTRACTING: HTMutableRecipeLookup<RTExtractingRecipe> = create(RagiumConstants.EXTRACTING)

    @JvmField
    val PRESSING: HTMutableRecipeLookup<RTPressingRecipe> = create(RagiumConstants.PRESSING)

    @JvmField
    val SIFTING: HTMutableRecipeLookup<RTSiftingRecipe> = create(RagiumConstants.SIFTING)

    // Heat
    @JvmField
    val ALLOYING: HTMutableRecipeLookup<RTAlloyingRecipe> = create(RagiumConstants.ALLOYING)

    @JvmField
    val DRYING: HTMutableRecipeLookup<RTDryingRecipe> = create(RagiumConstants.DRYING)

    @JvmField
    val FREEZING: HTMutableRecipeLookup<RTFreezingRecipe> = create(RagiumConstants.FREEZING)

    @JvmField
    val MELTING: HTMutableRecipeLookup<RTMeltingRecipe> = create(RagiumConstants.MELTING)

    @JvmField
    val PYROLYZING: HTMutableRecipeLookup<RTPyrolyzingRecipe> = create(RagiumConstants.PYROLYZING)

    @JvmField
    val REFINING: HTMutableRecipeLookup<RTRefiningRecipe> = create(RagiumConstants.REFINING)

    @JvmField
    val SMELTING: HTMutableRecipeLookup<RTSmeltingRecipe> = create(HTConstants.SMELTING)

    // Chemical
    @JvmField
    val AUTOCLAVING: HTMutableRecipeLookup<RTAutoclavingRecipe> = create(RagiumConstants.AUTOCLAVING)

    @JvmField
    val BATHING: HTMutableRecipeLookup<RTBathingRecipe> = create(RagiumConstants.BATHING)

    @JvmField
    val MIXING: HTMutableRecipeLookup<RTMixingRecipe> = create(RagiumConstants.MIXING)

    @JvmField
    val FLUID_REACTING: HTMutableRecipeLookup<RTFluidReactingRecipe> = create(RagiumConstants.FLUID_REACTING)

    @JvmField
    val ITEM_REACTING: HTMutableRecipeLookup<RTItemReactingRecipe> = create(RagiumConstants.ITEM_REACTING)

    // Resource
    @JvmField
    val BREWING: HTMutableRecipeLookup<RTBrewingRecipe> = create(RagiumConstants.BREWING)

    @JvmField
    val PLANTING: HTMutableRecipeLookup<RTPlantingRecipe> = create(RagiumConstants.PLANTING)

    @JvmField
    val FLUID_MINING: HTMutableRecipeLookup<RTFluidMiningRecipe> = create(RagiumConstants.FLUID_MINING)

    @JvmField
    val ITEM_MINING: HTMutableRecipeLookup<RTItemMiningRecipe> = create(RagiumConstants.ITEM_MINING)

    // Electronics
    @JvmField
    val ELECTROLYZING: HTMutableRecipeLookup<RTElectrolyzingRecipe> = create(RagiumConstants.ELECTROLYZING)

    @JvmField
    val PRINTING: HTMutableRecipeLookup<RTPrintingRecipe> = create(RagiumConstants.PRINTING)

    @JvmField
    val RECONSTRUCTING: HTMutableRecipeLookup<RTReconstructingRecipe> = create(RagiumConstants.RECONSTRUCTING)

    // Arcane
    @JvmField
    val ENCHANTING: HTMutableRecipeLookup<RTEnchantingRecipe> = create(RagiumConstants.ENCHANTING)
}
