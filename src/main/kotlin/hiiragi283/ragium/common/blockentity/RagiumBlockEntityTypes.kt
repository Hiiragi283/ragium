package hiiragi283.ragium.common.blockentity

import hiiragi283.lib.HTConstants
import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.capability.HTItemCapabilities
import hiiragi283.lib.registry.HTDeferredBlock
import hiiragi283.lib.registry.HTDeferredBlockEntityType
import hiiragi283.lib.registry.HTDeferredBlockEntityTypeRegister
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.common.block.HTBasicEntityBlock
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.blockentity.generator.HTWaterMillBlockEntity
import hiiragi283.ragium.common.blockentity.generator.HTWindMillBlockEntity
import hiiragi283.ragium.common.blockentity.generator.dynamo.HTCombustionDynamoBlockEntity
import hiiragi283.ragium.common.blockentity.generator.dynamo.HTSteamDynamoBlockEntity
import hiiragi283.ragium.common.blockentity.misc.HTBoilerBlockEntity
import hiiragi283.ragium.common.blockentity.misc.HTCokeOvenBlockEntity
import hiiragi283.ragium.common.blockentity.misc.HTNuclearReactorBlockEntity
import hiiragi283.ragium.common.blockentity.misc.HTUpgradeStationBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTAlloySmelterBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTAssemblerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTAutoclaveBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTBreweryBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTChemicalBathBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTCompressorBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTCrusherBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTCuttingMachineBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTDryerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTElectrolyzerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTEnchanterBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTExtractorBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTFreezerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTItemChemicalReactorBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTMelterBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTMixerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTPlanterBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTPressMachineBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTPrinterBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTPulverizerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTPyrolyzerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTReconstructorBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTRefineryBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTResourceMinerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTResourcePumpBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTScannerBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTSiftingMachineBlockEntity
import hiiragi283.ragium.common.blockentity.processor.HTSmelterBlockEntity
import hiiragi283.ragium.common.blockentity.storage.battery.HTBatteryBlockEntity
import hiiragi283.ragium.common.blockentity.storage.battery.HTCreativeBatteryBlockEntity
import hiiragi283.ragium.common.blockentity.storage.tank.HTCreativeTankBlockEntity
import hiiragi283.ragium.common.blockentity.storage.tank.HTExperienceTankBlockEntity
import hiiragi283.ragium.common.blockentity.storage.tank.HTTankBlockEntity
import hiiragi283.ragium.common.blockentity.storage.tank.HTVoidTankBlockEntity
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent

data object RagiumBlockEntityTypes {
    @JvmField
    val REGISTER = HTDeferredBlockEntityTypeRegister(RagiumAPI.MOD_ID)

    @JvmStatic
    fun register(event: IEventBus) {
        REGISTER.addAlias("centrifuge", RagiumConstants.EXTRACTOR)
        REGISTER.addAlias("potion_tank", "tank")
        REGISTER.addAlias("engraver", RagiumConstants.RECONSTRUCTOR)
        REGISTER.addAlias("chemical_labo", RagiumConstants.CHEMICAL_REACTOR)

        event.addListener(::addSupportedBlocks)
        event.addListener(::registerCapabilities)

        REGISTER.register(event)
    }

    @JvmStatic
    private fun <BE : HTBlockEntity> registerTick(name: String, factory: BlockEntityType.BlockEntitySupplier<BE>): HTDeferredBlockEntityType<BE> =
        REGISTER.registerType(name, factory, HTBlockEntity::tickServer, HTBlockEntity::tickClient)

    //    Generator    //

    // Mechanical
    @JvmField
    val WATER_MILL: HTDeferredBlockEntityType<HTWaterMillBlockEntity> =
        registerTick(RagiumConstants.WATER_MILL, ::HTWaterMillBlockEntity)

    @JvmField
    val WIND_MILL: HTDeferredBlockEntityType<HTWindMillBlockEntity> =
        registerTick(RagiumConstants.WIND_MILL, ::HTWindMillBlockEntity)

    // Heat
    @JvmField
    val SOLID_BOILER: HTDeferredBlockEntityType<HTBoilerBlockEntity.Solid> =
        registerTick(RagiumConstants.SOLID_BOILER, HTBoilerBlockEntity::Solid)

