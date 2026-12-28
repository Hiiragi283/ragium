package hiiragi283.ragium.common

import hiiragi283.lib.HTPhysicalSideHelper
import hiiragi283.lib.collection.asSequence
import hiiragi283.lib.collection.buildTable
import hiiragi283.lib.collection.getOrPut
import hiiragi283.lib.color.VanillaColoredCollections
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.recipe.ingredient.HTPotionFluidIngredient
import hiiragi283.lib.recipe.lookup.fromRecipeType
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.registry.getKeyOrThrow
import hiiragi283.lib.registry.getOrNull
import hiiragi283.lib.resource.modifyPath
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.api.recipe.RagiumRecipeTypes
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.fluid.RagiumFluids
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import net.minecraft.core.Holder
import net.minecraft.core.HolderGetter
import net.minecraft.core.HolderSet
import net.minecraft.core.Registry
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.alchemy.PotionBrewing
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.common.crafting.CompoundIngredient
import net.neoforged.neoforge.fluids.FluidInteractionRegistry
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps
import net.neoforged.neoforge.registries.datamaps.builtin.Oxidizable
import net.neoforged.neoforge.registries.datamaps.builtin.Waxable

internal data object RagiumCommon {
    fun initialize(event: FMLCommonSetupEvent) {
        event.enqueueWork(::initFluidInteractions)
        event.enqueueWork(::initRecipeLookups)
    }

    private fun initFluidInteractions() {
        // Convert lava source/flow into concrete by dye liquid
        // FlowingFluid#isRandomlyTicking を true に
        for (color: DyeColor in DyeColor.entries) {
            FluidInteractionRegistry.addInteraction(
                NeoForgeMod.LAVA_TYPE.value(),
                FluidInteractionRegistry.InteractionInformation(
                    RagiumFluids.DYES[color].getFluidType(),
                ) { state: FluidState ->
                    when (state.isSource) {
                        true -> Blocks.OBSIDIAN.defaultBlockState()
                        false -> VanillaColoredCollections.CONCRETE[color].defaultState
                    }
                },
            )
        }
    }

