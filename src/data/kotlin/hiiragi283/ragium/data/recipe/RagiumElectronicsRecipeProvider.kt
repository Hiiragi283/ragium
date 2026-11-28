package hiiragi283.ragium.data.recipe

import hiiragi283.lib.collection.nelOf
import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.VanillaRecipeBuilders
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.registry.HTTieredContents
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Items
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture

class RagiumElectronicsRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        electrolyzing()
        printing()
        reconstructing()

        circuitBoard()
        circuit()
        silicon()
    }

    override fun getName(): String = "Electronics Recipes"

    private fun electrolyzing() {
        // 2x H2O -> 2x H2 + O2
        RagiumRecipeBuilders.electrolyzing {
            ingredient { +waterSet() }
            fluidResult { +RagiumFluids.HYDROGEN }
            fluidResult {
                +RagiumFluids.OXYGEN
                amount /= 2
            }
            recipeId replace id("water")
        }.save(exporter)
        // 2x NaCl(aq) -> H2 + Cl2 + 2x NaOH(aq)
        /*RagiumRecipeBuilders.electrolyzing {
            ingredient { +holderSet(RagiumFluids.SALT_WATER) }
            fluidResult {
                +RagiumFluids.HYDROGEN
                amount /= 2
            }
            fluidResult {
                +RagiumFluids.CHLORINE
                amount /= 2
            }
            itemResult { +RagiumItems.ALKALI_HYDROXIDE }
            recipeId replace id("salt_water")
        }*/
    }

    private fun printing() {
        // Memory Disc
        RagiumRecipeBuilders.assembling {
            ingredient {
                +holderSet(HTCommonTags.Items.PLASTICS)
                count = 4
            }
            ingredient { +holderSet(CommonTagPrefixes.CIRCUITS, HTTieredContents.MATERIAL.industrial) }
            result { +RagiumItems.MEMORY_DISC }
        }.save(exporter)

        // Book + Written Book
        RagiumRecipeBuilders.printing {
            ingredient { items { +Items.WRITABLE_BOOK } }
            catalyst { items { +Items.WRITTEN_BOOK } }
            recipeId replace id("written_book")
        }.save(exporter)
        // Map + Filled Map
        RagiumRecipeBuilders.printing {
            ingredient { items { +Items.MAP } }
            catalyst { items { +Items.FILLED_MAP } }
            recipeId replace id("filled_map")
        }.save(exporter)

        // Blank Music Disc
        VanillaRecipeBuilders.shaped {
            +" A "
            +"A A"
            +" A "
            define('A') { +holderSet(HTCommonTags.Items.PLASTICS) }
            result { +RagiumItems.BLANK_MUSIC_DISC }
        }.save(exporter)
        // Blank Music Disc + Music Disc
        RagiumRecipeBuilders.printing {
            ingredient { items { +RagiumItems.BLANK_MUSIC_DISC } }
            catalyst { +holderSet(Tags.Items.MUSIC_DISCS) }
            recipeId replace id("music_disc")
        }.save(exporter)
    }

    private fun reconstructing() {
        // Dripstone + Nether -> Basalt
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +Items.DRIPSTONE_BLOCK } }
            catalyst { items { +RagiumItems.NETHER_TICKET } }
            result { +Items.BASALT }
        }.save(exporter)
        // Wither Star + Nether -> Nether Star
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +RagiumItems.WITHER_STAR } }
            catalyst { items { +RagiumItems.NETHER_TICKET } }
            result { +Items.NETHER_STAR }
        }.save(exporter)

        // Skeleton Skull + Wither -> Wither Skeleton Skull
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +Items.SKELETON_SKULL } }
            catalyst { items { +RagiumItems.WITHER_TICKET } }
            result { +Items.WITHER_SKELETON_SKULL }
        }.save(exporter)
        // Flower + Wither -> Wither Rose
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(ItemTags.FLOWERS) }
            catalyst { items { +RagiumItems.WITHER_TICKET } }
            result { +Items.WITHER_ROSE }
        }.save(exporter)

        // Cobblestone + Ender -> End Stone
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(Tags.Items.COBBLESTONES_NORMAL) }
            catalyst { items { +RagiumItems.ENDER_TICKET } }
            result { +Items.END_STONE }
        }.save(exporter)
        // Fruit + Ender -> Chorus Fruit
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(Tags.Items.FOODS_FRUIT) }
            catalyst { items { +RagiumItems.ENDER_TICKET } }
            result { +Items.CHORUS_FRUIT }
        }.save(exporter)
        // Flower + Ender -> Chorus Flower
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(ItemTags.FLOWERS) }
            catalyst { items { +RagiumItems.ENDER_TICKET } }
            result { +Items.CHORUS_FLOWER }
        }.save(exporter)
        // Nautilus Shell + Ender -> Shulker Shell
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +Items.NAUTILUS_SHELL } }
            catalyst { items { +RagiumItems.ENDER_TICKET } }
            result { +Items.SHULKER_SHELL }
        }.save(exporter)

        // Exp Bottle + Dragon -> Dragon Breath
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +Items.EXPERIENCE_BOTTLE } }
            catalyst { items { +RagiumItems.DRACONIC_TICKET } }
            result { +Items.DRAGON_BREATH }
        }.save(exporter)

        // MC1.13
        // Flint + Aquatic -> Prismarine Shard
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +Items.FLINT } }
            catalyst { items { +RagiumItems.AQUATIC_TICKET } }
            result { +Items.PRISMARINE_SHARD }
        }.save(exporter)
        // Quartz + Aquatic -> Prismarine Crystal
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.QUARTZ) }
            catalyst { items { +RagiumItems.AQUATIC_TICKET } }
            result { +Items.PRISMARINE_CRYSTALS }
        }.save(exporter)
        // Bone Block + Aquatic -> Nautilus Shell
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(Tags.Items.STORAGE_BLOCKS_BONE_MEAL) }
            catalyst { items { +RagiumItems.AQUATIC_TICKET } }
            result { +Items.NAUTILUS_SHELL }
        }.save(exporter)
        // Elder Heart + Aquatic -> Heart of the Sea
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +RagiumItems.ELDER_HEART } }
            catalyst { items { +RagiumItems.AQUATIC_TICKET } }
            result { +Items.HEART_OF_THE_SEA }
        }.save(exporter)

        // MC1.19
        // Amethyst + Skulk -> Echo Shard
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.AMETHYST) }
            catalyst { items { +RagiumItems.SCULK_TICKET } }
            result { +Items.ECHO_SHARD }
        }.save(exporter)

        // MC1.21.4
        // Moss + Pale -> Pale Moss
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +Items.MOSS_BLOCK } }
            catalyst { items { +RagiumItems.PALE_TICKET } }
            result { +Items.PALE_MOSS_BLOCK }
        }.save(exporter)
        RagiumRecipeBuilders.reconstructing {
            ingredient { items { +Items.PALE_MOSS_CARPET } }
            catalyst { items { +RagiumItems.PALE_TICKET } }
            result { +Items.PALE_MOSS_CARPET }
        }.save(exporter)
        // Sapling + Pale -> Pale Oak
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(ItemTags.SAPLINGS) }
            catalyst { items { +RagiumItems.PALE_TICKET } }
            result { +Items.PALE_OAK_SAPLING }
        }.save(exporter)
        // Flower + Pale -> Eye blossom
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(ItemTags.FLOWERS) }
            catalyst { items { +RagiumItems.PALE_TICKET } }
            result { +Items.CLOSED_EYEBLOSSOM }
        }.save(exporter)
        // Resin + Pale -> Resin
        RagiumRecipeBuilders.reconstructing {
            ingredient { +holderSet(Tags.Items.CLUMPS_RESIN) }
            catalyst { items { +RagiumItems.PALE_TICKET } }
            result { +Items.RESIN_CLUMP }
        }.save(exporter)
    }

    private fun circuitBoard() {
        // Plastic -> Blank Circuit Board
        RagiumRecipeBuilders.alloying {
            ingredient { +holderSet(HTCommonTags.Items.PLASTICS) }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SILICA) }
            result { +RagiumItems.BLANK_CIRCUIT_BOARD }
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient {
                +holderSet(HTCommonTags.Items.PLASTICS)
                count = 2
            }
            ingredient { +holderSet(HTCommonTags.Items.SILICON) }
            result {
                +RagiumItems.BLANK_CIRCUIT_BOARD
                count = 2
            }
            recipeId suffix "_with_crude_silicon"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient {
                +holderSet(HTCommonTags.Items.PLASTICS)
                count = 4
            }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SILICON) }
            result {
                +RagiumItems.BLANK_CIRCUIT_BOARD
                count = 4
            }
            recipeId suffix "_with_silicon"
        }.save(exporter)

        // Blank + Copper -> Basic
        RagiumRecipeBuilders.assembling {
            ingredient { items { +RagiumItems.BLANK_CIRCUIT_BOARD } }
            ingredient {
                +holderSet(CommonTagPrefixes.NUGGET, RagiumMaterial.Metal.COPPER)
                count = 3
            }
            result { +RagiumItems.CIRCUIT_BOARDS.basic }
        }.save(exporter)
        // Blank + Gold -> Advanced
        RagiumRecipeBuilders.assembling {
            ingredient { items { +RagiumItems.BLANK_CIRCUIT_BOARD } }
            ingredient {
                +holderSet(CommonTagPrefixes.NUGGET, RagiumMaterial.Metal.GOLD)
                count = 3
            }
            result { +RagiumItems.CIRCUIT_BOARDS.advanced }
        }.save(exporter)
        // Blank + Silver -> Industrial
        RagiumRecipeBuilders.assembling {
            ingredient { items { +RagiumItems.BLANK_CIRCUIT_BOARD } }
            ingredient {
                +holderSet(CommonTagPrefixes.NUGGET, RagiumMaterial.Metal.SILVER)
                count = 3
            }
            result { +RagiumItems.CIRCUIT_BOARDS.industrial }
        }.save(exporter)
    }

    private fun circuit() {
        // Basic
        VanillaRecipeBuilders.shaped {
            +"AAA"
            +"BCB"
            +"AAA"
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.COPPER) }
            define('B') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.REDSTONE) }
            define('C') { +holderSet(ItemTags.PLANKS) }
            result { +RagiumItems.CIRCUITS.basic }
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient { items { +RagiumItems.CIRCUIT_BOARDS.basic } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.REDSTONE) }
            result { +RagiumItems.CIRCUITS.basic }
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient {
                items { +RagiumItems.CIRCUIT_BOARDS.basic }
                count = 2
            }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.GLOWSTONE) }
            result {
                +RagiumItems.CIRCUITS.basic
                count = 2
            }
            recipeId suffix "_with_glowstone"
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient {
                items { +RagiumItems.CIRCUIT_BOARDS.basic }
                count = 4
            }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Gem.DIAMOND) }
            result {
                +RagiumItems.CIRCUITS.basic
                count = 4
            }
            recipeId suffix "_with_diamond"
        }.save(exporter)
        // Basic -> Advanced
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Gem.LAPIS) }
            define('B') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.REDSTONE) }
            define('C') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.GLOWSTONE) }
            define('D') { +holderSet(CommonTagPrefixes.CIRCUITS, HTTieredContents.MATERIAL.basic) }
            result { +RagiumItems.CIRCUITS.advanced }
        }.save(exporter)
        // Advanced
        RagiumRecipeBuilders.assembling {
            ingredient { items { +RagiumItems.CIRCUIT_BOARDS.advanced } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.GLOWSTONE) }
            result { +RagiumItems.CIRCUITS.advanced }
        }.save(exporter)
        RagiumRecipeBuilders.assembling {
            ingredient {
                items { +RagiumItems.CIRCUIT_BOARDS.advanced }
                count = 2
            }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Gem.DIAMOND) }
            result {
                +RagiumItems.CIRCUITS.advanced
                count = 2
            }
            recipeId suffix "_with_diamond"
        }.save(exporter)
        // Industrial
        RagiumRecipeBuilders.assembling {
            ingredient { items { +RagiumItems.CIRCUIT_BOARDS.industrial } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Gem.DIAMOND) }
            result { +RagiumItems.CIRCUITS.industrial }
        }.save(exporter)
    }

    private fun silicon() {
        // SiO2 + C -> Si + CO2
        RagiumRecipeBuilders.alloying {
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SILICA) }
            ingredient {
                +materialTags(
                    nelOf(
                        CommonTagPrefixes.DUST.itemTagKey(RagiumMaterial.Fuel.COAL_COKE),
                        CommonTagPrefixes.DUST.itemTagKey(RagiumMaterial.Fuel.PITCH_COKE),
                        CommonTagPrefixes.DUST.itemTagKey(RagiumMaterial.Chemical.CARBON),
                        RagiumTags.Items.COKES,
                    ),
                )
            }
            result { +RagiumItems.CRUDE_SILICON }
        }.save(exporter)
        // Crude Si + HCl -> Si Dust
        RagiumRecipeBuilders.itemReacting {
            itemIngredient { +holderSet(HTCommonTags.Items.SILICON) }
            fluidIngredient {
                +holderSet(RagiumFluids.HYDROCHLORIC_ACID)
                amount = 125
            }
            itemResult { +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Chemical.SILICON) }
            fluidResult {
                +RagiumFluids.HYDROCHLORIC_ACID
                amount = 100
            }
        }.save(exporter)

        // Si + Lapis -> Photovoltaic Cell
        RagiumRecipeBuilders.alloying {
            ingredient {
                +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SILICON)
                count = 3
            }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Gem.LAPIS) }
            result { +RagiumItems.PHOTOVOLTAIC_CELL }
        }.save(exporter)
    }
}
