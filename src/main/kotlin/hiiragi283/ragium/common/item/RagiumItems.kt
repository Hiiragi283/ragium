package hiiragi283.ragium.common.item

import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.collection.Table
import hiiragi283.lib.collection.buildSetMultiMap
import hiiragi283.lib.collection.flatMapTable
import hiiragi283.lib.collection.forEach
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.item.tool.HTToolType
import hiiragi283.lib.registry.HTDeferredItemRegister
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.text.HTHasTranslationKey
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.RagiumDataComponents
import hiiragi283.ragium.api.machine.HTMachineType
import hiiragi283.ragium.api.machine.HTMachineUpgrade
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.registry.HTTieredContents
import hiiragi283.ragium.api.text.HTItemTooltip
import hiiragi283.ragium.api.text.RagiumTranslation
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.component.RagiumToolMaterials
import hiiragi283.ragium.common.item.tool.HTIntrinsicEnchantedItem
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.tags.BlockTags
import net.minecraft.util.Unit
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.food.Foods
import net.minecraft.world.item.HoneycombItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.ToolMaterial
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.Tool
import net.minecraft.world.item.component.Weapon
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.ItemLike
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent
import net.neoforged.neoforge.transfer.access.ItemAccess
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler
import net.neoforged.neoforge.transfer.item.ItemResource

data object RagiumItems {
    @JvmField
    val REGISTER = HTDeferredItemRegister(RagiumAPI.MOD_ID)

    @JvmStatic
    fun register(eventBus: IEventBus) {
        REGISTER.addAlias("coal_coke_dust", "carbon_dust")
        REGISTER.addAlias("circuit_chip", "silicon_chip")
        REGISTER.addAlias("bio_machine_parts", "resource_machine_parts")
        REGISTER.addAlias("void_metal_ingot", "ingot/black_steel")
        REGISTER.addAlias("void_metal_nugget", "nugget/black_steel")
        REGISTER.addAlias("carbon_fiber", "synthetic_fiber")
        REGISTER.addAlias("cfrp_plate", "plastic_plate")
        REGISTER.addAlias("quartz_dust", "dust/silica")
        REGISTER.addAlias("amethyst_dust", "dust/silica")
        REGISTER.addAlias("blank_mold", "mold/blank")
        REGISTER.addAlias("ball_mold", "mold/ball")
        REGISTER.addAlias("block_mold", "mold/block")
        REGISTER.addAlias("plate_mold", "mold/plate")
        HTMachineType.entries.forEach { machineType: HTMachineType ->
            val name: String = machineType.materialName
            REGISTER.addAlias("${name}_machine_parts", "machine_parts/$name")
        }
        REGISTER.addAlias("sodium_hydroxide", "alkali_hydroxide")
        REGISTER.addAlias("soda_ash_dust", "alkali_carbonate")
        REGISTER.addAlias("mortar", "cement")
        REGISTER.addAlias("circuit_board", "circuit_board/blank")
        REGISTER.addAlias("electric_circuit", "circuit_board/advanced")
        REGISTER.addAlias("circuit_board/elite", "circuit_board/industrial")
        REGISTER.addAlias("circuit/elite", "circuit/industrial")
        REGISTER.addAlias("diamond_wafer", "silicon_wafer")
        REGISTER.addAlias("silicon_boule", "silicon_dust")
        REGISTER.addAlias("silicon_wafer", "silicon_dust")
        MATERIAL_ITEMS.forEach { (part: HTItemPart, material: RagiumMaterial, item: HTSimpleDeferredItem) ->
            val oldName: String = part.createOldName(material)
            val newName: String = item.id().path
            if (oldName != newName) {
                REGISTER.addAlias(oldName, newName)
            }
        }
        REGISTER.addAlias("basic_upgrade", "upgrade/basic")
        REGISTER.addAlias("advanced_upgrade", "upgrade/advanced")
        REGISTER.addAlias("elite_upgrade", "upgrade/elite")
        REGISTER.addAlias("ultimate_upgrade", "upgrade/ultimate")
        REGISTER.addAlias("bio_chaff", "biomass")
        REGISTER.addAlias("dust/niter", "dust/alkali_nitrate")
        REGISTER.addAlias("small_dust/niter", "small_dust/alkali_nitrate")
        REGISTER.addAlias("alkali_hydroxide", "small_dust/alkali_hydroxide")
        REGISTER.addAlias("alkali_carbonate", "small_dust/alkali_carbonate")
        REGISTER.addAlias("alkali_sulfate", "small_dust/alkali_sulfate")
        REGISTER.addAlias("dust/silica", "dust/quartz")
        REGISTER.addAlias("small_dust/silica", "small_dust/quartz")
        for (type: HTToolType in HTToolType.entries) {
            REGISTER.addAlias(type.createPath(RagiumMaterial.Alloy.SOOTY_IRON), type.createPath(RagiumMaterial.Alloy.STEEL))
        }

        eventBus.addListener(::registerCapabilities)
        eventBus.addListener(::modifyDefaultComponents)

        REGISTER.register(eventBus)
    }

