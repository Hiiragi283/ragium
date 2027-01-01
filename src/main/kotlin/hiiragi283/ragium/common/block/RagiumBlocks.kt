package hiiragi283.ragium.common.block

import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.collection.ListMultiMap
import hiiragi283.lib.collection.Table
import hiiragi283.lib.collection.buildListMultiMap
import hiiragi283.lib.collection.buildTable
import hiiragi283.lib.registry.HTBasicDeferredBlockAndItem
import hiiragi283.lib.registry.HTDecorationContent
import hiiragi283.lib.registry.HTDeferredBlockAndItem
import hiiragi283.lib.registry.HTDeferredBlockAndItemRegister
import hiiragi283.lib.registry.HTDeferredBlockEntityType
import hiiragi283.lib.registry.HTDeferredBlockRegister
import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.lib.registry.ItemWithContextFactory
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.transfer.energy.HTItemAccessEnergyStorage
import hiiragi283.lib.transfer.fluid.HTFluidTankUtil
import hiiragi283.lib.transfer.fluid.HTItemAccessFluidTank
import hiiragi283.lib.transfer.fluid.HTVoidingFluidTank
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.machine.HTMachineType
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.api.material.HTBlockPart
import hiiragi283.ragium.api.material.HTStorageBlockPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.registry.HTTieredContents
import hiiragi283.ragium.common.block.generator.HTDynamoBlock
import hiiragi283.ragium.common.block.generator.HTGeneratorBlock
import hiiragi283.ragium.common.block.misc.HTBoilerBlock
import hiiragi283.ragium.common.block.misc.HTUpgradeStationBlock
import hiiragi283.ragium.common.block.storage.HTStorageBlock
import hiiragi283.ragium.common.block.storage.tank.HTTankBlock
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.item.block.HTBatteryBlockItem
import hiiragi283.ragium.common.item.block.HTTankBlockItem
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.IronBarsBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.TransparentBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.transfer.InfiniteResourceHandler
import net.neoforged.neoforge.transfer.access.ItemAccess
import net.neoforged.neoforge.transfer.energy.InfiniteEnergyHandler
import net.neoforged.neoforge.transfer.fluid.FluidResource

data object RagiumBlocks {
    @JvmStatic
    private val BLOCK_ONLY = HTDeferredBlockRegister(RagiumAPI.MOD_ID)

    @JvmField
    val REGISTER = HTDeferredBlockAndItemRegister(BLOCK_ONLY)

    @JvmStatic
    fun register(eventBus: IEventBus) {
        REGISTER.addAlias("bio_machine_casing", "resource_machine_casing")
        REGISTER.addAlias("precision_assembler", "assembler")
        REGISTER.addAlias("void_metal_block", "storage_block/black_steel")

        REGISTER.addAlias(RagiumAPI.id("sulfur_ore"), vanillaId("stone"))
        REGISTER.addAlias(RagiumAPI.id("deepslate_sulfur_ore"), vanillaId("deepslate"))
        REGISTER.addAlias(RagiumAPI.id("nether_sulfur_ore"), vanillaId("netherrack"))
        REGISTER.addAlias(RagiumAPI.id("niter_ore"), vanillaId("stone"))
        REGISTER.addAlias(RagiumAPI.id("deepslate_niter_ore"), vanillaId("deepslate"))
        REGISTER.addAlias(RagiumAPI.id("nether_niter_ore"), vanillaId("netherrack"))

        REGISTER.addAlias("blender", "mixer")
        HTMachineType.entries.forEach { machineType: HTMachineType ->
            val name: String = machineType.materialName
            REGISTER.addAlias("${name}_machine_casing", "decoration_hull/$name")
        }
        REGISTER.addAlias("machine_casing", "decoration_casing/basic")
        REGISTER.addAlias("magmatic_dynamo", RagiumConstants.STEAM_DYNAMO)
        REGISTER.addAlias("centrifuge", RagiumConstants.EXTRACTOR)
        REGISTER.addAlias("potion_tank", "tank")
        REGISTER.addAlias("engraver", RagiumConstants.RECONSTRUCTOR)
        for ((material: RagiumMaterial, block: HTSimpleDeferredBlockAndItem) in STORAGE_BLOCKS) {
            val oldName: String = HTStorageBlockPart.DEFAULT.createOldName(material)
            val newName: String = block.id().path
            if (oldName != newName) {
                REGISTER.addAlias(oldName, newName)
            }
        }
        REGISTER.addAlias("chemical_labo", RagiumConstants.CHEMICAL_REACTOR)

        eventBus.addListener(::registerCapabilities)

        REGISTER.register(eventBus)
    }

