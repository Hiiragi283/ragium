package hiiragi283.ragium.common.block.entity.storage.tank

import hiiragi283.lib.transfer.fluid.HTVoidingFluidTank
import hiiragi283.ragium.common.block.entity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState

class HTVoidTankBlockEntity(pos: BlockPos, state: BlockState) : HTBaseTankBlockEntity(RagiumBlockEntityTypes.VOID_TANK.get(), pos, state) {
    override lateinit var tank: HTVoidingFluidTank
        private set

    override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
        tank = builder.addSlot(HTSlotInfo.INPUT, HTVoidingFluidTank)
    }
}
