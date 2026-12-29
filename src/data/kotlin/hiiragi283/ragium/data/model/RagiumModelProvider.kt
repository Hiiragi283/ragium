package hiiragi283.ragium.data.model

import hiiragi283.lib.HTConstants
import hiiragi283.lib.data.model.HTModelProvider
import hiiragi283.lib.data.model.HTModelTemplates
import hiiragi283.lib.data.model.buildTextureMapping
import hiiragi283.lib.data.model.create
import hiiragi283.lib.data.model.createBlock
import hiiragi283.lib.data.model.createWithSuffix
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.lib.resource.HTSimpleValueWithKey
import hiiragi283.lib.resource.modifyPath
import hiiragi283.lib.resource.vanillaId
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.machine.HTMachineType
import hiiragi283.ragium.client.renderer.HTBatteryItemRenderer
import hiiragi283.ragium.client.renderer.HTTankItemRenderer
import hiiragi283.ragium.common.block.RagiumBlockStateProperties
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumItems
import net.minecraft.client.data.models.BlockModelGenerators
import net.minecraft.client.data.models.ItemModelGenerators
import net.minecraft.client.data.models.blockstates.ConditionBuilder
import net.minecraft.client.data.models.blockstates.MultiPartGenerator
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator
import net.minecraft.client.data.models.blockstates.PropertyDispatch
import net.minecraft.client.data.models.model.ItemModelUtils
import net.minecraft.client.data.models.model.ModelTemplates
import net.minecraft.client.data.models.model.TextureMapping
import net.minecraft.client.data.models.model.TextureSlot
import net.minecraft.client.data.models.model.TexturedModel
import net.minecraft.client.renderer.item.ClientItem
import net.minecraft.client.renderer.item.CuboidItemModelWrapper
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.core.Direction
import net.minecraft.data.PackOutput
import net.minecraft.resources.Identifier
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.PipeBlock
import java.util.Optional

class RagiumModelProvider(output: PackOutput) : HTModelProvider(output, RagiumAPI.MOD_ID) {
    override fun registerModels(blockModels: BlockModelGenerators, itemModels: ItemModelGenerators) {
        // Fluids
        val dripFluids: List<HTFluidContent> = buildList {
            addAll(RagiumFluids.DYES)
            add(RagiumFluids.HONEY)
            add(RagiumFluids.MUSHROOM_STEW)
            add(RagiumFluids.MOLTEN_GLASS)

            add(RagiumFluids.CRUDE_OIL)
            add(RagiumFluids.MOLTEN_PLASTIC)
            add(RagiumFluids.GLUE)
            add(RagiumFluids.SULFURIC_ACID)
        }
        for (content: HTFluidContent in RagiumFluids.REGISTER.asSequence()) {
            // Item
            itemModels.generateBucketItem(content, content in dripFluids)
            // Block
            if (content is HTFluidContent.Flowing) {
                content.blockHolder?.let { blockModels.createFluid(it) }
            }
        }

        // Block
        registerBlockModels(blockModels)
        // Item
        registerItemModels(itemModels)
    }

    //    Block    //

