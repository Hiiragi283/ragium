package hiiragi283.ragium.data.recipe.compat

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.vanillaId
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.common.item.RagiumItems
import mods.railcraft.world.item.RailcraftItems
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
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
                +RailcraftItems.LEAD_INGOT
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
                +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.OBSIDIAN)
                count = 4
            }
            condition { modLoaded() }
            recipeId suffix "_from_crushed"
        }.save(exporter)
        // Steel Recycling
        val steelMaterial = RagiumMaterial.Alloy.STEEL
        val steelIngot: ItemLike = RailcraftItems.STEEL_INGOT
        recycleMaterial(steelMaterial, 5, "_from_helmet", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_HELMET } }
        recycleMaterial(steelMaterial, 8, "_from_chestplate", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_CHESTPLATE } }
        recycleMaterial(steelMaterial, 7, "_from_leggings", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_LEGGINGS } }
        recycleMaterial(steelMaterial, 4, "_from_boots", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_BOOTS } }

        recycleMaterial(steelMaterial, 1, "_from_shovel", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_SHOVEL } }
        recycleMaterial(steelMaterial, 3, "_from_pickaxe", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_PICKAXE } }
        recycleMaterial(steelMaterial, 3, "_from_axe", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_AXE } }
        recycleMaterial(steelMaterial, 2, "_from_hoe", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_HOE } }
        recycleMaterial(steelMaterial, 2, "_from_sword", ingot = steelIngot) { +nonDamaged { +RailcraftItems.STEEL_PICKAXE } }

        recycleMaterial(steelMaterial, 31, "_from_anvil", ingot = steelIngot) { items { +RailcraftItems.STEEL_ANVIL } }
        recycleMaterial(steelMaterial, 21, "_from_chipped_anvil", ingot = steelIngot) { items { +RailcraftItems.CHIPPED_STEEL_ANVIL } }
        recycleMaterial(steelMaterial, 11, "_from_damaged_anvil", ingot = steelIngot) { items { +RailcraftItems.DAMAGED_STEEL_ANVIL } }
    }
}
