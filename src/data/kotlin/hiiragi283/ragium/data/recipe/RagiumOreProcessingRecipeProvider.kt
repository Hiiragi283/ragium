package hiiragi283.ragium.data.recipe

import hiiragi283.lib.collection.buildTable
import hiiragi283.lib.collection.forEach
import hiiragi283.lib.collection.nelOf
import hiiragi283.lib.data.ConditionBuilder
import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.HTItemToMultiItemRecipeBuilder
import hiiragi283.lib.data.recipe.builder.VanillaRecipeBuilders
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.recipe.ingredient.HTMaterialTagsIngredient
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.recipe.RTCrushingRecipe
import hiiragi283.ragium.api.recipe.RTSiftingRecipe
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.material.RagiumMaterialHelper
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.data.PackOutput
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture

class RagiumOreProcessingRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    companion object {
        const val PREFIX = "ore_processing/"
    }

    override fun exportValues() {
        crushing()
        cutting()
        alloying()
        sifting()

        // Crushed XX Ore -> XX Ingot
        for (metal: RagiumMaterial.Metal in RagiumMaterial.Metal.entries) {
            // Tag-Based
            RagiumRecipeBuilders.smelting {
                ingredient { +holderSet(CommonTagPrefixes.CRUSHED_ORES, metal) }
                result { +holderSet(CommonTagPrefixes.INGOT, metal) }
                condition {
                    itemTagPresent(CommonTagPrefixes.CRUSHED_ORES, metal)
                    itemTagPresent(CommonTagPrefixes.INGOT, metal)
                }
                recipeId suffix "_from_crushed_by_tag"
            }.save(exporter)
            // Item-Based
            val ingot: HTSimpleDeferredItem = RagiumMaterialHelper.getIngot(metal) ?: continue
            VanillaRecipeBuilders.smeltingAndBlasting(exporter) {
                ingredient { +holderSet(CommonTagPrefixes.CRUSHED_ORES, metal) }
                result { +ingot }
                condition { itemTagPresent(CommonTagPrefixes.CRUSHED_ORES, metal) }
                recipeId suffix "_from_crushed"
            }
        }

        // Ancient Debris -> Netherite Scrap
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(Tags.Items.ORES_NETHERITE_SCRAP) }
            result {
                +Items.NETHERITE_SCRAP
                count = 2
            }
        }.save(exporter)
        // Netherite Scrap + 6x HF -> Netherite Dust
        RagiumRecipeBuilders.itemReacting {
            itemIngredient { items { +Items.NETHERITE_SCRAP } }
            fluidIngredient { +holderSet(RagiumFluids.HYDROFLUORIC_ACID) }
            itemResult { +RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Alloy.NETHERITE) }
            fluidResult {
                +RagiumFluids.HYDROFLUORIC_ACID
                amount = amount * 3 / 4
            }
        }.save(exporter)
    }

    override fun getName(): String = "Ore Processing Recipes"

    private fun oreOrRaw(material: HTMaterialLike): HTMaterialTagsIngredient =
        materialTags(nelOf(CommonTagPrefixes.ORE, CommonTagPrefixes.RAW_MATERIALS), material)

    private fun ConditionBuilder.oreOreRawPresent(material: HTMaterialLike) {
        or {
            itemTagPresent(CommonTagPrefixes.ORE, material)
            itemTagPresent(CommonTagPrefixes.RAW_MATERIALS, material)
        }
    }

    //    Crushing    //

    private fun crushing() {
        // XX Ore || Raw XX -> 2x Crushed XX + extra
        crushOre(RagiumMaterial.Fuel.COAL)

        crushOre(RagiumMaterial.Gem.LAPIS)
        crushOre(RagiumMaterial.Gem.QUARTZ)
        crushOre(RagiumMaterial.Gem.DIAMOND)
        crushOre(RagiumMaterial.Gem.EMERALD)

        crushOre(RagiumMaterial.Metal.COPPER)
        crushOre(RagiumMaterial.Metal.IRON)
        crushOre(RagiumMaterial.Metal.GOLD)

        crushOre(RagiumMaterial.Metal.ALUMINUM)
        crushOre(RagiumMaterial.Metal.NICKEL)
        crushOre(RagiumMaterial.Metal.ZINC)
        crushOre(RagiumMaterial.Metal.SILVER)
        crushOre(RagiumMaterial.Metal.PLATINUM)
        crushOre(RagiumMaterial.Metal.LEAD)

        crushOre(RagiumMaterial.Other.REDSTONE)
        // Crushed XX -> XX Dust
        pulverizeOre(RagiumMaterial.Fuel.COAL)

        pulverizeOre(RagiumMaterial.Gem.LAPIS, 3)
        pulverizeOre(RagiumMaterial.Gem.QUARTZ, 3)
        pulverizeOre(RagiumMaterial.Gem.DIAMOND)
        pulverizeOre(RagiumMaterial.Gem.EMERALD)

        pulverizeOre(RagiumMaterial.Metal.COPPER) { result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Metal.GOLD) } }
        pulverizeOre(RagiumMaterial.Metal.IRON) { result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Metal.NICKEL) } }
        pulverizeOre(RagiumMaterial.Metal.GOLD) { result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Metal.SILVER) } }

        pulverizeOre(RagiumMaterial.Metal.ALUMINUM)
        pulverizeOre(RagiumMaterial.Metal.NICKEL) { result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Metal.IRON) } }
        pulverizeOre(RagiumMaterial.Metal.ZINC)
        pulverizeOre(RagiumMaterial.Metal.SILVER) { result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Metal.GOLD) } }
        pulverizeOre(RagiumMaterial.Metal.PLATINUM) { result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Metal.NICKEL) } }
        pulverizeOre(RagiumMaterial.Metal.LEAD) { result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Metal.SILVER) } }

        pulverizeOre(RagiumMaterial.Other.REDSTONE, 4) { result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Gem.CINNABAR) } }
    }

    private fun crushOre(material: RagiumMaterial) {
        val crushedOre: HTSimpleDeferredItem = RagiumItems.MATERIAL_ITEMS[HTItemPart.CRUSHED_ORE, material] ?: return
        RagiumRecipeBuilders.crushing {
            ingredient { +oreOrRaw(material) }
            result {
                +crushedOre
                count = 2
            }
            condition { oreOreRawPresent(material) }
            recipeId prefix PREFIX
        }.save(exporter)
    }

    private fun pulverizeOre(
        material: RagiumMaterial,
        count: Int = 1,
        builderAction: HTItemToMultiItemRecipeBuilder<RTCrushingRecipe>.() -> Unit = {},
    ) {
        val dust: HolderSet<Item> = when (material) {
            RagiumMaterial.Gem.QUARTZ -> holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SILICA)
            else -> holderSet(CommonTagPrefixes.DUST, material)
        }
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(CommonTagPrefixes.CRUSHED_ORES, material) }
            result {
                +dust
                this.count = count
            }
            builderAction()
            recipeId prefix PREFIX
        }.save(exporter)
    }

    //    Cutting    //

    private fun cutting() {
        RagiumRecipeBuilders.cutting {
            ingredient { +oreOrRaw(RagiumMaterial.Fuel.COAL) }
            result {
                +Items.COAL
                count = 2
            }
            condition { oreOreRawPresent(RagiumMaterial.Fuel.COAL) }
            recipeId prefix PREFIX
        }.save(exporter)

        cuttingOre(RagiumMaterial.Gem.LAPIS, 3)
        cuttingOre(RagiumMaterial.Gem.QUARTZ, 3)
        cuttingOre(RagiumMaterial.Gem.DIAMOND)
        cuttingOre(RagiumMaterial.Gem.EMERALD)
    }

    private fun cuttingOre(material: RagiumMaterial.Gem, multiplier: Int = 1) {
        RagiumRecipeBuilders.cutting {
            ingredient { +oreOrRaw(material) }
            result {
                +holderSet(CommonTagPrefixes.GEM, material)
                count = multiplier * 2
            }
            condition { oreOreRawPresent(material) }
            recipeId prefix PREFIX
        }.save(exporter)
    }

    //    Alloying    //

    private fun alloying() {
        // XX Ore || Raw XX + Flux -> 3x XX
        buildTable {
            put(RagiumMaterial.Fuel.COAL, Items.COAL, 1)
            put(RagiumMaterial.Other.REDSTONE, Items.REDSTONE, 4)

            put(RagiumMaterial.Gem.LAPIS, Items.LAPIS_LAZULI, 3)
            put(RagiumMaterial.Gem.QUARTZ, Items.QUARTZ, 3)
            put(RagiumMaterial.Gem.DIAMOND, Items.DIAMOND, 1)
            put(RagiumMaterial.Gem.EMERALD, Items.EMERALD, 1)

            put(RagiumMaterial.Metal.COPPER, Items.COPPER_INGOT, 1)
            put(RagiumMaterial.Metal.IRON, Items.IRON_INGOT, 1)
            put(RagiumMaterial.Metal.GOLD, Items.GOLD_INGOT, 1)

            setOf(
                RagiumMaterial.Metal.ALUMINUM,
                // RagiumMaterial.Metal.NICKEL,
                // RagiumMaterial.Metal.ZINC,
                RagiumMaterial.Metal.SILVER,
                // RagiumMaterial.Metal.LEAD,
            ).forEach { put(it, RagiumItems.getOrThrow(HTItemPart.INGOT, it), 1) }
        }.forEach { (material: HTMaterialLike, result: ItemLike, multiplier: Int) ->
            RagiumRecipeBuilders.alloying {
                ingredient { +oreOrRaw(material) }
                ingredient { +holderSet(RagiumTags.Items.SMELTING_FLUXES) }
                result {
                    +result.asItem()
                    count *= 3 * multiplier
                }
                condition { oreOreRawPresent(material) }
                recipeId prefix PREFIX
            }.save(exporter)
        }
    }

    //    Sifting    //

    private fun sifting() {
        // 3x Crushed XX Ore -> 2x XX + 1x extra
        sifting(RagiumMaterial.Fuel.COAL, Items.COAL) { result { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.SULFUR) } }

        sifting(RagiumMaterial.Gem.LAPIS, Items.LAPIS_LAZULI, 3) { result { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.APATITE) } }
        sifting(RagiumMaterial.Gem.QUARTZ, Items.QUARTZ, 3) { result { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.FLUORITE) } }
        sifting(RagiumMaterial.Gem.DIAMOND, Items.DIAMOND) { result { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.CARBON) } }
        sifting(RagiumMaterial.Gem.EMERALD, Items.EMERALD)

        sifting(RagiumMaterial.Other.REDSTONE, Items.REDSTONE, 4) {
            result { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Other.RAGINITE) }
        }
    }

    private inline fun sifting(
        material: RagiumMaterial,
        output: ItemLike,
        multiplier: Int = 1,
        builderAction: HTItemToMultiItemRecipeBuilder<RTSiftingRecipe>.() -> Unit = {},
    ) {
        RagiumRecipeBuilders.sifting {
            ingredient {
                +holderSet(CommonTagPrefixes.CRUSHED_ORES, material)
                count = 3
            }
            result {
                +output.asItem()
                this.count = 2 * multiplier
            }
            builderAction()
            recipeId prefix PREFIX
        }.save(exporter)
    }
}