    private fun registerBlockModels(generators: BlockModelGenerators) {
        sequence {
            yieldAll(RagiumBlocks.MATERIAL_BLOCKS.values)
            yield(RagiumBlocks.ECHO_BLOCK)
            yield(RagiumBlocks.FLUORITE_BLOCK)
            yield(RagiumBlocks.SANDY_BLOCK)
            yield(RagiumBlocks.SANDY_BRICKS)

            yieldAll(RagiumBlocks.MACHINE_CASINGS)

            yield(RagiumBlocks.NUCLEAR_REACTOR) // TODO
        }.forEach { generators.createTrivialCube(it.getOrThrow()) }

        createEnergyPipe(generators)

        // Generator
        generators.createSimple(RagiumBlocks.WATER_MILL, TexturedModel.CUBE_TOP)
        generators.createSimple(RagiumBlocks.WIND_MILL, TexturedModel.CUBE_TOP)
        RagiumBlocks.SOLID_BOILER.let { boiler ->
            generators.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(boiler.getOrThrow())
                    .with(
                        PropertyDispatch.initial(RagiumBlockStateProperties.IS_ACTIVE)
                            .select(
                                false,
                                generators.plainVariant(
                                    boiler,
                                    ModelTemplates.CUBE_BOTTOM_TOP,
                                    buildTextureMapping(TextureMapping.cubeBottomTop(boiler.getOrThrow())) {
                                        put(TextureSlot.BOTTOM, Material(vanillaId(HTConstants.BLOCK, "bricks")))
                                    },
                                ),
                            )
                            .select(
                                true,
                                BlockModelGenerators.plainVariant(
                                    ModelTemplates.CUBE_BOTTOM_TOP.createBlock(
                                        boiler,
                                        buildTextureMapping(TextureMapping.cubeBottomTop(boiler.getOrThrow())) {
                                            put(TextureSlot.SIDE, Material(boiler.blockId().withSuffix("_side_active")))
                                            put(TextureSlot.BOTTOM, Material(vanillaId(HTConstants.BLOCK, "bricks")))
                                        },
                                        generators.modelOutput,
                                        "_active",
                                    ),
                                ),
                            ),
                    ),
            )
        }
        generators.createSimple(
            RagiumBlocks.SOLAR_BOILER,
            ModelTemplates.CUBE_BOTTOM_TOP,
            buildTextureMapping(TextureMapping.cubeBottomTop(RagiumBlocks.SOLAR_BOILER.getOrThrow())) {
                put(TextureSlot.BOTTOM, Material(vanillaId(HTConstants.BLOCK, "bricks")))
            },
        )
        createDynamoBlock(generators, RagiumBlocks.STEAM_DYNAMO)
        createDynamoBlock(generators, RagiumBlocks.COMBUSTION_DYNAMO)
        // Processor
        val inactiveModels: MutableMap<HTMachineType, Identifier> = hashMapOf()
        for ((machineType: HTMachineType, blockItems: List<HTSimpleDeferredBlockAndItem>) in RagiumBlocks.PROCESSORS.asMap()) {
            val inactive: Identifier = inactiveModels.computeIfAbsent(machineType) {
                val blockId: Identifier = RagiumAPI.id(HTConstants.BLOCK, RagiumConstants.MACHINE, machineType.materialName)
                ModelTemplates.CUBE_ORIENTABLE.create(
                    blockId,
                    textureMapping(machineType).put(TextureSlot.FRONT, Material(blockId.withSuffix("_front"))),
                    generators.modelOutput,
                )
            }
            for (blockItem: HTSimpleValueWithKey<Block> in blockItems) {
                createMachineBlock(
                    generators,
                    blockItem,
                    inactive,
                    machineModel(generators, machineType, blockItem),
                )
            }
        }

        // Decoration
        generators.createGlassBlocks(
            RagiumBlocks.QUARTZ_GLASS.getOrThrow(),
            RagiumBlocks.QUARTZ_GLASS_PANE.getOrThrow(),
        )
        RagiumBlocks.ALL_DECORATIONS.forEach { generators.createDecoration(it) }

