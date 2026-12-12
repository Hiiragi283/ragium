package hiiragi283.lib.transfer.fluid

import hiiragi283.lib.serialization.value.EmptyValueIOSerializable
import hiiragi283.lib.transfer.HTStackResourceHelper
import hiiragi283.lib.transfer.HTStackSlot
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.HTTransferPredicates
import hiiragi283.lib.transfer.HTTransferValidators
import hiiragi283.lib.transfer.access.exchangeWithEmpty
import hiiragi283.ragium.api.data.RagiumDataComponents
import net.minecraft.world.item.Item
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.SimpleFluidContent
import net.neoforged.neoforge.transfer.access.ItemAccess
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.TransactionContext
import java.util.function.BiPredicate
import java.util.function.Predicate

/**
 * 参照 [NeoForge - ItemAccessFluidHandler][net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler]
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
open class HTItemAccessFluidTank(
    val itemAccess: ItemAccess,
    private val capacity: Int,
    protected val canExtract: BiPredicate<FluidResource, HTTransferAccess>,
    protected val canInsert: BiPredicate<FluidResource, HTTransferAccess>,
    protected val filter: Predicate<FluidResource>,
) : HTStackSlot<FluidStack, FluidResource>,
    EmptyValueIOSerializable {
    companion object {
        @JvmStatic
        fun create(
            itemAccess: ItemAccess,
            capacity: Int,
            canExtract: BiPredicate<FluidResource, HTTransferAccess> = HTTransferPredicates.alwaysTrueBi(),
            canInsert: BiPredicate<FluidResource, HTTransferAccess> = HTTransferPredicates.alwaysTrueBi(),
            filter: Predicate<FluidResource> = HTTransferPredicates.alwaysTrue(),
        ): HTItemAccessFluidTank = HTItemAccessFluidTank(itemAccess, HTTransferValidators.validateCapacity(capacity), canExtract, canInsert, filter)

        @JvmStatic
        fun input(
            itemAccess: ItemAccess,
            capacity: Int,
            canInsert: Predicate<FluidResource> = HTTransferPredicates.alwaysTrue(),
            filter: Predicate<FluidResource> = canInsert,
        ): HTItemAccessFluidTank = create(
            itemAccess,
            capacity,
            HTTransferPredicates.notExternal(),
            { resource: FluidResource, _ -> canInsert.test(resource) },
            filter,
        )

        @JvmStatic
        fun output(itemAccess: ItemAccess, capacity: Int): HTItemAccessFluidTank =
            create(itemAccess, capacity, canInsert = HTTransferPredicates.internalOnly())
    }

    protected val validItem: Item = itemAccess.resource.item

    fun isValidItem(resource: ItemResource): Boolean = resource.`is`(validItem)

    protected fun updateResource(resource: ItemResource, newStack: FluidStack): ItemResource = when {
        newStack.isEmpty -> resource.without(RagiumDataComponents.FLUID).let(::modifyEmptyContainer)
        else -> resource.with(RagiumDataComponents.FLUID, SimpleFluidContent.copyOf(newStack))
    }

    protected open fun modifyEmptyContainer(resource: ItemResource): ItemResource = resource

    //    HTStackSlot    //

    override fun getHelper(): HTStackResourceHelper.Fluid = HTStackResourceHelper.Fluid

    override fun getStackCopy(): FluidStack {
        val accessResource: ItemResource = itemAccess.resource
        return when {
            !isValidItem(accessResource) -> FluidStack.EMPTY
            else -> HTFluidTankUtil.getFluid(accessResource)
        }
    }

    override fun setStack(stack: FluidStack, transaction: TransactionContext?) {
        if (!getHelper().isSame(getStackCopy(), stack)) {
            val newResource: ItemResource = updateResource(itemAccess.resource, stack)
            itemAccess.exchangeWithEmpty(newResource, 1, transaction)
        }
    }

    final override fun isValid(resource: FluidResource): Boolean = isValidItem(itemAccess.resource) && this.filter.test(resource)

    final override fun isValidForInsert(resource: FluidResource, access: HTTransferAccess): Boolean =
        super.isValidForInsert(resource, access) && this.canInsert.test(resource, access)

    final override fun canResourceExtract(resource: FluidResource, access: HTTransferAccess): Boolean =
        super.canResourceExtract(resource, access) && this.canExtract.test(resource, access)

    override fun getCapacity(resource: FluidResource): Int {
        val accessResource: ItemResource = itemAccess.resource
        return when {
            !isValidItem(accessResource) -> 0
            else -> this.capacity
        }
    }
}
