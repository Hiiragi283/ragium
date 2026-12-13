package hiiragi283.ragium.common.blockentity.storage.tank

import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.transfer.HTResourceSlotUtil
import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.util.right
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.common.blockentity.storage.HTBaseStorageBlockEntity
import hiiragi283.ragium.common.gui.widget.HTFluidWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

abstract class HTBaseTankBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTBaseStorageBlockEntity(type, pos, state) {
    abstract val tank: HTFluidTank

    abstract override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable)

    protected fun getTankCapacity(): Int = HTMachineUpgradeHelper.modifyCapacity(combinedUpgrade, RagiumConfig.SERVER.tankCapacity)

    protected open fun createTankWidget(x: Int, y: Int): HTFluidWidget = HTFluidWidget.Tank(tank, tank.right(), x, y, HTBackgroundType.BOTH)

    final override fun getComparatorOutput(state: BlockState, level: Level, pos: BlockPos): Int = HTResourceSlotUtil.calculateRedstoneLevel(tank)

    //    Sync    //

    override fun writeReducedUpdateTag(output: ValueOutput) {
        super.writeReducedUpdateTag(output)
        tank.serialize(output)
    }

    override fun readUpdateTag(input: ValueInput) {
        super.readUpdateTag(input)
        tank.deserialize(input)
    }

    //    Ticking    //

    final override fun getFilledLevel(): Float = tank.currentFilledLevel
}
