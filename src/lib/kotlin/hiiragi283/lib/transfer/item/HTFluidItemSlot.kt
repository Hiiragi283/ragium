package hiiragi283.lib.transfer.item

import hiiragi283.lib.HTConstants
import hiiragi283.lib.HTPhysicalSideHelper
import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.recipe.handler.cache.HTRecipeCacheHelper
import hiiragi283.lib.transfer.HTResourceHandler
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.HTTransferPredicates
import hiiragi283.lib.transfer.fluid.FluidResourceHandler
import hiiragi283.lib.transfer.fluid.HTFluidTank
import hiiragi283.lib.transfer.fluid.extractStack
import hiiragi283.lib.transfer.fluid.insertStack
import hiiragi283.lib.transfer.useSafeTransaction
import hiiragi283.lib.transfer.useTransaction
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.api.recipe.tank.HTTankDrainingRecipe
import hiiragi283.ragium.api.recipe.tank.HTTankFillingRecipe
import hiiragi283.ragium.api.recipe.tank.HTTankInteractingRecipe
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.neoforged.neoforge.fluids.FluidStack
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
sealed class HTFluidItemSlot<RECIPE : HTTankInteractingRecipe>(
    protected val tank: HTFluidTank,
    protected val cache: HTRecipeCacheHelper.TankInteraction<RECIPE>,
    canExtract: BiPredicate<ItemResource, HTTransferAccess>,
    canInsert: BiPredicate<ItemResource, HTTransferAccess>,
    filter: Predicate<ItemResource>,
    listener: Runnable?,
) : HTBasicItemSlot(1, canExtract, canInsert, filter, listener) {
    companion object {
        @JvmStatic
        private fun hasRecipe(cache: HTRecipeCacheHelper.TankInteraction<*>, resource: ItemResource): Boolean =
            cache.findFirstRecipe(resource, HTPhysicalSideHelper.createLookupContext()) != null

        @JvmStatic
        private fun getHandlerForCheck(resource: ItemResource): FluidResourceHandler? {
            if (resource.isEmpty) return null
            val slot: HTBasicItemSlot = create(listener = null)
            slot.setStack(resource.toStack())
            return HTFluidCapabilities.getCapability(slot.itemAccess)
        }
    }

    // NeoForge の移送ユーティリティからタンクを内部アクセスで操作する。
    protected val fakeHandler: FluidResourceHandler = HTResourceHandler(listOf(tank))

    override fun serialize(output: ValueOutput) {
        super.serialize(output)
        output.putChild(HTConstants.LAST_RECIPE, cache)
    }

    override fun deserialize(input: ValueInput) {
        super.deserialize(input)
        input.readChild(HTConstants.LAST_RECIPE, cache)
    }

    //    Fill    //

    /**
     * @author Hiriagi Tsubasa
     * @since 26.1.17
     */
    class Fill private constructor(
        tank: HTFluidTank,
        cache: HTRecipeCacheHelper.TankInteraction<HTTankFillingRecipe>,
        listener: Runnable?,
        filter: Predicate<ItemResource>,
    ) : HTFluidItemSlot<HTTankFillingRecipe>(
        tank,
        cache,
        HTTransferPredicates.notExternal<ItemResource>().or { resource, _ -> !canFill(cache, resource) },
        HTTransferPredicates.internalOnly<ItemResource>().or { resource, _ -> canFill(cache, resource) },
        filter,
        listener,
    ) {
        companion object {
            @JvmStatic
            private fun canFill(cache: HTRecipeCacheHelper.TankInteraction<*>, resource: ItemResource): Boolean {
                if (hasRecipe(cache, resource)) return true
                val handler: FluidResourceHandler = getHandlerForCheck(resource) ?: return false
                return useSafeTransaction { transaction: Transaction ->
                    ResourceHandlerUtil.findExtractableResource(handler, HTTransferPredicates.alwaysTrue(), transaction) != null
                }
            }
        }

        constructor(tank: HTFluidTank, listener: Runnable?, filter: Predicate<ItemResource> = HTTransferPredicates.alwaysTrue()) : this(
            tank,
            HTRecipeCacheHelper.TankInteraction(RagiumRecipeLookups.TANK_FILLING),
            listener,
            filter,
        )

        /**
         * スロット内のアイテムから液体を移動します
         */
        fun fillContainerFromSlot(parent: TransactionContext?): Boolean {
            if (isEmpty) return false
            // HTTankFillingRecipe に基づいて液体を処理する
            val container: ItemResource = this.resource
            for ((_, recipe: HTTankFillingRecipe) in cache.getAllRecipes(HTPhysicalSideHelper.createLookupContext())) {
                val result: HTTankFillingRecipe.FilledResult = recipe.fillContainerFromSlot(container)
                if (!result.isEmpty) {
                    val (fluid: FluidStack, remainder: ItemResource) = result
                    useTransaction(parent) { transaction: Transaction ->
                        val inserted: Int = this.tank.insertStack(fluid, transaction, HTTransferAccess.INTERNAL)
                        val exchanged: Int = when {
                            remainder.isEmpty -> this.extractSelf(1, transaction, HTTransferAccess.INTERNAL)
                            else -> itemAccess.exchange(remainder, 1, transaction)
                        }
                        if (inserted == fluid.amount() && exchanged == 1) {
                            transaction.commit()
                            return true
                        }
                    }
                }
            }
            // FluidResourceHandler に基づいて液体を移動する
            val handler: FluidResourceHandler = HTFluidCapabilities.getCapability(itemAccess) ?: return false

            return ResourceHandlerUtil.moveFirst(
                handler,
                fakeHandler,
                { fluid: FluidResource -> tank.getNeeded(fluid) > 0 },
                Int.MAX_VALUE,
                parent,
            ) != null
        }
    }

    //    Drain    //

    /**
     * @author Hiriagi Tsubasa
     * @since 26.1.17
     */
    class Drain private constructor(
        tank: HTFluidTank,
        cache: HTRecipeCacheHelper.TankInteraction<HTTankDrainingRecipe>,
        listener: Runnable?,
        filter: Predicate<ItemResource>,
    ) : HTFluidItemSlot<HTTankDrainingRecipe>(
        tank,
        cache,
        HTTransferPredicates.notExternal<ItemResource>().or { resource, _ -> !canDrain(tank, cache, resource) },
        HTTransferPredicates.internalOnly<ItemResource>().or { resource, _ -> canDrain(tank, cache, resource) },
        filter,
        listener,
    ) {
        companion object {
            @JvmStatic
            private fun canDrain(tank: HTFluidTank, cache: HTRecipeCacheHelper.TankInteraction<*>, resource: ItemResource): Boolean {
                if (hasRecipe(cache, resource)) return true
                val handler: FluidResourceHandler = getHandlerForCheck(resource) ?: return false
                if (tank.isEmpty) return !ResourceHandlerUtil.isFull(handler)
                return useSafeTransaction { transaction: Transaction -> handler.insert(tank.resource, tank.currentCapacity, transaction) > 0 }
            }
        }

        constructor(tank: HTFluidTank, listener: Runnable?, filter: Predicate<ItemResource> = HTTransferPredicates.alwaysTrue()) : this(
            tank,
            HTRecipeCacheHelper.TankInteraction(RagiumRecipeLookups.TANK_DRAINING),
            listener,
            filter,
        )

        /**
         * スロット内のアイテムに液体を移動します
         */
        fun drainContainerToSlot(parent: TransactionContext?): Boolean {
            if (isEmpty || tank.isEmpty) return false
            // HTTankDrainingRecipe に基づいて液体を処理する
            val container: ItemResource = this.resource
            for ((_, recipe: HTTankDrainingRecipe) in cache.getAllRecipes(HTPhysicalSideHelper.createLookupContext())) {
                val result: HTTankDrainingRecipe.DrainedResult = recipe.drainContainerToSlot(container, tank.resource, tank.amount)
                if (!result.isEmpty) {
                    val (filled: ItemResource, drained: FluidStack) = result
                    useTransaction(parent) { transaction: Transaction ->
                        val extracted: Int = this.tank.extractStack(drained, transaction, HTTransferAccess.INTERNAL)
                        val exchanged: Int = itemAccess.exchange(filled, 1, transaction)
                        if (extracted == drained.amount() && exchanged == 1) {
                            transaction.commit()
                            return true
                        }
                    }
                }
            }
            // FluidResourceHandler に基づいて液体を移動する
            val handler: FluidResourceHandler = HTFluidCapabilities.getCapability(itemAccess) ?: return false

            return ResourceHandlerUtil.move(fakeHandler, handler, HTTransferPredicates.alwaysTrue(), tank.amount, parent) > 0
        }
    }
}
