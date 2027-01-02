package hiiragi283.ragium.data.recipe.compat

import appeng.api.util.AEColor
import appeng.core.ConventionTags
import appeng.core.definitions.AEBlocks
import appeng.core.definitions.AEItems
import appeng.core.definitions.AEParts
import appeng.core.definitions.BlockDefinition
import appeng.core.definitions.ColoredItemDefinition
import appeng.core.definitions.ItemDefinition
import hiiragi283.lib.color.HTColoredCollection
import hiiragi283.lib.color.HTColoredContents
import hiiragi283.lib.data.HolderAcceptor
import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.ingredient
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.data.recipe.result.HTItemResultBuilder
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.common.fluid.RagiumFluids
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.TagKey
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike
import java.util.concurrent.CompletableFuture

class RagiumAE2RecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider.Integration(packOutput, future, RagiumAPI.MOD_ID, "ae2") {
    override fun exportValues() {
        ColoredContents.entries.forEach { coloring(it) }

        // XX Dust
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(ConventionTags.CERTUS_QUARTZ) }
            result { +AEItems.CERTUS_QUARTZ_DUST }
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { +holderSet(ConventionTags.FLUIX_CRYSTAL) }
            result { +AEItems.FLUIX_DUST }
        }.save(exporter)
        RagiumRecipeBuilders.crushing {
            ingredient { items { +AEBlocks.SKY_STONE_BLOCK } }
            result { +AEItems.SKY_DUST }
        }.save(exporter)
        // XX Dust -> XX Gem
        RagiumRecipeBuilders.autoclaving {
            itemIngredient { +holderSet(CommonTagPrefixes.DUST, AE2Material.CERTUS_QUARTZ) }
            fluidIngredient { +holderSet(RagiumFluids.STEAM) }
            result { +AEItems.CERTUS_QUARTZ_CRYSTAL }
            recipeId suffix "_from_dust"
        }.save(exporter)
        RagiumRecipeBuilders.autoclaving {
            itemIngredient { +holderSet(CommonTagPrefixes.DUST, AE2Material.FLUIX) }
            fluidIngredient { +holderSet(RagiumFluids.STEAM) }
            result { +AEItems.FLUIX_CRYSTAL }
            recipeId suffix "_from_dust"
        }.save(exporter)

        // Printed XX Circuit
        RagiumRecipeBuilders.pressing {
            ingredient { +holderSet(CommonTagPrefixes.GEM, AE2Material.CERTUS_QUARTZ) }
            catalyst { items { +AEItems.CALCULATION_PROCESSOR_PRESS } }
            result { +AEItems.CALCULATION_PROCESSOR_PRINT }
        }.save(exporter)
        RagiumRecipeBuilders.pressing {
            ingredient { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Metal.GOLD) }
            catalyst { items { +AEItems.LOGIC_PROCESSOR_PRESS } }
            result { +AEItems.LOGIC_PROCESSOR_PRINT }
        }.save(exporter)
        RagiumRecipeBuilders.pressing {
            ingredient { +holderSet(CommonTagPrefixes.GEM, RagiumMaterial.Gem.DIAMOND) }
            catalyst { items { +AEItems.ENGINEERING_PROCESSOR_PRESS } }
            result { +AEItems.ENGINEERING_PROCESSOR_PRINT }
        }.save(exporter)
        RagiumRecipeBuilders.pressing {
            ingredient { +holderSet(HTCommonTags.Items.SILICON) }
            catalyst { items { +AEItems.SILICON_PRESS } }
            result { +AEItems.SILICON_PRINT }
        }.save(exporter)

        // Quartz Tool Recycling
        recycleTool(
            RagiumMaterial.Gem.QUARTZ,
            HTToolCollection { toolType: HTToolType ->
                when (toolType) {
                    HTToolType.SWORD -> AEItems.NETHER_QUARTZ_SWORD
                    HTToolType.SHOVEL -> AEItems.NETHER_QUARTZ_SHOVEL
                    HTToolType.PICKAXE -> AEItems.NETHER_QUARTZ_PICK
                    HTToolType.AXE -> AEItems.NETHER_QUARTZ_AXE
                    HTToolType.HOE -> AEItems.NETHER_QUARTZ_HOE
                }
            },
        )
        recycleTool(
            AE2Material.CERTUS_QUARTZ,
            HTToolCollection { toolType: HTToolType ->
                when (toolType) {
                    HTToolType.SWORD -> AEItems.CERTUS_QUARTZ_SWORD
                    HTToolType.SHOVEL -> AEItems.CERTUS_QUARTZ_SHOVEL
                    HTToolType.PICKAXE -> AEItems.CERTUS_QUARTZ_PICK
                    HTToolType.AXE -> AEItems.CERTUS_QUARTZ_AXE
                    HTToolType.HOE -> AEItems.CERTUS_QUARTZ_HOE
                }
            },
            dust = AEItems.CERTUS_QUARTZ_DUST,
            gem = AEItems.CERTUS_QUARTZ_CRYSTAL,
        )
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

    //    ColoredContents    //

    private enum class ColoredContents(
        override val allTag: TagKey<Item>,
        override val items: HTColoredCollection<ItemLike>,
        override val uncolored: ItemLike,
    ) : HTColoredContents {
        PAINT_BALL(ConventionTags.PAINT_BALLS, AEItems.COLORED_PAINT_BALL, AEItems.MATTER_BALL),
        GLASS_CABLE(ConventionTags.GLASS_CABLE, AEParts.GLASS_CABLE),
        COVERED_DENSE_CABLE(ConventionTags.COVERED_DENSE_CABLE, AEParts.COVERED_DENSE_CABLE),
        SMART_CABLE(ConventionTags.SMART_CABLE, AEParts.SMART_CABLE),
        SMART_DENSE_CABLE(ConventionTags.SMART_DENSE_CABLE, AEParts.SMART_DENSE_CABLE),
        ;

        constructor(allTag: TagKey<Item>, definitions: ColoredItemDefinition<*>, uncolored: ItemLike) : this(
            allTag,
            HTColoredCollection { color: DyeColor -> AEColor.fromDye(color).let(definitions::item) },
            uncolored,
        )

        constructor(allTag: TagKey<Item>, definitions: ColoredItemDefinition<*>) : this(
            allTag,
            HTColoredCollection { color: DyeColor -> AEColor.fromDye(color).let(definitions::item) },
            definitions.item(AEColor.TRANSPARENT),
        )

        override fun getSerializedName(): String = name.lowercase()
    }
}
