package hiiragi283.lib.transfer.item

import hiiragi283.lib.transfer.HTResourceSlot
import hiiragi283.lib.transfer.HTResourceView
import hiiragi283.lib.transfer.HTTransferAccess
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.neoforged.neoforge.transfer.ResourceHandler
import net.neoforged.neoforge.transfer.item.ItemResource
import net.neoforged.neoforge.transfer.transaction.TransactionContext

//    ItemResource    //

/**
 * この[ItemStack][this]を[ItemResource]と個数に分解します。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
fun ItemStack.toResourcePair(): Pair<ItemResource, Int> = ItemResource.of(this) to this.count

/**
 * この[ItemStackTemplate][this]を[ItemResource]と個数に分解します。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
fun ItemStackTemplate?.toResourcePair(): Pair<ItemResource, Int> = ItemResource.of(this) to (this?.count ?: 0)

//    ResourceHandler    //

/**
 * [ItemResource]向けの[HTResourceView]のエイリアスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
typealias HTItemView = HTResourceView<ItemResource>

/**
 * この[HTItemView][this]から[ItemStack]を取得します。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
fun HTItemView.getItemStack(): ItemStack = this.resource.toStack(this.amount)

/**
 * [ItemResource]向けの[HTResourceSlot]のエイリアスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
typealias HTItemSlot = HTResourceSlot<ItemResource>

/**
 * この[HTItemSlot][this]にアイテムを搬入します。
 * @param stack 搬入するアイテムのスタック
 * @param transaction 現在のトランザクション
 * @return 搬入される量
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
fun HTItemSlot.insertStack(stack: ItemStack, transaction: TransactionContext, access: HTTransferAccess): Int {
    if (stack.isEmpty) return 0
    val (resource: ItemResource, amount: Int) = stack.toResourcePair()
    return this.insert(resource, amount, transaction, access)
}

/**
 * この[HTItemSlot][this]からアイテムを搬出します。
 * @param stack 搬出するアイテムのスタック
 * @param transaction 現在のトランザクション
 * @return 搬出される量
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
fun HTItemSlot.extractStack(stack: ItemStack, transaction: TransactionContext, access: HTTransferAccess): Int {
    if (stack.isEmpty) return 0
    val (resource: ItemResource, amount: Int) = stack.toResourcePair()
    return this.extract(resource, amount, transaction, access)
}

/**
 * [ItemResource]向けの[ResourceHandler]のエイリアスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
typealias ItemResourceHandler = ResourceHandler<ItemResource>