    //    Ingredient    //

    @JvmField
    val MATERIAL_ITEMS: Table<HTItemPart, RagiumMaterial, HTSimpleDeferredItem> =
        buildSetMultiMap(sortedMapOf(RagiumMaterial.COMPARATOR), ::sortedSetOf) {
            // Fuel
            putAll(RagiumMaterial.Fuel.COAL, HTItemPart.DUST, HTItemPart.TINY)
            putAll(RagiumMaterial.Fuel.CHARCOAL, HTItemPart.DUST, HTItemPart.TINY)
            putAll(RagiumMaterial.Fuel.COAL_COKE, HTItemPart.TINY)
            putAll(RagiumMaterial.Fuel.PITCH_COKE, HTItemPart.TINY)
            // Gem
            putAll(RagiumMaterial.Gem.LAPIS, HTItemPart.DUST)
            putAll(RagiumMaterial.Gem.QUARTZ, HTItemPart.DUST)
            putAll(RagiumMaterial.Gem.AMETHYST, HTItemPart.DUST)
            putAll(RagiumMaterial.Gem.DIAMOND, HTItemPart.DUST, HTItemPart.GEAR)
            putAll(RagiumMaterial.Gem.EMERALD, HTItemPart.DUST, HTItemPart.GEAR)
            putAll(RagiumMaterial.Gem.ECHO, HTItemPart.DUST)
            putAll(RagiumMaterial.Gem.CINNABAR, HTItemPart.DUST, HTItemPart.GEM)
            putAll(RagiumMaterial.Gem.FLUORITE, HTItemPart.DUST, HTItemPart.GEM)
            putAll(RagiumMaterial.Gem.APATITE, HTItemPart.DUST, HTItemPart.GEM)
            // Metal
            for (metal: RagiumMaterial.Metal in RagiumMaterial.Metal.entries) {
                putAll(metal, HTItemPart.CRUSHED_ORE, HTItemPart.DUST, HTItemPart.INGOT, HTItemPart.NUGGET)
                if (metal.isVanilla) {
                    put(metal, HTItemPart.GEAR)
                    removeAll(metal, HTItemPart.INGOT, HTItemPart.NUGGET)
                }
            }
            remove(RagiumMaterial.Metal.RAGIUM, HTItemPart.CRUSHED_ORE)
            // Alloy
            for (alloy: RagiumMaterial.Alloy in RagiumMaterial.Alloy.entries) {
                putAll(alloy, HTItemPart.DUST, HTItemPart.BLEND, HTItemPart.GEAR, HTItemPart.INGOT, HTItemPart.NUGGET)
            }
            remove(RagiumMaterial.Alloy.NETHERITE, HTItemPart.INGOT)
            remove(RagiumMaterial.Alloy.CONSTANTAN, HTItemPart.GEAR)
            removeAll(RagiumMaterial.Alloy.SOOTY_IRON, HTItemPart.DUST, HTItemPart.BLEND, HTItemPart.GEAR)
            removeAll(RagiumMaterial.Alloy.BLACK_STEEL, HTItemPart.GEAR)
            // Other
            for (dustLike: RagiumMaterial.DustLike in RagiumMaterial.DustLike.entries) {
                if (dustLike is RagiumMaterial.Other && dustLike.hasExistingDust) {
                    put(dustLike, HTItemPart.SMALL_DUST)
                } else {
                    putAll(dustLike, HTItemPart.DUST)
                }
            }
            putAll(RagiumMaterial.Other.WOOD, HTItemPart.GEAR)

            // Raws
            setOf(
                RagiumMaterial.Fuel.COAL,
                RagiumMaterial.Gem.LAPIS,
                RagiumMaterial.Gem.QUARTZ,
                RagiumMaterial.Gem.DIAMOND,
                RagiumMaterial.Gem.EMERALD,
                RagiumMaterial.Other.REDSTONE,
            ).forEach { putAll(it, HTItemPart.CRUSHED_ORE, HTItemPart.RAW) }
            // Mining Drills
            setOf(
                RagiumMaterial.Metal.COPPER,
                RagiumMaterial.Metal.IRON,
                RagiumMaterial.Metal.GOLD,
                RagiumMaterial.Metal.RAGIUM,
                RagiumMaterial.Alloy.NETHERITE,
                RagiumMaterial.Alloy.INVAR,
                RagiumMaterial.Alloy.SOOTY_IRON,
                RagiumMaterial.Alloy.BLACK_STEEL,
            ).forEach { put(it, HTItemPart.MINING_DRILL) }

            // Small Dust
            for (material: RagiumMaterial in this.keys) {
                if (HTItemPart.DUST in get(material)) {
                    put(material, HTItemPart.SMALL_DUST)
                }
            }
        }.flatMapTable { (material: RagiumMaterial, parts: Collection<HTItemPart>) ->
            parts.map { part: HTItemPart ->
                Triple(
                    part,
                    material,
                    REGISTER.registerSimpleItem(part.createName(material)) { properties: Item.Properties ->
                        if (material == RagiumMaterial.Alloy.NETHERITE) {
                            properties.fireResistant()
                        }
                        properties
                    },
                )
            }
        }