    @JvmStatic
    private fun copyOf(block: Block): BlockBehaviour.Properties = BlockBehaviour.Properties.ofFullCopy(block)

    @JvmStatic
    private fun properties(hardness: Float, resistance: Float = hardness): BlockBehaviour.Properties =
        BlockBehaviour.Properties.of().strength(hardness, resistance)

    @JvmStatic
    fun machine(): BlockBehaviour.Properties = properties(3.5f, 16f)
        .mapColor(MapColor.COLOR_BLACK)
        .requiresCorrectToolForDrops()
        .sound(SoundType.COPPER)

    @JvmStatic
    private fun <BLOCK : Block> registerWithBE(
        type: HTDeferredBlockEntityType<*>,
        factory: (HTDeferredBlockEntityType<*>, BlockBehaviour.Properties) -> BLOCK,
        properties: BlockBehaviour.Properties = machine(),
    ): HTBasicDeferredBlockAndItem<BLOCK> = REGISTER.registerSimple(type.id.path, { factory(type, properties.setId(it)) })

    @JvmStatic
    private fun <BLOCK : Block, ITEM : Item> registerWithBE(
        type: HTDeferredBlockEntityType<*>,
        factory: (HTDeferredBlockEntityType<*>, BlockBehaviour.Properties) -> BLOCK,
        itemFactory: ItemWithContextFactory<BLOCK, ITEM>,
        properties: BlockBehaviour.Properties = machine(),
    ): HTDeferredBlockAndItem<BLOCK, ITEM> = REGISTER.register(type.id.path, { factory(type, properties.setId(it)) }, itemFactory)

    //    Ingredient    //

    /*val MATERIAL_ORES: Table<HTOreBlockPart, RagiumMaterial, HTSimpleDeferredBlockAndItem> = buildSetMultiMap<RagiumMaterial, HTOreBlockPart>(
        {
            // Gem
            putAll(RagiumMaterial.Gem.CINNABAR, HTOreBlockPart.NETHER)
            putAll(RagiumMaterial.Gem.FLUORITE, HTOreBlockPart.NETHER)
            putAll(RagiumMaterial.Gem.APATITE, HTOreBlockPart.NETHER)
            // Chemical
            putAll(RagiumMaterial.Chemical.SULFUR, HTOreBlockPart.DEEPSLATE, HTOreBlockPart.NETHER)
        },
        ::sortedSetOf,
    ).flatMapTable { (material: RagiumMaterial, parts: Collection<HTOreBlockPart>) ->
        parts.map { part: HTOreBlockPart ->
            val properties: BlockBehaviour.Properties = when (part) {
                HTOreBlockPart.STONE -> copyOf(Blocks.COAL_ORE)

                HTOreBlockPart.DEEPSLATE -> copyOf(Blocks.DEEPSLATE_COAL_ORE)

                HTOreBlockPart.NETHER -> copyOf(Blocks.NETHER_QUARTZ_ORE)

                HTOreBlockPart.END -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(4.5f, 9f)
            }
            Triple(part, material, REGISTER.registerSimple(part.createName(material), properties))
        }
    }

    fun getOreOrThrow(part: HTOreBlockPart, material: RagiumMaterial): HTSimpleDeferredBlockAndItem =
        MATERIAL_ORES[part, material] ?: error("Unregistered block: ${part.createName(material)}")*/

