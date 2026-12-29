package hiiragi283.ragium.common.blockentity.generator

import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.energy.HTVariableEnergyStorage
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.blockentity.HTElectricMachineBlockEntity
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.BlockCapabilityCache
import net.neoforged.neoforge.transfer.energy.EnergyHandler
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil
import net.neoforged.neoforge.transfer.transaction.TransactionContext

abstract class HTGeneratorBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTElectricMachineBlockEntity(type, pos, state) {
    // Energy
    final override fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable) {
        storage = builder.addStorage(
            HTSlotInfo.OUTPUT,
            HTVariableEnergyStorage.output({ HTMachineUpgradeHelper.modifyCapacity(combinedUpgrade, getConfig().capacity) }, listener),
        )
    }

    protected fun generateEnergy(transaction: TransactionContext, multiplier: Int = 1): Int =
        storage.insert(currentEnergyPerTick * multiplier, transaction, HTTransferAccess.INTERNAL)

    protected fun exportEnergy(level: ServerLevel, pos: BlockPos) {
        for ((direction: Direction, cache: BlockCapabilityCache<EnergyHandler, Direction?>) in updateEnergyCache(level, pos)) {
            val handler: EnergyHandler = cache.capability ?: continue
            EnergyHandlerUtil.move(
                getEnergyHandler(direction),
                handler,
                Int.MAX_VALUE,
                null,
            )
        }
    }

    override fun getEnergySlotInfo(side: Direction): HTSlotInfo = HTSlotInfo.OUTPUT
}
