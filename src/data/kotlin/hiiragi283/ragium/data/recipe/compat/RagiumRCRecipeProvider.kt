package hiiragi283.ragium.data.recipe.compat

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTMaterialKey
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.RagiumMaterial
import mods.railcraft.world.item.RailcraftItems
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import java.util.concurrent.CompletableFuture

class RagiumRCRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider.Integration(packOutput, future, RagiumAPI.MOD_ID, "railcraft") {
    override fun exportValues() {
        // Minecart Splitting
        setOf(
            RailcraftItems.CARGO_MINECART to HTSimpleDeferredItem(vanillaId("barrel")),
            RailcraftItems.TANK_MINECART to RailcraftItems.STRENGTHENED_GLASS.variantFor(DyeColor.WHITE),
            RailcraftItems.VOID_CHEST_MINECART to RailcraftItems.VOID_CHEST,
            RailcraftItems.BED_MINECART to HTSimpleDeferredItem(vanillaId("white_bed")),
            RailcraftItems.WORLD_SPIKE_MINECART to RailcraftItems.WORLD_SPIKE,
        ).forEach { (input: Holder<Item>, output: Holder<Item>) ->
            RagiumRecipeBuilders.cutting {
                ingredient { items { +input } }
                result { +output }
                result { +Items.MINECART }
                condition { modLoaded() }
                recipeId suffix "_from_minecart"
            }.save(exporter)
        }
        RagiumRecipeBuilders.cutting {
            ingredient { items { +RailcraftItems.ENERGY_MINECART } }
            result {
                +Items.REDSTONE_BLOCK
                count = 4
            }
            result {
                +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.LEAD)
                count = 4
            }
            result { +Items.MINECART }
            condition { modLoaded() }
            recipeId suffix "_from_minecart"
        }.save(exporter)

        // Crushed Obsidian
        RagiumRecipeBuilders.crushing {
            ingredient { items { +RailcraftItems.CRUSHED_OBSIDIAN } }
            result {
                +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.OBSIDIAN)
                count = 4
            }
            condition { modLoaded() }
            recipeId suffix "_from_crushed"
        }.save(exporter)
        // Steel Anvil
        val steel = HTMaterialKey("steel")
        RagiumRecipeBuilders.crushing {
            ingredient { items { +RailcraftItems.STEEL_ANVIL } }
            result {
                +holderSet(CommonTagPrefixes.DUST, steel)
                count = 31
            }
            condition { modLoaded() }
            recipeId suffix "_from_anvil"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +RailcraftItems.CHIPPED_STEEL_ANVIL } }
            result {
                +holderSet(CommonTagPrefixes.DUST, steel)
                count = 21
            }
            condition { modLoaded() }
            recipeId suffix "_from_chipped_anvil"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +RailcraftItems.DAMAGED_STEEL_ANVIL } }
            result {
                +holderSet(CommonTagPrefixes.DUST, steel)
                count = 11
            }
            condition { modLoaded() }
            recipeId suffix "_from_damaged_anvil"
        }.save(exporter)
    }
}