    @JvmField
    val STORAGE_BLOCKS: Map<RagiumMaterial, HTSimpleDeferredBlockAndItem> = setOf(
        // Fuel
        RagiumMaterial.Fuel.CHARCOAL to copyOf(Blocks.COAL_BLOCK).mapColor(MapColor.TERRACOTTA_GRAY).sound(SoundType.TUFF),
        RagiumMaterial.Fuel.COAL_COKE to copyOf(Blocks.COAL_BLOCK).mapColor(MapColor.COLOR_GRAY),
        RagiumMaterial.Fuel.PITCH_COKE to copyOf(Blocks.COAL_BLOCK).mapColor(MapColor.TERRACOTTA_BLUE),
        // Metal
        RagiumMaterial.Metal.ALUMINUM to copyOf(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_PINK),
        RagiumMaterial.Metal.SILVER to copyOf(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY),
        RagiumMaterial.Metal.RAGIUM to copyOf(Blocks.NETHERITE_BLOCK).mapColor(MapColor.CRIMSON_NYLIUM),
        // Alloy
        RagiumMaterial.Alloy.CONSTANTAN to copyOf(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_ORANGE),
        RagiumMaterial.Alloy.STEEL to copyOf(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY),
        RagiumMaterial.Alloy.INVAR to copyOf(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_CYAN),
        RagiumMaterial.Alloy.STAINLESS_STEEL to copyOf(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_LIGHT_BLUE),
        RagiumMaterial.Alloy.SOOTY_IRON to copyOf(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY),
        RagiumMaterial.Alloy.BLACK_STEEL to copyOf(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_BLACK),
    ).associateTo(sortedMapOf(RagiumMaterial.COMPARATOR)) { (material: RagiumMaterial, properties: BlockBehaviour.Properties) ->
        material to REGISTER.registerSimple(HTStorageBlockPart.DEFAULT.createName(material), properties)
    }

    @JvmField
    val MATERIAL_BLOCKS: Table<HTBlockPart, RagiumMaterial, HTSimpleDeferredBlockAndItem> = buildTable {
        // putAll(MATERIAL_ORES)
        STORAGE_BLOCKS.forEach { (material: RagiumMaterial, blockItem: HTSimpleDeferredBlockAndItem) ->
            put(HTStorageBlockPart.DEFAULT, material, blockItem)
        }
    }

    @JvmStatic
    fun getStorageOrThrow(material: RagiumMaterial): HTSimpleDeferredBlockAndItem =
        STORAGE_BLOCKS[material] ?: error("Unregistered block: ${HTStorageBlockPart.DEFAULT.createName(material)}")

    @JvmStatic
    fun getOrThrow(part: HTBlockPart, material: RagiumMaterial): HTSimpleDeferredBlockAndItem =
        MATERIAL_BLOCKS[part, material] ?: error("Unregistered block: ${part.createName(material)}")

    // Echo
    @JvmField
    val ECHO_BLOCK: HTSimpleDeferredBlockAndItem = REGISTER.registerSimple("echo_block", copyOf(Blocks.AMETHYST_BLOCK).mapColor(MapColor.COLOR_CYAN))

    // Fluorite
    @JvmField
    val FLUORITE_BLOCK: HTSimpleDeferredBlockAndItem = REGISTER.registerSimple(
        "fluorite_block",
        copyOf(Blocks.QUARTZ_BLOCK).mapColor(MapColor.COLOR_GREEN),
    )

    @JvmField
    val FLUORITE_DECORATION: HTDecorationContent = HTDecorationContent.create(REGISTER, RagiumMaterial.Gem.FLUORITE.materialName, FLUORITE_BLOCK)

    // Sandy
    @JvmField
    val SANDY_BLOCK: HTSimpleDeferredBlockAndItem = REGISTER.registerSimple("sandy_block", copyOf(Blocks.BRICKS).mapColor(MapColor.SAND))

    @JvmField
    val SANDY_BLOCK_DECORATION: HTDecorationContent = HTDecorationContent.create(REGISTER, "sandy_block", SANDY_BLOCK)

    @JvmField
    val SANDY_BRICKS: HTSimpleDeferredBlockAndItem = REGISTER.registerSimple("sandy_bricks", copyOf(Blocks.BRICKS).mapColor(MapColor.SAND))

    @JvmField
    val SANDY_BRICK_DECORATION: HTDecorationContent = HTDecorationContent.create(
        REGISTER,
        "sandy_brick",
        SANDY_BRICKS,
        parent = SANDY_BLOCK_DECORATION,
    )

    // Glass
    @JvmField
    val QUARTZ_GLASS: HTBasicDeferredBlockAndItem<TransparentBlock> =
        REGISTER.registerSimple("quartz_glass", copyOf(Blocks.GLASS), ::TransparentBlock)

    @JvmField
    val QUARTZ_GLASS_PANE: HTBasicDeferredBlockAndItem<IronBarsBlock> =
        REGISTER.registerSimple("quartz_glass_pane", copyOf(Blocks.GLASS_PANE), ::IronBarsBlock)

    // Helper
    @JvmField
    val ALL_DECORATIONS: List<HTDecorationContent> = listOf(
        FLUORITE_DECORATION,
        SANDY_BLOCK_DECORATION,
        SANDY_BRICK_DECORATION,
    )

    //    Machine    //

