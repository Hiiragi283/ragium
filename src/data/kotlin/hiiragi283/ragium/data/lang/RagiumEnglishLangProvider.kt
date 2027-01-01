package hiiragi283.ragium.data.lang

import hiiragi283.lib.data.lang.HTLangProvider
import hiiragi283.lib.data.lang.HTLangTypes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.lib.text.HTCommonTranslation
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.api.text.RagiumTranslation
import hiiragi283.ragium.common.advancment.RagiumAdvancementKeys
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.effect.RagiumMobEffects
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumCreativeModeTabs
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.item.alchemy.RagiumPotions
import hiiragi283.ragium.integration.jade.HTMachineOwnerProvider
import hiiragi283.ragium.integration.jade.HTMachineUpgradeProvider
import net.minecraft.data.PackOutput

class RagiumEnglishLangProvider(output: PackOutput) :
    HTLangProvider(output, RagiumAPI.MOD_ID, HTLangTypes.EN_US),
    RagiumLangProvider {
    override fun addTranslations() {
        addPatternTranslations(this)

        // Advancement
        add(RagiumAdvancementKeys.ROOT, "Ragium", "Welcome to Ragium!")
        add(RagiumAdvancementKeys.UPGRADE_STATION, "Build Up", "Craft Upgrade Station")

        add(RagiumAdvancementKeys.SOOTY_IRON, "Like a Marble", "Craft Sooty Iron Ingot")
        add(RagiumAdvancementKeys.STEEL, "Invariable", "Craft Invar Ingot")
        add(RagiumAdvancementKeys.BLACK_STEEL, "Not like TFC...", "Craft Black Steel Ingot")

        add(RagiumAdvancementKeys.ASSEMBLER, "Gotcha!", "Craft Assembler")
        add(RagiumAdvancementKeys.CRUSHER, "Catastrom Crusher", "Craft Crusher")
        add(RagiumAdvancementKeys.PULVERIZER, "Pulverize!", "Craft Pulverizer")

        add(RagiumAdvancementKeys.SMELTER, "Electric Furnace", "Craft Smelter")
        add(RagiumAdvancementKeys.ALLOY_SMELTER, "Gotcha! Fire!", "Craft Alloy Smelter")

        add(RagiumAdvancementKeys.CHEMICAL_REACTOR, "Best Match!", "Craft Chemical Reactor")
        add(RagiumAdvancementKeys.PLASTIC, "Plas-Tic", "Acquire Molten Plastic")

        add(RagiumAdvancementKeys.BREWERY, "Industrial Brewery", "Craft Brewery")

        add(RagiumAdvancementKeys.SCANNER, "Scanning Charge!", "Craft Laser Scanner")
        add(RagiumAdvancementKeys.RECONSTRUCTOR, "Not like a Atomic...", "Craft Reconstructor")
        add(RagiumAdvancementKeys.ELDRITCH, "bEyoNd ThE woRld", "Acquire Eldritch Pearl")

        add(RagiumAdvancementKeys.ENCHANTER, "Selective Enchanting", "Craft Enchanter")

        add(RagiumAdvancementKeys.RAGINITE, "Like a Redstone", "Acquire Raginite Dust")
        add(RagiumAdvancementKeys.RAGIUM, "Ragium, Again", "Craft Ragium Ingot")
        add(RagiumAdvancementKeys.RAGIUM_SABER, "Almighty Saber", "Craft Ragium Saber")

        // Block
        add(RagiumBlocks.QUARTZ_GLASS, "Quartz Glass")
        add(RagiumBlocks.QUARTZ_GLASS_PANE, "Quartz Glass Pane")

        add(RagiumBlocks.WATER_MILL, "Water Mill")
        add(RagiumBlocks.WIND_MILL, "Wind Mill")
        add(RagiumBlocks.SOLID_BOILER, "Solid Fuel Boiler")
        add(RagiumBlocks.SOLAR_BOILER, "Solar Boiler")
        add(RagiumBlocks.STEAM_DYNAMO, "Steam Dynamo")
        add(RagiumBlocks.COMBUSTION_DYNAMO, "Combustion Dynamo")
        add(RagiumBlocks.NUCLEAR_REACTOR, "Nuclear Reactor")

        add(RagiumBlocks.ASSEMBLER, "Assembler")
        add(RagiumBlocks.CRUSHER, "Crusher")
        add(RagiumBlocks.COMPRESSOR, "Compressor")
        add(RagiumBlocks.CUTTING_MACHINE, "Cutting Machine")
        add(RagiumBlocks.EXTRACTOR, "Extractor")
        add(RagiumBlocks.PRESS_MACHINE, "Press Machine")
        add(RagiumBlocks.PULVERIZER, "Pulverizer")
        add(RagiumBlocks.SIFTING_MACHINE, "Sifting Machine")

        add(RagiumBlocks.ALLOY_SMELTER, "Alloy Smelter")
        add(RagiumBlocks.DRYER, "Dryer")
        add(RagiumBlocks.FREEZER, "Freezer")
        add(RagiumBlocks.MELTER, "Melter")
        add(RagiumBlocks.PYROLYZER, "Pyrolyzer")
        add(RagiumBlocks.REFINERY, "Refinery")
        add(RagiumBlocks.SMELTER, "Smelter")

        add(RagiumBlocks.AUTOCLAVE, "Autoclave")
        add(RagiumBlocks.CHEMICAL_BATH, "Chemical Bath")
        add(RagiumBlocks.CHEMICAL_REACTOR, "Chemical Reactor")
        add(RagiumBlocks.MIXER, "Mixer")

        add(RagiumBlocks.BREWERY, "Brewery")
        add(RagiumBlocks.PLANTER, "Planter")
        add(RagiumBlocks.RESOURCE_MINER, "Resource Miner")
        add(RagiumBlocks.RESOURCE_PUMP, "Resource Pump")

        add(RagiumBlocks.ELECTROLYZER, "Electrolyzer")
        add(RagiumBlocks.PRINTER, "Laser Printer")
        add(RagiumBlocks.RECONSTRUCTOR, "Reconstructor")
        add(RagiumBlocks.SCANNER, "Laser Scanner")

        add(RagiumBlocks.ENCHANTER, "Enchanter")

        add(RagiumBlocks.TANK, "Variable Tank")
        add(RagiumBlocks.EXPERIENCE_TANK, "Experience Tank")
        add(RagiumBlocks.VOID_TANK, "Void Tank")
        add(RagiumBlocks.CREATIVE_TANK, "Creative Tank")

        add(RagiumBlocks.ENERGY_PIPE, "Energy Pipe")
        add(RagiumBlocks.BATTERY, "Variable Battery")
        add(RagiumBlocks.CREATIVE_BATTERY, "Creative Battery")

        add(RagiumBlocks.UPGRADE_STATION, "Upgrade Station")

        // Creative Mode Tab
        addFromKey(RagiumCreativeModeTabs.COMMON, "Ragium - Common")
        addFromKey(RagiumCreativeModeTabs.FLUID, "Ragium - Fluid")
        addFromKey(RagiumCreativeModeTabs.POTION, "Ragium - Potion")

        // Damage Type
        add("death.attack.chemicalBurn", $$"%1$s was injured chemical burn")
        add("death.attack.chemicalBurn.player", $$"%1$s was injured chemical burn while fighting %2$s")

        // Fluid
        addFluid(RagiumFluids.EXPERIENCE, "Experience")
        // add(RagiumFluids.POTION.getFluidType().descriptionId, "Invalid Potion")
        add(RagiumFluids.POTION.bucketHolder, $$"%1$s Bucket")
        addFluid(RagiumFluids.HONEY, "Honey")
        addFluid(RagiumFluids.MUSHROOM_STEW, "Mushroom Stew")
        addFluid(RagiumFluids.MOLTEN_GLASS, "Molten Glass")

        // H
        addFluid(RagiumFluids.HYDROGEN, "Hydrogen")
        addFluid(RagiumFluids.STEAM, "Steam")
        // C
        addFluid(RagiumFluids.CARBON_DIOXIDE, "Carbon Dioxide")
        addFluid(RagiumFluids.CREOSOTE, "Creosote")
        addFluid(RagiumFluids.SYNTHETIC_GAS, "Synthetic Gas")
        addFluid(RagiumFluids.BLACK_LIQUOR, "Black Liquor")
        addFluid(RagiumFluids.PLANT_OIL, "Plant Oil")
        addFluid(RagiumFluids.ALCOHOL, "Alcohol")
        addFluid(RagiumFluids.ALDEHYDE, "Aldehyde")
        addFluid(RagiumFluids.AROMATIC_COMPOUND, "Aromatic Compound")
        addFluid(RagiumFluids.CRUDE_OIL, "Crude Oil")
        addFluid(RagiumFluids.SULFURIC_NAPHTHA, "Sulfuric Naphtha")
        addFluid(RagiumFluids.NAPHTHA, "Naphtha")
        addFluid(RagiumFluids.SULFURIC_FUEL, "Sulfuric Fuel")
        addFluid(RagiumFluids.FUEL, "Fuel")
        addFluid(RagiumFluids.MOLTEN_PLASTIC, "Molten Plastic")
        addFluid(RagiumFluids.GLUE, "Glue")
        // N
        addFluid(RagiumFluids.NITRIC_ACID, "Nitric Acid")
        addFluid(RagiumFluids.LIQUID_EXPLOSIVE, "Liquid Explosive")
        // O
        addFluid(RagiumFluids.OXYGEN, "Oxygen")
        // F
        addFluid(RagiumFluids.HYDROGEN_FLUORIDE, "Hydrogen Fluoride")
        addFluid(RagiumFluids.HYDROFLUORIC_ACID, "Hydrofluoric Acid")
        // Na
        addFluid(RagiumFluids.HYDROXIDE_SOLUTION, "Alkali Hydroxide Solution")
        addFluid(RagiumFluids.SULFATE_SOLUTION, "Alkali Sulfate Solution")
        // Al
        addFluid(RagiumFluids.ALUMINA_SOLUTION, "Alumina Solution")
        // P
        addFluid(RagiumFluids.PHOSPHORIC_ACID, "Phosphoric Acid")
        // S
        addFluid(RagiumFluids.HYDROGEN_SULFIDE, "Hydrogen Sulfide")
        addFluid(RagiumFluids.SULFUR_DIOXIDE, "Sulfur Dioxide")
        addFluid(RagiumFluids.SULFUR_TRIOXIDE, "Sulfur Trioxide")
        addFluid(RagiumFluids.SULFURIC_ACID, "Sulfuric Acid")
        // Cl
        addFluid(RagiumFluids.HYDROGEN_CHLORIDE, "Hydrogen Chloride")
        addFluid(RagiumFluids.HYDROCHLORIC_ACID, "Hydrochloric Acid")
        // Ca
        addFluid(RagiumFluids.LIMEWATER, "Limewater")
        // Cr
        addFluid(RagiumFluids.CHROMIUM_HYDROCHLORIC_SOLUTION, "Chromium Hydrochloric Solution")
        // Arcane
        addFluid(RagiumFluids.ELDRITCH_FLUX, "Eldritch Flux")

        // Item
        add(RagiumItems.BAMBOO_CHARCOAL, "Bamboo Charcoal")
        add(RagiumItems.PARTICLE_BOARD, "Particle Board")
        add(RagiumItems.CEMENT, "Cement")
        add(RagiumItems.REDSTONE_CIRCUIT_BOARD, "Redstone Circuit Board")
        add(RagiumItems.TAR, "Tar")
        add(RagiumItems.STICKY_BALL, "Sticky Ball")
        add(RagiumItems.SOAP, "Soap")
        add(RagiumItems.PLASTIC_PLATE, "Plastic Plate")
        add(RagiumItems.SYNTHETIC_FEATHER, "Synthetic Feather")
        add(RagiumItems.SYNTHETIC_LEATHER, "Synthetic Leather")
        add(RagiumItems.SYNTHETIC_FIBER, "Synthetic Fiber")
        add(RagiumItems.SYNTHETIC_RESIN_CLUMP, "Synthetic Resin Clump")
        // add(RagiumItems.ALCLAD_PLATE, "Alclad Plate")
        add(RagiumItems.FLOUR, "Flour")
        add(RagiumItems.DOUGH, "Dough")
        add(RagiumItems.BEESWAX, "Beeswax")
        add(RagiumItems.BIOMASS, "Biomass")
        add(RagiumItems.SPLASH_BOTTLE, "Splash Bottle")
        add(RagiumItems.LINGERING_BOTTLE, "Lingering Bottle")
        add(RagiumItems.YELLOW_CAKE, "Yellow Cake")
        add(RagiumItems.URANIUM_FUEL_PELLET, "Uranium Fuel Pellet")
        add(RagiumItems.URANIUM_FUEL_ROD, "Uranium Fuel Rod")
        add(RagiumItems.DEPLETED_URANIUM_FUEL_ROD, "Depleted Uranium Fuel Rod")
        add(RagiumItems.CRUDE_SILICON, "Crude Silicon")
        add(RagiumItems.BLANK_CIRCUIT_BOARD, "Empty Circuit Board")
        add(RagiumItems.PHOTOVOLTAIC_CELL, "Photovoltaic Cell")
        add(RagiumItems.BLANK_MUSIC_DISC, "Blank Music Disc")
        add(RagiumItems.ELDRITCH_PEARL, "Eldritch Pearl")
        add(RagiumItems.ELDER_HEART, "Elder Heart")
        add(RagiumItems.WITHER_DOLL, "Wither Doll")
        add(RagiumItems.WITHER_STAR, "Wither Star")

        add(RagiumItems.BLANK_DIE, "Blank Press Die")
        add(RagiumItems.GEAR_DIE, "Gear Press Die")
        add(RagiumItems.PACKING_DIE, "Packing Press Die")
        add(RagiumItems.UNPACKING_DIE, "Unpacking Press Die")
        add(RagiumItems.HEATING_COIL, "Heating Coil")
        add(RagiumItems.BLANK_MOLD, "Blank Mold")
        add(RagiumItems.BALL_MOLD, "Ball Mold")
        add(RagiumItems.BLOCK_MOLD, "Block Mold")
        add(RagiumItems.PLATE_MOLD, "Plate Mold")
        add(RagiumItems.MEMORY_DISC, "Memory Disc")
        add(RagiumItems.AQUATIC_TICKET, "Aquatic Ticket")
        add(RagiumItems.DRACONIC_TICKET, "Draconic Ticket")
        add(RagiumItems.ENDER_TICKET, "Ender Ticket")
        add(RagiumItems.NETHER_TICKET, "Nether Ticket")
        add(RagiumItems.PALE_TICKET, "Pale Ticket")
        add(RagiumItems.SCULK_TICKET, "Sculk Ticket")
        add(RagiumItems.WITHER_TICKET, "Wither Ticket")

        add(RagiumItems.MEAT_DUST, "Minced Meat")
        add(RagiumItems.MEAT_INGOT, "Meat Ingot")
        add(RagiumItems.COOKED_MEAT_INGOT, "Cooked Meat Ingot")

        add(RagiumItems.FORTUNE_PICKAXE, "Fortune Pickaxe")
        add(RagiumItems.SILKY_PICKAXE, "Silky Pickaxe")
        add(RagiumItems.RAGIUM_SABER, "Ragium Saber")
        add(RagiumItems.POTATO_BATTERY, "Potato Battery")
        add(RagiumItems.RAGI_CRYSTAL, "Ragi-Crystal")

        add(RagiumItems.BASIC_UPGRADE, "Basic Upgrade")
        add(RagiumItems.ADVANCED_UPGRADE, "Advanced Upgrade")
        add(RagiumItems.ELITE_UPGRADE, "Elite Upgrade")
        add(RagiumItems.ULTIMATE_UPGRADE, "Ultimate Upgrade")

        // Mob Effect
        add(RagiumMobEffects.FROSTBITE, "Frostbite")
        add(RagiumMobEffects.CHEMICAL_BURN, "Chemical Burn")

        // Potion
        addPotion(RagiumPotions.FROSTBITE, "Frostbite")
        addPotion(RagiumPotions.CHEMICAL_BURN, "Chemical Burn")

        addCustomPotion("nausea", "Nausea")
        addCustomPotion("blindness", "Blindness")
        addCustomPotion("hunger", "Hunger")
        addCustomPotion("wither", "Wither")
        addCustomPotion("darkness", "Darkness")
        addCustomPotion("golden_apple", "Golden Apple")
        addCustomPotion("enchanted_golden_apple", "Enchanted Golden Apple")

        // Tag - Common
        add(HTCommonTags.BlockItems.GLASS_BLOCKS_QUARTZ, "Quartz Glass Blocks")
        add(HTCommonTags.BlockItems.GLASS_PANES_QUARTZ, "Quartz Glass Panes")

        add(HTCommonTags.Items.COAL_COKE, "Coal Coke")
        add(HTCommonTags.Items.DOUGHS, "Doughs")
        add(HTCommonTags.Items.FOODS_DOUGH_WHEAT, "Wheat Doughs")
        add(HTCommonTags.Items.FLOUR, "Flour")
        add(HTCommonTags.Items.FLOURS, "Flours")
        add(HTCommonTags.Items.FLOURS_WHEAT, "Wheat Flours")
        add(HTCommonTags.Items.PAPER, "Paper")
        add(HTCommonTags.Items.PITCH_COKE, "Pitch Coke")
        add(HTCommonTags.Items.SALTS, "Salts")
        add(HTCommonTags.Items.SILICON, "Silicon")
        // Tag - Ragium
        add(RagiumTags.BlockItems.DECORATIONS_MACHINE, "Decorations (Machine)")
        add(RagiumTags.BlockItems.QUARTZ_BLOCKS, "Quartz Blocks")
        add(RagiumTags.BlockItems.STORAGES_CREATIVE, "Creative Storages")

        add(RagiumTags.Fluids.ALCOHOLS, "Alcohols")
        add(RagiumTags.Fluids.ALDEHYDES, "Aldehydes")
        add(RagiumTags.Fluids.ELDRITCH, "Eldritch")
        add(RagiumTags.Fluids.OIL_PETROLEUM, "Petroleum Oil")
        add(RagiumTags.Fluids.OIL_PLANT, "Plant Oil")

        add(RagiumTags.Items.COALS, "Coals")
        add(RagiumTags.Items.COKES, "Cokes")
        add(RagiumTags.Items.DOUGHS, "Doughs")
        add(RagiumTags.Items.FLOURS, "Flours")
        add(RagiumTags.Items.MOLDS, "Molds")
        add(RagiumTags.Items.PLASTICS, "Plastics")
        add(RagiumTags.Items.PRESS_DIES, "Press Dies")
        add(RagiumTags.Items.SHOW_ENERGY_TOOLTIPS, "Shows Energy Tooltips")
        add(RagiumTags.Items.SHOW_FLUID_TOOLTIPS, "Shows Fluid Tooltips")
        add(RagiumTags.Items.SMELTING_FLUXES, "Fluxes for Smelting")
        add(RagiumTags.Items.SOOTY_IRON_TOOL_MATERIALS, "Tool Materials for Sooty Iron")
        add(RagiumTags.Items.SUPPORT_UPGRADES, "Support Upgrades")
        add(RagiumTags.Items.WAXES, "Waxes")

        // Text - Lib
        add(HTCommonTranslation.ERROR, "Error")
        add(HTCommonTranslation.INFINITE, "Infinite")
        add(HTCommonTranslation.NONE, "None")
        add(HTCommonTranslation.EMPTY, "Empty")

        add(HTCommonTranslation.DOWN, "Down")
        add(HTCommonTranslation.UP, "Up")
        add(HTCommonTranslation.NORTH, "North")
        add(HTCommonTranslation.SOUTH, "South")
        add(HTCommonTranslation.WEST, "West")
        add(HTCommonTranslation.EAST, "East")

        add(HTCommonTranslation.INVALID_PACKET_S2C, $$"Invalid packet received from server side: %1$s")
        add(HTCommonTranslation.INVALID_PACKET_C2S, $$"Invalid packet received from client side: %1$s")

        add(HTCommonTranslation.PROGRESS, $$"Progress: %1$s %%")
        add(HTCommonTranslation.SECONDS, $$"%1$s sec (%2$s ticks)")

        add(HTCommonTranslation.BIOME, $$"Biome: %1$s")
        add(HTCommonTranslation.ENCHANTMENT_POWER, $$"Enchantment Power: %1$s")
        add(HTCommonTranslation.SOLAR_POWER, $$"Solar Level: %1$s")

        add(HTCommonTranslation.TOOLTIP_INTRINSIC_ENCHANTMENT, $$"Always has at least %1$s")
        add(HTCommonTranslation.TOOLTIP_SHOW_DESCRIPTION, "Press Shift to show description")
        add(HTCommonTranslation.TOOLTIP_SHOW_DETAILS, "Press Ctrl to show details")

        add(HTCommonTranslation.DATAPACK_WIP, "Enables work in progress contents")
        // Text - Ragium
        add(RagiumTranslation.RAGIUM, "Ragium")

        add(RagiumTranslation.CONFIG_ENERGY_CAPACITY, "Energy Capacity")
        add(RagiumTranslation.CONFIG_ENERGY_RATE, "Energy Rate")

        add(RagiumTranslation.RECIPE_CATEGORY_TANK_DRAINING, "Tank Draining")
        add(RagiumTranslation.RECIPE_CATEGORY_TANK_FILLING, "Tank Filling")

        add(RagiumTranslation.RECIPE_CATEGORY_ASSEMBLING, "Assembling")
        add(RagiumTranslation.RECIPE_CATEGORY_COMPRESSING, "Compressing")
        add(RagiumTranslation.RECIPE_CATEGORY_CRUSHING, "Crushing")
        add(RagiumTranslation.RECIPE_CATEGORY_CUTTING, "Cutting")
        add(RagiumTranslation.RECIPE_CATEGORY_EXTRACTING, "Extracting")
        add(RagiumTranslation.RECIPE_CATEGORY_PRESSING, "Pressing")
        add(RagiumTranslation.RECIPE_CATEGORY_SIFTING, "Sifting")

        add(RagiumTranslation.RECIPE_CATEGORY_ALLOYING, "Alloying")
        add(RagiumTranslation.RECIPE_CATEGORY_DRYING, "Drying")
        add(RagiumTranslation.RECIPE_CATEGORY_FREEZING, "Freezing")
        add(RagiumTranslation.RECIPE_CATEGORY_MELTING, "Melting")
        add(RagiumTranslation.RECIPE_CATEGORY_PYROLYZING, "Pyrolyzing")
        add(RagiumTranslation.RECIPE_CATEGORY_REFINING, "Refining")
        add(RagiumTranslation.RECIPE_CATEGORY_SMELTING, "Smelting")

        add(RagiumTranslation.RECIPE_CATEGORY_AUTOCLAVING, "Autoclaving")
        add(RagiumTranslation.RECIPE_CATEGORY_BATHING, "Chemical Bathing")
        add(RagiumTranslation.RECIPE_CATEGORY_MIXING, "Mixing")
        add(RagiumTranslation.RECIPE_CATEGORY_FLUID_REACTING, "Chemical Reacting - Fluid")
        add(RagiumTranslation.RECIPE_CATEGORY_ITEM_REACTING, "Chemical Reacting - Item")

        add(RagiumTranslation.RECIPE_CATEGORY_BREWING, "Brewing")
        add(RagiumTranslation.RECIPE_CATEGORY_PLANTING, "Planting")
        add(RagiumTranslation.RECIPE_CATEGORY_FLUID_MINING, "Resource Mining - Fluid")
        add(RagiumTranslation.RECIPE_CATEGORY_ITEM_MINING, "Resource Mining - Item")

        add(RagiumTranslation.RECIPE_CATEGORY_ELECTROLYZING, "Electrolyzing")
        add(RagiumTranslation.RECIPE_CATEGORY_PRINTING, "Laser Printing")
        add(RagiumTranslation.RECIPE_CATEGORY_RECONSTRUCTING, "Reconstructing")

        add(RagiumTranslation.RECIPE_CATEGORY_ENCHANTING, "Enchanting")

        add(RagiumTranslation.TOOLTIPS_SULFUR, "Dropped from Coal Ores")
        add(RagiumTranslation.TOOLTIPS_CINNABAR, "Dropped from Redstone Ores")
        add(RagiumTranslation.TOOLTIPS_APATITE, "Dropped from Lapis Lazuri Ores")
        add(RagiumTranslation.TOOLTIPS_CARBON, "Dropped from Diamond Ores")
        add(RagiumTranslation.TOOLTIPS_FLUORITE, "Dropped from Quartz Ores")
        add(RagiumTranslation.TOOLTIPS_FORTUNE_PICKAXE, "Fortune III always applied")
        add(RagiumTranslation.TOOLTIPS_SILKY_PICKAXE, "Silk Touch I always applied")

        add(RagiumTranslation.TOOLTIPS_FLUID_WIDGET, "Click while holding a fluid container to insert or extract fluids.")

        add(RagiumTranslation.TOOLTIPS_INTEGRATION_CONTENT, "This is content for mod integration")
        add(RagiumTranslation.TOOLTIPS_MEMORY_DISC_DATA, $$"Scanned Item: %1$s")
        add(RagiumTranslation.TOOLTIPS_UPGRADE_SPEED, $$"Speed: %1$s")
        add(RagiumTranslation.TOOLTIPS_UPGRADE_EFFICIENCY, $$"Energy Efficiency: %1$s")
        add(RagiumTranslation.TOOLTIPS_UPGRADE_CAPACITY, $$"Energy Capacity: %1$s")

        // Jade Config
        addJadeConfig(HTMachineOwnerProvider.ID, "機械の所有者")
        addJadeConfig(HTMachineUpgradeProvider.ID, "機械のアップグレード")
    }
}
