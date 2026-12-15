package hiiragi283.ragium.common.blockentity

import hiiragi283.ragium.common.transfer.energy.HTEnergyNetwork
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.energy.EnergyHandler
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal
import net.neoforged.neoforge.transfer.transaction.TransactionContext

class HTEnergyPipeBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(RagiumBlockEntityTypes.ENERGY_PIPE.get(), pos, state) {
    private val inputBudget = TransferBudget()
    private val outputBudgets: Array<TransferBudget?> = arrayOfNulls(Direction.entries.size)
    private val inputs: Map<Direction, EnergyHandler> = Direction.entries.associateWith(::Inlet)

    fun getEnergyInput(side: Direction?): EnergyHandler? = if (level is ServerLevel && !isRemoved) inputs[side] else null

    internal fun outputTo(side: Direction, handler: EnergyHandler, amount: Int, transaction: TransactionContext): Int {
        val tick: Long = (level as? ServerLevel)?.gameTime ?: return 0
        val outputBudget: TransferBudget = outputBudgets[side.ordinal] ?: TransferBudget().also { outputBudgets[side.ordinal] = it }
        val limit: Int = minOf(amount, outputBudget.remaining(tick))
        if (limit == 0 || isRemoved) return 0
        val moved: Int = handler.insert(limit, transaction)
        if (moved > 0) outputBudget.consume(tick, moved, transaction)
        return moved
    }

    override fun onLoad() {
        super.onLoad()
        val serverLevel: ServerLevel = level as? ServerLevel ?: return
        serverLevel.scheduleTick(blockPos, blockState.block, 1)
    }

    override fun setRemoved() {
        (level as? ServerLevel)?.let { HTEnergyNetwork.onPipeChanged(it, blockPos) }
        super.setRemoved()
    }

    private inner class Inlet(private val side: Direction) : EnergyHandler {
        override fun getAmountAsLong(): Long = 0

        override fun getCapacityAsLong(): Long = RagiumConfig.SERVER.energyPipeRate.get().toLong()

        override fun insert(amount: Int, transaction: TransactionContext): Int {
            TransferPreconditions.checkNonNegative(amount)
            val serverLevel: ServerLevel = level as? ServerLevel ?: return 0
            if (amount == 0 || isRemoved) return 0

            val tick: Long = serverLevel.gameTime
            val limit: Int = minOf(amount, inputBudget.remaining(tick))
            if (limit == 0) return 0
            val moved: Int = HTEnergyNetwork[serverLevel].forward(blockPos, side, limit, transaction)
            if (moved > 0) inputBudget.consume(tick, moved, transaction)
            return moved
        }

        override fun extract(amount: Int, transaction: TransactionContext): Int {
            TransferPreconditions.checkNonNegative(amount)
            return 0
        }
    }

    private data class Usage(val tick: Long, val amount: Int)

    private class TransferBudget : SnapshotJournal<Usage>() {
        private var usage = Usage(Long.MIN_VALUE, 0)

        private fun usedAt(tick: Long): Int = if (usage.tick == tick) usage.amount else 0

        fun remaining(tick: Long): Int = (RagiumConfig.SERVER.energyPipeRate.get() - usedAt(tick)).coerceAtLeast(0)

        fun consume(tick: Long, amount: Int, transaction: TransactionContext) {
            updateSnapshots(transaction)
            usage = Usage(tick, usedAt(tick) + amount)
        }

        override fun createSnapshot(): Usage = usage

        override fun revertToSnapshot(snapshot: Usage) {
            usage = snapshot
        }
    }
}