    private fun initRecipeLookups() {
        // from recipe types
        RagiumRecipeLookups.TANK_DRAINING.fromRecipeType(RagiumRecipeTypes.TANK_DRAINING)
        RagiumRecipeLookups.TANK_FILLING.fromRecipeType(RagiumRecipeTypes.TANK_FILLING)

        RagiumRecipeLookups.ASSEMBLING.fromRecipeType(RagiumRecipeTypes.ASSEMBLING)
        RagiumRecipeLookups.COMPRESSING.fromRecipeType(RagiumRecipeTypes.COMPRESSING)
        RagiumRecipeLookups.CRUSHING.fromRecipeType(RagiumRecipeTypes.CRUSHING)
        RagiumRecipeLookups.CUTTING.fromRecipeType(RagiumRecipeTypes.CUTTING)
        RagiumRecipeLookups.EXTRACTING.fromRecipeType(RagiumRecipeTypes.EXTRACTING)
        RagiumRecipeLookups.PRESSING.fromRecipeType(RagiumRecipeTypes.PRESSING)
        RagiumRecipeLookups.SIFTING.fromRecipeType(RagiumRecipeTypes.SIFTING)

        RagiumRecipeLookups.ALLOYING.fromRecipeType(RagiumRecipeTypes.ALLOYING)
        RagiumRecipeLookups.DRYING.fromRecipeType(RagiumRecipeTypes.DRYING)
        RagiumRecipeLookups.FREEZING.fromRecipeType(RagiumRecipeTypes.FREEZING)
        RagiumRecipeLookups.MELTING.fromRecipeType(RagiumRecipeTypes.MELTING)
        RagiumRecipeLookups.PYROLYZING.fromRecipeType(RagiumRecipeTypes.PYROLYZING)
        RagiumRecipeLookups.REFINING.fromRecipeType(RagiumRecipeTypes.REFINING)
        RagiumRecipeLookups.SMELTING.fromRecipeType(RagiumRecipeTypes.SMELTING)

        RagiumRecipeLookups.AUTOCLAVING.fromRecipeType(RagiumRecipeTypes.AUTOCLAVING)
        RagiumRecipeLookups.BATHING.fromRecipeType(RagiumRecipeTypes.BATHING)
        RagiumRecipeLookups.MIXING.fromRecipeType(RagiumRecipeTypes.MIXING)
        RagiumRecipeLookups.FLUID_REACTING.fromRecipeType(RagiumRecipeTypes.FLUID_REACTING)
        RagiumRecipeLookups.ITEM_REACTING.fromRecipeType(RagiumRecipeTypes.ITEM_REACTING)

        RagiumRecipeLookups.BREWING.fromRecipeType(RagiumRecipeTypes.BREWING)
        RagiumRecipeLookups.PLANTING.fromRecipeType(RagiumRecipeTypes.PLANTING)
        RagiumRecipeLookups.FLUID_MINING.fromRecipeType(RagiumRecipeTypes.FLUID_MINING)
        RagiumRecipeLookups.ITEM_MINING.fromRecipeType(RagiumRecipeTypes.ITEM_MINING)

        RagiumRecipeLookups.ELECTROLYZING.fromRecipeType(RagiumRecipeTypes.ELECTROLYZING)
        RagiumRecipeLookups.PRINTING.fromRecipeType(RagiumRecipeTypes.PRINTING)
        RagiumRecipeLookups.RECONSTRUCTING.fromRecipeType(RagiumRecipeTypes.RECONSTRUCTING)

        RagiumRecipeLookups.ENCHANTING.fromRecipeType(RagiumRecipeTypes.ENCHANTING)
        // runtime recipes
        RagiumRecipeLookups.ASSEMBLING.addSubLookup { (_, access: RegistryAccess) ->
            val waxes: HolderSet.Named<Item> = access.getOrNull(RagiumTags.Items.WAXES) ?: return@addSubLookup emptySequence()
            val registry: Registry<Block> = access.lookupOrThrow(Registries.BLOCK)
            registry
                .getDataMap(NeoForgeDataMaps.WAXABLES)
                .asSequence()
                .mapNotNull { (key: ResourceKey<Block>, value: Waxable) ->
                    val base: Item = registry.getValue(key)?.asItem() ?: return@mapNotNull null
                    RagiumRecipeBuilders.assembling {
                        ingredient { items { +base } }
                        ingredient { +waxes }
                        result { +value.waxed().asItem() }
                        time /= 4
                        recipeId prefix "waxing/"
                    }.buildSynthetic()
                }
        }
        /*RagiumRecipeLookups.CUTTING.addSubLookup { (_, access: RegistryAccess) ->
            val items: Registry<Item> = access.lookupOrThrow(Registries.ITEM)
            val blocks: Registry<Block> = access.lookupOrThrow(Registries.BLOCK)

            fun findSlab(base: ResourceKey<Item>): Holder<Item>? {
                val id: Identifier = base.identifier()
                if (!blocks.containsKey(id)) return null
                return id.modifyPath {
                    var basePath: String = it
                    // なんでレンガ類だけ派生形が単数形になるんや
                    if (basePath.endsWith("bricks")) {
                        basePath = basePath.dropLast(1)
                    }
                    // 木材もかよ
                    if (basePath.endsWith("_planks")) {
                        basePath = basePath.removeSuffix("_planks")
                    }
                    if (basePath.endsWith("_block")) {
                        basePath = basePath.removeSuffix("_block")
                    }
                    "${basePath}_slab"
                }.let(Registries.ITEM::createKey).let(items::getOrNull)
            }

            items.asHolderSequence().mapNotNull { holder: Holder.Reference<Item> ->
                val slab: Holder<Item> = findSlab(holder.key()) ?: return@mapNotNull null
                RagiumRecipeBuilders.cutting {
                    ingredient { items { +holder } }
                    result {
                        +slab
                        count = 2
                    }
                    recipeId suffix "_from_full"
                }.buildSynthetic()
            }
        }*/
        RagiumRecipeLookups.CUTTING.addSubLookup { (_, access: RegistryAccess) ->
            val registry: Registry<Block> = access.lookupOrThrow(Registries.BLOCK)
            registry
                .getDataMap(NeoForgeDataMaps.WAXABLES)
                .asSequence()
                .mapNotNull { (key: ResourceKey<Block>, value: Waxable) ->
                    val base: Item = registry.getValue(key)?.asItem() ?: return@mapNotNull null
                    RagiumRecipeBuilders.cutting {
                        ingredient { items { +value.waxed().asItem() } }
                        result { +base }
                        time /= 4
                        recipeId prefix "unwaxing/"
                    }.buildSynthetic()
                }
        }
        /*RagiumRecipeLookups.EXTRACTING.addRecipes(
            buildMap {
                HTBottleType.entries.forEach { bottleType: HTBottleType ->
                    this[RagiumAPI.id("/${RagiumConstants.EXTRACTING}/potion_bottle/${bottleType.serializedName}")] =
                        RTPotionBottleExtractingRecipe(bottleType)
                }
                this[RagiumAPI.id("/${RagiumConstants.EXTRACTING}/bucket")] = RTBucketExtractingRecipe
            },
        )
        RagiumRecipeLookups.FILLING.addRecipes(
            buildMap {
                HTBottleType.entries.forEach { bottleType: HTBottleType ->
                    this[RagiumAPI.id("/${RagiumConstants.FILLING}/potion_bottle/${bottleType.serializedName}")] =
                        RTPotionBottleFillingRecipe(bottleType)
                }
                this[RagiumAPI.id("/${RagiumConstants.FILLING}/bucket")] = RTBucketFillingRecipe
            },
        )*/

        RagiumRecipeLookups.BATHING.addSubLookup { (_, access: RegistryAccess) ->
            val oxygen: HolderSet<Fluid> = access.getOrNull(RagiumFluids.OXYGEN) ?: return@addSubLookup emptySequence()
            val registry: Registry<Block> = access.lookupOrThrow(Registries.BLOCK)
            registry
                .getDataMap(NeoForgeDataMaps.OXIDIZABLES)
                .asSequence()
                .mapNotNull { (key: ResourceKey<Block>, value: Oxidizable) ->
                    val base: Item = registry.getValue(key)?.asItem() ?: return@mapNotNull null
                    RagiumRecipeBuilders.bathing {
                        itemIngredient { items { +base } }
                        fluidIngredient {
                            +oxygen
                            amount = 250
                        }
                        result { +value.nextOxidationStage().asItem() }
                        recipeId prefix "oxidization/"
                    }.buildSynthetic()
                }
        }
        RagiumRecipeLookups.BATHING.addSubLookup { (_, access: RegistryAccess) ->
            val hydrogen: HolderSet<Fluid> = access.getOrNull(RagiumFluids.HYDROGEN) ?: return@addSubLookup emptySequence()
            val registry: Registry<Block> = access.lookupOrThrow(Registries.BLOCK)
            registry
                .getDataMap(NeoForgeDataMaps.OXIDIZABLES)
                .asSequence()
                .mapNotNull { (key: ResourceKey<Block>, value: Oxidizable) ->
                    val base: Item = registry.getValue(key)?.asItem() ?: return@mapNotNull null
                    RagiumRecipeBuilders.bathing {
                        itemIngredient { items { +value.nextOxidationStage().asItem() } }
                        fluidIngredient {
                            +hydrogen
                            amount = 250
                        }
                        result { +base }
                        recipeId prefix "reduction/"
                    }.buildSynthetic()
                }
        }

        RagiumRecipeLookups.BREWING.addSubLookup { _ ->
            val mixes: List<PotionBrewing.Mix<Potion>> = HTPhysicalSideHelper.getPotionBrewing()
                ?.let(PotionBrewing::potionMixes)
                ?: return@addSubLookup emptySequence()
            // PotionBrewingから醸造レシピを集める
            buildTable {
                for (mix: PotionBrewing.Mix<Potion> in mixes) {
                    val potionFrom: Holder<Potion> = mix.from().delegate
                    val ingredient: Ingredient = mix.ingredient()
                    val potionTo: Holder<Potion> = mix.to().delegate
                    this.getOrPut(potionFrom, potionTo, ::ObjectArrayList) += ingredient
                }
            }
                .asSequence()
                .map { (potionFrom: Holder<Potion>, potionTo: Holder<Potion>, ingredients: List<Ingredient>) ->
                    // 集めた醸造レシピから RTBrewingRecipe に変換する
                    RagiumRecipeBuilders.brewing {
                        itemIngredient { +CompoundIngredient(ingredients) }
                        fluidIngredient { +HTPotionFluidIngredient(potionFrom) }
                        result { +potionTo }
                        recipeId replace potionTo.getKeyOrThrow()
                            .identifier()
                            .modifyPath { "${it}_from_${potionFrom.getKeyOrThrow().identifier().toDebugFileName()}" }
                    }.build()
                }
        }
    }

    private fun HolderGetter.Provider.getOrNull(content: HTFluidContent): HolderSet<Fluid>? = this.getOrNull(content.fluidTag)
}
