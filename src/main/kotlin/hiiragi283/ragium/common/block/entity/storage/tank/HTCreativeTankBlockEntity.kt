package hiiragi283.ragium.common.block.entity.storage.tank

import hiiragi283.lib.HTConstants
import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.transfer.fluid.HTFluidTankUtil
import hiiragi283.lib.util.left
import hiiragi283.ragium.common.block.entity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.gui.widget.HTFluidWidget
import hiiragi283.ragium.common.transfer.holder.HTBasicFluidTankHolder
import hiiragi283.ragium.common.transfer.holder.HTSlotInfo
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.transaction.TransactionContext

class HTCreativeTankBlockEntity(pos: BlockPos, state: BlockState) :
    HTBaseTankBlockEntity(RagiumBlockEntityTypes.CREATIVE_TANK.get(), pos, state) {
    override lateinit var tank: CreativeFluidTank
        private set

    override fun createFluidTanks(builder: HTBasicFluidTankHolder.Builder, listener: Runnable) {
        tank = builder.addSlot(HTSlotInfo.OUTPUT, CreativeFluidTank())
    }

    override fun createTankWidget(x: Int, y: Int): HTFluidWidget = HTFluidWidget.Tank(
        tank,
        { stack: FluidStack -> this.tank.resource = FluidResource.of(stack) }.left(),
        x,
        y,
        HTBackgroundType.BOTH,
    )

    //    Sync    //

    override fun applyImplicitComponents(components: DataComponentGetter) {
        super.applyImplicitComponents(components)
        tank.resource = HTFluidTankUtil.getFluid(components).let(FluidResource::of)
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        HTFluidTankUtil.updateFluid(components, tank.resource.toStack(1))
    }

    //    CreativeFluidTank    //

    /**
     * @see net.neoforged.neoforge.transfer.InfiniteResourceHandler
     */
    class CreativeFluidTank : HTFluidTank {
        override fun isValid(resource: FluidResource): Boolean = resource == this.resource

        override fun insert(resource: FluidResource, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount)
            return when (resource) {
                this.resource -> amount
                else -> 0
            }
        }

        override fun extract(resource: FluidResource, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount)
            return when (resource) {
                this.resource -> amount
                else -> 0
            }
        }

        override var resource: FluidResource = FluidResource.EMPTY

        override val amount: Int
            get() = when (resource.isEmpty) {
                true -> 0
                false -> Int.MAX_VALUE
            }

        override fun getCapacity(resource: FluidResource): Int = when (resource.isEmpty) {
            true -> 0
            false -> Int.MAX_VALUE
        }

        override fun serialize(output: ValueOutput) {
            output.store(HTConstants.FLUID, FluidResource.OPTIONAL_CODEC, this.resource)
        }

        override fun deserialize(input: ValueInput) {
            input.read(HTConstants.FLUID, FluidResource.OPTIONAL_CODEC).ifPresent(this::resource::set)
        }
    }
}
