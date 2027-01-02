package hiiragi283.ragium.data.recipe

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.VanillaRecipeBuilders
import hiiragi283.lib.data.recipe.ingredient.IngredientBuilder
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
import hiiragi283.lib.registry.HTDecorationContent
import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.item.component.RagiumToolMaterials
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Items
import net.minecraft.world.item.ToolMaterial
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture
import kotlin.collections.forEach

class RagiumVanillaRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        vanilla()
        decoration()
        storage()
        upgrade()

        // Particle Board
        VanillaRecipeBuilders.shaped {
            hollow8()
            define('A') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.WOOD) }
            define('B') { +holderSet(Tags.Items.SLIME_BALLS) }
            result {
                +RagiumItems.PARTICLE_BOARD
                count = 4
            }
        }.save(exporter)
        // Cement
        VanillaRecipeBuilders.shapeless {
            ingredient { +holderSet(Tags.Items.SANDS) }
            ingredient { +holderSet(Tags.Items.GRAVELS) }
            result {
                +RagiumItems.CEMENT
                count = 2
            }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { +holderSet(Tags.Items.SANDS) }
            ingredient { +holderSet(Tags.Items.GRAVELS) }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.QUICK_LIME) }
            result {
                +RagiumItems.CEMENT
                count = 4
            }
            recipeId suffix "_with_lime"
        }.save(exporter)

        // XX Tools
        registerTools(RagiumItems.STEEL_TOOLS, RagiumToolMaterials.STEEL)
        registerTools(RagiumItems.INVAR_TOOLS, RagiumToolMaterials.INVAR)
        registerTools(RagiumItems.BLACK_STEEL_TOOLS, RagiumToolMaterials.BLACK_STEEL)
        // Fortune Pickaxe
        VanillaRecipeBuilders.shaped {
            +" B "
            +" B "
            +"AAA"
            define('A') { +holderSet(CommonTagPrefixes.STORAGE_BLOCK, RagiumMaterial.Gem.LAPIS) }
            define('B') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.SILVER) }
            result { +RagiumItems.FORTUNE_PICKAXE }
        }.save(exporter)
        // Silky Pickaxe
        VanillaRecipeBuilders.shaped {
            +" B "
            +" B "
            +"AAA"
            define('A') { +holderSet(RagiumTags.BlockItems.QUARTZ_BLOCKS.item) }
            define('B') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.SILVER) }
            result { +RagiumItems.SILKY_PICKAXE }
        }.save(exporter)
        // Ragium Saber
        VanillaRecipeBuilders.shaped {
            +"A"
            +"A"
            +"B"
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.RAGIUM) }
            define('B') { +holderSet(Tags.Items.OBSIDIANS_CRYING) }
            result { +RagiumItems.RAGIUM_SABER }
        }.save(exporter)
    }

    private fun registerTools(tools: HTToolCollection<HTSimpleDeferredItem>, material: ToolMaterial) {
        fun registerTool(toolType: HTToolType, patterns: Iterable<String>) {
            VanillaRecipeBuilders.shaped {
                this.pattern(patterns)
                define('A') { +holderSet(material.repairItems) }
                define('B') { +holderSet(Tags.Items.RODS_WOODEN) }
                result { +tools[toolType] }
                category = RecipeCategory.TOOLS
            }.save(exporter)
        }

        registerTool(HTToolType.SWORD, listOf("B", "A", "A"))
        registerTool(HTToolType.SHOVEL, listOf("B", "B", "A"))
        registerTool(HTToolType.PICKAXE, listOf(" B ", " B ", "AAA"))
        registerTool(HTToolType.AXE, listOf("B ", "BA", "AA"))
        registerTool(HTToolType.HOE, listOf("B ", "B ", "AA"))
    }

    //    Vanilla    //

    private fun vanilla() {
        // Prismarine Bricks -> 9x Prismarine Shard
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +Items.PRISMARINE_BRICKS } }

            result {
                +Items.PRISMARINE_SHARD
                count = 9
            }
            category = RecipeCategory.BUILDING_BLOCKS
            group = "prismarine_shard"
            recipeId suffix "_from_bricks"
        }.save(exporter)
        // Gunpowder
        VanillaRecipeBuilders.shapeless {
            ingredient {
                +setOf(RagiumMaterial.Fuel.COAL, RagiumMaterial.Fuel.CHARCOAL)
                    .map(CommonTagPrefixes.DUST::itemTagKey)
                    .let(::holderSet)
            }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SULFUR) }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_NITRATE) }
            result {
                +Items.GUNPOWDER
                count = 3
            }
        }.save(exporter)
        // Blaze Rod
        VanillaRecipeBuilders.shaped {
            layered()
            define('A') { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.AMETHYST) }
            define('B') { items { +Items.MAGMA_BLOCK } }
            define('C') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SULFUR) }
            result { +Items.BLAZE_ROD }
        }.save(exporter)
        // Breeze Rod
        VanillaRecipeBuilders.shaped {
            layered()
            define('A') { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.AMETHYST) }
            define('B') { items { +Items.ICE } }
            define('C') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_NITRATE) }
            result { +Items.BREEZE_ROD }
        }.save(exporter)
        // Ender Pearl
        VanillaRecipeBuilders.smelting {
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.ENDER_PEARL) }
            result { +Items.ENDER_PEARL }
            exp = 0.35f
            recipeId suffix "_from_dust"
        }.save(exporter)

        // Fossil Fuels
        fun fossilFuels(outputs: Int, suffix: String, ingredient: IngredientBuilder.() -> Unit) {
            // Torch
            VanillaRecipeBuilders.shaped {
                +"A"
                +"B"
                define('A', ingredient)
                define('B') { +holderSet(Tags.Items.RODS_WOODEN) }
                result {
                    +Items.TORCH
                    count = outputs
                }
                recipeId suffix "_from_$suffix"
            }.save(exporter)
            // Fire Charge
            VanillaRecipeBuilders.shapeless {
                ingredient { +holderSet(Tags.Items.GUNPOWDERS) }
                ingredient { items { +Items.BLAZE_POWDER } }
                ingredient(ingredient)
                result {
                    +Items.FIRE_CHARGE
                    count = outputs - 2
                }
                recipeId suffix "_from_$suffix"
            }.save(exporter)
        }

        fossilFuels(3, "tar") { items { +RagiumItems.TAR } }
        fossilFuels(6, "pitch_coke") { +holderSet(HTCommonTags.Items.PITCH_COKE) }
        fossilFuels(8, "coal_coke") { +holderSet(HTCommonTags.Items.COAL_COKE) }
        // Iron Alt
        fun ironAlt(material: HTMaterialLike, modifier: Float) {
            if (modifier > 2) {
                // Hopper
                VanillaRecipeBuilders.shaped {
                    +"A A"
                    +"ABA"
                    +" A "
                    define('A') { +holderSet(CommonTagPrefixes.INGOT, material) }
                    define('B') { +holderSet(Tags.Items.CHESTS_WOODEN) }
                    result {
                        +Items.HOPPER
                        count = modifier.toInt()
                    }
                    recipeId suffix "_by_${material.materialName}"
                }.save(exporter)
            }
            // Rail
            VanillaRecipeBuilders.shaped {
                +"A A"
                +"ABA"
                +"A A"
                define('A') { +holderSet(CommonTagPrefixes.INGOT, material) }
                define('B') { +holderSet(Tags.Items.RODS_WOODEN) }
                result {
                    +Items.RAIL
                    count = (16 * modifier).toInt()
                }
                recipeId suffix "_by_${material.materialName}"
            }.save(exporter)
        }

        ironAlt(RagiumMaterial.Alloy.STEEL, 2f)
        ironAlt(RagiumMaterial.Alloy.BLACK_STEEL, 4f)
        ironAlt(RagiumMaterial.Alloy.STAINLESS_STEEL, 6f)
    }

    //    Decoration    //

    private fun decoration() {
        RagiumBlocks.ALL_DECORATIONS.forEach(::registerDecoration)

        // Sandy
        VanillaRecipeBuilders.shaped {
            mosaic4()
            define('A') { +holderSet(Tags.Items.SANDSTONE_BLOCKS) }
            define('B') { +holderSet(ItemTags.TERRACOTTA) }
            result {
                +RagiumBlocks.SANDY_BLOCK
                count = 4
            }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            mosaic4()
            define('A') { +holderSet(Tags.Items.SANDS) }
            define('B') { +holderSet(Tags.Items.BRICKS_NORMAL) }
            result { +RagiumBlocks.SANDY_BRICKS }
        }.save(exporter)
        // Quartz Glass Pane
        VanillaRecipeBuilders.shaped {
            +"AAA"
            +"AAA"
            define('A') { items { +RagiumBlocks.QUARTZ_GLASS } }
            result {
                +RagiumBlocks.QUARTZ_GLASS_PANE
                count = 8
            }
        }.save(exporter)

        // Machine
        VanillaRecipeBuilders.shaped {
            +"ABA"
            +"B B"
            +"ABA"
            define('A') { +holderSet(CommonTagPrefixes.NUGGET, RagiumMaterial.Alloy.SOOTY_IRON) }
            define('B') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON) }
            result {
                +RagiumBlocks.DECORATION_CASINGS.basic
                count = 4
            }
        }.save(exporter)

        sequenceOf(RagiumBlocks.DECORATION_CASINGS, RagiumBlocks.DECORATION_HULLS.values).flatten().forEach { block: HTSimpleDeferredBlockAndItem ->
            VanillaRecipeBuilders.stonecutting {
                ingredient { +holderSet(RagiumTags.BlockItems.DECORATIONS_MACHINE.item) }
                result { +block }
            }.save(exporter)
        }
    }

    private fun registerDecoration(content: HTDecorationContent) {
        val (base, slab, stairs, wall) = content
        val stonecutterInput: IngredientBuilder.() -> Unit = {
            items {
                +base
                content.parent?.base?.let { +it }
            }
        }
        // Slab
        VanillaRecipeBuilders.shaped {
            +"AAA"
            define('A') { items { +base } }
            result {
                +content.slab
                count = 6
            }
            group = content.slab.id().path
        }.save(exporter)
        VanillaRecipeBuilders.stonecutting {
            ingredient(stonecutterInput)
            result {
                +slab
                count = 2
            }
            group = slab.id().path
        }.save(exporter)
        // Stairs
        if (stairs != null) {
            VanillaRecipeBuilders.shaped {
                +"A  "
                +"AA "
                +"AAA"
                define('A') { items { +base } }
                result {
                    +stairs
                    count = 4
                }
                group = stairs.id().path
            }.save(exporter)
            VanillaRecipeBuilders.stonecutting {
                ingredient(stonecutterInput)
                result { +stairs }
                group = stairs.id().path
            }.save(exporter)
        }
        // Wall
        if (wall != null) {
            VanillaRecipeBuilders.shaped {
                +"AAA"
                +"AAA"
                define('A') { items { +base } }
                result {
                    +wall
                    count = 6
                }
                group = wall.id().path
            }.save(exporter)
            VanillaRecipeBuilders.stonecutting {
                ingredient(stonecutterInput)
                result { +wall }
                group = wall.id().path
            }.save(exporter)
        }
    }

    //    Storage    //

    private fun storage() {
        // Tank
        VanillaRecipeBuilders.shaped {
            hollow8()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON) }
            define('B') { +holderSet(Tags.Items.BUCKETS_EMPTY) }
            result { +RagiumBlocks.TANK }
            recipeId suffix "_by_sooty_iron"
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow4()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.BLACK_STEEL) }
            define('B') { +holderSet(Tags.Items.BUCKETS_EMPTY) }
            result { +RagiumBlocks.TANK }
            recipeId suffix "_by_black_steel"
        }.save(exporter)
        // Void Tank
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +RagiumBlocks.TANK } }
            ingredient { +holderSet(Tags.Items.ENDER_PEARLS) }
            result { +RagiumBlocks.VOID_TANK }
        }.save(exporter)

        // Battery
        VanillaRecipeBuilders.shaped {
            hollow8()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON) }
            define('B') { +holderSet(CommonTagPrefixes.STORAGE_BLOCK, RagiumMaterial.Other.REDSTONE) }
            result { +RagiumBlocks.BATTERY }
            recipeId suffix "_by_sooty_iron"
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow4()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.BLACK_STEEL) }
            define('B') { +holderSet(CommonTagPrefixes.STORAGE_BLOCK, RagiumMaterial.Other.REDSTONE) }
            result { +RagiumBlocks.BATTERY }
            recipeId suffix "_by_black_steel"
        }.save(exporter)

        // Potato Battery
        VanillaRecipeBuilders.shapeless {
            ingredient { +holderSet(Tags.Items.CROPS_POTATO) }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.REDSTONE) }
            ingredient { +holderSet(CommonTagPrefixes.NUGGET, RagiumMaterial.Metal.COPPER) }
            result { +RagiumItems.POTATO_BATTERY }
        }.save(exporter)
    }

    //    Upgrade    //

    private fun upgrade() {
        // Upgrade Station
        VanillaRecipeBuilders.shaped {
            cross8()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON) }
            define('B') { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Metal.IRON) }
            define('C') { +holderSet(Tags.Items.PLAYER_WORKSTATIONS_CRAFTING_TABLES) }
            result { +RagiumBlocks.UPGRADE_STATION }
        }.save(exporter)

        // Basic
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.IRON) }
            define('B') { +holderSet(Tags.Items.GLASS_BLOCKS_CHEAP) }
            define('C') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.REDSTONE) }
            define('D') { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Metal.COPPER) }
            result { +RagiumItems.BASIC_UPGRADE }
        }.save(exporter)
        // Advanced
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.GOLD) }
            define('B') { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.QUARTZ) }
            define('C') { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Metal.IRON) }
            define('D') { items { +RagiumItems.BASIC_UPGRADE } }
            result { +RagiumItems.ADVANCED_UPGRADE }
        }.save(exporter)
        // Elite
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.DIAMOND) }
            define('B') { +holderSet(HTCommonTags.BlockItems.GLASS_BLOCKS_QUARTZ.item) }
            define('C') { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Metal.GOLD) }
            define('D') { items { +RagiumItems.ADVANCED_UPGRADE } }
            result { +RagiumItems.ELITE_UPGRADE }
        }.save(exporter)
        // Ultimate
        netheriteUpgrading {
            base { items { +RagiumItems.ELITE_UPGRADE } }
            result { +RagiumItems.ULTIMATE_UPGRADE }
        }
    }

    override fun getName(): String = "Vanilla Recipes"
}
