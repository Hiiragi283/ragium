package hiiragi283.ragium.data.recipe

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.VanillaRecipeBuilders
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.machine.HTMachineType
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.registry.HTTieredContents
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.crafting.CompoundIngredient
import java.util.concurrent.CompletableFuture

class RagiumMachineRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        casings()
        parts()

        generators()
        processor()
    }

    override fun getName(): String = "Machine Recipes"

    data object MachineParts {
        val MECHANICAL: HTSimpleDeferredItem by lazy { RagiumItems.getParts(HTMachineType.MECHANICAL) }
        val HEAT: HTSimpleDeferredItem by lazy { RagiumItems.getParts(HTMachineType.HEAT) }
        val CHEMICAL: HTSimpleDeferredItem by lazy { RagiumItems.getParts(HTMachineType.CHEMICAL) }
        val RESOURCE: HTSimpleDeferredItem by lazy { RagiumItems.getParts(HTMachineType.RESOURCE) }
        val ELECTRONICS: HTSimpleDeferredItem by lazy { RagiumItems.getParts(HTMachineType.ELECTRONICS) }
        val ARCANE: HTSimpleDeferredItem by lazy { RagiumItems.getParts(HTMachineType.ARCANE) }
    }

    data object MachineCasing {
        val BASIC: HTSimpleDeferredBlockAndItem by lazy { RagiumBlocks.MACHINE_CASINGS.basic }
        val ADVANCED: HTSimpleDeferredBlockAndItem by lazy { RagiumBlocks.MACHINE_CASINGS.advanced }
        val INDUSTRIAL: HTSimpleDeferredBlockAndItem by lazy { RagiumBlocks.MACHINE_CASINGS.industrial }
    }

    private fun casings() {
        // Basic
        VanillaRecipeBuilders.shaped {
            hollow()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON) }
            result { +MachineCasing.BASIC }
            recipeId suffix "_from_sooty_iron"
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.STEEL) }
            result {
                +MachineCasing.BASIC
                count = 2
            }
            recipeId suffix "_from_steel"
        }.save(exporter)
        // Advanced
        VanillaRecipeBuilders.shaped {
            cross4()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.SILVER) }
            define('B') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.NICKEL) }
            define('C') { items { +MachineCasing.BASIC } }
            result { +MachineCasing.ADVANCED }
            recipeId suffix "_from_basic"
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.BLACK_STEEL) }
            result { +MachineCasing.ADVANCED }
            recipeId suffix "_from_black_steel"
        }.save(exporter)
        // Elite
        VanillaRecipeBuilders.shaped {
            cross8()
            define('A') { +holderSet(RagiumTags.Items.PLASTICS) }
            define('B') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Gem.DIAMOND) }
            define('C') { items { +MachineCasing.ADVANCED } }
            result { +MachineCasing.INDUSTRIAL }
        }.save(exporter)
    }

    private fun parts() {
        // Mechanical: Metal + Gear + Circuit -> Parts
        VanillaRecipeBuilders.shapeless {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON) }
            ingredient { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Metal.COPPER) }
            ingredient { +holderSet(CommonTagPrefixes.CIRCUITS, HTTieredContents.MATERIAL.basic) }
            result {
                +MachineParts.MECHANICAL
                count = 3
            }
            recipeId suffix "_by_sooty_iron_and_copper"
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.STEEL) }
            ingredient { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Metal.COPPER) }
            ingredient { +holderSet(CommonTagPrefixes.CIRCUITS, HTTieredContents.MATERIAL.basic) }
            result {
                +MachineParts.MECHANICAL
                count = 6
            }
            recipeId suffix "_by_black_steel_and_copper"
        }.save(exporter)
        // Heat
        VanillaRecipeBuilders.shaped {
            cross4()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.STEEL) }
            define('B') { items { +MachineParts.MECHANICAL } }
            define('C') {
                +CompoundIngredient.of(ingredient(CommonTagPrefixes.STORAGE_BLOCK, RagiumMaterial.Metal.COPPER), Ingredient.of(Items.MAGMA_BLOCK))
            }
            result { +MachineParts.HEAT }
        }.save(exporter)
        // Chemical
        RagiumRecipeBuilders.alloying {
            ingredient { items { +MachineParts.HEAT } }
            ingredient {
                +dustOrIngot(RagiumMaterial.Metal.GOLD)
                count = 2
            }
            result { +MachineParts.CHEMICAL }
            recipeId suffix "_from_heat"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.BLACK_STEEL) }
            ingredient {
                +dustOrIngot(RagiumMaterial.Metal.GOLD)
                count = 2
            }
            result { +MachineParts.CHEMICAL }
            recipeId suffix "_from_black_steel"
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.STAINLESS_STEEL) }
            ingredient { +dustOrIngot(RagiumMaterial.Metal.GOLD) }
            result {
                +MachineParts.CHEMICAL
                count = 2
            }
            recipeId suffix "_from_stainless_steel"
        }.save(exporter)
        // Resource
        RagiumRecipeBuilders.bathing {
            itemIngredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.BLACK_STEEL) }
            fluidIngredient {
                +holderSet(RagiumFluids.MOLTEN_PLASTIC)
                amount = 90
            }
            result { +MachineParts.RESOURCE }
        }.save(exporter)
        // Electronics
        RagiumRecipeBuilders.assembling {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.STAINLESS_STEEL) }
            ingredient { +holderSet(CommonTagPrefixes.CIRCUITS, HTTieredContents.MATERIAL.advanced) }
            result { +MachineParts.ELECTRONICS }
            recipeId suffix "_by_advanced_circuit"
        }.save(exporter)

        RagiumRecipeBuilders.assembling {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.STAINLESS_STEEL) }
            ingredient { +holderSet(CommonTagPrefixes.CIRCUITS, HTTieredContents.MATERIAL.industrial) }
            result {
                +MachineParts.ELECTRONICS
                count = 4
            }
            recipeId suffix "_by_industrial_circuit"
        }.save(exporter)
        // Arcane
        RagiumRecipeBuilders.bathing {
            itemIngredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.BLACK_STEEL) }
            fluidIngredient {
                +holderSet(RagiumTags.Fluids.ELDRITCH)
                amount /= 4
            }
            result { +MachineParts.ARCANE }
        }.save(exporter)
    }

    private fun generators() {
        // Mechanical
        VanillaRecipeBuilders.shaped {
            cross8()
            define('A') { +holderSet(ItemTags.WOODEN_SLABS) }
            define('B') { +holderSet(ItemTags.PLANKS) }
            define('C') { items { +MachineCasing.BASIC } }
            result { +RagiumBlocks.WATER_MILL }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow4()
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.IRON) }
            define('B') { items { +MachineCasing.BASIC } }
            result { +RagiumBlocks.WIND_MILL }
        }.save(exporter)
        // Heat
        VanillaRecipeBuilders.shaped {
            +"AAA"
            +"ABA"
            +"CCC"
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.COPPER) }
            define('B') { +holderSet(Tags.Items.PLAYER_WORKSTATIONS_FURNACES) }
            define('C') { items { +Items.BRICKS } }
            result { +RagiumBlocks.SOLID_BOILER }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            +"AAA"
            +"ABA"
            +"CCC"
            define('A') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.SILVER) }
            define('B') { +holderSet(Tags.Items.PLAYER_WORKSTATIONS_FURNACES) }
            define('C') { items { +Items.BRICKS } }
            result { +RagiumBlocks.SOLAR_BOILER }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            +" A "
            +"BCB"
            +"DED"
            define('A') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.REDSTONE) }
            define('B') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON) }
            define('C') { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Metal.COPPER) }
            define('D') { items { +RagiumItems.getParts(HTMachineType.HEAT) } }
            define('E') { items { +RagiumBlocks.TANK } }
            result { +RagiumBlocks.STEAM_DYNAMO }
        }.save(exporter)
        // Chemical
        VanillaRecipeBuilders.shaped {
            +" A "
            +"BCB"
            +"DED"
            define('A') { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.REDSTONE) }
            define('B') { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.BLACK_STEEL) }
            define('C') { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Metal.GOLD) }
            define('D') { items { +RagiumItems.getParts(HTMachineType.CHEMICAL) } }
            define('E') { items { +RagiumBlocks.TANK } }
            result { +RagiumBlocks.COMBUSTION_DYNAMO }
        }.save(exporter)
        // Resource
        // Electronics
        // Arcane
    }

    private fun processor() {
        // Coke Oven
        VanillaRecipeBuilders.shaped {
            hollow8()
            define('A') { items { +RagiumBlocks.SANDY_BRICKS } }
            define('B') { items { +Items.FURNACE } }
            result { +RagiumBlocks.COKE_OVEN }
        }.save(exporter)

        // Mechanical
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { items { +Items.SMOOTH_STONE } }
            ingredient { items { +MachineParts.MECHANICAL } }
            result { +RagiumBlocks.COMPRESSOR }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { items { +Items.STONECUTTER } }
            ingredient { items { +MachineParts.MECHANICAL } }
            result { +RagiumBlocks.CUTTING_MACHINE }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { items { +Items.HOPPER } }
            ingredient { items { +MachineParts.MECHANICAL } }
            result { +RagiumBlocks.EXTRACTOR }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { items { +Items.FLINT } }
            ingredient { items { +MachineParts.MECHANICAL } }
            result { +RagiumBlocks.PULVERIZER }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { items { +Items.IRON_TRAPDOOR } }
            ingredient { items { +MachineParts.MECHANICAL } }
            result { +RagiumBlocks.SIFTING_MACHINE }
        }.save(exporter)

        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { +holderSet(CommonTagPrefixes.CIRCUITS, HTTieredContents.MATERIAL.advanced) }
            define('B') { items { +MachineParts.MECHANICAL } }
            define('C') { items { +Items.CRAFTER } }
            define('D') { items { +MachineCasing.ADVANCED } }
            result { +RagiumBlocks.ASSEMBLER }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { items { +Items.GRINDSTONE } }
            define('B') { items { +MachineParts.MECHANICAL } }
            define('C') { items { +RagiumBlocks.PULVERIZER } }
            define('D') { items { +MachineCasing.ADVANCED } }
            result { +RagiumBlocks.CRUSHER }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { items { +Items.PISTON } }
            define('B') { items { +MachineParts.MECHANICAL } }
            define('C') { items { +RagiumBlocks.COMPRESSOR } }
            define('D') { items { +MachineCasing.ADVANCED } }
            result { +RagiumBlocks.PRESS_MACHINE }
        }.save(exporter)
        // Heat
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { +holderSet(Tags.Items.SANDS) }
            ingredient { items { +MachineParts.HEAT } }
            result { +RagiumBlocks.DRYER }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { +holderSet(Tags.Items.BUCKETS_WATER) }
            ingredient { items { +MachineParts.HEAT } }
            result { +RagiumBlocks.FREEZER }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { +holderSet(Tags.Items.BUCKETS_LAVA) }
            ingredient { items { +MachineParts.HEAT } }
            result { +RagiumBlocks.MELTER }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { +holderSet(Tags.Items.PLAYER_WORKSTATIONS_FURNACES) }
            ingredient { items { +MachineParts.HEAT } }
            result { +RagiumBlocks.SMELTER }
        }.save(exporter)

        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { +holderSet(Tags.Items.BRICKS_NORMAL) }
            define('B') { items { +MachineParts.HEAT } }
            define('C') { items { +RagiumBlocks.SMELTER } }
            define('D') { items { +MachineCasing.ADVANCED } }
            result { +RagiumBlocks.ALLOY_SMELTER }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { +holderSet(Tags.Items.BRICKS_NETHER) }
            define('B') { items { +MachineParts.HEAT } }
            define('C') { items { +RagiumBlocks.SMELTER } }
            define('D') { items { +MachineCasing.ADVANCED } }
            result { +RagiumBlocks.PYROLYZER }
        }.save(exporter)

        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { items { +RagiumBlocks.EXTRACTOR } }
            define('B') { items { +MachineParts.HEAT } }
            define('C') { items { +RagiumBlocks.PYROLYZER } }
            define('D') { items { +MachineCasing.INDUSTRIAL } }
            result { +RagiumBlocks.REFINERY }
        }.save(exporter)
        // Chemical
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { items { +Items.CAULDRON } }
            ingredient { items { +MachineParts.CHEMICAL } }
            result { +RagiumBlocks.CHEMICAL_BATH }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { +holderSet(ItemTags.BARS) }
            ingredient { items { +MachineParts.CHEMICAL } }
            result { +RagiumBlocks.MIXER }
        }.save(exporter)

        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.ADVANCED } }
            ingredient { +holderSet(HTCommonTags.BlockItems.GLASS_BLOCKS_QUARTZ.item) }
            ingredient { items { +MachineParts.CHEMICAL } }
            result { +RagiumBlocks.AUTOCLAVE }
        }.save(exporter)
        // Resource
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.ADVANCED } }
            ingredient { items { +Items.BREWING_STAND } }
            ingredient { items { +MachineParts.RESOURCE } }
            result { +RagiumBlocks.BREWERY }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.BASIC } }
            ingredient { items { +Items.FLOWER_POT } }
            ingredient { items { +MachineParts.RESOURCE } }
            result { +RagiumBlocks.PLANTER }
        }.save(exporter)

        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { items { +Items.DIAMOND_PICKAXE } }
            define('B') { items { +MachineParts.RESOURCE } }
            define('C') { items { +RagiumBlocks.EXTRACTOR } }
            define('D') { items { +MachineCasing.INDUSTRIAL } }
            result { +RagiumBlocks.RESOURCE_MINER }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { items { +RagiumBlocks.TANK } }
            define('B') { items { +MachineParts.RESOURCE } }
            define('C') { items { +RagiumBlocks.EXTRACTOR } }
            define('D') { items { +MachineCasing.INDUSTRIAL } }
            result { +RagiumBlocks.RESOURCE_PUMP }
        }.save(exporter)
        // Electronics
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.ADVANCED } }
            ingredient { items { +Items.SPYGLASS } }
            ingredient { items { +MachineParts.ELECTRONICS } }
            result { +RagiumBlocks.SCANNER }
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.ADVANCED } }
            ingredient { items { +RagiumItems.MEMORY_DISC } }
            ingredient { items { +MachineParts.ELECTRONICS } }
            result { +RagiumBlocks.PRINTER }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { +holderSet(ItemTags.LIGHTNING_RODS) }
            define('B') { items { +MachineParts.ELECTRONICS } }
            define('C') { items { +RagiumBlocks.EXTRACTOR } }
            define('D') { items { +MachineCasing.INDUSTRIAL } }
            result { +RagiumBlocks.ELECTROLYZER }
        }.save(exporter)

        VanillaRecipeBuilders.shapeless {
            ingredient { items { +MachineCasing.INDUSTRIAL } }
            ingredient {
                items {
                    +Items.BEACON
                    +Items.CONDUIT
                }
            }
            ingredient { items { +MachineParts.ELECTRONICS } }
            result { +RagiumBlocks.RECONSTRUCTOR }
        }.save(exporter)
        // Arcane
        VanillaRecipeBuilders.shaped {
            crossLayered()
            define('A') { items { +Items.ENCHANTED_BOOK } }
            define('B') { items { +MachineParts.ARCANE } }
            define('C') { items { +Items.ENCHANTING_TABLE } }
            define('D') { items { +MachineCasing.ADVANCED } }
            result { +RagiumBlocks.ENCHANTER }
        }.save(exporter)
    }
}
