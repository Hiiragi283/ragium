package hiiragi283.ragium.data.recipe

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.VanillaRecipeBuilders
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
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

        gear()

        // 4x Small Dust -> Dust
        for (material: RagiumMaterial in RagiumMaterial.entries) {
            val smallDust: HTSimpleDeferredItem = RagiumItems.MATERIAL_ITEMS[HTItemPart.SMALL_DUST, material] ?: continue
            val dust: HTSimpleDeferredItem = RagiumItems.MATERIAL_ITEMS[HTItemPart.DUST, material] ?: continue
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
        ingotToNugget(RagiumMaterial.Alloy.INVAR)
        ingotToNugget(RagiumMaterial.Alloy.SOOTY_IRON)
        ingotToNugget(RagiumMaterial.Alloy.BLACK_STEEL)
        // Dust <-> Ingot
        for (metal: RagiumMaterial.MetalLike in RagiumMaterial.MetalLike.entries) {
            val dust: HTSimpleDeferredItem? = RagiumMaterialHelper.INSTANCE.getDust(metal)
            val ingot: HTSimpleDeferredItem? = RagiumMaterialHelper.INSTANCE.getIngot(metal)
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
            // Tag-Based Smelting
            ingot?.let {
                RagiumRecipeBuilders.smelting {
                    ingredient { +holderSet(CommonTagPrefixes.DUST, metal) }
                    result { +it }
                    condition { itemTagPresent(CommonTagPrefixes.DUST, metal) }
                    recipeId suffix "_from_dust_by_tag"
                }.save(exporter)
            }
            // Item-Based Smelting
            if (dust != null && ingot != null) {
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
            ingredient { +holderSet(CommonTagPrefixes.STORAGE_BLOCK, material) }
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
            ingredient { +holderSet(CommonTagPrefixes.STORAGE_BLOCK, material) }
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
            ingredient { +holderSet(CommonTagPrefixes.INGOT, material) }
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
                condition {
                    itemTagPresent(CommonTagPrefixes.GEAR, material)
                    itemTagPresent(CommonTagPrefixes.DUST, material)
                }
                recipeId suffix "_from_gear"
            }.save(exporter)
        }
    }

    override fun getName(): String = "Material Recipes"
}