    @JvmField
    val SOLAR_BOILER: HTDeferredBlockEntityType<HTBoilerBlockEntity.Solar> =
        registerTick(RagiumConstants.SOLAR_BOILER, HTBoilerBlockEntity::Solar)

    @JvmField
    val STEAM_DYNAMO: HTDeferredBlockEntityType<HTSteamDynamoBlockEntity> =
        registerTick(RagiumConstants.STEAM_DYNAMO, ::HTSteamDynamoBlockEntity)

    // Chemical
    @JvmField
    val COMBUSTION_DYNAMO: HTDeferredBlockEntityType<HTCombustionDynamoBlockEntity> =
        registerTick(RagiumConstants.COMBUSTION_DYNAMO, ::HTCombustionDynamoBlockEntity)

    // Resource
    @JvmField
    val NUCLEAR_REACTOR: HTDeferredBlockEntityType<HTNuclearReactorBlockEntity> =
        registerTick(RagiumConstants.NUCLEAR_REACTOR, ::HTNuclearReactorBlockEntity)

    // Electronics
    // Arcane

    //    Processor    //

    // Mechanical
    @JvmField
    val ASSEMBLER: HTDeferredBlockEntityType<HTAssemblerBlockEntity> =
        registerTick(RagiumConstants.ASSEMBLER, ::HTAssemblerBlockEntity)

    @JvmField
    val CRUSHER: HTDeferredBlockEntityType<HTCrusherBlockEntity> =
        registerTick(RagiumConstants.CRUSHER, ::HTCrusherBlockEntity)

    @JvmField
    val COMPRESSOR: HTDeferredBlockEntityType<HTCompressorBlockEntity> =
        registerTick(RagiumConstants.COMPRESSOR, ::HTCompressorBlockEntity)

    @JvmField
    val CUTTING_MACHINE: HTDeferredBlockEntityType<HTCuttingMachineBlockEntity> =
        registerTick(RagiumConstants.CUTTING_MACHINE, ::HTCuttingMachineBlockEntity)

    @JvmField
    val EXTRACTOR: HTDeferredBlockEntityType<HTExtractorBlockEntity> =
        registerTick(RagiumConstants.EXTRACTOR, ::HTExtractorBlockEntity)

    @JvmField
    val PRESS_MACHINE: HTDeferredBlockEntityType<HTPressMachineBlockEntity> =
        registerTick(RagiumConstants.PRESS_MACHINE, ::HTPressMachineBlockEntity)

    @JvmField
    val PULVERIZER: HTDeferredBlockEntityType<HTPulverizerBlockEntity> =
        registerTick(RagiumConstants.PULVERIZER, ::HTPulverizerBlockEntity)

    @JvmField
    val SIFTING_MACHINE: HTDeferredBlockEntityType<HTSiftingMachineBlockEntity> =
        registerTick(RagiumConstants.SIFTING_MACHINE, ::HTSiftingMachineBlockEntity)

    // Heat
    @JvmField
    val ALLOY_SMELTER: HTDeferredBlockEntityType<HTAlloySmelterBlockEntity> =
        registerTick(RagiumConstants.ALLOY_SMELTER, ::HTAlloySmelterBlockEntity)

    @JvmField
    val DRYER: HTDeferredBlockEntityType<HTDryerBlockEntity> =
        registerTick(RagiumConstants.DRYER, ::HTDryerBlockEntity)

    @JvmField
    val FREEZER: HTDeferredBlockEntityType<HTFreezerBlockEntity> =
        registerTick(RagiumConstants.FREEZER, ::HTFreezerBlockEntity)

    @JvmField
    val MELTER: HTDeferredBlockEntityType<HTMelterBlockEntity> =
        registerTick(RagiumConstants.MELTER, ::HTMelterBlockEntity)

    @JvmField
    val PYROLYZER: HTDeferredBlockEntityType<HTPyrolyzerBlockEntity> =
        registerTick(RagiumConstants.PYROLYZER, ::HTPyrolyzerBlockEntity)

    @JvmField
    val REFINERY: HTDeferredBlockEntityType<HTRefineryBlockEntity> =
        registerTick(RagiumConstants.REFINERY, ::HTRefineryBlockEntity)

