package hiiragi283.lib.transfer.item

import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.HTTransferPredicates
import hiiragi283.lib.transfer.energy.HTEnergyHandler
import hiiragi283.lib.transfer.energy.HTEnergyStorage
import hiiragi283.lib.transfer.useSafeTransaction
import net.neoforged.neoforge.transfer.energy.EnergyHandler
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.Transaction
import net.neoforged.neoforge.transfer.transaction.TransactionContext
import java.util.function.BiPredicate
import java.util.function.Predicate

/**
 * 保持しているアイテムに対して充放電が可能な[HTBasicItemSlot]の拡張クラスです。
 *
 * 参照 : [Mekanism - EnergyInventorySlot](https://github.com/mekanism/Mekanism/blob/26.3/src/main/java/mekanism/common/inventory/slot/EnergyInventorySlot.java)
 * @author Hiiragi Tsubasa
 * @since 26.1.9
 */
class HTEnergyItemSlot(
    private val storage: HTEnergyStorage,
    canExtract: BiPredicate<ItemResource, HTTransferAccess>,
    canInsert: BiPredicate<ItemResource, HTTransferAccess>,
    filter: Predicate<ItemResource>,
    listener: Runnable?,
) : HTBasicItemSlot(1, canExtract, canInsert, filter, listener),
    HTContainerInItemSlot {
    companion object {
        /**
         * スロット内のアイテムに含まれるエネルギーを[storage]に移動する[HTEnergyItemSlot]を作成します。
         */
        @JvmStatic
        fun fill(
            storage: HTEnergyStorage,
            listener: Runnable?,
            filter: Predicate<ItemResource> = HTTransferPredicates.alwaysTrue(),
        ): HTEnergyItemSlot = HTEnergyItemSlot(
            storage,
            HTTransferPredicates.notExternal<ItemResource>().or { resource: ItemResource, _ -> !canFill(resource) },
            HTTransferPredicates.internalOnly<ItemResource>().or { resource: ItemResource, _ -> canFill(resource) },
            filter,
            listener,
        )

        /**
         * [storage]に含まれるエネルギーをスロット内のアイテムに移動する[HTEnergyItemSlot]を作成します。
         */
        @JvmStatic
        fun drain(
            storage: HTEnergyStorage,
            listener: Runnable?,
            filter: Predicate<ItemResource> = HTTransferPredicates.alwaysTrue(),
        ): HTEnergyItemSlot = HTEnergyItemSlot(
            storage,
            HTTransferPredicates.notExternal<ItemResource>().or { resource: ItemResource, _ -> !canDrain(storage, resource) },
            HTTransferPredicates.internalOnly<ItemResource>().or { resource: ItemResource, _ -> canDrain(storage, resource) },
            filter,
            listener,
        )

        /**
         * [storage]が保持するエネルギーを，[resource]が提供する[EnergyHandler]に移動できるか判定します。
         * @return 移動できる場合は`true`
         */
        @JvmStatic
        fun canDrain(storage: HTEnergyStorage, resource: ItemResource): Boolean {
            val handler: EnergyHandler = getHandlerForCheck(resource) ?: return false
            return canDrain(storage, handler)
        }

        /**
         * [storage]が保持するエネルギーを，[handler]に移動できるか判定します。
         * @return 移動できる場合は`true`
         */
        @JvmStatic
        private fun canDrain(storage: HTEnergyStorage, handler: EnergyHandler): Boolean = if (storage.amount == 0) {
            handler.amountAsLong < handler.capacityAsLong
        } else {
            useSafeTransaction { transaction: Transaction -> handler.insert(storage.capacity, transaction) > 0 }
        }

        /**
         * [resource]が提供する[EnergyHandler]が保持するエネルギーを移動できるか判定します。
         * @return 移動できる場合は`true`
         */
        @JvmStatic
        fun canFill(resource: ItemResource): Boolean {
            val handler: EnergyHandler = getHandlerForCheck(resource) ?: return false
            return useSafeTransaction { transaction: Transaction -> handler.extract(Int.MAX_VALUE, transaction) > 0 }
        }

        @JvmStatic
        private fun getHandlerForCheck(resource: ItemResource): EnergyHandler? {
            if (resource.isEmpty) return null
            val slot: HTBasicItemSlot = create(listener = null)
            slot.setStack(resource.toStack())
            return HTEnergyCapabilities.getCapability(slot.itemAccess)
        }
    }

    private val fakeHandler = HTEnergyHandler(storage)

    /**
     * スロット内のアイテムからエネルギーを移動します
     */
    override fun fillContainerFromSlot(parent: TransactionContext?): Boolean {
        if (isEmpty) return false
        val handler: EnergyHandler = HTEnergyCapabilities.getCapability(itemAccess) ?: return false

        return EnergyHandlerUtil.move(handler, fakeHandler, Int.MAX_VALUE, parent) > 0
    }

    /**
     * スロット内のアイテムにエネルギーを移動します
     */
    override fun drainContainerToSlot(parent: TransactionContext?): Boolean {
        if (this.isEmpty || this.storage.isEmpty) return false
        val handler: EnergyHandler = HTEnergyCapabilities.getCapability(itemAccess) ?: return false

        return EnergyHandlerUtil.move(fakeHandler, handler, storage.amount, parent) > 0
    }
}
