package hiiragi283.ragium.common.blockentity

import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.block.RagiumBlockStateProperties
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

abstract class HTBaseMachineBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    HTUpgradableBlockEntity(type, pos, state),
    HTBlockEntityWithMenu {
    protected fun getTankCapacity(): Int = HTMachineUpgradeHelper.modifyCapacity(combinedUpgrade, RagiumConfig.SERVER.machineTankCapacity)

    fun isActive(): Boolean = isActive(this.blockState)

    fun isActive(state: BlockState): Boolean = state.getValueOrElse(RagiumBlockStateProperties.IS_ACTIVE, false)

    override fun setupMenu(widgetHolder: HTWidgetHolder) {}

    //    Ticking    //

    final override fun onUpdateServer(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean {
        val lastActive: Boolean = isActive(state)
        val result: Boolean = onUpdateMachine(level, pos, state)
        // 以前の結果と異なる場合は更新する
        if (result != lastActive) {
            val newState: BlockState = when {
                state.hasProperty(RagiumBlockStateProperties.IS_ACTIVE) -> state.setValue(RagiumBlockStateProperties.IS_ACTIVE, result)
                else -> state
            }
            level.setBlockAndUpdate(pos, newState)
            setChanged()
        }
        return result
    }

    protected abstract fun onUpdateMachine(level: ServerLevel, pos: BlockPos, state: BlockState): Boolean
}
