package hiiragi283.ragium.common.block.entity.storage

import hiiragi283.ragium.common.block.entity.HTBlockEntityWithMenu
import hiiragi283.ragium.common.block.entity.HTConfigurableBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

abstract class HTBaseStorageBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    HTConfigurableBlockEntity(type, pos, state),
    HTBlockEntityWithMenu {
    override fun markDirtyComparator() {
        level?.updateNeighbourForOutputSignal(blockPos, blockState.block)
    }

    abstract override fun getComparatorOutput(state: BlockState, level: Level, pos: BlockPos): Int

    //    Ticking    //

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
