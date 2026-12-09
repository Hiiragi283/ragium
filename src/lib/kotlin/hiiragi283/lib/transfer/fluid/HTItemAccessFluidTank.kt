package hiiragi283.lib.transfer.fluid

import com.google.common.primitives.Ints
import hiiragi283.lib.serialization.value.EmptyValueIOSerializable
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.HTTransferPredicates
import hiiragi283.lib.transfer.HTTransferValidators
import hiiragi283.ragium.api.data.RagiumDataComponents
import net.minecraft.world.item.Item
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.SimpleFluidContent
import net.neoforged.neoforge.transfer.TransferPreconditions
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
    private val capacityIn: Int,
    protected val canExtract: BiPredicate<FluidResource, HTTransferAccess>,
    protected val canInsert: BiPredicate<FluidResource, HTTransferAccess>,
    protected val filter: Predicate<FluidResource>,
) : HTFluidTank,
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

    protected open fun getResourceFrom(resource: ItemResource): Pair<FluidResource, Int> = when {
        !isValidItem(resource) -> FluidResource.EMPTY to 0
        else -> HTFluidTankUtil.getFluid(resource).toResourcePair()
    }

    protected open fun updateResource(resource: ItemResource, newResource: FluidResource, newAmount: Int): ItemResource? =
        updateResource(resource, newResource.toStack(newAmount))

    protected open fun updateResource(resource: ItemResource, newStack: FluidStack): ItemResource? = when {
        newStack.isEmpty -> resource.without(RagiumDataComponents.FLUID).let(::modifyEmptyContainer)
        else -> resource.with(RagiumDataComponents.FLUID, SimpleFluidContent.copyOf(newStack))
    }

    protected open fun modifyEmptyContainer(resource: ItemResource): ItemResource = resource

    override fun isValid(resource: FluidResource): Boolean = isValidItem(itemAccess.resource) && this.filter.test(resource)

    override fun insert(resource: FluidResource, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount)

        val accessAmount: Int = itemAccess.amount
        if (accessAmount == 0) return 0
        val amountPerItem: Int = amount / accessAmount

        val accessResource: ItemResource = itemAccess.resource
        val (currentResource: FluidResource, currentAmountPerItem: Int) = getResourceFrom(itemAccess.resource)

        if ((currentAmountPerItem == 0 || resource == currentResource) && isValidForInsert(resource, access)) {
            val insertedPerItem: Int = minOf(amountPerItem, getCapacity(resource) - currentAmountPerItem)

            if (insertedPerItem > 0) {
                val filledResource: ItemResource? = updateResource(accessResource, resource, insertedPerItem + currentAmountPerItem)

                if (filledResource == null) {
                    return insertedPerItem * itemAccess.extract(itemAccess.resource, accessAmount, transaction)
                } else if (!filledResource.isEmpty) {
                    return insertedPerItem * itemAccess.exchange(filledResource, accessAmount, transaction)
                }
            }
        }

        return 0
    }

    override fun extract(resource: FluidResource, amount: Int, transaction: TransactionContext, access: HTTransferAccess): Int {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount)

        val accessAmount: Int = itemAccess.amount
        if (accessAmount == 0) return 0

        val accessResource: ItemResource = itemAccess.resource
        val (currentResource: FluidResource, currentAmountPerItem: Int) = getResourceFrom(itemAccess.resource)

        if (resource == currentResource && canResourceExtract(resource, access)) {
            val extractedPerItem: Int = minOf(amount / accessAmount, currentAmountPerItem)
            if (extractedPerItem > 0) {
                val emptiedResource: ItemResource? = updateResource(accessResource, resource, currentAmountPerItem - extractedPerItem)

                if (emptiedResource == null) {
                    return extractedPerItem * itemAccess.extract(itemAccess.resource, accessAmount, transaction)
                } else if (!emptiedResource.isEmpty) {
                    return extractedPerItem * itemAccess.exchange(emptiedResource, accessAmount, transaction)
                }
            }
        }
        return 0
    }

    override val resource: FluidResource get() = getResourceFrom(itemAccess.resource).first
    override val amount: Int get() = getResourceFrom(itemAccess.resource).second

    override fun getCapacity(resource: FluidResource): Int {
        val resource: ItemResource = itemAccess.resource
        return when {
            !isValidItem(resource) -> 0
            else -> Ints.saturatedCast(itemAccess.amount * this.capacityIn.toLong())
        }
    }
}
