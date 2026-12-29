package hiiragi283.ragium.common.blockentity

import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.transfer.holder.HTEnergyStorageHolder
import hiiragi283.lib.transfer.holder.HTResourceSlotHolder
import hiiragi283.lib.transfer.item.HTItemSlot
import hiiragi283.ragium.common.transfer.holder.HTBasicEnergyStorageHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTBasicItemSlotHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

/**
 * 搬入出の面を制御可能な[HTBlockEntity]の拡張クラスです。
 *
 * 参考 : [Mekanism - TileEntityConfigurableMachine](https://github.com/mekanism/Mekanism/blob/26.3/src/main/java/mekanism/common/tile/prefab/TileEntityConfigurableMachine.java)
 */
abstract class HTConfigurableBlockEntity(type: BlockEntityType<*>, worldPosition: BlockPos, blockState: BlockState) :
    HTBlockEntity(type, worldPosition, blockState) {
    //    Capability    //

    // Energy
    final override fun createEnergyStorage(listener: Runnable): HTEnergyStorageHolder? {
        val builder: HTBasicEnergyStorageHolder.Builder = HTBasicEnergyStorageHolder.builder(this::getEnergySlotInfo)
        createEnergyStorage(builder, listener)
        return builder.build()
    }

    protected open fun createEnergyStorage(builder: HTBasicEnergyStorageHolder.Builder, listener: Runnable) {}

    protected open fun getEnergySlotInfo(side: Direction): HTSlotInfo = HTSlotInfo.BOTH

    // Fluid
    final override fun createFluidHandler(listener: Runnable): HTResourceSlotHolder<HTFluidTank>? {
        val builder: HTBasicFluidTankHolder.Builder = HTBasicFluidTankHolder.builder(this::getFluidSlotInfo)
        createFluidTanks(builder, listener)
        return builder.build()
    }

    protected open fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {}

    protected open fun getFluidSlotInfo(side: Direction): HTSlotInfo = HTSlotInfo.BOTH

    // Item
    final override fun createItemHandler(listener: Runnable): HTResourceSlotHolder<HTItemSlot>? {
        val builder: HTBasicItemSlotHolder.Builder = HTBasicItemSlotHolder.builder(this::getItemSlotInfo)
        createItemSlots(builder, listener)
        return builder.build()
    }

    protected open fun createItemSlots(builder: HTBasicItemSlotHolder.Builder, listener: Runnable) {}

    protected open fun getItemSlotInfo(side: Direction): HTSlotInfo = HTSlotInfo.BOTH
}
