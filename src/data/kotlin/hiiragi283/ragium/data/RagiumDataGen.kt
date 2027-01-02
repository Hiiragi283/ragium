package hiiragi283.ragium.data

import hiiragi283.lib.data.createLootTables
import hiiragi283.ragium.api.world.RagiumDamageTypes
import hiiragi283.ragium.data.advancement.RagiumAdvancementProvider
import hiiragi283.ragium.data.lang.RagiumEnglishLangProvider
import hiiragi283.ragium.data.lang.RagiumJapaneseLangProvider
import hiiragi283.ragium.data.loot.RagiumBlockLootTableProvider
import hiiragi283.ragium.data.loot.RagiumGlobalLootModifierProvider
import hiiragi283.ragium.data.loot.RagiumGlobalLootTableProvider
import hiiragi283.ragium.data.model.RagiumModelProvider
import hiiragi283.ragium.data.recipe.RagiumArcaneRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumChemicalRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumColoringRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumElectronicsRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumHeatRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumMachineRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumMaterialRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumMechanicalRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumOreProcessingRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumRecipePriorityProvider
import hiiragi283.ragium.data.recipe.RagiumRecycleRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumResourceRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumTankInteractionRecipeProvider
import hiiragi283.ragium.data.recipe.RagiumVanillaRecipeProvider
import hiiragi283.ragium.data.recipe.compat.RagiumAE2RecipeProvider
import hiiragi283.ragium.data.recipe.compat.RagiumJDTRecipeProvider
import hiiragi283.ragium.data.recipe.compat.RagiumOritechRecipeProvider
import hiiragi283.ragium.data.recipe.compat.RagiumPnCRecipeProvider
import hiiragi283.ragium.data.recipe.compat.RagiumRCRecipeProvider
import hiiragi283.ragium.data.tag.RagiumBlockTagsProvider
import hiiragi283.ragium.data.tag.RagiumDamageTypeTagsProvider
import hiiragi283.ragium.data.tag.RagiumFluidTagsProvider
import hiiragi283.ragium.data.tag.RagiumItemTagsProvider
import hiiragi283.ragium.data.texture.RagiumTextureProvider
import hiiragi283.ragium.data.worldgen.RagiumWorldData
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.server.packs.PackType
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent

@EventBusSubscriber
data object RagiumDataGen {
    @SubscribeEvent
    fun gatherData(event: GatherDataEvent.Client) {
        event.createDatapackRegistryObjects(
            RegistrySetBuilder()
                .add(Registries.DAMAGE_TYPE, RagiumDamageTypes::bootstrap)
                .apply(RagiumWorldData::bootstrap),
        )

        // Server
        event.createProvider(::RagiumAdvancementProvider)

        event.createProvider(::RagiumDataMapProvider)

        event.createLootTables(
            ::RagiumBlockLootTableProvider to LootContextParamSets.BLOCK,
            RagiumGlobalLootTableProvider::ForBlock to LootContextParamSets.BLOCK,
            RagiumGlobalLootTableProvider::ForEntity to LootContextParamSets.ENTITY,
        )
        event.createProvider(::RagiumGlobalLootModifierProvider)

        event.createProvider(::RagiumVanillaRecipeProvider)

        event.createProvider(::RagiumColoringRecipeProvider)
        event.createProvider(::RagiumMachineRecipeProvider)
        event.createProvider(::RagiumMaterialRecipeProvider)
        event.createProvider(::RagiumOreProcessingRecipeProvider)
        event.createProvider(::RagiumRecycleRecipeProvider)
        event.createProvider(::RagiumTankInteractionRecipeProvider)

        event.createProvider(::RagiumMechanicalRecipeProvider)
        event.createProvider(::RagiumHeatRecipeProvider)
        event.createProvider(::RagiumChemicalRecipeProvider)
        event.createProvider(::RagiumResourceRecipeProvider)
        event.createProvider(::RagiumElectronicsRecipeProvider)
        event.createProvider(::RagiumArcaneRecipeProvider)

        event.createProvider(::RagiumAE2RecipeProvider)
        event.createProvider(::RagiumJDTRecipeProvider)
        event.createProvider(::RagiumOritechRecipeProvider)
        event.createProvider(::RagiumPnCRecipeProvider)
        event.createProvider(::RagiumRCRecipeProvider)

        event.createProvider(::RagiumRecipePriorityProvider)

        event.createProvider(::RagiumBlockTagsProvider)
        event.createProvider(::RagiumFluidTagsProvider)
        event.createProvider(::RagiumItemTagsProvider)

        event.createProvider(::RagiumDamageTypeTagsProvider)
        // Client
        event.createProvider { output: PackOutput -> RagiumTextureProvider(output, event.getResourceManager(PackType.CLIENT_RESOURCES)) }

        event.createProvider(::RagiumSpriteSourceProvider)

        event.createProvider(::RagiumModelProvider)

        event.createProvider(::RagiumEnglishLangProvider)
        event.createProvider(::RagiumJapaneseLangProvider)
        // Report
        event.createProvider(::RagiumRegistryDumpReport)
    }
}
