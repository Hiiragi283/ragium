package hiiragi283.lib.transfer.item

import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.transfer.HTResourceHandler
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
 * @author codex
 * @since 26.1.15
 */
class HTFluidItemSlot(
    private val tank: HTFluidTank,
    canExtract: BiPredicate<ItemResource, HTTransferAccess>,
    canInsert: BiPredicate<ItemResource, HTTransferAccess>,
    filter: Predicate<ItemResource>,
    listener: Runnable?,
) : HTBasicItemSlot(Item.ABSOLUTE_MAX_STACK_SIZE, canExtract, canInsert, filter, listener),
    HTContainerInItemSlot {
    companion object {
        @JvmStatic
        fun fill(tank: HTFluidTank, listener: Runnable?, filter: Predicate<ItemResource> = HTTransferPredicates.alwaysTrue()): HTFluidItemSlot =
            HTFluidItemSlot(
                tank,
                HTTransferPredicates.notExternal<ItemResource>().or { resource, _ -> !canFill(resource) },
                HTTransferPredicates.internalOnly<ItemResource>().or { resource, _ -> canFill(resource) },
                filter,
                listener,
            )

        @JvmStatic
        fun drain(tank: HTFluidTank, listener: Runnable?, filter: Predicate<ItemResource> = HTTransferPredicates.alwaysTrue()): HTFluidItemSlot =
            HTFluidItemSlot(
                tank,
                HTTransferPredicates.notExternal<ItemResource>().or { resource, _ -> !canDrain(tank, resource) },
                HTTransferPredicates.internalOnly<ItemResource>().or { resource, _ -> canDrain(tank, resource) },
                filter,
                listener,
            )

        @JvmStatic
        fun canFill(resource: ItemResource): Boolean {
            val handler: FluidResourceHandler = getHandlerForCheck(resource) ?: return false
            return useSafeTransaction { transaction: Transaction ->
                ResourceHandlerUtil.findExtractableResource(handler, HTTransferPredicates.alwaysTrue(), transaction) != null
            }
        }

        @JvmStatic
        fun canDrain(tank: HTFluidTank, resource: ItemResource): Boolean {
            val handler: FluidResourceHandler = getHandlerForCheck(resource) ?: return false
            if (tank.isEmpty) return !ResourceHandlerUtil.isFull(handler)
            return useSafeTransaction { transaction: Transaction -> handler.insert(tank.resource, tank.currentCapacity, transaction) > 0 }
        }

        @JvmStatic
        private fun getHandlerForCheck(resource: ItemResource): FluidResourceHandler? {
            if (resource.isEmpty) return null
            val slot: HTBasicItemSlot = create(listener = null)
            slot.setStack(resource.toStack())
            return HTFluidCapabilities.getCapability(slot.itemAccess)
        }
    }

    // NeoForge の移送ユーティリティからタンクを内部アクセスで操作する。
    private val fakeHandler: FluidResourceHandler = HTResourceHandler(listOf(tank))

    /**
     * スロット内のアイテムから液体を移動します
     */
    override fun fillContainerFromSlot(parent: TransactionContext?): Boolean {
        if (isEmpty) return false
        val handler: FluidResourceHandler = HTFluidCapabilities.getCapability(itemAccess) ?: return false

        return useTransaction(parent) { transaction: Transaction ->
            val moved: Boolean = ResourceHandlerUtil.moveFirst(
                handler,
                fakeHandler,
                { fluid: FluidResource -> tank.getNeeded(fluid) > 0 },
                Int.MAX_VALUE,
                transaction,
            ) != null
            if (moved) transaction.commit()
            moved
        }
    }

    /**
     * スロット内のアイテムに液体を移動します
     */
    override fun drainContainerToSlot(parent: TransactionContext?): Boolean {
        if (isEmpty || tank.isEmpty) return false
        val handler: FluidResourceHandler = HTFluidCapabilities.getCapability(itemAccess) ?: return false

        return ResourceHandlerUtil.move(fakeHandler, handler, HTTransferPredicates.alwaysTrue(), tank.amount, parent) > 0
    }
}
