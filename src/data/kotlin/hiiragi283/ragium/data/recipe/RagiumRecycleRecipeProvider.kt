package hiiragi283.ragium.data.recipe

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.registry.and
import hiiragi283.lib.resource.debugPath
import hiiragi283.lib.resource.vanillaId
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.material.RagiumMaterialHelper
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture

class RagiumRecycleRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    val woodPulp: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.WOOD)
    val ironDust: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Metal.IRON)
    val goldDust: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Metal.GOLD)
    val diamondDust: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Gem.DIAMOND)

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
        crushTool(RagiumMaterial.Other.WOOD, "wooden")
        crushEquipment(RagiumMaterial.Metal.COPPER)
        crushEquipment(RagiumMaterial.Metal.IRON)
        crushEquipment(RagiumMaterial.Metal.GOLD, "golden")
        crushEquipment(RagiumMaterial.Gem.DIAMOND)

        smeltEquipment(RagiumMaterial.Metal.COPPER)
        smeltEquipment(RagiumMaterial.Metal.IRON)
        smeltEquipment(RagiumMaterial.Metal.GOLD, "golden")
    }

    fun crushArmor(material: RagiumMaterial, prefix: String = material.materialName) {
        val dust: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, material)
        // XX Armor -> XX Dust
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_helmet")) } }
            result {
                +dust
                count = 5
            }
            recipeId suffix "_from_helmet"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_chestplate")) } }
            result {
                +dust
                count = 8
            }
            recipeId suffix "_from_chestplate"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_leggings")) } }
            result {
                +dust
                count = 7
            }
            recipeId suffix "_from_leggings"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_boots")) } }
            result {
                +dust
                count = 4
            }
            recipeId suffix "_from_boots"
        }.save(exporter)
    }

    fun crushTool(material: RagiumMaterial, prefix: String = material.materialName) {
        val dust: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, material)
        // XX Tool -> XX Dust + Sawdust
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_shovel")) } }
            result {
                +dust
                count = 1
            }
            result {
                +woodPulp
                count = 2
            }
            recipeId suffix "_from_shovel"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_pickaxe")) } }
            result {
                +dust
                count = 3
            }
            result {
                +woodPulp
                count = 2
            }
            recipeId suffix "_from_pickaxe"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_axe")) } }
            result {
                +dust
                count = 3
            }
            result {
                +woodPulp
                count = 2
            }
            recipeId suffix "_from_axe"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_hoe")) } }
            result {
                +dust
                count = 2
            }
            result {
                +woodPulp
                count = 2
            }
            recipeId suffix "_from_hoe"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_sword")) } }
            result {
                +dust
                count = 2
            }
            result {
                +woodPulp
                count = 1
            }
            recipeId suffix "_from_sword"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_spear")) } }
            result {
                +dust
                count = 1
            }
            result {
                +woodPulp
                count = 2
            }
            recipeId suffix "_from_spear"
        }.save(exporter)
    }

    fun crushEquipment(material: RagiumMaterial, prefix: String = material.materialName) {
        crushArmor(material, prefix)
        crushTool(material, prefix)
    }

    private fun smeltEquipment(material: RagiumMaterial.MetalLike, prefix: String = material.materialName) {
        val ingot: HTSimpleDeferredItem = RagiumMaterialHelper.getIngot(material) ?: return
        // XX Armor -> XX Dust
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_helmet")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 5
            }
            recipeId suffix "_from_helmet"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_chestplate")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 8
            }
            recipeId suffix "_from_chestplate"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_leggings")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 7
            }
            recipeId suffix "_from_leggings"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_boots")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 4
            }
            recipeId suffix "_from_boots"
        }.save(exporter)
        // XX Tool -> XX Dust + Sawdust
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_shovel")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 1
            }
            recipeId suffix "_from_shovel"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_pickaxe")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 3
            }
            recipeId suffix "_from_pickaxe"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_axe")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 3
            }
            recipeId suffix "_from_axe"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_hoe")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 2
            }
            recipeId suffix "_from_hoe"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_sword")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 2
            }
            recipeId suffix "_from_sword"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +nonDamaged { +HTSimpleDeferredItem(vanillaId("${prefix}_spear")) } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            result {
                +ingot
                count = 1
            }
            recipeId suffix "_from_spear"
        }.save(exporter)
    }

    private fun wood() {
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
            ingredient { +(holderSet(ItemTags.BOATS) and notHolderSet(ItemTags.CHEST_BOATS)) }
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
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.IRON_DOOR } }
            result {
                +ironDust
                count = 2
            }
            recipeId suffix "_from_door"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.IRON_TRAPDOOR } }
            result {
                +ironDust
                count = 4
            }
            recipeId suffix "_from_trapdoor"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.HEAVY_WEIGHTED_PRESSURE_PLATE } }
            result {
                +ironDust
                count = 2
            }
            recipeId suffix "_from_pressure_plate"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.MINECART } }
            result {
                +ironDust
                count = 5
            }
            recipeId suffix "_from_minecart"
        }.save(exporter)

        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.ANVIL } }
            result {
                +ironDust
                count = 31
            }
            recipeId suffix "_from_anvil"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.CHIPPED_ANVIL } }
            result {
                +ironDust
                count = 21
            }
            recipeId suffix "_from_chipped_anvil"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.DAMAGED_ANVIL } }
            result {
                +ironDust
                count = 11
            }
            recipeId suffix "_from_damaged_anvil"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.CAULDRON } }
            result {
                +ironDust
                count = 7
            }
            recipeId suffix "_from_cauldron"
        }.save(exporter)
    }

    private fun gold() {
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.LIGHT_WEIGHTED_PRESSURE_PLATE } }
            result {
                +goldDust
                count = 2
            }
            recipeId suffix "_from_pressure_plate"
        }.save(exporter)
    }

    private fun diamond() {
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.JUKEBOX } }
            result { +diamondDust }
            result {
                +woodPulp
                count = 8
            }
            recipeId suffix "_from_jukebox"
        }.save(exporter)
    }
}
