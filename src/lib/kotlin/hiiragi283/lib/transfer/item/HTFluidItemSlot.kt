package hiiragi283.lib.transfer.item

import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.HTTransferPredicates
import hiiragi283.lib.transfer.fluid.FluidResourceHandler
import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.transfer.useSafeTransaction
import hiiragi283.lib.transfer.useTransaction
import net.minecraft.world.item.Item
import net.neoforged.neoforge.transfer.ResourceHandlerUtil
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.Transaction
import net.neoforged.neoforge.transfer.transaction.TransactionContext
import java.util.function.BiPredicate
import java.util.function.Predicate

/**
 * 保持しているアイテムに対して液体の搬入出が可能な[HTBasicItemSlot]の拡張クラスです。
 *
 * 参照 : [Mekanism - FluidInventorySlot](https://github.com/mekanism/Mekanism/blob/26.3/src/main/java/mekanism/common/inventory/slot/FluidInventorySlot.java)
 * @author Hiiragi Tsubasa
 * @since 26.1.15
 */
class HTFluidItemSlot(
    private val tank: HTFluidTank,
    canExtract: BiPredicate<ItemResource, HTTransferAccess>,
    canInsert: BiPredicate<ItemResource, HTTransferAccess>,
    filter: Predicate<ItemResource>,
    listener: Runnable?,
) : HTBasicItemSlot(Item.ABSOLUTE_MAX_STACK_SIZE, canExtract, canInsert, filter, listener) {
    companion object {
        @JvmStatic
        fun fill(tank: HTFluidTank, listener: Runnable?, filter: Predicate<ItemResource> = HTTransferPredicates.alwaysTrue()): HTFluidItemSlot =
            HTFluidItemSlot(
                tank,
                HTTransferPredicates.notExternal<ItemResource>().or { resource: ItemResource, _ -> !canFill(resource) },
                HTTransferPredicates.internalOnly<ItemResource>().or { resource: ItemResource, _ -> canFill(resource) },
                filter,
                listener,
            )

        @JvmStatic
        fun drain(tank: HTFluidTank, listener: Runnable?, filter: Predicate<ItemResource> = HTTransferPredicates.alwaysTrue()): HTFluidItemSlot =
            HTFluidItemSlot(
                tank,
                HTTransferPredicates.notExternal<ItemResource>().or { resource: ItemResource, _ -> !canDrain(tank, resource) },
                HTTransferPredicates.internalOnly<ItemResource>().or { resource: ItemResource, _ -> canDrain(tank, resource) },
                filter,
                listener,
            )

        @JvmStatic
        fun canDrain(tank: HTFluidTank, resource: ItemResource): Boolean {
            val handler: FluidResourceHandler = resource.toStack().let(HTFluidCapabilities::getCapability) ?: return false
            return canDrain(tank, handler)
        }

        @JvmStatic
        private fun canDrain(tank: HTFluidTank, handler: FluidResourceHandler): Boolean = if (tank.isEmpty) {
            !ResourceHandlerUtil.isFull(handler)
        } else {
            useSafeTransaction { transaction: Transaction -> handler.insert(tank.resource, tank.currentCapacity, transaction) > 0 }
        }

        @JvmStatic
        fun canFill(resource: ItemResource): Boolean {
            val handler: FluidResourceHandler = resource.toStack().let(HTFluidCapabilities::getCapability) ?: return false
            return useSafeTransaction { transaction: Transaction ->
                ResourceHandlerUtil.extractFirst(handler, HTTransferPredicates.alwaysTrue(), Int.MAX_VALUE, transaction) != null
            }
        }
    }

    /**
     * スロット内のアイテムから液体を移動します
     */
    fun fillContainerFromSlot(parent: TransactionContext?): Boolean {
        if (this.isEmpty || this.tank.currentNeeded == 0) {
            return false
        }

        val handlerInItem: FluidResourceHandler = HTFluidCapabilities.getCapability(this.itemAccess) ?: return false
        val resourceInHandler: FluidResource =
            ResourceHandlerUtil.findExtractableResource(handlerInItem, HTTransferPredicates.alwaysTrue(), parent) ?: return false

        var maxExtract: Int
        useTransaction(parent) { transaction: Transaction ->
            maxExtract = this.tank.insert(resourceInHandler, this.tank.currentNeeded, transaction, HTTransferAccess.INTERNAL)
            if (maxExtract == 0) return false
        }
        useTransaction(parent) { transaction: Transaction ->
            val extracted: Int = handlerInItem.extract(resourceInHandler, maxExtract, transaction)
            if (extracted > 0 && this.tank.insert(resourceInHandler, extracted, transaction, HTTransferAccess.INTERNAL) == extracted) {
                transaction.commit()
                return true
            }
        }
        return false
    }

    /**
     * スロット内のアイテムに液体を移動します
     */
    fun drainContainerToSlot(parent: TransactionContext?): Boolean {
        if (this.isEmpty || this.tank.isEmpty) {
            return false
        }
        val handlerInItem: FluidResourceHandler = HTFluidCapabilities.getCapability(this.itemAccess) ?: return false
        val resourceInTank: FluidResource = this.tank.resource
        if (resourceInTank.isEmpty) return false

        val maxInsert: Int
        useTransaction(parent) { transaction: Transaction ->
            maxInsert = this.tank.extractSelf(this.tank.amount, transaction, HTTransferAccess.INTERNAL)
            if (maxInsert == 0) return false
        }
        useTransaction(parent) { transaction: Transaction ->
            val inserted: Int = handlerInItem.insert(resourceInTank, maxInsert, transaction)
            if (inserted > 0 && this.tank.extractSelf(inserted, transaction, HTTransferAccess.INTERNAL) == inserted) {
                transaction.commit()
                return true
            }
        }
        return false
    }
}
