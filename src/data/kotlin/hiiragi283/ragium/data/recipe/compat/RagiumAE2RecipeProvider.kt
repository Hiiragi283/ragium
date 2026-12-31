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
        ColoredContents.entries.forEach { coloring(it) { modLoaded() } }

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
        // XX Dust -> XX Gem
        RagiumRecipeBuilders.autoclaving {
            itemIngredient { +holderSet(CommonTagPrefixes.DUST, AE2Material.CERTUS_QUARTZ) }
            fluidIngredient { +holderSet(RagiumFluids.STEAM) }
            result { +AEItems.CERTUS_QUARTZ_CRYSTAL }
            condition { modLoaded() }
            recipeId suffix "_from_dust"
        }.save(exporter)
        RagiumRecipeBuilders.autoclaving {
            itemIngredient { +holderSet(CommonTagPrefixes.DUST, AE2Material.FLUIX) }
            fluidIngredient { +holderSet(RagiumFluids.STEAM) }
            result { +AEItems.FLUIX_CRYSTAL }
            condition { modLoaded() }
            recipeId suffix "_from_dust"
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

        // Quartz Tool Recycling
        val quartz = RagiumMaterial.Gem.QUARTZ
        recycleMaterial(quartz, 1, "_from_shovel") { +nonDamaged { +AEItems.NETHER_QUARTZ_SHOVEL } }
        recycleMaterial(quartz, 3, "_from_pickaxe") { +nonDamaged { +AEItems.NETHER_QUARTZ_PICK } }
        recycleMaterial(quartz, 3, "_from_axe") { +nonDamaged { +AEItems.NETHER_QUARTZ_AXE } }
        recycleMaterial(quartz, 2, "_from_hoe") { +nonDamaged { +AEItems.NETHER_QUARTZ_HOE } }
        recycleMaterial(quartz, 2, "_from_sword") { +nonDamaged { +AEItems.NETHER_QUARTZ_SWORD } }

        val certus = AE2Material.CERTUS_QUARTZ
        val certusDust: ItemLike = AEItems.CERTUS_QUARTZ_DUST
        val certusGem: ItemLike = AEItems.CERTUS_QUARTZ_CRYSTAL
        recycleMaterial(certus, 1, "_from_shovel", dust = certusDust, gem = certusGem) { +nonDamaged { +AEItems.CERTUS_QUARTZ_SHOVEL } }
        recycleMaterial(certus, 3, "_from_pickaxe", dust = certusDust, gem = certusGem) { +nonDamaged { +AEItems.CERTUS_QUARTZ_PICK } }
        recycleMaterial(certus, 3, "_from_axe", dust = certusDust, gem = certusGem) { +nonDamaged { +AEItems.CERTUS_QUARTZ_AXE } }
        recycleMaterial(certus, 2, "_from_hoe", dust = certusDust, gem = certusGem) { +nonDamaged { +AEItems.CERTUS_QUARTZ_HOE } }
        recycleMaterial(certus, 2, "_from_sword", dust = certusDust, gem = certusGem) { +nonDamaged { +AEItems.CERTUS_QUARTZ_SWORD } }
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
