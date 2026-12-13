package hiiragi283.lib.transfer.energy

import hiiragi283.lib.serialization.value.EmptyValueIOSerializable
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.HTTransferPredicates
import hiiragi283.lib.transfer.HTTransferValidators
import hiiragi283.lib.transfer.access.exchangeWithEmpty
import hiiragi283.ragium.api.data.RagiumDataComponents
import net.minecraft.world.item.Item
import net.neoforged.neoforge.transfer.TransferPreconditions
import net.neoforged.neoforge.transfer.access.ItemAccess
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.TransactionContext
import java.util.function.Predicate

/**
 * [ItemAccess]に基づいた[HTEnergyStorage]の実装クラスです。
 *
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
open class HTItemAccessEnergyStorage(
    val itemAccess: ItemAccess,
    private val capacityIn: Int,
    protected val canExtract: Predicate<HTTransferAccess>,
    protected val canInsert: Predicate<HTTransferAccess>,
) : HTEnergyStorage.Mutable,
    EmptyValueIOSerializable {
    companion object {
        @JvmStatic
        fun input(itemAccess: ItemAccess, capacity: Int): HTItemAccessEnergyStorage =
            create(itemAccess, capacity, HTTransferAccess.NOT_EXTERNAL, HTTransferPredicates.alwaysTrue())

        @JvmStatic
        fun output(itemAccess: ItemAccess, capacity: Int): HTItemAccessEnergyStorage =
            create(itemAccess, capacity, HTTransferPredicates.alwaysTrue(), HTTransferAccess.INTERNAL_ONLY)

        @JvmStatic
        fun create(
            itemAccess: ItemAccess,
            capacity: Int,
            canExtract: Predicate<HTTransferAccess> = HTTransferPredicates.alwaysTrue(),
            canInsert: Predicate<HTTransferAccess> = HTTransferPredicates.alwaysTrue(),
        ): HTItemAccessEnergyStorage = HTItemAccessEnergyStorage(itemAccess, HTTransferValidators.validateCapacity(capacity), canExtract, canInsert)
    }

    protected val validItem: Item = itemAccess.resource.item

    fun isValidItem(resource: ItemResource): Boolean = resource.`is`(validItem)

    protected fun updateResource(resource: ItemResource, newAmount: Int): ItemResource = when {
        newAmount <= 0 -> resource.without(RagiumDataComponents.ENERGY).let(::modifyEmptyContainer)
        else -> resource.with(RagiumDataComponents.ENERGY, newAmount)
    }

    protected open fun modifyEmptyContainer(resource: ItemResource): ItemResource = resource

    //    HTEnergyStorage    //

    override fun setAmount(newAmount: Int, transaction: TransactionContext?) {
        TransferPreconditions.checkNonNegative(newAmount)
        if (newAmount != this.amount) {
            itemAccess.exchangeWithEmpty(updateResource(itemAccess.resource, newAmount), 1, transaction)
        }
    }

    final override fun canInsert(access: HTTransferAccess): Boolean = this.canInsert.test(access)

    final override fun canExtract(access: HTTransferAccess): Boolean = this.canExtract.test(access)

    final override val amount: Int get() {
        val accessResource: ItemResource = itemAccess.resource
        return when {
            !isValidItem(accessResource) -> 0
            else -> HTEnergyStorageUtil.getEnergy(accessResource)
        }
    }

    override val capacity: Int get() {
        val accessResource: ItemResource = itemAccess.resource
        return when {
            !isValidItem(accessResource) -> 0
            else -> this.capacityIn
        }
    }
}
