package hiiragi283.ragium.data.recipe

import hiiragi283.lib.color.HTColoredCollection
import hiiragi283.lib.color.VanillaColoredCollections
import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.crafting.IntersectionIngredient
import java.util.concurrent.CompletableFuture

class RagiumColoringRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        for (color: DyeColor in DyeColor.entries) {
            val name: String = color.serializedName
            val dyeContent: HTFluidContent = RagiumFluids.DYES[color]
            // Water + Solid Dye -> Liquid Dye
            RagiumRecipeBuilders.mixing {
                itemIngredient { +holderSet(color.tag) }
                fluidIngredient {
                    +waterSet()
                    amount /= 4
                }
                result {
                    +dyeContent
                    amount /= 4
                }
                time /= 2
                recipeId replace id("$name/liquid_dye")
            }.save(exporter)
            // Liquid Dye -> Solid Dye + Water
            RagiumRecipeBuilders.drying {
                ingredient {
                    +holderSet(dyeContent)
                    amount /= 4
                }
                itemResult { +VanillaColoredCollections.DYE[color] }
                fluidResult {
                    water()
                    amount /= 4
                }
                time /= 4
                recipeId replace id("dye/$name")
            }.save(exporter)

            // Water + XX Concrete Powder -> XX Concrete
            RagiumRecipeBuilders.bathing {
                itemIngredient { items { +VanillaColoredCollections.CONCRETE_POWDER[color] } }
                fluidIngredient {
                    +waterSet()
                    amount /= 8
                }
                result { +VanillaColoredCollections.CONCRETE[color] }
                time /= 4
                recipeId replace id("$name/concrete_from_powder")
            }.save(exporter)
            // Sand + Gravel + Liquid Dye -> XX Concrete
            RagiumRecipeBuilders.bathing {
                itemIngredient { items { +RagiumItems.CEMENT } }
                fluidIngredient {
                    +holderSet(dyeContent)
                    amount /= 8
                }
                result { +VanillaColoredCollections.CONCRETE[color] }
                time /= 4
                recipeId replace id("$name/concrete_from_cement")
            }.save(exporter)

            // Banner + Banner
            RagiumRecipeBuilders.printing {
                val banner: HTSimpleDeferredBlockAndItem = VanillaColoredCollections.BANNER[color]
                ingredient { items { +banner } }
                catalyst { items { +banner } }
                recipeId replace id("$name/banner")
            }.save(exporter)

            // Coloring
            if (color == DyeColor.WHITE) continue
            for (contents: ColoredContents in ColoredContents.entries) {
                RagiumRecipeBuilders.bathing {
                    itemIngredient { +contents.onlyWhites() }
                    fluidIngredient {
                        +holderSet(dyeContent)
                        amount /= 8
                    }
                    result { +contents.items[color].asItem() }
                    time /= 4
                    recipeId replace id("$name/${contents.serializedName}")
                }.save(exporter)
            }
        }

        // Bleaching
        for (contents: ColoredContents in ColoredContents.entries) {
            RagiumRecipeBuilders.assembling {
                ingredient { +contents.excludeWhites() }
                ingredient { items { +RagiumItems.SOAP } }
                result { +contents.white.asItem() }
                recipeId replace id("white/${contents.serializedName}")
            }.save(exporter)
        }
    }

    override fun getName(): String = "Coloring Recipes"

    private enum class ColoredContents(val allTag: TagKey<Item>, val items: HTColoredCollection<ItemLike>) : StringRepresentable {
        BANNER(ItemTags.BANNERS, VanillaColoredCollections.BANNER),
        BED(ItemTags.BEDS, VanillaColoredCollections.BED),
        HARNESS(ItemTags.HARNESSES, VanillaColoredCollections.HARNESS),
        SHULKER_BOX(ItemTags.SHULKER_BOXES, VanillaColoredCollections.SHULKER_BOX),
        WOOL(ItemTags.WOOL, VanillaColoredCollections.WOOL),
        WOOL_CARPET(ItemTags.WOOL_CARPETS, VanillaColoredCollections.CARPET),
        ;

        val white: ItemLike get() = items[DyeColor.WHITE]

        override fun getSerializedName(): String = name.lowercase()
    }

    /**
     * 白色のアイテムのみを判定します。
     */
    private fun ColoredContents.onlyWhites(): Ingredient = IntersectionIngredient.of(ingredient(this.allTag), ingredient(Tags.Items.DYED_WHITE))

    /**
     * 白色以外のアイテムを判定します。
     */
    private fun ColoredContents.excludeWhites(): Ingredient =
        difference({ +holderSet(this@excludeWhites.allTag) }, { +holderSet(Tags.Items.DYED_WHITE) })
}