    @JvmField
    val MACHINE_CASINGS: HTTieredContents<HTSimpleDeferredBlockAndItem> =
        HTTieredContents.NAMES.map { name: String -> REGISTER.registerSimple("machine_casing/$name", machine()) }

    //    Generator    //

    @JvmStatic
    private fun registerGenerator(
        type: HTDeferredBlockEntityType<*>,
        properties: BlockBehaviour.Properties = machine(),
    ): HTBasicDeferredBlockAndItem<HTGeneratorBlock> = registerWithBE(type, ::HTGeneratorBlock, properties)

    @JvmStatic
    private fun registerDynamo(
        type: HTDeferredBlockEntityType<*>,
        properties: BlockBehaviour.Properties = machine().noOcclusion(),
    ): HTBasicDeferredBlockAndItem<HTDynamoBlock> = registerWithBE(type, ::HTDynamoBlock, properties)

    // Mechanical
    @JvmField
    val WATER_MILL: HTBasicDeferredBlockAndItem<HTGeneratorBlock> = registerGenerator(RagiumBlockEntityTypes.WATER_MILL)

    @JvmField
    val WIND_MILL: HTBasicDeferredBlockAndItem<HTGeneratorBlock> = registerGenerator(RagiumBlockEntityTypes.WIND_MILL)

    // Heat
    @JvmField
    val SOLID_BOILER: HTBasicDeferredBlockAndItem<HTBoilerBlock> = registerWithBE(RagiumBlockEntityTypes.SOLID_BOILER, ::HTBoilerBlock, machine())

    @JvmField
    val SOLAR_BOILER: HTBasicDeferredBlockAndItem<HTBoilerBlock> = registerWithBE(RagiumBlockEntityTypes.SOLAR_BOILER, ::HTBoilerBlock, machine())

    @JvmField
    val STEAM_DYNAMO: HTBasicDeferredBlockAndItem<HTDynamoBlock> = registerDynamo(RagiumBlockEntityTypes.STEAM_DYNAMO)

    // Chemical
    @JvmField
    val COMBUSTION_DYNAMO: HTBasicDeferredBlockAndItem<HTDynamoBlock> = registerDynamo(RagiumBlockEntityTypes.COMBUSTION_DYNAMO)

    // Resource
    @JvmField
    val NUCLEAR_REACTOR: HTBasicDeferredBlockAndItem<HTBoilerBlock> = registerWithBE(
        RagiumBlockEntityTypes.NUCLEAR_REACTOR,
        ::HTBoilerBlock,
        machine(),
    )

    @JvmField
    val GENERATORS: ListMultiMap<HTMachineType, HTSimpleDeferredBlockAndItem> = buildListMultiMap(mutableMapOf(), ::mutableListOf) {
        put(HTMachineType.MECHANICAL, WATER_MILL)
        put(HTMachineType.MECHANICAL, WIND_MILL)

        put(HTMachineType.HEAT, SOLID_BOILER)
        put(HTMachineType.HEAT, SOLAR_BOILER)
        put(HTMachineType.HEAT, STEAM_DYNAMO)

        put(HTMachineType.CHEMICAL, COMBUSTION_DYNAMO)

        put(HTMachineType.RESOURCE, NUCLEAR_REACTOR)
    }

    //    Processor    //

    @JvmStatic
    private fun registerProcessor(
        type: HTDeferredBlockEntityType<*>,
        properties: BlockBehaviour.Properties = machine(),
    ): HTBasicDeferredBlockAndItem<HTMachineBlock> = registerWithBE(type, ::HTMachineBlock, properties)

