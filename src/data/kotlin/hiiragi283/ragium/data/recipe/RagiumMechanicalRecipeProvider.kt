package hiiragi283.ragium.data.recipe

import hiiragi283.lib.color.HTColoredCollection
import hiiragi283.lib.color.VanillaColoredCollections
import hiiragi283.lib.data.HolderAcceptor
import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.VanillaRecipeBuilders
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.data.recipe.ingredient.HTItemIngredientBuilder
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.registry.and
import hiiragi283.lib.registry.or
import hiiragi283.lib.resource.debugPath
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.material.RagiumMaterialHelper
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture

class RagiumMechanicalRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        assembling()
        compressing()
        crushing()
        cutting()
        extracting()
        pressing()
        sifting()

        filling()

        meat()
    }

    val woodPulp: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.WOOD)

    private fun assembling() {
        // Blackstone + Gold -> Gilded Blackstone
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.BLACKSTONE } }
            ingredient {
                +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.GOLD)
                count = 8
            }
            result { +Items.GILDED_BLACKSTONE }
        }.save(exporter)
        // Dirt + Leaves -> Podzol
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.DIRT } }
            ingredient {
                +holderSet(ItemTags.LEAVES)
                count = 8
            }
            result { +Items.PODZOL }
        }.save(exporter)
        // Dirt + Mushroom -> Mycelium
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.DIRT } }
            ingredient { +holderSet(Tags.Items.MUSHROOMS) }
            result { +Items.MYCELIUM }
        }.save(exporter)
        // Crimson Nylium
        RagiumRecipeBuilders.assembling {
            ingredient { +holderSet(Tags.Items.NETHERRACKS) }
            ingredient { items { +Items.CRIMSON_FUNGUS } }
            result { +Items.CRIMSON_NYLIUM }
        }.save(exporter)
        // Warped Nylium
        RagiumRecipeBuilders.assembling {
            ingredient { +holderSet(Tags.Items.NETHERRACKS) }
            ingredient { items { +Items.WARPED_FUNGUS } }
            result { +Items.WARPED_NYLIUM }
        }.save(exporter)
        // String + Slime Ball -> Cobweb
        RagiumRecipeBuilders.assembling {
            ingredient {
                +holderSet(Tags.Items.STRINGS)
                count = 5
            }
            ingredient { +holderSet(Tags.Items.SLIME_BALLS) }
            result { +Items.COBWEB }
        }.save(exporter)

        // XX Ingot + XX Nugget -> XX Chain
        setOf(
            RagiumMaterial.Metal.COPPER to Items.COPPER_CHAIN.unaffected(),
            RagiumMaterial.Metal.IRON to Items.IRON_CHAIN,
        ).forEach { (metal: RagiumMaterial.Metal, chain: Item) ->
            RagiumRecipeBuilders.assembling {
                ingredient { +holderSet(CommonTagPrefixes.INGOT, metal) }
                ingredient {
                    +holderSet(CommonTagPrefixes.NUGGET, metal)
                    count = 3
                }
                result {
                    +chain
                    count = 3
                }
            }.save(exporter)
        }
        // XX Ingot + Torch -> XX Lantern
        setOf(
            RagiumMaterial.Metal.COPPER to Items.COPPER_LANTERN.unaffected(),
            RagiumMaterial.Metal.IRON to Items.LANTERN,
        ).forEach { (metal: RagiumMaterial.Metal, lantern: Item) ->
            RagiumRecipeBuilders.assembling {
                ingredient { +holderSet(CommonTagPrefixes.INGOT, metal) }
                ingredient { items { +Items.TORCH } }
                result {
                    +lantern
                    count = 2
                }
            }.save(exporter)
        }
        RagiumRecipeBuilders.assembling {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.IRON) }
            ingredient { items { +Items.SOUL_TORCH } }
            result {
                +Items.SOUL_LANTERN
                count = 2
            }
        }.save(exporter)
        // Redstone Circuits
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.SMOOTH_STONE_SLAB } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.REDSTONE) }
            result {
                +RagiumItems.REDSTONE_CIRCUIT_BOARD
                count = 2
            }
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient { items { +RagiumItems.REDSTONE_CIRCUIT_BOARD } }
            ingredient { items { +Items.REDSTONE_TORCH } }
            result { +Items.REPEATER }
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.REPEATER } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SILICA) }
            result { +Items.COMPARATOR }
        }.save(exporter)
        // Dispenser
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.DROPPER } }
            ingredient { +holderSet(Tags.Items.TOOLS_BOW) }
            result { +Items.DISPENSER }
        }.save(exporter)
        // TNT
        RagiumRecipeBuilders.assembling {
            ingredient {
                +holderSet(Tags.Items.SANDS)
                count = 4
            }
            ingredient {
                +holderSet(Tags.Items.GUNPOWDERS)
                count = 5
            }
            result {
                +Items.TNT
                count = 2
            }
        }.save(exporter)
        // Head
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.SKELETON_SKULL } }
            ingredient {
                items { +Items.ROTTEN_FLESH }
                count = 8
            }
            result { +Items.ZOMBIE_HEAD }
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.SKELETON_SKULL } }
            ingredient {
                +holderSet(Tags.Items.GUNPOWDERS)
                count = 8
            }
            result { +Items.CREEPER_HEAD }
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.SKELETON_SKULL } }
            ingredient {
                items { +Items.PORKCHOP }
                count = 8
            }
            result { +Items.PIGLIN_HEAD }
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.SKELETON_SKULL } }
            ingredient {
                +holderSet(Tags.Items.LEATHERS)
                count = 8
            }
            result { +Items.PLAYER_HEAD }
        }.save(exporter)

        // Gold Block + Apple -> Enchanted Golden Apple
        RagiumRecipeBuilders.assembling {
            ingredient { items { +Items.APPLE } }
            ingredient {
                +holderSet(CommonTagPrefixes.STORAGE_BLOCK, RagiumMaterial.Metal.GOLD)
                count = 8
            }
            result { +Items.ENCHANTED_GOLDEN_APPLE }
            time *= 8
        }.save(exporter)
    }

    private fun compressing() {
        // Snow -> Snow Block
        RagiumRecipeBuilders.compressing {
            ingredient {
                items { +Items.SNOW }
                count = 8
            }
            result { +Items.SNOW_BLOCK }
        }.save(exporter)
        // Snow Block -> Ice
        RagiumRecipeBuilders.compressing {
            ingredient { items { +Items.SNOW_BLOCK } }
            result { +Items.ICE }
        }.save(exporter)
        // Ice -> Packed Ice
        RagiumRecipeBuilders.compressing {
            ingredient {
                items { +Items.ICE }
                count = 6
            }
            result { +Items.PACKED_ICE }
        }.save(exporter)
        // Packed Ice -> Blue Ice
        RagiumRecipeBuilders.compressing {
            ingredient {
                items { +Items.PACKED_ICE }
                count = 6
            }
            result { +Items.BLUE_ICE }
        }.save(exporter)

        // Mud -> Clay
        RagiumRecipeBuilders.compressing {
            ingredient { items { +Items.MUD } }
            result { +Items.CLAY }
        }.save(exporter)
        // Moss Carpet -> Moss
        RagiumRecipeBuilders.compressing {
            ingredient {
                items { +Items.MOSS_CARPET }
                count = 3
            }
            result {
                +Items.MOSS_BLOCK
                count = 2
            }
            recipeId suffix "_from_carpet"
        }.save(exporter)
        RagiumRecipeBuilders.compressing {
            ingredient {
                items { +Items.PALE_MOSS_CARPET }
                count = 3
            }
            result {
                +Items.PALE_MOSS_BLOCK
                count = 2
            }
            recipeId suffix "_from_carpet"
        }.save(exporter)
        // Sculk Vein -> Sculk
        RagiumRecipeBuilders.compressing {
            ingredient {
                items { +Items.SCULK_VEIN }
                count = 8
            }
            result { +Items.SCULK }
        }.save(exporter)

        // XX Carpet -> XX Wool
        for (color: DyeColor in DyeColor.entries) {
            RagiumRecipeBuilders.compressing {
                ingredient {
                    items { +VanillaColoredCollections.CARPET[color] }
                    count = 3
                }
                result {
                    +VanillaColoredCollections.WOOL[color]
                    count = 2
                }
                recipeId replace id("wool_from_carpet", color.serializedName)
            }.save(exporter)
        }

        // XX Dust -> XX
        for (fuel: RagiumMaterial.Fuel in RagiumMaterial.Fuel.entries) {
            val baseItem: HTSimpleDeferredItem = RagiumMaterialHelper.getBase(fuel)
            RagiumRecipeBuilders.compressing {
                ingredient { +holderSet(CommonTagPrefixes.DUST, fuel) }
                result { +baseItem }
                recipeId suffix "_from_dust"
                condition { itemTagPresent(CommonTagPrefixes.DUST, fuel) }
            }.save(exporter)
        }
        setOf(
            RagiumMaterial.Other.WOOD to RagiumItems.PARTICLE_BOARD,
            RagiumMaterial.Other.PAPER to HTSimpleDeferredItem(vanillaId("paper")),
        ).forEach { (material: RagiumMaterial, item: HTSimpleDeferredItem) ->
            RagiumRecipeBuilders.compressing {
                ingredient {
                    +holderSet(CommonTagPrefixes.DUST, material)
                    count = 2
                }
                result { +item }
            }.save(exporter)
        }
        RagiumRecipeBuilders.compressing {
            ingredient {
                +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.OBSIDIAN)
                count = 4
            }
            result { +Items.OBSIDIAN }
        }.save(exporter)
        RagiumRecipeBuilders.compressing {
            ingredient {
                +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.CARBON)
                count = 64
            }
            result { +Items.DIAMOND }
            time *= 4
            recipeId suffix "_from_carbon"
        }.save(exporter)

        // 4x Blaze Powder -> Blaze Rod
        RagiumRecipeBuilders.compressing {
            ingredient {
                items { +Items.BLAZE_POWDER }
                count = 4
            }
            result { +Items.BLAZE_ROD }
        }.save(exporter)
        // 6x Wind Charge -> Breeze Rod
        RagiumRecipeBuilders.compressing {
            ingredient {
                items { +Items.WIND_CHARGE }
                count = 6
            }
            result { +Items.BREEZE_ROD }
        }.save(exporter)
    }

    private fun crushing() {
        crushMaterial()
        crushWood()

        // Stone -> Cobblestone
        RagiumRecipeBuilders.crushing {
            ingredient {
                +(HolderAcceptor.buildItemSet { +Items.STONE } or holderSet(ItemTags.STONE_BRICKS))
            }
            result { +Items.COBBLESTONE }
            time /= 2
            recipeId suffix "_from_stones"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient {
                items {
                    +Items.DEEPSLATE
                    +Items.POLISHED_DEEPSLATE
                    +Items.DEEPSLATE_BRICKS
                    +Items.CRACKED_DEEPSLATE_BRICKS
                    +Items.DEEPSLATE_TILES
                    +Items.CRACKED_DEEPSLATE_TILES
                    +Items.CHISELED_DEEPSLATE
                }
            }
            result { +Items.COBBLED_DEEPSLATE }
            time /= 2
            recipeId suffix "_from_stones"
        }
        // Cobblestone -> Gravel
        RagiumRecipeBuilders.crushing {
            ingredient {
                +(holderSet(Tags.Items.COBBLESTONES) and notHolderSet(Tags.Items.COBBLESTONES_INFESTED))
            }
            result { +Items.GRAVEL }
            time /= 2
            recipeId suffix "_from_cobblestones"
        }.save(exporter)
        // Gravel -> Sand + 2x Flint Shard
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(Tags.Items.GRAVELS) }
            result { +Items.SAND }
            time /= 2
            recipeId suffix "_from_gravel"
        }.save(exporter)

        // Sandstone -> 4x Sand
        setOf(
            Tags.Items.SANDSTONE_UNCOLORED_BLOCKS to Items.SAND,
            Tags.Items.SANDSTONE_RED_BLOCKS to Items.RED_SAND,
        ).forEach { (input: TagKey<Item>, output: Item) ->
            RagiumRecipeBuilders.crushing {
                ingredient { +holderSet(input) }
                result {
                    +output
                    count = 4
                }
                time /= 2
                recipeId suffix "_from_sandstone"
            }.save(exporter)
        }

        // Book -> 3x Paper Pulp
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.BOOK } }
            result {
                +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.PAPER)
                count = 3
            }
            recipeId suffix "_from_book"
        }.save(exporter)
        // Blaze Rod -> 4x Blaze Powder
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(Tags.Items.RODS_BLAZE) }
            result {
                +Items.BLAZE_POWDER
                count = 4
            }
        }.save(exporter)
        // Breeze Rod -> 6x Wind Charge
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(Tags.Items.RODS_BREEZE) }
            result {
                +Items.WIND_CHARGE
                count = 6
            }
        }.save(exporter)
        // Bone -> 6x Bone Meal
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(Tags.Items.BONES) }
            result {
                +Items.BONE_MEAL
                count = 6
            }
        }.save(exporter)

        // Recycling
        fun recycleEquipment(material: RagiumMaterial, prefix: String = material.materialName) {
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

        recycleEquipment(RagiumMaterial.Metal.COPPER)
        recycleEquipment(RagiumMaterial.Metal.IRON)
        recycleEquipment(RagiumMaterial.Metal.GOLD, "golden")
        recycleEquipment(RagiumMaterial.Gem.DIAMOND)
    }

    private fun crushMaterial() {
        // XX Dust
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.COAL } }
            result { +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Fuel.COAL) }
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.CHARCOAL } }
            result { +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Fuel.CHARCOAL) }
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(RagiumTags.Items.COKES) }
            result { +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Chemical.CARBON) }
        }.save(exporter)

        RagiumRecipeBuilders.crushing {
            ingredient {
                items {
                    +Items.CALCITE
                    +Items.DRIPSTONE_BLOCK
                }
            }
            result { +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Chemical.LIME) }
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient {
                items { +Items.POINTED_DRIPSTONE }
                count = 4
            }
            result { +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Chemical.LIME) }
            recipeId suffix "_from_pointed"
        }.save(exporter)

        for (gem: RagiumMaterial.Gem in RagiumMaterial.Gem.entries) {
            val dust: HTSimpleDeferredItem = RagiumItems.MATERIAL_ITEMS[HTItemPart.DUST, gem] ?: continue
            RagiumRecipeBuilders.crushing {
                ingredient { +holderSet(CommonTagPrefixes.GEM, gem) }
                result { +dust }
                recipeId suffix "_from_gem"
                condition { itemTagPresent(CommonTagPrefixes.GEM, gem) }
            }.save(exporter)
        }

        for (metalLike: RagiumMaterial.MetalLike in RagiumMaterial.MetalLike.entries) {
            val dust: HTSimpleDeferredItem = RagiumItems.MATERIAL_ITEMS[HTItemPart.DUST, metalLike] ?: continue
            RagiumRecipeBuilders.crushing {
                ingredient { +holderSet(CommonTagPrefixes.INGOT, metalLike) }
                result { +dust }
                recipeId suffix "_from_ingot"
                condition { itemTagPresent(CommonTagPrefixes.INGOT, metalLike) }
            }.save(exporter)
        }

        val silicaDust: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Chemical.SILICA)
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.QUARTZ) }
            result { +silicaDust }
            recipeId suffix "_from_quartz"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(RagiumTags.BlockItems.QUARTZ_BLOCKS.item) }
            result {
                +silicaDust
                count = 4
            }
            recipeId suffix "_from_quartz_block"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient {
                +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.AMETHYST)
                count = 4
            }
            result { +silicaDust }
            recipeId suffix "_from_amethyst"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +Items.AMETHYST_BLOCK } }
            result { +silicaDust }
            recipeId suffix "_from_amethyst_block"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(Tags.Items.OBSIDIANS_NORMAL) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.OBSIDIAN)
                count = 4
            }
        }.save(exporter)
        /*RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(Tags.Items.OBSIDIANS_CRYING) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.OBSIDIAN)
                count = 4
            }
            result { +RagiumItems.ELDRITCH_TEAR }
            recipeId suffix "_from_crying"
        }.save(exporter)*/
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(Tags.Items.ENDER_PEARLS) }
            result { +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Other.ENDER_PEARL) }
        }.save(exporter)
        // Gear -> Dust
        for (material: RagiumMaterial in RagiumMaterial.entries) {
            val dust: HTSimpleDeferredItem = RagiumItems.MATERIAL_ITEMS[HTItemPart.DUST, material] ?: continue
            if (RagiumItems.MATERIAL_ITEMS.contains(HTItemPart.GEAR, material)) {
                RagiumRecipeBuilders.crushing {
                    ingredient { +holderSet(CommonTagPrefixes.GEAR, material) }
                    result {
                        +dust
                        count = 4
                    }
                    recipeId suffix "_from_gear"
                }.save(exporter)
            }
        }
    }

    private fun crushWood() {
        setOf(
            Triple(ItemTags.PLANKS, 1, 1),
            Triple(ItemTags.WOODEN_BUTTONS, 1, 1),
            Triple(ItemTags.WOODEN_DOORS, 1, 2),
            Triple(ItemTags.WOODEN_STAIRS, 2, 3),
            Triple(ItemTags.WOODEN_SLABS, 2, 1),
            Triple(ItemTags.WOODEN_PRESSURE_PLATES, 1, 2),
            Triple(ItemTags.WOODEN_SHELVES, 1, 6),
            Triple(ItemTags.LOGS, 1, 6),
            Triple(ItemTags.WOODEN_TRAPDOORS, 3, 1),
            Triple(ItemTags.SIGNS, 1, 2),
            Triple(ItemTags.HANGING_SIGNS, 1, 6),
            Triple(ItemTags.CHEST_BOATS, 1, 13),
            Triple(Tags.Items.BARRELS_WOODEN, 1, 7),
            Triple(Tags.Items.CHESTS_WOODEN, 1, 8),
            Triple(Tags.Items.FENCE_GATES_WOODEN, 1, 4),
            Triple(Tags.Items.FENCES_WOODEN, 1, 1),
            Triple(Tags.Items.RODS_WOODEN, 2, 1),
            Triple(CommonTagPrefixes.GEAR.itemTagKey(RagiumMaterial.Other.WOOD), 4, 1),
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
                recipeId suffix "_from_${input.location().debugPath}"
            }.save(exporter)
        }

        RagiumRecipeBuilders.crushing {
            ingredient { +(holderSet(ItemTags.BOATS) and notHolderSet(ItemTags.CHEST_BOATS)) }
            result {
                +woodPulp
                count = 5
            }
            recipeId suffix "_from_boats"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +Items.WOODEN_SHOVEL } }
            result {
                +woodPulp
                count = 3
            }
            recipeId suffix "_from_shovel"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +Items.WOODEN_PICKAXE } }
            result {
                +woodPulp
                count = 5
            }
            recipeId suffix "_from_pickaxe"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +Items.WOODEN_AXE } }
            result {
                +woodPulp
                count = 5
            }
            recipeId suffix "_from_axe"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +Items.WOODEN_HOE } }
            result {
                +woodPulp
                count = 4
            }
            recipeId suffix "_from_hoe"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +Items.WOODEN_SWORD } }
            result {
                +woodPulp
                count = 3
            }
            recipeId suffix "_from_sword"
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +nonDamaged { +Items.WOODEN_SPEAR } }
            result {
                +woodPulp
                count = 3
            }
            recipeId suffix "_from_spear"
        }.save(exporter)
    }

    private fun cutting() {
        // Sapling -> Stick
        RagiumRecipeBuilders.cutting {
            ingredient { +holderSet(ItemTags.SAPLINGS) }
            result { +Items.STICK }
            recipeId suffix "_from_saplings"
        }.save(exporter)
        // Book -> Leather + 3x Paper
        RagiumRecipeBuilders.cutting {
            ingredient { items { +Items.BOOK } }
            result {
                +Items.PAPER
                count = 3
            }
            result { +Items.LEATHER }
            recipeId suffix "_from_book"
        }.save(exporter)
        // XX with Minecraft -> XX + Minecart
        setOf(
            Items.CHEST_MINECART to Items.CHEST,
            Items.FURNACE_MINECART to Items.FURNACE,
            Items.HOPPER_MINECART to Items.HOPPER,
            Items.TNT_MINECART to Items.TNT,
        ).forEach { (input: Item, output: Item) ->
            RagiumRecipeBuilders.cutting {
                ingredient { items { +input } }
                result { +output }
                result { +Items.MINECART }
                recipeId suffix "_from_minecart"
            }.save(exporter)
        }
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
            recipeId suffix "_from_sabble"
        }.save(exporter)
    }

    private fun extracting() {
        extractingDyes()

        // Wet Sponge -> Sponge + Water
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.WET_SPONGE } }
            itemResult { +Items.SPONGE }
            fluidResult { water() }
        }.save(exporter)
        // Mud -> Dirt + Water
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.MUD } }
            itemResult { +Items.DIRT }
            fluidResult {
                water()
                amount /= 4
            }
            time /= 4
            recipeId suffix "_from_mud"
        }.save(exporter)

        // Kelp -> Dried Kelp + Water
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.KELP } }
            itemResult { +Items.DRIED_KELP }
            fluidResult {
                water()
                amount /= 8
            }
            time /= 4
        }.save(exporter)
        // Rotten Flesh -> Leather
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.ROTTEN_FLESH } }
            itemResult { +Items.LEATHER }
        }.save(exporter)

        // Exp Bottle -> Glass Bottle + Exp
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.EXPERIENCE_BOTTLE } }
            itemResult { +Items.GLASS_BOTTLE }
            fluidResult {
                +RagiumFluids.EXPERIENCE
                amount = 250
            }
            recipeId replace id("experience_from_bottle")
        }.save(exporter)
    }

    private fun extractingDyes() {
        // Single
        val single = HTColoredCollection<(HTItemIngredientBuilder.() -> Unit)?>(
            white = {
                items {
                    +Items.BONE_MEAL
                    +Items.LILY_OF_THE_VALLEY
                }
            },
            orange = {
                items {
                    +Items.ORANGE_TULIP
                    +Items.TORCHFLOWER
                    +Items.OPEN_EYEBLOSSOM
                }
            },
            magenta = { items { +Items.ALLIUM } },
            lightBlue = { items { +Items.BLUE_ORCHID } },
            yellow = {
                items {
                    +Items.DANDELION
                    +Items.GOLDEN_DANDELION
                    +Items.WILDFLOWERS
                }
            },
            lime = { items { +Items.SEA_PICKLE } },
            pink = {
                items {
                    +Items.CACTUS_FLOWER
                    +Items.PINK_PETALS
                    +Items.PINK_TULIP
                }
            },
            gray = { items { +Items.CLOSED_EYEBLOSSOM } },
            lightGray = {
                items {
                    +Items.AZURE_BLUET
                    +Items.OXEYE_DAISY
                    +Items.WHITE_TULIP
                }
            },
            cyan = null,
            purple = null,
            blue = { items { +Items.CORNFLOWER } },
            brown = { items { +Items.COCOA_BEANS } },
            green = { items { +Items.CACTUS } },
            red = {
                items {
                    +Items.POPPY
                    +Items.BEETROOT
                }
            },
            black = {
                items {
                    +Items.INK_SAC
                    +Items.WITHER_ROSE
                }
            },
        )
        for (color: DyeColor in DyeColor.entries) {
            val builder: HTItemIngredientBuilder.() -> Unit = single[color] ?: continue
            RagiumRecipeBuilders.extracting {
                ingredient(builder)
                itemResult {
                    +VanillaColoredCollections.DYE[color]
                    count = 2
                }
                recipeId replace id("dyes", color.serializedName)
            }.save(exporter)
        }
        // Double
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.ROSE_BUSH } }
            itemResult {
                +Items.RED_DYE
                count = 4
            }
            recipeId replace id("dyes", "red_double")
        }.save(exporter)
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.SUNFLOWER } }
            itemResult {
                +Items.YELLOW_DYE
                count = 4
            }
            recipeId replace id("dyes", "yellow_double")
        }.save(exporter)
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.PITCHER_PLANT } }
            itemResult {
                +Items.CYAN_DYE
                count = 4
            }
            recipeId replace id("dyes", "cyan_double")
        }.save(exporter)
        RagiumRecipeBuilders.extracting {
            ingredient { items { +Items.LILAC } }
            itemResult {
                +Items.PINK_DYE
                count = 4
            }
            recipeId replace id("dyes", "pink_double")
        }.save(exporter)
    }

    private fun pressing() {
        // XX Press Die
        VanillaRecipeBuilders.shaped {
            +"AA"
            +"AA"
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON) }
            result { +RagiumItems.BLANK_DIE }
        }.save(exporter)
        for (pressDie: HTSimpleDeferredItem in RagiumItems.PRESS_DIES) {
            VanillaRecipeBuilders.stonecutting {
                ingredient { +holderSet(RagiumTags.Items.PRESS_DIES) }
                result { +pressDie }
            }.save(exporter)
        }

        val unpacking: Ingredient = Ingredient.of(RagiumItems.UNPACKING_DIE)
        // Melon -> Sliced Melon
        RagiumRecipeBuilders.pressing {
            ingredient { items { +Items.MELON } }
            +unpacking
            result {
                +Items.MELON_SLICE
                count = 9
            }
        }.save(exporter)

        // XX Block -> XX
        setOf(
            Items.AMETHYST_BLOCK to Items.AMETHYST_SHARD,
            Items.BRICKS to Items.BRICK,
            Items.CLAY to Items.CLAY_BALL,
            Items.DRIPSTONE_BLOCK to Items.POINTED_DRIPSTONE,
            Items.GLOWSTONE to Items.GLOWSTONE_DUST,
            Items.HONEYCOMB_BLOCK to Items.HONEYCOMB,
            Items.MAGMA_BLOCK to Items.MAGMA_CREAM,
            Items.NETHER_BRICKS to Items.NETHER_BRICK,
            Items.PRISMARINE to Items.PRISMARINE_SHARD,
            Items.PURPUR_BLOCK to Items.POPPED_CHORUS_FRUIT,
            Items.SNOW_BLOCK to Items.SNOWBALL,
            RagiumBlocks.ECHO_BLOCK to Items.ECHO_SHARD,
            RagiumBlocks.FLUORITE_BLOCK to RagiumItems.getOrThrow(HTItemPart.GEM, RagiumMaterial.Gem.FLUORITE),
            // RagiumBlocks.CRYOLITE_BLOCK to RagiumItems.getOrThrow(HTItemPart.GEM, RagiumMaterial.Gem.CRYOLITE)
        ).forEach { (block: ItemLike, base: ItemLike) ->
            RagiumRecipeBuilders.pressing {
                ingredient { items { +block.asItem() } }
                +unpacking
                result {
                    +base.asItem()
                    count = 4
                }
            }.save(exporter)
        }

        setOf(
            RagiumTags.BlockItems.QUARTZ_BLOCKS.item to Items.QUARTZ,
        ).forEach { (block: TagKey<Item>, base: Item) ->
            RagiumRecipeBuilders.pressing {
                ingredient { +holderSet(block) }
                +unpacking
                result {
                    +base
                    count = 4
                }
            }.save(exporter)
        }
    }

    private fun sifting() {
        // Gravel -> Flint
        RagiumRecipeBuilders.sifting {
            ingredient { +holderSet(Tags.Items.GRAVELS) }
            result { +Items.FLINT }
        }.save(exporter)
        // Sand -> 2x Small Salt + 1x Small Niter
        RagiumRecipeBuilders.sifting {
            ingredient {
                +holderSet(Tags.Items.SANDS)
                count = 4
            }
            result {
                +RagiumItems.getOrThrow(HTItemPart.SMALL_DUST, RagiumMaterial.Chemical.SALT)
                count = 2
            }
            result { +RagiumItems.getOrThrow(HTItemPart.SMALL_DUST, RagiumMaterial.Chemical.NITER) }
        }.save(exporter)
    }

    private fun filling() {
        // Glass Bottle + Exp -> Exp Bottle
        RagiumRecipeBuilders.filling {
            itemIngredient { items { +Items.GLASS_BOTTLE } }
            fluidIngredient {
                +holderSet(RagiumFluids.EXPERIENCE)
                amount = 250
            }
            result { +Items.EXPERIENCE_BOTTLE }
        }.save(exporter)
        // Dirt + Water -> Mud
        RagiumRecipeBuilders.filling {
            itemIngredient { items { +Items.DIRT } }
            fluidIngredient {
                +waterSet()
                amount = 250
            }
            result { +Items.MUD }
        }.save(exporter)
    }

    private fun meat() {
        // Meat -> Minced Meat
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(setOf(Tags.Items.FOODS_RAW_FISH, Tags.Items.FOODS_RAW_MEAT)) }
            result { +RagiumItems.MEAT_DUST }
        }.save(exporter)
        // Mined Meat -> Meat Ingot
        RagiumRecipeBuilders.compressing {
            ingredient { items { +RagiumItems.MEAT_DUST } }
            result { +RagiumItems.MEAT_INGOT }
        }.save(exporter)
        // Meat Ingot -> Cooked Meat Ingot
        VanillaRecipeBuilders.smeltingAndSmoking(exporter) {
            ingredient { items { +RagiumItems.MEAT_INGOT } }
            result { +RagiumItems.COOKED_MEAT_INGOT }
            exp = 0.35f
        }

        // Rotten Flesh + HCl -> Minced Meat
        RagiumRecipeBuilders.bathing {
            itemIngredient { items { +Items.ROTTEN_FLESH } }
            fluidIngredient {
                +holderSet(RagiumFluids.HYDROCHLORIC_ACID)
                amount /= 8
            }
            result { +RagiumItems.MEAT_DUST }
            time /= 4
        }.save(exporter)
    }

    override fun getName(): String = "Mechanical Recipes"
}