        RagiumBlocks.DECORATION_CASINGS.zip(
            RagiumBlocks.MACHINE_CASINGS,
        ) { decoration: HTSimpleDeferredBlockAndItem, casing: HTSimpleDeferredBlockAndItem ->
            generators.createSimple(decoration, ModelTemplates.CUBE_ALL, TextureMapping.cube(Material(casing.blockId())))
        }
        for ((machineType: HTMachineType, block: HTSimpleValueWithKey<Block>) in RagiumBlocks.DECORATION_HULLS) {
            generators.createSimple(block, ModelTemplates.CUBE_TOP, textureMapping(machineType))
        }
        // Storage
        for (tank: HTSimpleDeferredBlockAndItem in RagiumBlocks.TANKS) {
            generators.createSimple(tank, HTModelTemplates.Providers.TANK_TEMPLATE)
            generators.itemModelOutput.accept(
                tank.asItem(),
                ItemModelUtils.specialModel(tank.blockId(), HTTankItemRenderer.Unbaked(tank.id().withSuffix("_for_body"))),
            )
            generators.itemModelOutput.register(
                tank.id().withSuffix("_for_body"),
                ClientItem(CuboidItemModelWrapper.Unbaked(tank.blockId(), Optional.empty(), emptyList()), ClientItem.Properties.DEFAULT, null),
            )
        }
        for (battery: HTSimpleDeferredBlockAndItem in RagiumBlocks.BATTERIES) {
            generators.createSimple(battery, HTModelTemplates.Providers.BATTERY_TEMPLATE)
            generators.itemModelOutput.accept(
                battery.asItem(),
                ItemModelUtils.specialModel(battery.blockId(), HTBatteryItemRenderer.Unbaked(battery.id().withSuffix("_for_body"))),
            )
            generators.itemModelOutput.register(
                battery.id().withSuffix("_for_body"),
                ClientItem(CuboidItemModelWrapper.Unbaked(battery.blockId(), Optional.empty(), emptyList()), ClientItem.Properties.DEFAULT, null),
            )
        }
        // Misc
        RagiumBlocks.COKE_OVEN.run {
            val block = this.getOrThrow()
            createMachineBlock(
                generators,
                this,
                TexturedModel.ORIENTABLE.create(block, generators.modelOutput),
                TexturedModel.ORIENTABLE
                    .get(block)
                    .updateTextures { it.put(TextureSlot.FRONT, Material(this.blockId().withSuffix("_front_active"))) }
                    .createWithSuffix(block, "_active", generators.modelOutput),
            )
        }
        generators.createSimple(RagiumBlocks.UPGRADE_STATION, TexturedModel.CUBE_TOP_BOTTOM)
    }

    private fun createEnergyPipe(generators: BlockModelGenerators) {
        val block: Block = RagiumBlocks.ENERGY_PIPE.getOrThrow()
        val core: Identifier = RagiumAPI.id(HTConstants.BLOCK, "energy_pipe")
        val arm = BlockModelGenerators.plainVariant(RagiumAPI.id(HTConstants.BLOCK, "energy_pipe_arm"))
        val multipart: MultiPartGenerator = MultiPartGenerator.multiPart(block).with(BlockModelGenerators.plainVariant(core))
        for ((side, property) in PipeBlock.PROPERTY_BY_DIRECTION) {
            val variant = when (side) {
                Direction.NORTH -> arm
                Direction.SOUTH -> arm.with(BlockModelGenerators.Y_ROT_180)
                Direction.WEST -> arm.with(BlockModelGenerators.Y_ROT_270)
                Direction.EAST -> arm.with(BlockModelGenerators.Y_ROT_90)
                Direction.UP -> arm.with(BlockModelGenerators.X_ROT_270)
                Direction.DOWN -> arm.with(BlockModelGenerators.X_ROT_90)
            }
            multipart.with(ConditionBuilder().term(property, true), variant)
        }
        generators.blockStateOutput.accept(multipart)
        generators.registerSimpleItemModel(block, core)
    }

    private fun createDynamoBlock(generators: BlockModelGenerators, block: HTSimpleValueWithKey<Block>) {
        val block: Block = block.getOrThrow()
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                block,
                BlockModelGenerators.plainVariant(HTModelTemplates.Providers.DYNAMO_TEMPLATE.create(block, generators.modelOutput)),
            ).with(BlockModelGenerators.ROTATIONS_COLUMN_WITH_FACING),
        )
    }

    private fun createMachineBlock(generators: BlockModelGenerators, block: HTSimpleValueWithKey<Block>, inactive: Identifier, active: Identifier) {
        generators.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(block.getOrThrow())
                .with(
                    PropertyDispatch.initial(RagiumBlockStateProperties.IS_ACTIVE)
                        .select(false, BlockModelGenerators.plainVariant(inactive))
                        .select(true, BlockModelGenerators.plainVariant(active)),
                ).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING),
        )
    }

    private fun machineModel(generators: BlockModelGenerators, machineType: HTMachineType, block: HTSimpleValueWithKey<Block>): Identifier =
        ModelTemplates.CUBE_ORIENTABLE.create(
            block.blockId(),
            buildTextureMapping(textureMapping(machineType)) {
                put(
                    TextureSlot.FRONT,
                    Material(block.id().modifyPath { "${HTConstants.BLOCK}/${RagiumConstants.MACHINE}/${it}_front" }),
                )
            },
            generators.modelOutput,
        )

    private fun textureMapping(machineType: HTMachineType): TextureMapping = buildTextureMapping {
        put(TextureSlot.TOP, Material(RagiumBlocks.MACHINE_CASINGS.basic.blockId()))
        put(TextureSlot.SIDE, Material(RagiumAPI.id(HTConstants.BLOCK, RagiumConstants.MACHINE, "${machineType.materialName}_side")))
    }

    //    Item    //

    private fun registerItemModels(generators: ItemModelGenerators) {
        val handheld: Set<HTSimpleValueWithKey<Item>> = buildSet {
            add(RagiumItems.BAMBOO_CHARCOAL)
            add(RagiumItems.WITHER_DOLL)

            addAll(RagiumItems.SOOTY_IRON_TOOLS)
            add(RagiumItems.FORTUNE_PICKAXE)
            add(RagiumItems.SILKY_PICKAXE)
            add(RagiumItems.RAGIUM_SABER)
        }.onEach { generators.generateFlatItem(it, template = ModelTemplates.FLAT_HANDHELD_ITEM) }

        buildSet {
            addAll(RagiumItems.REGISTER.asSequence())

            remove(RagiumItems.SPLASH_BOTTLE)
            remove(RagiumItems.LINGERING_BOTTLE)

            remove(RagiumItems.MEMORY_DISC)

            removeAll(handheld)
        }.forEach { generators.generateFlatItem(it) }

        generators.generateFlatItem(
            RagiumItems.SPLASH_BOTTLE,
            layer = vanillaId(HTConstants.ITEM, "splash_potion"),
        )
        generators.generateFlatItem(
            RagiumItems.LINGERING_BOTTLE,
            layer = vanillaId(HTConstants.ITEM, "lingering_potion"),
        )
        generators.generateFlatItem(RagiumItems.MEMORY_DISC, template = ModelTemplates.MUSIC_DISC)
    }
}