    // Mechanical
    @JvmField
    val ASSEMBLER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.ASSEMBLER)

    @JvmField
    val CRUSHER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.CRUSHER)

    @JvmField
    val COMPRESSOR: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.COMPRESSOR)

    @JvmField
    val CUTTING_MACHINE: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.CUTTING_MACHINE)

    @JvmField
    val EXTRACTOR: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.EXTRACTOR)

    @JvmField
    val PRESS_MACHINE: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.PRESS_MACHINE)

    @JvmField
    val PULVERIZER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.PULVERIZER)

    @JvmField
    val SIFTING_MACHINE: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.SIFTING_MACHINE)

    // Heat
    @JvmField
    val ALLOY_SMELTER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.ALLOY_SMELTER)

    @JvmField
    val DRYER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.DRYER)

    @JvmField
    val FREEZER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.FREEZER)

    @JvmField
    val MELTER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.MELTER)

    @JvmField
    val PYROLYZER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.PYROLYZER)

    @JvmField
    val REFINERY: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.REFINERY)

    @JvmField
    val SMELTER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.SMELTER)

    // Chemical
    @JvmField
    val AUTOCLAVE: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.AUTOCLAVE)

    @JvmField
    val CHEMICAL_BATH: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.CHEMICAL_BATH)

    @JvmField
    val CHEMICAL_REACTOR: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.CHEMICAL_REACTOR)

    @JvmField
    val MIXER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.MIXER)

    // Resource
    @JvmField
    val BREWERY: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.BREWERY)

    @JvmField
    val PLANTER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.PLANTER)

    @JvmField
    val RESOURCE_MINER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.RESOURCE_MINER)

    @JvmField
    val RESOURCE_PUMP: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.RESOURCE_PUMP)

    // Electronics
    @JvmField
    val ELECTROLYZER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.ELECTROLYZER)

    @JvmField
    val PRINTER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.PRINTER)

    @JvmField
    val RECONSTRUCTOR: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.RECONSTRUCTOR)

    @JvmField
    val SCANNER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.SCANNER)

    // Arcane
    @JvmField
    val ENCHANTER: HTBasicDeferredBlockAndItem<HTMachineBlock> = registerProcessor(RagiumBlockEntityTypes.ENCHANTER)

    @JvmField
    val PROCESSORS: ListMultiMap<HTMachineType, HTBasicDeferredBlockAndItem<HTMachineBlock>> = buildListMultiMap(mutableMapOf(), ::mutableListOf) {
        put(HTMachineType.MECHANICAL, ASSEMBLER)
        put(HTMachineType.MECHANICAL, CRUSHER)
        put(HTMachineType.MECHANICAL, COMPRESSOR)
        put(HTMachineType.MECHANICAL, CUTTING_MACHINE)
        put(HTMachineType.MECHANICAL, EXTRACTOR)
        put(HTMachineType.MECHANICAL, PRESS_MACHINE)
        put(HTMachineType.MECHANICAL, PULVERIZER)
        put(HTMachineType.MECHANICAL, SIFTING_MACHINE)

        put(HTMachineType.HEAT, ALLOY_SMELTER)
        put(HTMachineType.HEAT, DRYER)
        put(HTMachineType.HEAT, MELTER)
        put(HTMachineType.HEAT, PYROLYZER)
        put(HTMachineType.HEAT, REFINERY)
        put(HTMachineType.HEAT, SMELTER)

        put(HTMachineType.CHEMICAL, AUTOCLAVE)
        put(HTMachineType.CHEMICAL, CHEMICAL_BATH)
        put(HTMachineType.CHEMICAL, CHEMICAL_REACTOR)
        put(HTMachineType.CHEMICAL, MIXER)

        put(HTMachineType.RESOURCE, BREWERY)
        put(HTMachineType.RESOURCE, PLANTER)
        put(HTMachineType.RESOURCE, RESOURCE_MINER)
        put(HTMachineType.RESOURCE, RESOURCE_PUMP)

        put(HTMachineType.ELECTRONICS, ELECTROLYZER)
        put(HTMachineType.ELECTRONICS, PRINTER)
        put(HTMachineType.ELECTRONICS, RECONSTRUCTOR)
        put(HTMachineType.ELECTRONICS, SCANNER)

        put(HTMachineType.ARCANE, ENCHANTER)

        put(HTMachineType("cryo"), FREEZER)
    }

    //    Storage    //

    // Tank
    @JvmStatic
    private val tankProperty: BlockBehaviour.Properties = properties(1.5f, 16f)
        .mapColor(MapColor.COLOR_BLACK)
        .sound(SoundType.COPPER)
        .noOcclusion()

    @JvmField
    val TANK: HTDeferredBlockAndItem<HTTankBlock, HTTankBlockItem> = registerWithBE(
        RagiumBlockEntityTypes.TANK,
        ::HTTankBlock,
        ::HTTankBlockItem,
        tankProperty,
    )

    @JvmField
    val EXPERIENCE_TANK: HTDeferredBlockAndItem<HTTankBlock, HTTankBlockItem> = registerWithBE(
        RagiumBlockEntityTypes.EXPERIENCE_TANK,
        ::HTTankBlock,
        ::HTTankBlockItem,
        tankProperty,
    )

    @JvmField
    val VOID_TANK: HTDeferredBlockAndItem<HTTankBlock, HTTankBlockItem> = registerWithBE(
        RagiumBlockEntityTypes.VOID_TANK,
        ::HTTankBlock,
        ::HTTankBlockItem,
        tankProperty,
    )

    @JvmField
    val CREATIVE_TANK: HTDeferredBlockAndItem<HTTankBlock, HTTankBlockItem> = registerWithBE(
        RagiumBlockEntityTypes.CREATIVE_TANK,
        ::HTTankBlock,
        ::HTTankBlockItem,
        tankProperty,
    )

    @JvmField
    val TANKS: List<HTSimpleDeferredBlockAndItem> = listOf(TANK, EXPERIENCE_TANK, VOID_TANK, CREATIVE_TANK)

    // Battery
    @JvmField
    val ENERGY_PIPE: HTBasicDeferredBlockAndItem<HTEnergyPipeBlock> = registerWithBE(
        RagiumBlockEntityTypes.ENERGY_PIPE,
        ::HTEnergyPipeBlock,
        properties(2f).requiresCorrectToolForDrops().sound(SoundType.COPPER).noOcclusion(),
    )

    @JvmField
    val BATTERY: HTDeferredBlockAndItem<HTStorageBlock, HTBatteryBlockItem> = registerWithBE(
        RagiumBlockEntityTypes.BATTERY,
        ::HTStorageBlock,
        ::HTBatteryBlockItem,
        machine().noOcclusion(),
    )

    @JvmField
    val CREATIVE_BATTERY: HTDeferredBlockAndItem<HTStorageBlock, HTBatteryBlockItem> = registerWithBE(
        RagiumBlockEntityTypes.CREATIVE_BATTERY,
        ::HTStorageBlock,
        ::HTBatteryBlockItem,
        machine().noOcclusion(),
    )

    @JvmField
    val BATTERIES: List<HTSimpleDeferredBlockAndItem> = listOf(BATTERY, CREATIVE_BATTERY)

    //    Misc    //

    @JvmField
    val COKE_OVEN: HTBasicDeferredBlockAndItem<HTMachineBlock> =
        registerProcessor(RagiumBlockEntityTypes.COKE_OVEN, copyOf(Blocks.BRICKS).mapColor(MapColor.SAND))

    @JvmField
    val UPGRADE_STATION: HTBasicDeferredBlockAndItem<HTUpgradeStationBlock> =
        registerWithBE(RagiumBlockEntityTypes.UPGRADE_STATION, ::HTUpgradeStationBlock)

    //    Decoration    //

    @JvmField
    val DECORATION_CASINGS: HTTieredContents<HTSimpleDeferredBlockAndItem> =
        HTTieredContents.NAMES.map { name: String -> REGISTER.registerSimple("decoration_casing/$name", machine()) }

    @JvmField
    val DECORATION_HULLS: Map<HTMachineType, HTSimpleDeferredBlockAndItem> = HTMachineType.entries.associateWith { machineType: HTMachineType ->
        REGISTER.registerSimple("decoration_hull/${machineType.materialName}", machine())
    }

    //    Events    //

    @JvmStatic
    private fun registerCapabilities(event: RegisterCapabilitiesEvent) {
        // Item
        HTFluidCapabilities.registerItem(
            event,
            { stack: ItemStack, access: ItemAccess ->
                HTItemAccessFluidTank.create(access, HTMachineUpgradeHelper.modifyCapacity(stack, RagiumConfig.SERVER.tankCapacity))
            },
            TANK,
        )
        HTFluidCapabilities.registerItem(event, { _, _ -> HTVoidingFluidTank }, VOID_TANK)
        event.registerItem(
            HTFluidCapabilities.item,
            { stack: ItemStack, _ ->
                HTFluidTankUtil.getFluid(stack)
                    .let(FluidResource::of)
                    .takeUnless(FluidResource::isEmpty)
                    ?.let(::InfiniteResourceHandler)
            },
            CREATIVE_TANK,
        )

        HTEnergyCapabilities.registerItem(
            event,
            { stack, access ->
                HTItemAccessEnergyStorage.create(access, HTMachineUpgradeHelper.modifyCapacity(stack, RagiumConfig.SERVER.batteryCapacity))
            },
            BATTERY,
        )
        event.registerItem(HTEnergyCapabilities.item, { _, _ -> InfiniteEnergyHandler.INSTANCE }, CREATIVE_BATTERY)
    }
}
