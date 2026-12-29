package hiiragi283.ragium.common.blockentity

import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.transfer.energy.HTEnergyStorageUtil
import hiiragi283.lib.transfer.energy.HTVariableEnergyStorage
import hiiragi283.ragium.api.machine.HTMachineUpgrade
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.blockentity.component.HTUpgradeBEComponent
import hiiragi283.ragium.common.gui.widget.HTEnergySlotWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.config.HTEnergyConfig
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.BlockCapabilityCache
import net.neoforged.neoforge.transfer.energy.EnergyHandler

abstract class HTElectricMachineBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    HTBaseMachineBlockEntity(type, pos, state) {
    // Energy
    protected lateinit var storage: HTVariableEnergyStorage

    abstract override fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable)

    fun addEnergySlot(widgetHolder: HTWidgetHolder, x: Int, y: Int) {
        widgetHolder += HTEnergySlotWidget(storage, x, y)
        widgetHolder.track(storage)
    }

    override fun applyImplicitComponents(components: DataComponentGetter) {
        super.applyImplicitComponents(components)
        HTEnergyStorageUtil.getEnergy(components).let(storage::setAmount)
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        HTEnergyStorageUtil.updateEnergy(components, storage.amount)
    }

    // Energy Config
    protected abstract fun getConfig(): HTEnergyConfig

    protected val baseEnergyPerTick: Int
        get() = getConfig().rate.asInt
    protected val currentEnergyPerTick: Int
        get() = HTMachineUpgradeHelper.modifySpeed(combinedUpgrade, this.baseEnergyPerTick)

    // Energy Cache
    protected var neighborEnergyCaches: Map<Direction, BlockCapabilityCache<EnergyHandler, Direction?>>? = null

    override fun setRemoved() {
        neighborEnergyCaches = null
        super.setRemoved()
    }

    protected fun updateEnergyCache(level: ServerLevel, pos: BlockPos): Map<Direction, BlockCapabilityCache<EnergyHandler, Direction?>> =
        neighborEnergyCaches ?: Direction.entries
            .associateWith { direction: Direction -> HTEnergyCapabilities.createCache(level, pos.relative(direction), direction.opposite) }
            .also { neighborEnergyCaches = it }

    // Upgrade
    private lateinit var upgradeComponent: HTUpgradeBEComponent

    override fun collectComponent(collector: Collector) {
        super.collectComponent(collector)
        upgradeComponent = collector.collect(HTUpgradeBEComponent())
    }

    val combinedUpgrade: HTMachineUpgrade get() = when {
        ::upgradeComponent.isInitialized -> upgradeComponent.combinedUpgrade
        else -> HTMachineUpgrade.EMPTY
    }

    override fun getTankCapacity(): Int = HTMachineUpgradeHelper.modifyCapacity(combinedUpgrade, RagiumConfig.SERVER.machineTankCapacity)
}
