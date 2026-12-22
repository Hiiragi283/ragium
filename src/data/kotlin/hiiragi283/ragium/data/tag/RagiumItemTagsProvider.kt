package hiiragi283.ragium.data.tag

import hiiragi283.lib.HTConstants
import hiiragi283.lib.collection.forEach
import hiiragi283.lib.color.VanillaColoredCollections
import hiiragi283.lib.data.tag.HTBlockItemTagsProvider
import hiiragi283.lib.data.tag.HTItemTagsProvider
import hiiragi283.lib.data.tag.HTTagDependType
import hiiragi283.lib.item.component.HTToolType
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.resource.HTSimpleValueWithKey
import hiiragi283.lib.resource.toId
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.lib.tag.HTMaterialKey
import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.machine.HTMachineType
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.registry.HTTieredContents
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture

class RagiumItemTagsProvider(output: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    HTItemTagsProvider(output, lookupProvider, RagiumAPI.MOD_ID) {
    override fun appendTags(registries: HolderLookup.Provider) {
        RagiumBlockItemTagsProvider { (_, item: TagKey<Item>) ->
            HTBlockItemTagsProvider.forItem(builder(item))
        }.run()
        // Material
        builder(CommonTagPrefixes.GEM, RagiumMaterial.Gem.ECHO).add(vanillaId("echo_shard"))
        builder(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_HYDROXIDE)
            .addTag(HTConstants.COMMON.toId("dust/sodium_hydroxide"), HTTagDependType.OPTIONAL)
            .addTag(HTConstants.COMMON.toId("dust/potassium_hydroxide"), HTTagDependType.OPTIONAL)
        builder(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_CARBONATE)
            .addTag(HTConstants.COMMON.toId("dust/sodium_carbonate"), HTTagDependType.OPTIONAL)
            .addTag(HTConstants.COMMON.toId("dust/potassium_carbonate"), HTTagDependType.OPTIONAL)
        builder(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_NITRATE)
            .addTag(HTConstants.COMMON.toId("dust/sodium_nitrate"), HTTagDependType.OPTIONAL)
            .addTag(HTConstants.COMMON.toId("dust/potassium_nitrate"), HTTagDependType.OPTIONAL)
            .addTag(HTConstants.COMMON.toId("dust/saltpeter"), HTTagDependType.OPTIONAL)
            .addTag(HTConstants.COMMON.toId("dust/niter"), HTTagDependType.OPTIONAL)
        builder(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_SULFATE)
            .addTag(HTConstants.COMMON.toId("dust/sodium_sulfate"), HTTagDependType.OPTIONAL)
            .addTag(HTConstants.COMMON.toId("dust/potassium_sulfate"), HTTagDependType.OPTIONAL)

        RagiumItems.MATERIAL_ITEMS
            .forEach { (part: HTItemPart, material: RagiumMaterial, item: HTSimpleValueWithKey<Item>) ->
                builder(part.tagPrefix, material).add(item)
                if (part == HTItemPart.GEM || part == HTItemPart.INGOT) {
                    builder(ItemTags.BEACON_PAYMENT_ITEMS).add(item)
                }
                if (part == HTItemPart.NUGGET) {
                    builder(ItemTags.METAL_NUGGETS).add(item)
                }
                if (part == HTItemPart.DUST && material == RagiumMaterial.Chemical.SALT) {
                    builder(HTCommonTags.Items.SALTS).add(item)
                }
            }

        builder(Tags.Items.DUSTS).add(RagiumItems.MEAT_DUST)
        builder(Tags.Items.INGOTS)
            .add(RagiumItems.MEAT_INGOT)
            .add(RagiumItems.COOKED_MEAT_INGOT)

        RagiumItems.CIRCUITS.zip(HTTieredContents.MATERIAL) { circuit: HTSimpleValueWithKey<Item>, key: HTMaterialKey ->
            builder(CommonTagPrefixes.CIRCUITS, key).add(circuit)
        }
        // Buckets
        for (content: HTFluidContent in RagiumFluids.REGISTER.asSequence()) {
            builders(Tags.Items.BUCKETS, content.bucketTag).add(content.bucketHolder)
        }
        // Tools
        for (toolType: HTToolType in HTToolType.entries) {
            builder(toolType.toolTag).add(RagiumItems.SOOTY_IRON_TOOLS[toolType])
        }
        builder(ItemTags.PICKAXES)
            .add(RagiumItems.FORTUNE_PICKAXE)
            .add(RagiumItems.SILKY_PICKAXE)
        builder(ItemTags.SWORDS).add(RagiumItems.RAGIUM_SABER)

        builder(RagiumTags.Items.SOOTY_IRON_TOOL_MATERIALS)
            .addTag(CommonTagPrefixes.INGOT.itemTagKey(RagiumMaterial.Alloy.SOOTY_IRON))
        // Foods
        builder(RagiumTags.Items.DOUGHS)
            .addTag(Tags.Items.FOODS_DOUGH)
            .addTag(HTCommonTags.Items.DOUGHS)
        builders(Tags.Items.FOODS_DOUGH, HTCommonTags.Items.FOODS_DOUGH_WHEAT).add(RagiumItems.DOUGH)
        builder(HTCommonTags.Items.DOUGHS).add(RagiumItems.DOUGH)

        builder(RagiumTags.Items.FLOURS)
            .addTag(HTCommonTags.Items.FLOUR)
            .addTag(HTCommonTags.Items.FLOURS)
        builder(HTCommonTags.Items.FLOUR).add(RagiumItems.FLOUR)
        builders(HTCommonTags.Items.FLOURS, HTCommonTags.Items.FLOURS_WHEAT).add(RagiumItems.FLOUR)
        // Others
        builder(ItemTags.MEAT)
            .add(RagiumItems.MEAT_INGOT)
            .add(RagiumItems.COOKED_MEAT_INGOT)
        builder(ItemTags.PLANKS).add(RagiumItems.PARTICLE_BOARD)

        builder(Tags.Items.CLUMPS_RESIN).add(RagiumItems.SYNTHETIC_RESIN_CLUMP)
        builder(Tags.Items.FEATHERS).add(RagiumItems.SYNTHETIC_FEATHER)
        builder(Tags.Items.LEATHERS).add(RagiumItems.SYNTHETIC_LEATHER)
        builder(Tags.Items.STRINGS).add(RagiumItems.SYNTHETIC_FIBER)

        builder(Tags.Items.SLIME_BALLS).add(RagiumItems.STICKY_BALL)
        builder(Tags.Items.FERTILIZERS).add(RagiumItems.getOrThrow(HTItemPart.DUST, RagiumMaterial.Gem.APATITE))
        for (color: DyeColor in DyeColor.entries) {
            builder(color.dyedTag).add(VanillaColoredCollections.HARNESS[color])
        }

        builder(Tags.Items.FOODS_RAW_MEAT).add(RagiumItems.MEAT_INGOT)
        builder(Tags.Items.FOODS_COOKED_MEAT).add(RagiumItems.COOKED_MEAT_INGOT)

        builder(HTCommonTags.Items.COAL_COKE).add(RagiumItems.COAL_COKE)
        builder(HTCommonTags.Items.PAPER).add(vanillaId("paper"))
        builder(HTCommonTags.Items.PITCH_COKE).add(RagiumItems.PITCH_COKE)
        builder(HTCommonTags.Items.PLASTICS).add(RagiumItems.PLASTIC_PLATE)
        builder(HTCommonTags.Items.SILICON).add(RagiumItems.CRUDE_SILICON)

        builder(RagiumTags.Items.COALS)
            .add(RagiumItems.BAMBOO_CHARCOAL)
            .add(vanillaId("charcoal"))
            .add(vanillaId("coal"))
        builder(RagiumTags.Items.COKES)
            .addTag(HTCommonTags.Items.COAL_COKE)
            .addTag(HTCommonTags.Items.PITCH_COKE)
        RagiumItems.MOLDS.forEach(builder(RagiumTags.Items.MOLDS)::add)
        RagiumItems.PRESS_DIES.forEach(builder(RagiumTags.Items.PRESS_DIES)::add)
        for (gem: RagiumMaterial.Gem in setOf(RagiumMaterial.Gem.CINNABAR, RagiumMaterial.Gem.FLUORITE)) {
            for (prefix: HTTagPrefix in setOf(CommonTagPrefixes.DUST, CommonTagPrefixes.GEM)) {
                builder(RagiumTags.Items.SMELTING_FLUXES).addTag(prefix.itemTagKey(gem))
            }
        }

        RagiumBlocks.TANKS.forEach { builder(RagiumTags.Items.SHOW_FLUID_TOOLTIPS).add(it) }
        RagiumBlocks.BATTERIES.forEach { builder(RagiumTags.Items.SHOW_ENERGY_TOOLTIPS).add(it) }
        builder(RagiumTags.Items.SHOW_ENERGY_TOOLTIPS)
            .add(RagiumItems.POTATO_BATTERY)
            .add(RagiumItems.RAGI_CRYSTAL)

        builder(RagiumTags.Items.SUPPORT_UPGRADES)
            .add(RagiumBlocks.TANK)
            .add(RagiumBlocks.BATTERY)
            .addTag(HTMachineType.GENERATOR_PREFIX.rawCommonTag.item)
            .addTag(HTMachineType.PROCESSOR_PREFIX.rawCommonTag.item)
        builder(RagiumTags.Items.WAXES)
            .add(vanillaId("honeycomb"))
            .add(RagiumItems.BEESWAX)
    }
}
