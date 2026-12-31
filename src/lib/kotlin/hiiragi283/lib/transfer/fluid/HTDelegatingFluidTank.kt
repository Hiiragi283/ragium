package hiiragi283.lib.transfer.fluid

import hiiragi283.lib.transfer.HTDelegatingResourceSlot
import net.neoforged.neoforge.transfer.fluid.FluidResource

/**
 * [FluidResource]向けの[HTDelegatingResourceSlot]の実装クラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
class HTDelegatingFluidTank(delegate: () -> HTFluidTank?) : HTDelegatingResourceSlot<FluidResource>(delegate) {
    override fun emptyResource(): FluidResource = FluidResource.EMPTY
}
