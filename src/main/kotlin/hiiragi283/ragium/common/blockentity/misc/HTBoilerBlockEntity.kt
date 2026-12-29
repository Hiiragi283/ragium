package hiiragi283.ragium.common.blockentity.misc

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.fluid.HTVariableFluidTank
import hiiragi283.lib.transfer.item.HTBasicItemSlot
import hiiragi283.lib.transfer.useTransaction
import hiiragi283.ragium.common.blockentity.HTBaseMachineBlockEntity
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.blockentity.component.HTProgressBEComponent
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.gui.widget.HTFluidWidget
import hiiragi283.ragium.common.gui.widget.HTItemWidget
import hiiragi283.ragium.common.gui.widget.HTSolarWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.entity.FuelValues
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluids
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.Transaction

abstract class HTBoilerBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTBaseMachineBlockEntity(type, pos, state) {
    companion object {
        @JvmStatic
        protected val WATER_RESOURCE: FluidResource by lazy { FluidResource.of(Fluids.WATER) }

        @JvmStatic
        protected val STEAM_RESOURCE: FluidResource by lazy(RagiumFluids.STEAM::asResourceOrEmpty)
    }

    protected lateinit var waterTank: HTVariableFluidTank
        private set
    protected lateinit var steamTank: HTVariableFluidTank
        private set

    protected fun createTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
        waterTank = builder.addSlot(HTSlotInfo.INPUT, HTVariableFluidTank.input(::getTankCapacity, listener, filter = { it.`is`(Tags.Fluids.WATER) }))
        steamTank = builder.addSlot(HTSlotInfo.OUTPUT, HTVariableFluidTank.output(::getTankCapacity, listener))
    }

    override fun onUpdateMachine(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean = useTransaction { transaction: Transaction ->
        useTransaction(transaction) { sub: Transaction -> if (!isBurning(level, sub)) return false }

        val waterToConsume: Int = RagiumConfig.SERVER.generator.boilerWaterPerTick.get()
        val waterExtracted: Int = waterTank.extract(WATER_RESOURCE, waterToConsume, transaction, HTTransferAccess.INTERNAL)
        if (waterExtracted <= 0) {
            onWaterInsufficient(level)
            return false
        }

        val steamToGenerate: Int = RagiumConfig.SERVER.generator.boilerSteamRate.get() * waterExtracted
        val steamInserted: Int = steamTank.insert(STEAM_RESOURCE, steamToGenerate, transaction, HTTransferAccess.INTERNAL)
        if (steamInserted > 0) {
            transaction.commit()
            true
        } else {
            onWaterNotBoiled(level)
            false
        }
    }

    protected abstract fun isBurning(level: ServerLevel, transaction: Transaction): Boolean

    protected open fun onWaterInsufficient(level: ServerLevel) {}

    protected open fun onWaterNotBoiled(level: ServerLevel) {}

    //    Solid    //

    class Solid(pos: BlockPos, state: BlockState) : HTBoilerBlockEntity(RagiumBlockEntityTypes.SOLID_BOILER.get(), pos, state) {
        override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
            createTanks(builder, listener)
        }

        private lateinit var fuelSlot: HTBasicItemSlot

        override fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {
            fuelSlot = builder.addSlot(
                HTSlotInfo.INPUT,
                HTBasicItemSlot.input(
                    listener,
                    canInsert = { resource: ItemResource ->
                        val fuelValue: FuelValues = this.level?.fuelValues() ?: return@input false
                        resource.toStack().getBurnTime(null, fuelValue) > 0
                    },
                ),
            )
        }

        override fun setupMenu(widgetHolder: HTWidgetHolder) {
            // progress
            progressComponent.addProgressBar(widgetHolder)
            // inputs
            widgetHolder += HTItemWidget.Container(
                fuelSlot,
                HTSlotHelper.getSlotPosX(2.5),
                HTSlotHelper.getSlotPosY(0.5),
                HTBackgroundType.INPUT,
            )
            widgetHolder.track(fuelSlot)
            widgetHolder += HTFluidWidget.Tank(
                waterTank,
                HTSlotHelper.getSlotPosX(1),
                HTSlotHelper.getSlotPosY(0),
                HTBackgroundType.INPUT,
            )
            widgetHolder.track(waterTank)
            // output
            widgetHolder += HTFluidWidget.Tank(
                steamTank,
                HTSlotHelper.getSlotPosX(6),
                HTSlotHelper.getSlotPosY(0),
                HTBackgroundType.OUTPUT,
            )
            widgetHolder.track(steamTank)
        }

        // Boiler
        private lateinit var progressComponent: HTProgressBEComponent

        override fun collectComponent(collector: Collector) {
            super.collectComponent(collector)
            progressComponent = collector.collect(HTProgressBEComponent())
        }

        override fun isBurning(level: ServerLevel, transaction: Transaction): Boolean {
            if (progressComponent.progress <= 0) {
                val burnTime: Int = fuelSlot.resource.toStack(1).getBurnTime(null, level.fuelValues())
                if (burnTime <= 0) return false
                val extracted: Int = fuelSlot.extractSelf(1, transaction, HTTransferAccess.INTERNAL)
                if (extracted == 1) {
                    progressComponent.maxProgress = burnTime
                    progressComponent.progress = progressComponent.maxProgress
                    transaction.commit()
                } else {
                    return false
                }
            }
            if (progressComponent.maxProgress > 0) {
                progressComponent.progress--
                return true
            } else {
                return false
            }
        }
    }

    //    Solar    //

    class Solar(pos: BlockPos, state: BlockState) : HTBoilerBlockEntity(RagiumBlockEntityTypes.SOLAR_BOILER.get(), pos, state) {
        override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
            createTanks(builder, listener)
        }

        override fun setupMenu(widgetHolder: HTWidgetHolder) {
            // progress
            widgetHolder += HTSolarWidget(::getSunAngle, HTSlotHelper.getSlotPosX(4), HTSlotHelper.getSlotPosY(1))
            // inputs
            widgetHolder += HTFluidWidget.Tank(
                waterTank,
                HTSlotHelper.getSlotPosX(2),
                HTSlotHelper.getSlotPosY(0),
                HTBackgroundType.INPUT,
            )
            widgetHolder.track(waterTank)
            // output
            widgetHolder += HTFluidWidget.Tank(
                steamTank,
                HTSlotHelper.getSlotPosX(6),
                HTSlotHelper.getSlotPosY(0),
                HTBackgroundType.OUTPUT,
            )
            widgetHolder.track(steamTank)
        }

        override fun isBurning(level: ServerLevel, transaction: Transaction): Boolean = getSunAngle() > 0

        override fun getFluidSlotInfo(side: Direction): HTSlotInfo = when (side) {
            Direction.UP -> HTSlotInfo.NONE
            else -> HTSlotInfo.OUTPUT
        }
    }
}
