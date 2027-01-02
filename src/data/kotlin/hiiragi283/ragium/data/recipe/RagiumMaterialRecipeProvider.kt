package hiiragi283.ragium.data.recipe

import hiiragi283.lib.collection.nelOf
import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.VanillaRecipeBuilders
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.recipe.ingredient.HTMaterialTagsIngredient
import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.HTStorageBlockPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.material.RagiumMaterialHelper
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient
import java.util.concurrent.CompletableFuture

class RagiumMaterialRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        fuel()
        gem()
        metal()

        alloy()
        gear()

        // 4x Small Dust -> Dust
        for (material: RagiumMaterial in RagiumMaterial.entries) {
            val smallDust: HTSimpleDeferredItem = RagiumItems.MATERIAL_ITEMS[HTItemPart.SMALL_DUST, material] ?: continue
            val dust: HTSimpleDeferredItem = RagiumMaterialHelper.INSTANCE.getDust(material) ?: continue
            VanillaRecipeBuilders.shaped {
                +"AA"
                +"AB"
                define('A') { +holderSet(CommonTagPrefixes.SMALL_DUST, material) }
                define('B') { items { +smallDust } }
                result { +dust }
                recipeId suffix "_from_small"
            }.save(exporter)
        }
    }

    private fun fuel() {
        for (fuel: RagiumMaterial.Fuel in RagiumMaterial.Fuel.entries) {
            val base: HTSimpleDeferredItem = RagiumMaterialHelper.INSTANCE.getFuel(fuel)
            // Storage
            nineToBlock(fuel, Ingredient.of(base), base)
            // Tiny
            val tiny: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.TINY, fuel)
            VanillaRecipeBuilders.shapeless {
                ingredient { items { +base } }
                result {
                    +tiny
                    count = 8
                }
                group = tiny.id.path
            }.save(exporter)
            VanillaRecipeBuilders.shaped {
                hollow()
                define('A') { +holderSet(CommonTagPrefixes.TINY, fuel) }
                result { +base }
                group = base.id.path
                recipeId suffix "_from_tiny"
            }.save(exporter)
        }
    }

    private fun gem() {
        gemBlock(RagiumMaterial.Gem.ECHO, RagiumBlocks.ECHO_BLOCK)
        gemBlock(RagiumMaterial.Gem.FLUORITE, RagiumBlocks.FLUORITE_BLOCK)

        for (gem: RagiumMaterial.Gem in RagiumMaterial.Gem.entries) {
            val dust: HTSimpleDeferredItem? = RagiumMaterialHelper.INSTANCE.getDust(gem)
            val gemItem: HTSimpleDeferredItem? = RagiumMaterialHelper.INSTANCE.getGem(gem)
            dust?.let {
                // Dust -> Gem
                RagiumRecipeBuilders.crushing {
                    ingredient { +holderSet(CommonTagPrefixes.GEM, gem) }
                    result { +it }
                    recipeId suffix "_from_gem"
                }.save(exporter)
            }
            // Gem -> Dust
            gemItem?.let {
                RagiumRecipeBuilders.autoclaving {
                    itemIngredient { +holderSet(CommonTagPrefixes.DUST, gem) }
                    fluidIngredient { +holderSet(RagiumFluids.STEAM) }
                    result { +it }
                    recipeId suffix "_from_dust"
                }.save(exporter)
            }
        }
    }

    private fun metal() {
        ingotToNugget(RagiumMaterial.Metal.ALUMINUM)
        ingotToNugget(RagiumMaterial.Metal.SILVER)
        ingotToNugget(RagiumMaterial.Metal.RAGIUM)
        ingotToNugget(RagiumMaterial.Alloy.NETHERITE, ingot = HTSimpleDeferredItem(vanillaId("netherite_ingot")))
        ingotToNugget(RagiumMaterial.Alloy.CONSTANTAN)
        ingotToNugget(RagiumMaterial.Alloy.SOOTY_IRON)
        ingotToNugget(RagiumMaterial.Alloy.BLACK_STEEL)
        // Dust <-> Ingot
        for (metal: RagiumMaterial.MetalLike in RagiumMaterial.MetalLike.entries) {
            val dust: HTSimpleDeferredItem? = RagiumMaterialHelper.INSTANCE.getDust(metal)

            // Ingot <-> Block
            nineToBlock(metal, HTItemPart.INGOT)
            // Crushing
            dust?.let {
                RagiumRecipeBuilders.crushing {
                    ingredient { +holderSet(CommonTagPrefixes.INGOT, metal) }
                    result { +it }
                    recipeId suffix "_from_ingot"
                    condition { itemTagPresent(CommonTagPrefixes.INGOT, metal) }
                }.save(exporter)
            }
            // Smelting
            val ingot: HTSimpleDeferredItem = RagiumMaterialHelper.INSTANCE.getIngot(metal) ?: continue
            if (dust != null) {
                VanillaRecipeBuilders.smeltingAndBlasting(exporter) {
                    ingredient { items { +dust } }
                    result { +ingot }
                    exp = 0.35f
                    group = ingot.id.path
                    recipeId suffix "_from_dust"
                }
            }
        }
    }

    private fun alloy() {
        sootyIron()
        steel()

        // Copper + Nickel -> Constantan
        VanillaRecipeBuilders.shapeless {
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.COPPER) }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.NICKEL) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.BLEND, RagiumMaterial.Alloy.CONSTANTAN)
                count = 2
            }
        }.save(exporter)
        VanillaRecipeBuilders.smeltingAndBlasting(exporter) {
            ingredient { +holderSet(CommonTagPrefixes.BLEND, RagiumMaterial.Alloy.CONSTANTAN) }
            result { +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.CONSTANTAN) }
            exp = 0.35f
            recipeId suffix "_from_blend"
        }
        RagiumRecipeBuilders.alloying {
            ingredient { +dustOrIngot(RagiumMaterial.Metal.COPPER) }
            ingredient { +dustOrIngot(RagiumMaterial.Metal.NICKEL) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.CONSTANTAN)
                count = 2
            }
        }.save(exporter)
        // Iron + Nickel -> Invar
        VanillaRecipeBuilders.shapeless {
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.IRON) }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.IRON) }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.NICKEL) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.BLEND, RagiumMaterial.Alloy.INVAR)
                count = 3
            }
        }.save(exporter)
        VanillaRecipeBuilders.smeltingAndBlasting(exporter) {
            ingredient { +holderSet(CommonTagPrefixes.BLEND, RagiumMaterial.Alloy.INVAR) }
            result { +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.INVAR) }
            exp = 0.35f
            recipeId suffix "_from_blend"
        }
        RagiumRecipeBuilders.alloying {
            ingredient {
                +dustOrIngot(RagiumMaterial.Metal.IRON)
                count = 2
            }
            ingredient { +dustOrIngot(RagiumMaterial.Metal.NICKEL) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.INVAR)
                count = 3
            }
        }.save(exporter)
        // Steel + Nickel + Obsidian -> Black Steel
        VanillaRecipeBuilders.shapeless {
            repeat(2) { ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Alloy.STEEL) } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.NICKEL) }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Other.OBSIDIAN) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.BLEND, RagiumMaterial.Alloy.BLACK_STEEL)
                count = 4
            }
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +holderSet(CommonTagPrefixes.BLEND, RagiumMaterial.Alloy.BLACK_STEEL) }
            ingredient { +holderSet(RagiumTags.Items.COKES) }
            result { +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.BLACK_STEEL) }
        }.save(exporter)
        // Iron + Nickel + Chromium -> Stainless Steel
        VanillaRecipeBuilders.shapeless {
            repeat(6) { ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.IRON) } }
            repeat(2) { ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.NICKEL) } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.CHROMIUM) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.BLEND, RagiumMaterial.Alloy.STAINLESS_STEEL)
                count = 9
            }
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient { +holderSet(CommonTagPrefixes.BLEND, RagiumMaterial.Alloy.STAINLESS_STEEL) }
            ingredient { +holderSet(RagiumTags.Items.COKES) }
            result { +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.STAINLESS_STEEL) }
        }.save(exporter)
    }

    private fun sootyIron() {
        // Tiny Fuel
        val ironIngot: HolderSet<Item> = holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.IRON)
        val sootyIronIngot: HTSimpleDeferredItem = RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.SOOTY_IRON)
        VanillaRecipeBuilders.shaped {
            hollow8()
            define('A') {
                +materialTags(
                    CommonTagPrefixes.TINY,
                    nelOf(RagiumMaterial.Fuel.COAL, RagiumMaterial.Fuel.CHARCOAL),
                )
            }
            define('B') { +ironIngot }
            result { +sootyIronIngot }
            group = sootyIronIngot.id.path
            recipeId suffix "_by_coal"
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow4()
            define('A') {
                +materialTags(
                    CommonTagPrefixes.TINY,
                    nelOf(RagiumMaterial.Fuel.COAL_COKE, RagiumMaterial.Fuel.PITCH_COKE, RagiumMaterial.Chemical.CARBON),
                )
            }
            define('B') { +ironIngot }
            result { +sootyIronIngot }
            group = sootyIronIngot.id.path
            recipeId suffix "_by_coke"
        }.save(exporter)
        // Dust
        VanillaRecipeBuilders.shapeless {
            ingredient { +ironIngot }
            ingredient {
                +materialTags(
                    CommonTagPrefixes.DUST,
                    nelOf(RagiumMaterial.Fuel.COAL, RagiumMaterial.Fuel.CHARCOAL),
                )
            }
            result { +sootyIronIngot }
            group = sootyIronIngot.id.path
            recipeId suffix "_by_coal_dust"
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            ingredient { +ironIngot }
            ingredient { +ironIngot }
            ingredient {
                +materialTags(
                    CommonTagPrefixes.DUST,
                    nelOf(RagiumMaterial.Fuel.COAL_COKE, RagiumMaterial.Fuel.PITCH_COKE, RagiumMaterial.Chemical.CARBON),
                )
            }
            result {
                +sootyIronIngot
                count = 2
            }
            group = sootyIronIngot.id.path
            recipeId suffix "_by_coke_dust"
        }.save(exporter)
    }

    private fun steel() {
        val carbonDusts: HTMaterialTagsIngredient = materialTags(
            CommonTagPrefixes.DUST,
            nelOf(RagiumMaterial.Fuel.COAL_COKE, RagiumMaterial.Fuel.PITCH_COKE, RagiumMaterial.Chemical.CARBON),
        )

        // Iron + Carbon + Flux -> Steel Blend
        VanillaRecipeBuilders.shapeless {
            repeat(6) { ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.IRON) } }
            repeat(2) { ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Fuel.CHARCOAL) } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.LIME) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.BLEND, RagiumMaterial.Alloy.STEEL)
                count = 8
            }
            recipeId suffix "_from_charcoal"
        }.save(exporter)
        VanillaRecipeBuilders.shapeless {
            repeat(6) { ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Metal.IRON) } }
            repeat(2) { ingredient { +carbonDusts } }
            ingredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.LIME) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.BLEND, RagiumMaterial.Alloy.STEEL)
                count = 8
            }
            recipeId suffix "_from_carbon"
        }.save(exporter)
        VanillaRecipeBuilders.blasting {
            ingredient { +holderSet(CommonTagPrefixes.BLEND, RagiumMaterial.Alloy.STEEL) }
            result { +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.STEEL) }
            exp = 0.5f
            recipeId suffix "_from_blend"
        }.save(exporter)
        // Sooty Iron + Flux -> Steel
        RagiumRecipeBuilders.alloying {
            ingredient {
                +dustOrIngot(RagiumMaterial.Alloy.SOOTY_IRON)
                count = 2
            }
            ingredient { +holderSet(CommonTagPrefixes.SMALL_DUST, RagiumMaterial.Chemical.LIME) }
            result {
                +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.STEEL)
                count = 2
            }
            recipeId suffix "_from_sooty_iron"
        }.save(exporter)
        // Iron + Coal -> Steel
        RagiumRecipeBuilders.alloying {
            ingredient {
                +dustOrIngot(RagiumMaterial.Metal.IRON)
                count = 6
            }
            ingredient {
                +carbonDusts
                count = 2
            }
            result {
                +RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Alloy.STEEL)
                count = 8
            }
            recipeId suffix "_from_iron"
        }.save(exporter)
    }

    private fun gear() {
        // XX -> XX Gear
        for (gem: RagiumMaterial.Gem in RagiumMaterial.Gem.entries) {
            registerGear(CommonTagPrefixes.GEM, gem)
        }
        for (metal: RagiumMaterial.MetalLike in RagiumMaterial.MetalLike.entries) {
            if (metal == RagiumMaterial.Alloy.NETHERITE) continue
            registerGear(CommonTagPrefixes.INGOT, metal)
        }
        // Wooden Gear
        RagiumRecipeBuilders.pressing {
            ingredient {
                +holderSet(ItemTags.PLANKS)
                count = 4
            }
            catalyst { items { +RagiumItems.GEAR_DIE } }
            result { +RagiumItems.getOrThrow(HTItemPart.GEAR, RagiumMaterial.Other.WOOD) }
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow4()
            define('A') { +holderSet(ItemTags.PLANKS) }
            define('B') { +holderSet(ItemTags.WOODEN_BUTTONS) }
            result { +RagiumItems.getOrThrow(HTItemPart.GEAR, RagiumMaterial.Other.WOOD) }
        }.save(exporter)
        // Netherite Gear
        RagiumItems.MATERIAL_ITEMS[HTItemPart.GEAR, RagiumMaterial.Alloy.NETHERITE]?.let {
            netheriteUpgrading {
                base { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Gem.DIAMOND) }
                result { +it }
            }
        }
    }

    // Extensions
    private fun gemBlock(material: RagiumMaterial, block: HTSimpleDeferredBlockAndItem) {
        VanillaRecipeBuilders.shaped {
            +"AA"
            +"AA"
            define('A') { +holderSet(CommonTagPrefixes.GEM, material) }
            result { +block }
            category = RecipeCategory.BUILDING_BLOCKS
            group = block.id().path
        }.save(exporter)
    }

    private fun nineToBlock(material: RagiumMaterial, basePart: HTItemPart) {
        val base: HTSimpleDeferredItem = RagiumItems.MATERIAL_ITEMS[basePart, material] ?: return
        val block: HTSimpleDeferredBlockAndItem = RagiumBlocks.MATERIAL_BLOCKS[HTStorageBlockPart.DEFAULT, material] ?: return
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +block } }
            result {
                +base
                count = 9
            }
            group = base.id.path
            recipeId suffix "_from_block"
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow8()
            define('A') { +holderSet(basePart.tagPrefix, material) }
            define('B') { items { +base } }
            result { +block }
            category = RecipeCategory.BUILDING_BLOCKS
            group = block.item.id.path
        }.save(exporter)
    }

    private fun nineToBlock(material: RagiumMaterial, baseInput: Ingredient, base: HTSimpleDeferredItem) {
        val block: HTSimpleDeferredBlockAndItem = RagiumBlocks.STORAGE_BLOCKS[material] ?: return
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +block } }
            result {
                +base
                count = 9
            }
            group = base.id.path
            recipeId suffix "_from_block"
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow8()
            define('A') { +baseInput }
            define('B') { items { +base } }
            result { +block }
            category = RecipeCategory.BUILDING_BLOCKS
            group = block.item.id.path
        }.save(exporter)
    }

    private fun ingotToNugget(
        material: RagiumMaterial,
        ingot: HTSimpleDeferredItem? = RagiumItems.MATERIAL_ITEMS[HTItemPart.INGOT, material],
        nugget: HTSimpleDeferredItem? = RagiumItems.MATERIAL_ITEMS[HTItemPart.NUGGET, material],
    ) {
        if (ingot == null || nugget == null) return
        VanillaRecipeBuilders.shapeless {
            ingredient { items { +ingot } }
            result {
                +nugget
                count = 9
            }
            group = nugget.id.path
            recipeId suffix "_from_ingot"
        }.save(exporter)
        VanillaRecipeBuilders.shaped {
            hollow8()
            define('A') { +holderSet(CommonTagPrefixes.NUGGET, material) }
            define('B') { items { +nugget } }
            result { +ingot }
            group = ingot.id.path
            recipeId suffix "_from_nugget"
        }.save(exporter)
    }

    private fun registerGear(basePrefix: HTTagPrefix, material: RagiumMaterial) {
        val inputs: HolderSet<Item> = holderSet(basePrefix, material)
        val gear: HTSimpleDeferredItem? = RagiumItems.MATERIAL_ITEMS[HTItemPart.GEAR, material]
        val dust: HTSimpleDeferredItem? = RagiumMaterialHelper.INSTANCE.getDust(material)
        gear?.let {
            // Crafting
            VanillaRecipeBuilders.shaped {
                hollow4()
                define('A') { +inputs }
                define('B') { +holderSet(CommonTagPrefixes.GEAR, RagiumMaterial.Other.WOOD) }
                result { +it }
            }.save(exporter)
            // Pressing
            RagiumRecipeBuilders.pressing {
                ingredient {
                    +inputs
                    count = 4
                }
                catalyst { items { +RagiumItems.GEAR_DIE } }
                result { +it }
                condition { itemTagPresent(basePrefix, material) }
            }.save(exporter)
        }
        // Crushing
        dust?.let {
            RagiumRecipeBuilders.crushing {
                ingredient { +holderSet(CommonTagPrefixes.GEAR, material) }
                result {
                    +it
                    count = 4
                }
                condition { itemTagPresent(CommonTagPrefixes.GEAR, material) }
                recipeId suffix "_from_gear"
            }.save(exporter)
        }
    }

    override fun getName(): String = "Material Recipes"
}
