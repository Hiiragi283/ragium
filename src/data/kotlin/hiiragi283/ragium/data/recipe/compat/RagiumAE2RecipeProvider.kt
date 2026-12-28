package hiiragi283.ragium.data.recipe.compat

import appeng.api.util.AEColor
import appeng.core.ConventionTags
import appeng.core.definitions.AEBlocks
import appeng.core.definitions.AEItems
import appeng.core.definitions.AEParts
import appeng.core.definitions.BlockDefinition
import appeng.core.definitions.ItemDefinition
import hiiragi283.lib.data.HolderAcceptor
import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.data.recipe.result.HTItemResultBuilder
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.common.fluid.RagiumFluids
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import java.util.concurrent.CompletableFuture

class RagiumAE2RecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider.Integration(packOutput, future, RagiumAPI.MOD_ID, "ae2") {
    override fun exportValues() {
        color()

        // XX Dust
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(ConventionTags.CERTUS_QUARTZ) }
            result { +AEItems.CERTUS_QUARTZ_DUST }
            condition { modLoaded() }
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(ConventionTags.FLUIX_CRYSTAL) }
            result { +AEItems.FLUIX_DUST }
            condition { modLoaded() }
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +AEBlocks.SKY_STONE_BLOCK } }
            result { +AEItems.SKY_DUST }
            condition { modLoaded() }
        }.save(exporter)
        // Printed XX Circuit
        RagiumRecipeBuilders.pressing {
            ingredient { +holderSet(CommonTagPrefixes.GEM, AE2Material.CERTUS_QUARTZ) }
            catalyst { items { +AEItems.CALCULATION_PROCESSOR_PRESS } }
            result { +AEItems.CALCULATION_PROCESSOR_PRINT }
            condition { modLoaded() }
        }.save(exporter)
        RagiumRecipeBuilders.pressing {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.GOLD) }
            catalyst { items { +AEItems.LOGIC_PROCESSOR_PRESS } }
            result { +AEItems.LOGIC_PROCESSOR_PRINT }
            condition { modLoaded() }
        }.save(exporter)
        RagiumRecipeBuilders.pressing {
            ingredient { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.DIAMOND) }
            catalyst { items { +AEItems.ENGINEERING_PROCESSOR_PRESS } }
            result { +AEItems.ENGINEERING_PROCESSOR_PRINT }
            condition { modLoaded() }
        }.save(exporter)
        RagiumRecipeBuilders.pressing {
            ingredient { +holderSet(HTCommonTags.Items.SILICON) }
            catalyst { items { +AEItems.SILICON_PRESS } }
            result { +AEItems.SILICON_PRINT }
            condition { modLoaded() }
        }.save(exporter)
    }

    private fun color() {
        for (color: AEColor in AEColor.entries) {
            if (color == AEColor.TRANSPARENT) continue
            val name: String = color.serializedName
            val dyeContent: HTFluidContent = RagiumFluids.DYES[color.dye]
            // Matter Ball -> Paint Ball
            RagiumRecipeBuilders.bathing {
                itemIngredient { items { +AEItems.MATTER_BALL } }
                fluidIngredient {
                    +holderSet(dyeContent)
                    amount /= 8
                }
                result { +AEItems.COLORED_PAINT_BALL.item(color) }
                condition { modLoaded() }
                time /= 4
                recipeId replace id("$name/paint_ball")
            }.save(exporter)
            // Glass Cable
            RagiumRecipeBuilders.bathing {
                itemIngredient { items { +AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT) } }
                fluidIngredient {
                    +holderSet(dyeContent)
                    amount /= 8
                }
                result { +AEParts.GLASS_CABLE.item(color) }
                condition { modLoaded() }
                time /= 4
                recipeId replace id("$name/glass_cable")
            }.save(exporter)
            // Dense Cable
            RagiumRecipeBuilders.bathing {
                itemIngredient { items { +AEParts.COVERED_DENSE_CABLE.item(AEColor.TRANSPARENT) } }
                fluidIngredient {
                    +holderSet(dyeContent)
                    amount /= 8
                }
                result { +AEParts.COVERED_DENSE_CABLE.item(color) }
                condition { modLoaded() }
                time /= 4
                recipeId replace id("$name/dense_cable")
            }.save(exporter)
            // Smart Cable
            RagiumRecipeBuilders.bathing {
                itemIngredient { items { +AEParts.SMART_CABLE.item(AEColor.TRANSPARENT) } }
                fluidIngredient {
                    +holderSet(dyeContent)
                    amount /= 8
                }
                result { +AEParts.SMART_CABLE.item(color) }
                condition { modLoaded() }
                time /= 4
                recipeId replace id("$name/smart_cable")
            }.save(exporter)
            // Dense Smart Cable
            RagiumRecipeBuilders.bathing {
                itemIngredient { items { +AEParts.SMART_DENSE_CABLE.item(AEColor.TRANSPARENT) } }
                fluidIngredient {
                    +holderSet(dyeContent)
                    amount /= 8
                }
                result { +AEParts.SMART_DENSE_CABLE.item(color) }
                condition { modLoaded() }
                time /= 4
                recipeId replace id("$name/smart_dense_cable")
            }.save(exporter)
        }
    }

    // Extension
    context(acceptor: HolderAcceptor.ItemAcceptor)
    private operator fun BlockDefinition<*>.unaryPlus() {
        +this.item()
    }

    context(acceptor: HolderAcceptor.ItemAcceptor)
    private operator fun ItemDefinition<*>.unaryPlus() {
        acceptor.apply { +this@unaryPlus.holder() }
    }

    context(builder: HTItemResultBuilder)
    private operator fun BlockDefinition<*>.unaryPlus() {
        +this.item()
    }

    context(builder: HTItemResultBuilder)
    private operator fun ItemDefinition<*>.unaryPlus() {
        builder.apply { +this@unaryPlus.holder() }
    }

    //    AE2Material    //

    enum class AE2Material : HTMaterialLike {
        CERTUS_QUARTZ,
        FLUIX,
        SKY_STONE,
        ;

        override val materialName: String = name.lowercase()
    }
}
