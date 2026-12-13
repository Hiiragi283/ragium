package hiiragi283.ragium.common.blockentity.storage.battery

import hiiragi283.lib.transfer.energy.HTEnergyStorage
import hiiragi283.lib.transfer.energy.HTEnergyStorageUtil
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.blockentity.storage.HTBaseStorageBlockEntity
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

abstract class HTBaseBatteryBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTBaseStorageBlockEntity(type, pos, state) {
    abstract val storage: HTEnergyStorage

    abstract override fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable)

    protected fun getBatteryCapacity(): Int = HTMachineUpgradeHelper.modifyCapacity(combinedUpgrade, RagiumConfig.SERVER.batteryCapacity)

    final override fun getComparatorOutput(state: BlockState, level: Level, pos: BlockPos): Int = HTEnergyStorageUtil.calculateRedstoneLevel(storage)

    //    Sync    //

    override fun writeReducedUpdateTag(output: ValueOutput) {
        super.writeReducedUpdateTag(output)
        storage.serialize(output)
    }

    override fun readUpdateTag(input: ValueInput) {
        super.readUpdateTag(input)
        storage.deserialize(input)
    }

    //    Ticking    //

    override fun getFilledLevel(): Float = storage.filledLevel
}