    @JvmStatic
    fun getOrThrow(part: HTItemPart, material: RagiumMaterial): HTSimpleDeferredItem =
        MATERIAL_ITEMS[part, material] ?: error("Unregistered item: ${part.createName(material)}")

    // Mechanical
    @JvmField
    val BAMBOO_CHARCOAL: HTSimpleDeferredItem = REGISTER.registerSimpleItem("bamboo_charcoal")

    @JvmField
    val PARTICLE_BOARD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("particle_board")

    @JvmField
    val CEMENT: HTSimpleDeferredItem = REGISTER.registerSimpleItem("cement")

    @JvmField
    val REDSTONE_CIRCUIT_BOARD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("circuit_board/redstone")

    // val HEAVY_METAL_SCRAP: HTSimpleDeferredItem = REGISTER.registerSimpleItem("heavy_metal_scrap")

    // Heat
    @JvmField
    val COAL_COKE: HTSimpleDeferredItem = REGISTER.registerSimpleItem(RagiumMaterial.Fuel.COAL_COKE.materialName)

    @JvmField
    val TAR: HTSimpleDeferredItem = REGISTER.registerSimpleItem("tar")

    @JvmField
    val PITCH_COKE: HTSimpleDeferredItem = REGISTER.registerSimpleItem(RagiumMaterial.Fuel.PITCH_COKE.materialName)

    @JvmField
    val STICKY_BALL: HTSimpleDeferredItem = REGISTER.registerSimpleItem("sticky_ball")

    // Chemical
    @JvmField
    val SOAP: HTSimpleDeferredItem = REGISTER.registerSimpleItem("soap")

    @JvmField
    val PLASTIC_PLATE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("plastic_plate")

    @JvmField
    val SYNTHETIC_FEATHER: HTSimpleDeferredItem = REGISTER.registerSimpleItem("synthetic_feather")