    @JvmField
    val SMELTER: HTDeferredBlockEntityType<HTSmelterBlockEntity> =
        registerTick(RagiumConstants.SMELTER, ::HTSmelterBlockEntity)

    // Chemical
    @JvmField
    val AUTOCLAVE: HTDeferredBlockEntityType<HTAutoclaveBlockEntity> =
        registerTick(RagiumConstants.AUTOCLAVE, ::HTAutoclaveBlockEntity)

    @JvmField
    val CHEMICAL_BATH: HTDeferredBlockEntityType<HTChemicalBathBlockEntity> =
        registerTick(RagiumConstants.CHEMICAL_BATH, ::HTChemicalBathBlockEntity)

    @JvmField
    val CHEMICAL_REACTOR: HTDeferredBlockEntityType<HTItemChemicalReactorBlockEntity> =
        registerTick(RagiumConstants.CHEMICAL_REACTOR, ::HTItemChemicalReactorBlockEntity)

    @JvmField
    val MIXER: HTDeferredBlockEntityType<HTMixerBlockEntity> =
        registerTick(RagiumConstants.MIXER, ::HTMixerBlockEntity)

    // Resource
    @JvmField
    val BREWERY: HTDeferredBlockEntityType<HTBreweryBlockEntity> =
        registerTick(RagiumConstants.BREWERY, ::HTBreweryBlockEntity)

    @JvmField
    val PLANTER: HTDeferredBlockEntityType<HTPlanterBlockEntity> =
        registerTick(RagiumConstants.PLANTER, ::HTPlanterBlockEntity)

    @JvmField
    val RESOURCE_MINER: HTDeferredBlockEntityType<HTResourceMinerBlockEntity> =
        registerTick(RagiumConstants.RESOURCE_MINER, ::HTResourceMinerBlockEntity)

    @JvmField
    val RESOURCE_PUMP: HTDeferredBlockEntityType<HTResourcePumpBlockEntity> =
        registerTick(RagiumConstants.RESOURCE_PUMP, ::HTResourcePumpBlockEntity)

    // Electronics
    @JvmField
    val ELECTROLYZER: HTDeferredBlockEntityType<HTElectrolyzerBlockEntity> =
        registerTick(RagiumConstants.ELECTROLYZER, ::HTElectrolyzerBlockEntity)

    @JvmField
    val PRINTER: HTDeferredBlockEntityType<HTPrinterBlockEntity> =
        registerTick(RagiumConstants.PRINTER, ::HTPrinterBlockEntity)

    @JvmField
    val RECONSTRUCTOR: HTDeferredBlockEntityType<HTReconstructorBlockEntity> =
        registerTick(RagiumConstants.RECONSTRUCTOR, ::HTReconstructorBlockEntity)

    @JvmField
    val SCANNER: HTDeferredBlockEntityType<HTScannerBlockEntity> =
        registerTick(RagiumConstants.SCANNER, ::HTScannerBlockEntity)

    // Arcane
    @JvmField
    val ENCHANTER: HTDeferredBlockEntityType<HTEnchanterBlockEntity> =
        registerTick(RagiumConstants.ENCHANTER, ::HTEnchanterBlockEntity)

    //    Storage    //

    // Tank
    @JvmField
    val TANK: HTDeferredBlockEntityType<HTTankBlockEntity> =
        registerTick(HTConstants.TANK, ::HTTankBlockEntity)

    @JvmField
    val EXPERIENCE_TANK: HTDeferredBlockEntityType<HTExperienceTankBlockEntity> =
        registerTick("experience_tank", ::HTExperienceTankBlockEntity)

    @JvmField
    val VOID_TANK: HTDeferredBlockEntityType<HTVoidTankBlockEntity> =
        registerTick("void_tank", ::HTVoidTankBlockEntity)

    @JvmField
    val CREATIVE_TANK: HTDeferredBlockEntityType<HTCreativeTankBlockEntity> =
        registerTick("creative_tank", ::HTCreativeTankBlockEntity)

    // Battery
    @JvmField
    val ENERGY_PIPE: HTDeferredBlockEntityType<HTEnergyPipeBlockEntity> =
        REGISTER.registerType("energy_pipe", ::HTEnergyPipeBlockEntity)

    @JvmField
    val BATTERY: HTDeferredBlockEntityType<HTBatteryBlockEntity> =
        registerTick("battery", ::HTBatteryBlockEntity)

