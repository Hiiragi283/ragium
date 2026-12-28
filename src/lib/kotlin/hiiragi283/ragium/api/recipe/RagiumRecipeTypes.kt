package hiiragi283.ragium.api.recipe

import hiiragi283.lib.HTConstants
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.recipe.tank.HTTankDrainingRecipe
import hiiragi283.ragium.api.recipe.tank.HTTankFillingRecipe
import net.minecraft.resources.Identifier
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeType
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.OnDatapackSyncEvent

/**
 * Ragiumで使用される[RecipeType]をまとめたクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
@EventBusSubscriber
data object RagiumRecipeTypes {
    @JvmStatic
    val allTypes: Map<Identifier, RecipeType<*>>
        field: MutableMap<Identifier, RecipeType<*>> = mutableMapOf()

    @JvmStatic
    private fun <T : Recipe<*>> create(name: String): RecipeType<T> {
        val id: Identifier = RagiumAPI.id(name)
        val recipeType: RecipeType<T> = RecipeType.simple<T>(id)
        allTypes[id] = recipeType
        return recipeType
    }

    @SubscribeEvent
    fun onDatapackSync(event: OnDatapackSyncEvent) {
        event.sendRecipes(allTypes.values)
    }

    // Tank Interaction
    @JvmField
    val TANK_DRAINING: RecipeType<HTTankDrainingRecipe> = create(RagiumConstants.TANK_DRAINING)

    @JvmField
    val TANK_FILLING: RecipeType<HTTankFillingRecipe> = create(RagiumConstants.TANK_FILLING)

    // Mechanical
    @JvmField
    val ASSEMBLING: RecipeType<RTAssemblingRecipe> = create(RagiumConstants.ASSEMBLING)

    @JvmField
    val COMPRESSING: RecipeType<RTCompressingRecipe> = create(RagiumConstants.COMPRESSING)

    @JvmField
    val CRUSHING: RecipeType<RTCrushingRecipe> = create(RagiumConstants.CRUSHING)

    @JvmField
    val CUTTING: RecipeType<RTCuttingRecipe> = create(RagiumConstants.CUTTING)

    @JvmField
    val EXTRACTING: RecipeType<RTExtractingRecipe> = create(RagiumConstants.EXTRACTING)

    @JvmField
    val PRESSING: RecipeType<RTPressingRecipe> = create(RagiumConstants.PRESSING)

    @JvmField
    val SIFTING: RecipeType<RTSiftingRecipe> = create(RagiumConstants.SIFTING)

    // Heat
    @JvmField
    val ALLOYING: RecipeType<RTAlloyingRecipe> = create(RagiumConstants.ALLOYING)

    @JvmField
    val DRYING: RecipeType<RTDryingRecipe> = create(RagiumConstants.DRYING)

    @JvmField
    val FREEZING: RecipeType<RTFreezingRecipe> = create(RagiumConstants.FREEZING)

    @JvmField
    val MELTING: RecipeType<RTMeltingRecipe> = create(RagiumConstants.MELTING)

    @JvmField
    val PYROLYZING: RecipeType<RTPyrolyzingRecipe> = create(RagiumConstants.PYROLYZING)

    @JvmField
    val REFINING: RecipeType<RTRefiningRecipe> = create(RagiumConstants.REFINING)

    @JvmField
    val SMELTING: RecipeType<RTSmeltingRecipe> = create(HTConstants.SMELTING)

    // Chemical
    @JvmField
    val AUTOCLAVING: RecipeType<RTAutoclavingRecipe> = create(RagiumConstants.AUTOCLAVING)

    @JvmField
    val BATHING: RecipeType<RTBathingRecipe> = create(RagiumConstants.BATHING)

    @JvmField
    val MIXING: RecipeType<RTMixingRecipe> = create(RagiumConstants.MIXING)

    @JvmField
    val FLUID_REACTING: RecipeType<RTFluidReactingRecipe> = create(RagiumConstants.FLUID_REACTING)

    @JvmField
    val ITEM_REACTING: RecipeType<RTItemReactingRecipe> = create(RagiumConstants.ITEM_REACTING)

    // Resource
    @JvmField
    val BREWING: RecipeType<RTBrewingRecipe> = create(RagiumConstants.BREWING)

    @JvmField
    val PLANTING: RecipeType<RTPlantingRecipe> = create(RagiumConstants.PLANTING)

    @JvmField
    val FLUID_MINING: RecipeType<RTFluidMiningRecipe> = create(RagiumConstants.FLUID_MINING)

    @JvmField
    val ITEM_MINING: RecipeType<RTItemMiningRecipe> = create(RagiumConstants.ITEM_MINING)

    // Electronics
    @JvmField
    val ELECTROLYZING: RecipeType<RTElectrolyzingRecipe> = create(RagiumConstants.ELECTROLYZING)

    @JvmField
    val RECONSTRUCTING: RecipeType<RTReconstructingRecipe> = create(RagiumConstants.RECONSTRUCTING)

    @JvmField
    val PRINTING: RecipeType<RTPrintingRecipe> = create(RagiumConstants.PRINTING)

    // Arcane
    @JvmField
    val ENCHANTING: RecipeType<RTEnchantingRecipe> = create(RagiumConstants.ENCHANTING)
}