    @JvmField
    val SYNTHETIC_LEATHER: HTSimpleDeferredItem = REGISTER.registerSimpleItem("synthetic_leather")

    @JvmField
    val SYNTHETIC_FIBER: HTSimpleDeferredItem = REGISTER.registerSimpleItem("synthetic_fiber")

    @JvmField
    val SYNTHETIC_RESIN_CLUMP: HTSimpleDeferredItem = REGISTER.registerSimpleItem("synthetic_resin_clump")

    // val ALCLAD_PLATE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("alclad_plate")

    // Resource
    @JvmField
    val FLOUR: HTSimpleDeferredItem = REGISTER.registerSimpleItem("flour")

    @JvmField
    val DOUGH: HTSimpleDeferredItem = REGISTER.registerSimpleItem("dough")

    @JvmField
    val BEESWAX: HTSimpleDeferredItem = REGISTER.registerItem("beeswax", ::HoneycombItem)

    @JvmField
    val BIOMASS: HTSimpleDeferredItem = REGISTER.registerSimpleItem("biomass")

    @JvmField
    val SPLASH_BOTTLE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("splash_bottle")

    @JvmField
    val LINGERING_BOTTLE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("lingering_bottle")

    @JvmField
    val YELLOW_CAKE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("yellow_cake")

    @JvmField
    val URANIUM_FUEL_PELLET: HTSimpleDeferredItem = REGISTER.registerSimpleItem("fuel_pellet/uranium")

    // ゲーム内時間で1週間もつと想定
    @JvmField
    val URANIUM_FUEL_ROD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("fuel_rod/uranium") { it.durability(20 * 60 * 20 * 7) }

    @JvmField
    val DEPLETED_URANIUM_FUEL_ROD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("fuel_rod/uranium/depleted")

    // Electronics
    @JvmField
    val CRUDE_SILICON: HTSimpleDeferredItem = REGISTER.registerSimpleItem("crude_silicon")

    @JvmField
    val BLANK_CIRCUIT_BOARD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("circuit_board/blank")

    @JvmField
    val CIRCUIT_BOARDS: HTTieredContents<HTSimpleDeferredItem> =
        HTTieredContents.NAMES.map { name: String -> REGISTER.registerSimpleItem("circuit_board/$name") }

    @JvmField
    val CIRCUITS: HTTieredContents<HTSimpleDeferredItem> =
        HTTieredContents.NAMES.map { name: String -> REGISTER.registerSimpleItem("circuit/$name") }

    @JvmField
    val PHOTOVOLTAIC_CELL: HTSimpleDeferredItem = REGISTER.registerSimpleItem("photovoltaic_cell")

    @JvmField
    val BLANK_MUSIC_DISC: HTSimpleDeferredItem = REGISTER.registerSimpleItem("blank_music_disc")

    // Arcane
    @JvmField
    val ELDRITCH_PEARL: HTSimpleDeferredItem = REGISTER.registerSimpleItem("eldritch_pearl") { it.rarity(Rarity.UNCOMMON) }

    @JvmField
    val ELDER_HEART: HTSimpleDeferredItem = REGISTER.registerSimpleItem("elder_heart") { it.rarity(Rarity.UNCOMMON) }

    @JvmField
    val WITHER_DOLL: HTSimpleDeferredItem = REGISTER.registerSimpleItem("wither_doll")

    @JvmField
    val WITHER_STAR: HTSimpleDeferredItem = REGISTER.registerSimpleItem("wither_star") { it.rarity(Rarity.UNCOMMON) }

    //    Parts    //

    @JvmField
    val MACHINE_PARTS: Map<HTMachineType, HTSimpleDeferredItem> = HTMachineType.entries.associateWith { machineType: HTMachineType ->
        REGISTER.registerSimpleItem("machine_parts/${machineType.materialName}")
    }

    @JvmStatic
    fun getParts(machineType: HTMachineType): HTSimpleDeferredItem = MACHINE_PARTS.getValue(machineType)

    // Mechanical
    @JvmField
    val BLANK_DIE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("press_die/blank")

    @JvmField
    val GEAR_DIE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("press_die/gear")

