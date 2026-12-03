package hiiragi283.ragium.common.block.entity.storage

import hiiragi283.lib.transfer.item.HTContainerInItemSlot
import hiiragi283.lib.transfer.useTransaction
import hiiragi283.ragium.common.block.entity.HTBlockEntityWithMenu
import hiiragi283.ragium.common.block.entity.HTConfigurableBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.transfer.transaction.Transaction

abstract class HTBaseStorageBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    HTConfigurableBlockEntity(type, pos, state),
    HTBlockEntityWithMenu {
    abstract val fillSlot: HTContainerInItemSlot
    abstract val drainSlot: HTContainerInItemSlot

    override fun markDirtyComparator() {
        level?.updateNeighbourForOutputSignal(blockPos, blockState.block)
    }

    abstract override fun getComparatorOutput(state: BlockState, level: Level, pos: BlockPos): Int

    //    Ticking    //

    override fun onUpdateServer(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean = moveContentInSlots() || updateScale()

    // スロット内の内容物とバッテリーのストレージ間でエネルギーを移動する
    protected fun moveContentInSlots(): Boolean = useTransaction { transaction: Transaction ->
        val hasFilled: Boolean = fillSlot.fillContainerFromSlot(transaction)
        val hasDrained: Boolean = drainSlot.drainContainerToSlot(transaction)
        val moved: Boolean = hasDrained || hasFilled
        if (moved) transaction.commit()
        moved
    }

    private var oldScale: Float = 0f

    // 保持する量の変化があれば更新させる
    protected fun updateScale(): Boolean {
        val scale: Float = getFilledLevel()
        if (scale != this.oldScale) {
            this.oldScale = scale
            return true
        }
        return false
    }

    protected abstract fun getFilledLevel(): Float
}
