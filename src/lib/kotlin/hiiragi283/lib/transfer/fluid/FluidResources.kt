package hiiragi283.lib.transfer.fluid

import hiiragi283.lib.transfer.HTResourceSlot
import hiiragi283.lib.transfer.HTResourceView
import hiiragi283.lib.transfer.HTTransferAccess
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.FluidStackTemplate
import net.neoforged.neoforge.transfer.ResourceHandler
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.transaction.TransactionContext

//    FluidResource    //

/**
 * この[FluidStack][this]を[FluidResource]と個数に分解します。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
fun FluidStack.toResourcePair(): Pair<FluidResource, Int> = FluidResource.of(this) to this.amount

/**
 * この[FluidStackTemplate][this]を[FluidResource]と個数に分解します。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
fun FluidStackTemplate?.toResourcePair(): Pair<FluidResource, Int> = FluidResource.of(this) to (this?.amount ?: 0)

//    ResourceHandler    //

/**
 * [FluidResource]向けの[HTResourceView]のエイリアスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
typealias HTFluidView = HTResourceView<FluidResource>

/**
 * この[HTFluidView][this]から[FluidStack]を取得します。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
fun HTFluidView.getFluidStack(): FluidStack = this.resource.toStack(this.amount)

/**
 * [FluidResource]向けの[HTResourceSlot]のエイリアスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
typealias HTFluidTank = HTResourceSlot<FluidResource>

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
fun HTFluidTank.insertStack(stack: FluidStack, transaction: TransactionContext, access: HTTransferAccess): Int {
    if (stack.isEmpty) return 0
    val (resource: FluidResource, amount: Int) = stack.toResourcePair()
    return this.insert(resource, amount, transaction, access)
}

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
fun HTFluidTank.extractStack(stack: FluidStack, transaction: TransactionContext, access: HTTransferAccess): Int {
    if (stack.isEmpty) return 0
    val (resource: FluidResource, amount: Int) = stack.toResourcePair()
    return this.extract(resource, amount, transaction, access)
}

/**
 * [FluidResource]向けの[ResourceHandler]のエイリアスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
typealias FluidResourceHandler = ResourceHandler<FluidResource>