    @JvmField
    val PACKING_DIE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("press_die/packing")

    @JvmField
    val UNPACKING_DIE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("press_die/unpacking")

    @JvmField
    val PRESS_DIES: Set<HTSimpleDeferredItem> = setOf(BLANK_DIE, GEAR_DIE, PACKING_DIE, UNPACKING_DIE)

    @JvmField
    val HEATING_COIL: HTSimpleDeferredItem = REGISTER.registerSimpleItem("heating_coil")

    // Heat
    @JvmField
    val BLANK_MOLD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("mold/blank") { it.stacksTo(1) }

    @JvmField
    val BALL_MOLD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("mold/ball") { it.stacksTo(1) }

    @JvmField
    val BLOCK_MOLD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("mold/block") { it.stacksTo(1) }

    @JvmField
    val PLATE_MOLD: HTSimpleDeferredItem = REGISTER.registerSimpleItem("mold/plate") { it.stacksTo(1) }

    @JvmField
    val MOLDS: Set<HTSimpleDeferredItem> = setOf(BLANK_MOLD, BALL_MOLD, BLOCK_MOLD, PLATE_MOLD)

    // Chemical

    // Resource

    // Electronics
    @JvmField
    val MEMORY_DISC: HTSimpleDeferredItem = REGISTER.registerItem("memory_disc", ::HTMemoryDiscItem)

    @JvmField
    val AQUATIC_TICKET: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ticket/aquatic") { it.rarity(Rarity.RARE) }

    @JvmField
    val DRACONIC_TICKET: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ticket/draconic") { it.rarity(Rarity.RARE) }

    @JvmField
    val ENDER_TICKET: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ticket/ender") { it.rarity(Rarity.RARE) }

    @JvmField
    val NETHER_TICKET: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ticket/nether") { it.rarity(Rarity.RARE) }

    @JvmField
    val PALE_TICKET: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ticket/pale") { it.rarity(Rarity.RARE) }

    @JvmField
    val SCULK_TICKET: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ticket/sculk") { it.rarity(Rarity.RARE) }

    @JvmField
    val WITHER_TICKET: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ticket/wither") { it.rarity(Rarity.RARE) }

    // Arcane

    //    Foods    //

    @JvmField
    val MEAT_DUST: HTSimpleDeferredItem = REGISTER.registerSimpleItem("dust/meat")

    @JvmField
    val MEAT_INGOT: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ingot/meat") { it.food(Foods.BEEF) }

    @JvmField
    val COOKED_MEAT_INGOT: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ingot/cooked_meat") { it.food(Foods.COOKED_BEEF) }

    //    Tool    //

    @JvmStatic
    private fun registerTools(material: HTMaterialLike, toolMaterial: ToolMaterial): HTToolCollection<HTSimpleDeferredItem> =
        HTToolCollection { toolType: HTToolType ->
            REGISTER.registerItem(
                toolType.createPath(material),
                { prop: Item.Properties -> toolType.createItem(prop, toolMaterial, 6f, -3.1f, -2f, -1f) },
            )
        }

    @JvmField
    val STEEL_TOOLS: HTToolCollection<HTSimpleDeferredItem> = registerTools(RagiumMaterial.Alloy.STEEL, RagiumToolMaterials.STEEL)

    @JvmField
    val INVAR_TOOLS: HTToolCollection<HTSimpleDeferredItem> = registerTools(RagiumMaterial.Alloy.INVAR, RagiumToolMaterials.INVAR)

    @JvmField
    val BLACK_STEEL_TOOLS: HTToolCollection<HTSimpleDeferredItem> = registerTools(RagiumMaterial.Alloy.BLACK_STEEL, RagiumToolMaterials.BLACK_STEEL)

    @JvmField
    val TOOLS: Map<RagiumMaterial, HTToolCollection<HTSimpleDeferredItem>> = mapOf(
        RagiumMaterial.Alloy.STEEL to STEEL_TOOLS,
        RagiumMaterial.Alloy.INVAR to INVAR_TOOLS,
        RagiumMaterial.Alloy.BLACK_STEEL to BLACK_STEEL_TOOLS,
    )

