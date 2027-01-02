package hiiragi283.ragium.data.tag

import hiiragi283.lib.HTConstants
import hiiragi283.lib.collection.forEach
import hiiragi283.lib.color.VanillaColoredCollections
import hiiragi283.lib.data.tag.HTBlockItemTagsProvider
import hiiragi283.lib.data.tag.HTItemTagsProvider
import hiiragi283.lib.data.tag.HTTagDependType
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.registry.HTSimpleDeferredItem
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
import hiiragi283.ragium.api.material.RagiumMaterialHelper
import hiiragi283.ragium.api.registry.HTTieredContents
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import me.desht.pneumaticcraft.api.data.PneumaticCraftTags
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
        RagiumBlockItemTagsProvider { (_, item: TagKey<Item>) -> HTBlockItemTagsProvider.forItem(createBuilder(item)) }.run()
        // Material
        useBuilder(CommonTagPrefixes.GEM, RagiumMaterial.Gem.ECHO) { add(vanillaId("echo_shard")) }
        useBuilder(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_HYDROXIDE) {
            addTag(HTConstants.COMMON.toId("dust/sodium_hydroxide"), HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("dust/potassium_hydroxide"), HTTagDependType.OPTIONAL)
        }
        useBuilder(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_CARBONATE) {
            addTag(HTConstants.COMMON.toId("dust/sodium_carbonate"), HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("dust/potassium_carbonate"), HTTagDependType.OPTIONAL)
        }
        useBuilder(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_NITRATE) {
            addTag(HTConstants.COMMON.toId("dust/sodium_nitrate"), HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("dust/potassium_nitrate"), HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("dust/saltpeter"), HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("dust/niter"), HTTagDependType.OPTIONAL)
        }
        useBuilder(CommonTagPrefixes.DUST, RagiumMaterial.Chemical.ALKALI_SULFATE) {
            addTag(HTConstants.COMMON.toId("dust/sodium_sulfate"), HTTagDependType.OPTIONAL)
            addTag(HTConstants.COMMON.toId("dust/potassium_sulfate"), HTTagDependType.OPTIONAL)
        }

        RagiumItems.MATERIAL_ITEMS
            .forEach { (part: HTItemPart, material: RagiumMaterial, item: HTSimpleValueWithKey<Item>) ->
                useBuilder(part.tagPrefix, material) { add(item) }
                if (part == HTItemPart.GEM || part == HTItemPart.INGOT) {
                    createBuilder(ItemTags.BEACON_PAYMENT_ITEMS).add(item)
                }
                if (part == HTItemPart.NUGGET) {
                    createBuilder(ItemTags.METAL_NUGGETS).add(item)
                }
                if (part == HTItemPart.DUST && material == RagiumMaterial.Chemical.SALT) {
                    createBuilder(HTCommonTags.Items.SALTS).add(item)
                }
            }

        createBuilder(Tags.Items.DUSTS).add(RagiumItems.MEAT_DUST)
        useBuilder(Tags.Items.INGOTS) {
            add(RagiumItems.MEAT_INGOT)
            add(RagiumItems.COOKED_MEAT_INGOT)
        }

        RagiumItems.CIRCUITS.zip(HTTieredContents.MATERIAL) { circuit: HTSimpleValueWithKey<Item>, key: HTMaterialKey ->
            useBuilder(CommonTagPrefixes.CIRCUITS, key) { add(circuit) }
        }
        // Buckets
        for (content: HTFluidContent in RagiumFluids.REGISTER.asSequence()) {
            useBuilder(Tags.Items.BUCKETS) {
                addTag(content.bucketTag) {
                    add(content.bucketHolder)
                }
            }
        }
        // Tools
        for (tools: HTToolCollection<HTSimpleDeferredItem> in RagiumItems.TOOLS.values) {
            for (toolType: HTToolType in HTToolType.entries) {
                createBuilder(toolType.toolTag).add(tools[toolType])
                createBuilder(toolType.subTags).add(tools[toolType])
            }
        }
        useBuilder(ItemTags.PICKAXES) {
            add(RagiumItems.FORTUNE_PICKAXE)
            add(RagiumItems.SILKY_PICKAXE)
        }
        createBuilder(ItemTags.SWORDS).add(RagiumItems.RAGIUM_SABER)
        // Foods
        useBuilder(Tags.Items.FOODS) {
            /*addTag(RagiumTags.Items.BUTTERS) {
                addTag(HTCommonTags.Items.FOODS_BUTTER) {
                    add(RagiumItems.BUTTER)
                    add(RagiumItems.MARGARINE)
                }
                addTag(HTCommonTags.Items.BUTTERS) {
                    add(RagiumItems.BUTTER)
                    add(RagiumItems.MARGARINE)
                }
            }*/
            addTag(RagiumTags.Items.DOUGHS) {
                addTag(Tags.Items.FOODS_DOUGH) {
                    addTag(HTCommonTags.Items.FOODS_DOUGH_WHEAT) {
                        add(RagiumItems.DOUGH)
                    }
                }
                addTag(HTCommonTags.Items.DOUGHS) {
                    add(RagiumItems.DOUGH)
                }
            }
        }

        useBuilder(RagiumTags.Items.FLOURS) {
            addTag(HTCommonTags.Items.FLOUR) {
                add(RagiumItems.FLOUR)
            }
            addTag(HTCommonTags.Items.FLOURS) {
                addTag(HTCommonTags.Items.FLOURS_WHEAT) {
                    add(RagiumItems.FLOUR)
                }
            }
        }

        useBuilder(ItemTags.MEAT) {
            add(RagiumItems.MEAT_INGOT)
            add(RagiumItems.COOKED_MEAT_INGOT)
        }
        // Others
        createBuilder(ItemTags.PLANKS).add(RagiumItems.PARTICLE_BOARD)

        createBuilder(Tags.Items.CLUMPS_RESIN).add(RagiumItems.SYNTHETIC_RESIN_CLUMP)
        createBuilder(Tags.Items.FEATHERS).add(RagiumItems.SYNTHETIC_FEATHER)
        createBuilder(Tags.Items.LEATHERS).add(RagiumItems.SYNTHETIC_LEATHER)
        createBuilder(Tags.Items.STRINGS).add(RagiumItems.SYNTHETIC_FIBER)

        createBuilder(Tags.Items.SLIME_BALLS).add(RagiumItems.STICKY_BALL)
        createBuilder(Tags.Items.FERTILIZERS).add(RagiumMaterialHelper.INSTANCE.dustOrThrow(RagiumMaterial.Gem.APATITE))
        for (color: DyeColor in DyeColor.entries) {
            createBuilder(color.dyedTag).add(VanillaColoredCollections.HARNESS[color])
        }

        createBuilder(Tags.Items.FOODS_RAW_MEAT).add(RagiumItems.MEAT_INGOT)
        createBuilder(Tags.Items.FOODS_COOKED_MEAT).add(RagiumItems.COOKED_MEAT_INGOT)

        createBuilder(HTCommonTags.Items.COAL_COKE).add(RagiumItems.COAL_COKE)
        createBuilder(HTCommonTags.Items.PAPER).add(vanillaId("paper"))
        createBuilder(HTCommonTags.Items.PITCH_COKE).add(RagiumItems.PITCH_COKE)
        useBuilder(RagiumTags.Items.PLASTICS) {
            addTag(HTCommonTags.Items.PLASTICS) {
                add(RagiumItems.PLASTIC_PLATE)
            }
            addTag(PneumaticCraftTags.Items.PLASTIC_SHEETS, HTTagDependType.OPTIONAL) {
                add(RagiumItems.PLASTIC_PLATE)
            }
        }
        createBuilder(HTCommonTags.Items.SILICON).add(RagiumItems.CRUDE_SILICON)

        useBuilder(RagiumTags.Items.COALS) {
            add(RagiumItems.BAMBOO_CHARCOAL)
            add(vanillaId("charcoal"))
            add(vanillaId("coal"))
        }
        useBuilder(RagiumTags.Items.COKES) {
            addTag(HTCommonTags.Items.COAL_COKE)
            addTag(HTCommonTags.Items.PITCH_COKE)
        }
        RagiumItems.MOLDS.forEach(createBuilder(RagiumTags.Items.MOLDS)::add)
        RagiumItems.PRESS_DIES.forEach(createBuilder(RagiumTags.Items.PRESS_DIES)::add)
        for (gem: RagiumMaterial.Gem in setOf(RagiumMaterial.Gem.CINNABAR, RagiumMaterial.Gem.FLUORITE)) {
            for (prefix: HTTagPrefix in setOf(CommonTagPrefixes.DUST, CommonTagPrefixes.GEM)) {
                createBuilder(RagiumTags.Items.SMELTING_FLUXES).addTag(prefix, gem)
            }
        }

        RagiumBlocks.TANKS.forEach { createBuilder(RagiumTags.Items.SHOW_FLUID_TOOLTIPS).add(it) }
        RagiumBlocks.BATTERIES.forEach { createBuilder(RagiumTags.Items.SHOW_ENERGY_TOOLTIPS).add(it) }
        useBuilder(RagiumTags.Items.SHOW_ENERGY_TOOLTIPS) {
            add(RagiumItems.POTATO_BATTERY)
            add(RagiumItems.RAGI_CRYSTAL)
        }

        useBuilder(RagiumTags.Items.SUPPORT_UPGRADES) {
            add(RagiumBlocks.TANK)
            add(RagiumBlocks.BATTERY)
            addTag(HTMachineType.GENERATOR_PREFIX.rawCommonTag.item)
            addTag(HTMachineType.PROCESSOR_PREFIX.rawCommonTag.item)
        }
        useBuilder(RagiumTags.Items.WAXES) {
            add(vanillaId("honeycomb"))
            add(RagiumItems.BEESWAX)
        }
    }
}
