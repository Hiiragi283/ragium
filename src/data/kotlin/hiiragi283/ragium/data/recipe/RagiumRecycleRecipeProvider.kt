package hiiragi283.ragium.data.recipe

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.debugPath
import hiiragi283.lib.resource.vanillaId
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.resources.Identifier
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture

class RagiumRecycleRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        equipment()

        wood()
        leather()
        iron()
        gold()
        diamond()
    }

    override fun getName(): String = "Recycle Recipes"

    private fun equipment() {
        recycleTool(RagiumMaterial.Other.WOOD, "wooden")
        metalEquipment(RagiumMaterial.Metal.COPPER)
        metalEquipment(RagiumMaterial.Metal.IRON)
        metalEquipment(RagiumMaterial.Metal.GOLD, "golden")
        metalEquipment(RagiumMaterial.Gem.DIAMOND)

        recycleTool(RagiumMaterial.Alloy.SOOTY_IRON, id = ::id)
    }

    private fun metalEquipment(material: RagiumMaterial, prefix: String = material.materialName, id: (String) -> Identifier = ::vanillaId) {
        recycleArmor(material, prefix, id)
        recycleTool(material, prefix, id)
    }

    private fun recycleArmor(material: RagiumMaterial, prefix: String = material.materialName, id: (String) -> Identifier = ::vanillaId) {
        // XX Armor -> XX Dust
        recycleMaterial(material, 5, "_from_helmet") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_helmet")) } }
        recycleMaterial(material, 8, "_from_chestplate") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_chestplate")) } }
        recycleMaterial(material, 7, "_from_leggings") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_leggings")) } }
        recycleMaterial(material, 4, "_from_boots") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_boots")) } }
    }

    private fun recycleTool(material: RagiumMaterial, prefix: String = material.materialName, id: (String) -> Identifier = ::vanillaId) {
        // XX Tool -> XX Dust + Sawdust
        recycleMaterial(material, 1, "_from_shovel") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_shovel")) } }
        recycleMaterial(material, 3, "_from_pickaxe") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_pickaxe")) } }
        recycleMaterial(material, 3, "_from_axe") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_axe")) } }
        recycleMaterial(material, 2, "_from_hoe") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_hoe")) } }
        recycleMaterial(material, 2, "_from_sword") { +nonDamaged { +HTSimpleDeferredItem(id("${prefix}_sword")) } }
        val spear = HTSimpleDeferredItem(id("${prefix}_spear"))
        if (spear.isBound) {
            recycleMaterial(material, 1, "_from_spear") { +nonDamaged { +spear } }
        }
    }

    private fun wood() {
        val woodPulp: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.WOOD)
        // Full Dust
        setOf(
            Pair(ItemTags.PLANKS, 1),
            Pair(ItemTags.WOODEN_BUTTONS, 1),
            Pair(ItemTags.WOODEN_DOORS, 2),
            Pair(ItemTags.WOODEN_PRESSURE_PLATES, 2),
            Pair(ItemTags.WOODEN_SHELVES, 6),
            Pair(ItemTags.LOGS, 6),
            Pair(ItemTags.WOODEN_TRAPDOORS, 3),
            Pair(ItemTags.SIGNS, 2),
            Pair(ItemTags.HANGING_SIGNS, 6),
            Pair(ItemTags.CHEST_BOATS, 13),
            Pair(Tags.Items.BARRELS_WOODEN, 7),
            Pair(Tags.Items.CHESTS_WOODEN, 8),
            Pair(Tags.Items.FENCE_GATES_WOODEN, 4),
            Pair(Tags.Items.FENCES_WOODEN, 1),
        ).forEach { (input: TagKey<Item>, outputCount: Int) ->
            RagiumRecipeBuilders.crushing {
                ingredient { +holderSet(input) }
                result {
                    +woodPulp
                    count = outputCount
                }
                recipeId suffix "_from_${input.location().debugPath}"
            }.save(exporter)
        }

        RagiumRecipeBuilders.crushing {
            ingredient {
                +holderSet(Tags.Items.FENCES_WOODEN)
                count = 3
            }
            result {
                +woodPulp
                count = 5
            }
            recipeId suffix "_from_full_fences_wooden"
        }.save(exporter)
        // Small Dust
        setOf(
            Pair(ItemTags.WOODEN_STAIRS, 6),
            Pair(ItemTags.WOODEN_SLABS, 2),
            Pair(Tags.Items.RODS_WOODEN, 2),
        ).forEach { (input: TagKey<Item>, outputCount: Int) ->
            RagiumRecipeBuilders.crushing {
                ingredient { +holderSet(input) }
                result {
                    +RagiumItems.getOrThrow(HTItemPart.SMALL_DUST, RagiumMaterial.Other.WOOD)
                    count = outputCount
                }
                recipeId suffix "_from_${input.location().debugPath}"
            }.save(exporter)
        }

        setOf(
            Triple(ItemTags.WOODEN_STAIRS, 4, 6),
            Triple(ItemTags.WOODEN_SLABS, 2, 1),
            Triple(Tags.Items.RODS_WOODEN, 2, 1),
        ).forEach { (input: TagKey<Item>, inputCount: Int, outputCount: Int) ->
            RagiumRecipeBuilders.crushing {
                ingredient {
                    +holderSet(input)
                    count = inputCount
                }
                result {
                    +woodPulp
                    count = outputCount
                }
                recipeId suffix "_from_full_${input.location().debugPath}"
            }.save(exporter)
        }
        // Other
        RagiumRecipeBuilders.crushing {
            ingredient { +difference({ +holderSet(ItemTags.BOATS) }, { +holderSet(ItemTags.CHEST_BOATS) }) }
            result {
                +woodPulp
                count = 5
            }
            recipeId suffix "_from_boats"
        }.save(exporter)
        RagiumRecipeBuilders.cutting {
            ingredient { items { +Items.BOOKSHELF } }
            result {
                +Items.BOOK
                count = 3
            }
            result {
                +RagiumItems.PARTICLE_BOARD
                count = 6
            }
            recipeId suffix "_from_bookshelf"
        }.save(exporter)
    }

    private fun leather() {
        // Leather Armor -> Leather
        RagiumRecipeBuilders.cutting {
            ingredient { +nonDamaged { +Items.LEATHER_HELMET } }
            result {
                +Items.LEATHER
                count = 5
            }
            recipeId suffix "_from_helmet"
        }.save(exporter)
        RagiumRecipeBuilders.cutting {
            ingredient { +nonDamaged { +Items.LEATHER_CHESTPLATE } }
            result {
                +Items.LEATHER
                count = 8
            }
            recipeId suffix "_from_chestplate"
        }.save(exporter)
        RagiumRecipeBuilders.cutting {
            ingredient { +nonDamaged { +Items.LEATHER_LEGGINGS } }
            result {
                +Items.LEATHER
                count = 7
            }
            recipeId suffix "_from_leggings"
        }.save(exporter)
        RagiumRecipeBuilders.cutting {
            ingredient { +nonDamaged { +Items.LEATHER_BOOTS } }
            result {
                +Items.LEATHER
                count = 4
            }
            recipeId suffix "_from_boots"
        }.save(exporter)

        RagiumRecipeBuilders.cutting {
            ingredient { items { +Items.SADDLE } }
            result {
                +Items.LEATHER
                count = 3
            }
            result { +Items.IRON_NUGGET }
            recipeId suffix "_from_saddle"
        }.save(exporter)
        RagiumRecipeBuilders.cutting {
            ingredient { items { +Items.ITEM_FRAME } }
            result { +Items.LEATHER }
            result {
                +Items.STICK
                count = 8
            }
            recipeId suffix "_from_item_frame"
        }.save(exporter)
    }

    private fun iron() {
        recycleMaterial(RagiumMaterial.Metal.IRON, 2, "_from_door") { items { +Items.IRON_DOOR } }
        recycleMaterial(RagiumMaterial.Metal.IRON, 4, "_from_trapdoor") { items { +Items.IRON_TRAPDOOR } }
        recycleMaterial(RagiumMaterial.Metal.IRON, 2, "_from_pressure_plate") { items { +Items.HEAVY_WEIGHTED_PRESSURE_PLATE } }
        recycleMaterial(RagiumMaterial.Metal.IRON, 5, "_from_minecart") { items { +Items.MINECART } }
        recycleMaterial(RagiumMaterial.Metal.IRON, 31, "_from_anvil") { items { +Items.ANVIL } }
        recycleMaterial(RagiumMaterial.Metal.IRON, 21, "_from_chipped_anvil") { items { +Items.CHIPPED_ANVIL } }
        recycleMaterial(RagiumMaterial.Metal.IRON, 11, "_from_damaged_anvil") { items { +Items.DAMAGED_ANVIL } }
        recycleMaterial(RagiumMaterial.Metal.IRON, 7, "_from_cauldron") { items { +Items.CAULDRON } }
    }

    private fun gold() {
        recycleMaterial(RagiumMaterial.Metal.GOLD, 2, "_from_pressure_plate") { items { +Items.LIGHT_WEIGHTED_PRESSURE_PLATE } }
    }

    private fun diamond() {
        recycleMaterial(RagiumMaterial.Gem.DIAMOND, 1, "_from_jukebox") { items { +Items.JUKEBOX } }
    }
}
