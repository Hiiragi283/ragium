package hiiragi283.ragium.common.blockentity.generator.dynamo

import hiiragi283.lib.transfer.useTransaction
import hiiragi283.ragium.common.block.HTDirectionalEntityBlock
import hiiragi283.ragium.common.blockentity.component.HTProgressBEComponent
import hiiragi283.ragium.common.blockentity.generator.HTGeneratorBlockEntity
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.transaction.Transaction
import net.neoforged.neoforge.transfer.transaction.TransactionContext

abstract class HTDynamoBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTGeneratorBlockEntity(type, pos, state) {
    override fun getFront(): Direction = blockState.getValue(HTDirectionalEntityBlock.FACING)

    override fun getEnergySlotInfo(side: Direction): HTSlotInfo = when (side) {
        getFront() -> HTSlotInfo.OUTPUT
        else -> HTSlotInfo.NONE
    }

    // Ticking
    protected lateinit var progressComponent: HTProgressBEComponent

    override fun collectComponent(collector: Collector) {
        super.collectComponent(collector)
        progressComponent = collector.collect(HTProgressBEComponent())
    }

    override fun onUpdateMachine(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean {
        // 周囲にエネルギーを自動搬出
        exportEnergy(level, pos)
        // 進捗が0の場合，燃焼時間を更新する
        if (progressComponent.progress <= 0) {
            useTransaction { transaction: Transaction ->
                val maxProgress: Int = getMaxProgress(level, pos, state, transaction)
                if (maxProgress > 0) {
                    progressComponent.maxProgress = maxProgress
                    progressComponent.progress = maxProgress
                    transaction.commit()
                }
            }
        }
        // 進捗が0より大きい場合，発電を試みる
        if (progressComponent.progress > 0 && progressComponent.maxProgress > 0) {
            useTransaction { transaction: Transaction ->
                val energyGenerated: Int = generateEnergy(level, pos, state, transaction)
                if (energyGenerated > 0) {
                    progressComponent.progress--
                    onEnergyGenerated(level, pos, state)
                    transaction.commit()
                    return true
                }
            }
        }
        return false
    }

    protected abstract fun getMaxProgress(level: ServerLevel, pos: BlockPos, state: BlockState, transaction: TransactionContext): Int

    protected open fun generateEnergy(level: ServerLevel, pos: BlockPos, state: BlockState, transaction: TransactionContext): Int =
        generateEnergy(transaction)

    protected open fun onEnergyGenerated(level: ServerLevel, pos: BlockPos, state: BlockState) {}
}
