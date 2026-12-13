package hiiragi283.ragium.api.recipe

import com.mojang.serialization.MapCodec
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.recipe.tank.HTTankDrainingRecipe
import hiiragi283.ragium.api.recipe.tank.HTTankFillingRecipe
import hiiragi283.ragium.api.recipe.tank.RTEldritchDrainingRecipe
import hiiragi283.ragium.api.recipe.tank.RTMendingDrainingRecipe
import hiiragi283.ragium.api.recipe.tank.RTPotionDrainingRecipe
import hiiragi283.ragium.api.recipe.tank.RTPotionFillingRecipe
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.Identifier
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeSerializer

/**
 * Ragiumで使用される[RecipeSerializer]をまとめたクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object RagiumRecipeSerializers {
    @JvmStatic
    val allSerializers: Map<Identifier, RecipeSerializer<*>>
        field: MutableMap<Identifier, RecipeSerializer<*>> = Object2ObjectLinkedOpenHashMap()

    @JvmStatic
    private fun <RECIPE : Recipe<*>> register(
        name: String,
        codec: MapCodec<RECIPE>,
        streamCodec: StreamCodec<RegistryFriendlyByteBuf, RECIPE>,
    ): RecipeSerializer<RECIPE> = register(name, RecipeSerializer(codec, streamCodec))

    @JvmStatic
    private fun <RECIPE : Recipe<*>> register(name: String, serializer: RecipeSerializer<RECIPE>): RecipeSerializer<RECIPE> {
        allSerializers[RagiumAPI.id(name)] = serializer
        return serializer
    }

    // Tank Interaction
    @JvmField
    val TANK_DRAINING: RecipeSerializer<HTTankDrainingRecipe.Simple> =
        register(RagiumConstants.TANK_DRAINING, HTTankDrainingRecipe.Simple.SERIALIZER)

    @JvmField
    val TANK_FILLING: RecipeSerializer<HTTankFillingRecipe.Simple> =
        register(RagiumConstants.TANK_FILLING, HTTankFillingRecipe.Simple.SERIALIZER)

    @JvmField
    val POTION_DRAINING: RecipeSerializer<RTPotionDrainingRecipe> =
        register("${RagiumConstants.TANK_DRAINING}/potion", RTPotionDrainingRecipe.SERIALIZER)

    @JvmField
    val POTION_FILLING: RecipeSerializer<RTPotionFillingRecipe> =
        register("${RagiumConstants.TANK_FILLING}/potion", RTPotionFillingRecipe.SERIALIZER)

    @JvmField
    val MENDING_DRAINING: RecipeSerializer<RTMendingDrainingRecipe> =
        register("${RagiumConstants.TANK_DRAINING}/memding", RTMendingDrainingRecipe.SERIALIZER)

    @JvmField
    val ELDRITCH_DRAINING: RecipeSerializer<RTEldritchDrainingRecipe> =
        register("${RagiumConstants.TANK_DRAINING}/eldritch", RTEldritchDrainingRecipe.SERIALIZER)

    // Mechanical
    @JvmField
    val ASSEMBLING: RecipeSerializer<RTAssemblingRecipe> =
        register(RagiumConstants.ASSEMBLING, RTAssemblingRecipe.SERIALIZER)

    @JvmField
    val COMPRESSING: RecipeSerializer<RTCompressingRecipe> =
        register(RagiumConstants.COMPRESSING, RTCompressingRecipe.SERIALIZER)

    @JvmField
    val CRUSHING: RecipeSerializer<RTCrushingRecipe> =
        register(RagiumConstants.CRUSHING, RTCrushingRecipe.SERIALIZER)

    @JvmField
    val CUTTING: RecipeSerializer<RTCuttingRecipe> =
        register(RagiumConstants.CUTTING, RTCuttingRecipe.SERIALIZER)

    @JvmField
    val EXTRACTING: RecipeSerializer<RTExtractingRecipe> =
        register(RagiumConstants.EXTRACTING, RTExtractingRecipe.SERIALIZER)

    @JvmField
    val PRESSING: RecipeSerializer<RTPressingRecipe> =
        register(RagiumConstants.PRESSING, RTPressingRecipe.SERIALIZER)

    @JvmField
    val SIFTING: RecipeSerializer<RTSiftingRecipe> =
        register(RagiumConstants.SIFTING, RTSiftingRecipe.SERIALIZER)

    // Heat
    @JvmField
    val ALLOYING: RecipeSerializer<RTAlloyingRecipe> =
        register(RagiumConstants.ALLOYING, RTAlloyingRecipe.SERIALIZER)

    @JvmField
    val DRYING: RecipeSerializer<RTDryingRecipe> =
        register(RagiumConstants.DRYING, RTDryingRecipe.SERIALIZER)

    @JvmField
    val FREEZING: RecipeSerializer<RTFreezingRecipe> =
        register(RagiumConstants.FREEZING, RTFreezingRecipe.SERIALIZER)

    @JvmField
    val MELTING: RecipeSerializer<RTMeltingRecipe> =
        register(RagiumConstants.MELTING, RTMeltingRecipe.SERIALIZER)

    @JvmField
    val PYROLYZING: RecipeSerializer<RTPyrolyzingRecipe> =
        register(RagiumConstants.PYROLYZING, RTPyrolyzingRecipe.SERIALIZER)

    @JvmField
    val REFINING: RecipeSerializer<RTRefiningRecipe> =
        register(RagiumConstants.REFINING, RTRefiningRecipe.SERIALIZER)

    // Chemical
    @JvmField
    val AUTOCLAVING: RecipeSerializer<RTAutoclavingRecipe> =
        register(RagiumConstants.AUTOCLAVING, RTAutoclavingRecipe.SERIALIZER)

    @JvmField
    val BATHING: RecipeSerializer<RTBathingRecipe> =
        register(RagiumConstants.BATHING, RTBathingRecipe.SERIALIZER)

    @JvmField
    val MIXING: RecipeSerializer<RTMixingRecipe> =
        register(RagiumConstants.MIXING, RTMixingRecipe.SERIALIZER)

    @JvmField
    val FLUID_REACTING: RecipeSerializer<RTFluidReactingRecipe> =
        register(RagiumConstants.FLUID_REACTING, RTFluidReactingRecipe.SERIALIZER)

    @JvmField
    val ITEM_REACTING: RecipeSerializer<RTItemReactingRecipe> =
        register(RagiumConstants.ITEM_REACTING, RTItemReactingRecipe.SERIALIZER)

    // Resource
    @JvmField
    val BREWING: RecipeSerializer<RTBrewingRecipe> =
        register(RagiumConstants.BREWING, RTBrewingRecipe.SERIALIZER)

    @JvmField
    val PLANTING: RecipeSerializer<RTPlantingRecipe> =
        register(RagiumConstants.PLANTING, RTPlantingRecipe.SERIALIZER)

    @JvmField
    val FLUID_MINING: RecipeSerializer<RTFluidMiningRecipe> =
        register(RagiumConstants.FLUID_MINING, RTFluidMiningRecipe.SERIALIZER)

    @JvmField
    val ITEM_MINING: RecipeSerializer<RTItemMiningRecipe> =
        register(RagiumConstants.ITEM_MINING, RTItemMiningRecipe.SERIALIZER)

    // Electronics
    @JvmField
    val ELECTROLYZING: RecipeSerializer<RTElectrolyzingRecipe> =
        register(RagiumConstants.ELECTROLYZING, RTElectrolyzingRecipe.SERIALIZER)

    @JvmField
    val RECONSTRUCTING: RecipeSerializer<RTReconstructingRecipe> =
        register(RagiumConstants.RECONSTRUCTING, RTReconstructingRecipe.SERIALIZER)

    @JvmField
    val PRINTING: RecipeSerializer<RTPrintingRecipe> =
        register(RagiumConstants.PRINTING, RTPrintingRecipe.SERIALIZER)

    // Arcane
    @JvmField
    val ENCHANTING: RecipeSerializer<RTEnchantingRecipe> =
        register(RagiumConstants.ENCHANTING, RTEnchantingRecipe.SERIALIZER)
}