    @JvmField
    val FORTUNE_PICKAXE: HTSimpleDeferredItem = REGISTER.registerItem(
        "fortune_pickaxe",
        { HTIntrinsicEnchantedItem(Enchantments.FORTUNE, it) },
        {
            it
                .durability(63)
                .delayedComponent(DataComponents.TOOL) { provider: HolderLookup.Provider ->
                    Tool(listOf(Tool.Rule.minesAndDrops(provider.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 12f)), 1f, 1, true)
                }
                .component(DataComponents.WEAPON, Weapon(2, 0f))
        },
    )

    @JvmField
    val SILKY_PICKAXE: HTSimpleDeferredItem = REGISTER.registerItem(
        "silky_pickaxe",
        { HTIntrinsicEnchantedItem(Enchantments.SILK_TOUCH, it) },
        {
            it
                .durability(63)
                .delayedComponent(DataComponents.TOOL) { provider: HolderLookup.Provider ->
                    Tool(listOf(Tool.Rule.minesAndDrops(provider.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 12f)), 1f, 1, true)
                }
                .component(DataComponents.WEAPON, Weapon(2, 0f))
        },
    )

    @JvmField
    val RAGIUM_SABER: HTSimpleDeferredItem = REGISTER.registerSimpleItem("ragium_saber") {
        it
            .attributes(
                ItemAttributeModifiers.builder()
                    .add(
                        Attributes.ATTACK_DAMAGE,
                        AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 19.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND,
                    ).add(
                        Attributes.ATTACK_SPEED,
                        AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 4.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND,
                    ).build(),
            )
            .enchantable(1109)
            .rarity(Rarity.EPIC)
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
            .delayedHolderComponent(DataComponents.DAMAGE_TYPE, DamageTypes.FELL_OUT_OF_WORLD)
    }

    @JvmField
    val POTATO_BATTERY: HTSimpleDeferredItem = REGISTER.registerItem("potato_battery", ::HTBatteryItem)

    @JvmField
    val RAGI_CRYSTAL: HTSimpleDeferredItem = REGISTER.registerItem("ragi_crystal", ::HTBatteryItem) { it.rarity(Rarity.EPIC) }

    //    Upgrades    //

    @JvmField
    val BASIC_UPGRADE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("upgrade/basic") {
        it.component(RagiumDataComponents.UPGRADE, HTMachineUpgrade(speed = 25, efficiency = 25, capacity = 25))
    }

    @JvmField
    val ADVANCED_UPGRADE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("upgrade/advanced") {
        it.component(RagiumDataComponents.UPGRADE, HTMachineUpgrade(speed = 50, efficiency = 50, capacity = 50))
    }

    @JvmField
    val ELITE_UPGRADE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("upgrade/elite") {
        it.component(RagiumDataComponents.UPGRADE, HTMachineUpgrade(speed = 75, efficiency = 75, capacity = 75))
    }

    @JvmField
    val ULTIMATE_UPGRADE: HTSimpleDeferredItem = REGISTER.registerSimpleItem("upgrade/ultimate") {
        it.component(RagiumDataComponents.UPGRADE, HTMachineUpgrade(speed = 100, efficiency = 100, capacity = 100))
    }

    //    Events    //