    @JvmField
    val CREATIVE_BATTERY: HTDeferredBlockEntityType<HTCreativeBatteryBlockEntity> =
        registerTick("creative_battery", ::HTCreativeBatteryBlockEntity)

    //    Misc    //

    @JvmField
    val COKE_OVEN: HTDeferredBlockEntityType<HTCokeOvenBlockEntity> =
        registerTick("coke_oven", ::HTCokeOvenBlockEntity)

    @JvmField
    val UPGRADE_STATION: HTDeferredBlockEntityType<HTUpgradeStationBlockEntity> =
        registerTick("upgrade_station", ::HTUpgradeStationBlockEntity)

    //    Events    //

    @JvmStatic
    private fun addSupportedBlocks(event: BlockEntityTypeAddBlocksEvent) {
        for (holder: HTDeferredBlock<*> in RagiumBlocks.REGISTER.asBlockSequence()) {
            val block: Block = holder.get()
            if (block is HTBasicEntityBlock) {
                event.modify(block.type.get(), block)
            }
        }
    }

    @JvmStatic
    private fun registerCapabilities(event: RegisterCapabilitiesEvent) {
        event.registerBlockEntity(HTEnergyCapabilities.block, ENERGY_PIPE.get(), HTEnergyPipeBlockEntity::getEnergyInput)

        fun <BE : HTBlockEntity> registerBlockEntity(type: BlockEntityType<BE>) {
            event.registerBlockEntity(HTEnergyCapabilities.block, type, HTBlockEntity::getEnergyHandler)
            event.registerBlockEntity(HTFluidCapabilities.block, type, HTBlockEntity::getFluidHandler)
            event.registerBlockEntity(HTItemCapabilities.block, type, HTBlockEntity::getItemHandler)
        }

        // Generator
        registerBlockEntity(WATER_MILL.get())
        registerBlockEntity(WIND_MILL.get())

        registerBlockEntity(SOLID_BOILER.get())
        registerBlockEntity(SOLAR_BOILER.get())
        registerBlockEntity(STEAM_DYNAMO.get())

        registerBlockEntity(COMBUSTION_DYNAMO.get())

        registerBlockEntity(NUCLEAR_REACTOR.get())

        // Processor
        registerBlockEntity(ASSEMBLER.get())
        registerBlockEntity(CRUSHER.get())
        registerBlockEntity(COMPRESSOR.get())
        registerBlockEntity(CUTTING_MACHINE.get())
        registerBlockEntity(EXTRACTOR.get())
        registerBlockEntity(PRESS_MACHINE.get())
        registerBlockEntity(PULVERIZER.get())
        registerBlockEntity(SIFTING_MACHINE.get())

        registerBlockEntity(ALLOY_SMELTER.get())
        registerBlockEntity(DRYER.get())
        registerBlockEntity(FREEZER.get())
        registerBlockEntity(MELTER.get())
        registerBlockEntity(PYROLYZER.get())
        registerBlockEntity(REFINERY.get())
        registerBlockEntity(SMELTER.get())

        registerBlockEntity(AUTOCLAVE.get())
        registerBlockEntity(CHEMICAL_BATH.get())
        registerBlockEntity(CHEMICAL_REACTOR.get())
        registerBlockEntity(MIXER.get())

        registerBlockEntity(BREWERY.get())
        registerBlockEntity(PLANTER.get())
        registerBlockEntity(RESOURCE_MINER.get())
        registerBlockEntity(RESOURCE_PUMP.get())

        registerBlockEntity(ELECTROLYZER.get())
        registerBlockEntity(PRINTER.get())
        registerBlockEntity(RECONSTRUCTOR.get())
        registerBlockEntity(SCANNER.get())

        registerBlockEntity(ENCHANTER.get())
        // Storage
        registerBlockEntity(TANK.get())
        registerBlockEntity(EXPERIENCE_TANK.get())
        registerBlockEntity(VOID_TANK.get())
        registerBlockEntity(CREATIVE_TANK.get())

        registerBlockEntity(BATTERY.get())
        registerBlockEntity(CREATIVE_BATTERY.get())
        // Misc
        registerBlockEntity(COKE_OVEN.get())
        registerBlockEntity(UPGRADE_STATION.get())
    }
}
