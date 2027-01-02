package hiiragi283.ragium.data.recipe.compat

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.item.armor.HTArmorCollection
import hiiragi283.lib.item.armor.HTArmorType
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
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
                +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Metal.LEAD)
                count = 4
            }
            result { +Items.MINECART }
            recipeId suffix "_from_minecart"
        }.save(exporter)

        // Crushed Obsidian
        RagiumRecipeBuilders.crushing {
            ingredient { items { +RailcraftItems.CRUSHED_OBSIDIAN } }
            result {
                +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.OBSIDIAN)
                count = 6
            }
            recipeId suffix "_from_crushed"
        }.save(exporter)
        // Steel Recycling
        recycleEquipment(
            RagiumMaterial.Alloy.STEEL,
            HTToolCollection { toolType: HTToolType ->
                when (toolType) {
                    HTToolType.SWORD -> RailcraftItems.STEEL_SWORD
                    HTToolType.SHOVEL -> RailcraftItems.STEEL_SHOVEL
                    HTToolType.PICKAXE -> RailcraftItems.STEEL_PICKAXE
                    HTToolType.AXE -> RailcraftItems.STEEL_AXE
                    HTToolType.HOE -> RailcraftItems.STEEL_HOE
                }
            },
            HTArmorCollection { armorType: HTArmorType ->
                when (armorType) {
                    HTArmorType.HELMET -> RailcraftItems.STEEL_HELMET
                    HTArmorType.CHESTPLATE -> RailcraftItems.STEEL_CHESTPLATE
                    HTArmorType.LEGGINGS -> RailcraftItems.STEEL_LEGGINGS
                    HTArmorType.BOOTS -> RailcraftItems.STEEL_BOOTS
                }
            },
        )

        recycleMaterial(RagiumMaterial.Alloy.STEEL, 31, "_from_anvil") { items { +RailcraftItems.STEEL_ANVIL } }
        recycleMaterial(RagiumMaterial.Alloy.STEEL, 21, "_from_chipped_anvil") { items { +RailcraftItems.CHIPPED_STEEL_ANVIL } }
        recycleMaterial(RagiumMaterial.Alloy.STEEL, 11, "_from_damaged_anvil") { items { +RailcraftItems.DAMAGED_STEEL_ANVIL } }
    }
}