    @JvmStatic
    private fun registerCapabilities(event: RegisterCapabilitiesEvent) {
        // Energy
        event.registerItem(
            HTEnergyCapabilities.item,
            { _, access: ItemAccess ->
                val capacity: Int = RagiumConfig.SERVER.potatoBatteryCapacity.asInt
                object : ItemAccessEnergyHandler(access, RagiumDataComponents.ENERGY, capacity, 0, capacity) {
                    override fun getAmountFrom(accessResource: ItemResource): Int {
                        if (!accessResource.`is`(this.validItem)) {
                            return 0
                        }
                        return accessResource.getOrDefault(this.energyComponent, capacity)
                    }

                    override fun update(accessResource: ItemResource, newAmount: Int): ItemResource = when {
                        newAmount <= 0 -> ItemResource.of(Items.BAKED_POTATO, accessResource.componentsPatch)
                        newAmount == capacity -> accessResource.without(this.energyComponent)
                        else -> accessResource.with(this.energyComponent, newAmount)
                    }
                }
            },
            POTATO_BATTERY,
        )
        event.registerItem(
            HTEnergyCapabilities.item,
            { _, access: ItemAccess -> ItemAccessEnergyHandler(access, RagiumDataComponents.ENERGY, Int.MAX_VALUE) },
            RAGI_CRYSTAL,
        )
        // Fluid
        event.registerItem(
            HTFluidCapabilities.item,
            { _, access: ItemAccess -> HTPotionBucketItem.BucketHandler(access) },
            RagiumFluids.POTION.bucketHolder,
        )
    }

    @JvmStatic
    private fun modifyDefaultComponents(event: ModifyDefaultComponentsEvent) {
        fun <T : Any> set(item: ItemLike, type: DataComponentType<T>, value: T) {
            event.modify(item) { builder: DataComponentMap.Builder, _, _ -> builder.set(type, value) }
        }

        // Rarity
        sequenceOf(RagiumBlocks.MATERIAL_BLOCKS, MATERIAL_ITEMS)
            .flatMap { it.entries.map { (_, material: RagiumMaterial, item: ItemLike) -> material to item } }
            .forEach { (material, item) ->
                event.modify(item) { builder, _, _ ->
                    builder.set(
                        DataComponents.RARITY,
                        when (material) {
                            RagiumMaterial.Alloy.BLACK_STEEL -> Rarity.UNCOMMON
                            RagiumMaterial.Other.RAGINITE -> Rarity.RARE
                            RagiumMaterial.Metal.RAGIUM -> Rarity.EPIC
                            else -> null
                        },
                    )
                }
            }
        event.modify(RagiumBlocks.CREATIVE_BATTERY) { builder, _, _ ->
            builder.set(DataComponents.RARITY, Rarity.EPIC)
        }

        // Tooltip
        fun setTooltip(item: ItemLike, delegate: HTHasTranslationKey) {
            set(item, RagiumDataComponents.ITEM_TOOLTIP, HTItemTooltip.wrap(delegate))
        }

        setTooltip(getOrThrow(HTItemPart.DUST, RagiumMaterial.Chemical.SULFUR), RagiumTranslation.TOOLTIPS_SULFUR)
        setTooltip(getOrThrow(HTItemPart.GEM, RagiumMaterial.Gem.CINNABAR), RagiumTranslation.TOOLTIPS_CINNABAR)
        setTooltip(getOrThrow(HTItemPart.GEM, RagiumMaterial.Gem.APATITE), RagiumTranslation.TOOLTIPS_APATITE)
        setTooltip(getOrThrow(HTItemPart.DUST, RagiumMaterial.Chemical.CARBON), RagiumTranslation.TOOLTIPS_CARBON)
        setTooltip(getOrThrow(HTItemPart.GEM, RagiumMaterial.Gem.FLUORITE), RagiumTranslation.TOOLTIPS_FLUORITE)

        setTooltip(FORTUNE_PICKAXE, RagiumTranslation.TOOLTIPS_FORTUNE_PICKAXE)
        setTooltip(SILKY_PICKAXE, RagiumTranslation.TOOLTIPS_SILKY_PICKAXE)

        setOf(RagiumMaterial.Metal.ZINC, RagiumMaterial.Metal.PLATINUM, RagiumMaterial.Metal.LEAD)
            .map(MATERIAL_ITEMS::column)
            .flatMap { it.values }
            .forEach { setTooltip(it, RagiumTranslation.TOOLTIPS_INTEGRATION_CONTENT) }
        setOf(RagiumMaterial.Metal.NICKEL, RagiumMaterial.Metal.SILVER)
            .map { getOrThrow(HTItemPart.CRUSHED_ORE, it) }
            .forEach { setTooltip(it, RagiumTranslation.TOOLTIPS_INTEGRATION_CONTENT) }
    }
}
