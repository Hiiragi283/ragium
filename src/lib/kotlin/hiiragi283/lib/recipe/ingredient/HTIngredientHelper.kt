package hiiragi283.lib.recipe.ingredient

import com.mojang.serialization.DataResult
import hiiragi283.lib.registry.isAir
import hiiragi283.lib.registry.isEmpty
import hiiragi283.lib.util.dataResult
import hiiragi283.ragium.api.RagiumAPI
import net.minecraft.core.TypedInstance
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemInstance
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.level.material.Fluid
import net.neoforged.neoforge.fluids.FluidInstance
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.FluidStackTemplate
import net.neoforged.neoforge.fluids.FluidType
import net.neoforged.neoforge.transfer.fluid.FluidResource
import net.neoforged.neoforge.transfer.item.ItemResource
import kotlin.jvm.optionals.getOrDefault

/**
 * [TypedInstance]の変換を補助するクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object HTIngredientHelper {

    //    Fluid    //

    /**
     * [FluidInstance]を[FluidStack]に変換します。
     */
    @JvmName("unwrapFluid")
    @JvmStatic
    fun unwrap(instance: TypedInstance<Fluid>): FluidStack =
        unwrapData(instance).resultOrPartial(RagiumAPI.LOGGER::error).getOrDefault(FluidStack.EMPTY)

    /**
     * [FluidInstance]を[FluidStack]に変換します。
     * @since 26.1.17
     */
    @JvmName("unwrapDataFluid")
    @JvmStatic
    fun unwrapData(instance: TypedInstance<Fluid>): DataResult<FluidStack> = when (instance) {
        is FluidInstance -> when (instance) {
            is FluidStack -> instance.copy().dataResult()
            is FluidStackTemplate -> instance.create().dataResult()
            else -> DataResult.error({ "Unknown to unwrap fluid instance: $instance" }, FluidStack(instance.typeHolder(), instance.amount()))
        }

        is FluidResource -> instance.toStack(FluidType.BUCKET_VOLUME).dataResult()

        else -> DataResult.error({ "Unknown to unwrap fluid instance: $instance" }, FluidStack(instance.typeHolder(), FluidType.BUCKET_VOLUME))
    }

    /**
     * 液体の[TypedInstance]が空かどうか判定します。
     */
    @JvmName("isEmptyFluid")
    @JvmStatic
    fun isEmpty(instance: TypedInstance<Fluid>): Boolean = when (instance) {
        is FluidInstance -> when (instance) {
            is FluidStack -> instance.isEmpty
            is FluidStackTemplate -> false
            else -> instance.typeHolder().isEmpty || instance.amount() <= 0
        }

        is FluidResource -> instance.isEmpty

        else -> instance.typeHolder().isEmpty
    }

    /**
     * @since 26.1.13
     */
    @JvmName("isEmptyFluids")
    @JvmStatic
    fun isEmpty(instances: Iterable<FluidInstance>): Boolean = instances.none() || instances.all(::isEmpty)

    /**
     * @since 26.1.7
     */
    @JvmStatic
    fun copyWithAmount(instance: FluidInstance, newAmount: Int): FluidInstance =
        copyWithAmountData(instance, newAmount).resultOrPartial(RagiumAPI.LOGGER::error).getOrDefault(FluidStack.EMPTY)

    /**
     * @since 26.1.17
     */
    @JvmStatic
    fun copyWithAmountData(instance: FluidInstance, newAmount: Int): DataResult<FluidInstance> = when (instance) {
        is FluidStack -> instance.copyWithAmount(newAmount).dataResult()
        is FluidStackTemplate -> instance.withAmount(newAmount).dataResult()
        else -> DataResult.error({ "Unknown to copy fluid instance: $instance" }, FluidStackTemplate(instance.typeHolder(), newAmount))
    }

    /*/**
     * @since 26.1.11
     */
    @JvmName("matchFluids")
    @JvmStatic
    fun match(ingredients: Iterable<HTFluidIngredient>, inputs: Iterable<FluidInstance>): Boolean {
        if (ingredients.none()) return true
        val combined: List<FluidStack> = inputs
            .fold(mutableMapOf()) { map: MutableMap<FluidResource, Int>, instance: FluidInstance ->
                val resource: FluidResource = unwrap(instance).let(FluidResource::of)
                if (!resource.isEmpty) {
                    map.compute(resource) { _, old: Int? -> (old ?: 0) + instance.amount() }
                }
                map
            }.map { (resource: FluidResource, count: Int) -> resource.toStack(count) }
        if (combined.isEmpty()) return false
        ingredient@for (ingredient: HTFluidIngredient in ingredients) {
            for (stack: FluidStack in combined) {
                if (ingredient.test(stack)) {
                    stack.amount -= ingredient.getMatchingStack(stack).amount()
                    continue@ingredient
                }
            }
            return false
        }
        return true
    }

    /**
     * @since 26.1.11
     */
    @JvmName("getMatchingFluids")
    @JvmStatic
    fun getMatchingStacks(ingredients: Iterable<HTFluidIngredient>, inputs: Iterable<FluidInstance>): List<FluidInstance> {
        if (ingredients.none()) return listOf()
        val combined: List<FluidStack> = inputs
            .fold(mutableMapOf()) { map: MutableMap<FluidResource, Int>, instance: FluidInstance ->
                val resource: FluidResource = unwrap(instance).let(FluidResource::of)
                if (!resource.isEmpty) {
                    map.compute(resource) { _, old: Int? -> (old ?: 0) + instance.amount() }
                }
                map
            }.map { (resource: FluidResource, count: Int) -> resource.toStack(count) }
        if (combined.isEmpty()) return listOf()
        val results: MutableList<FluidInstance> = mutableListOf()
        ingredient@for (ingredient: HTFluidIngredient in ingredients) {
            for (stack: FluidStack in combined) {
                if (ingredient.test(stack)) {
                    val stackMatched: FluidInstance = ingredient.getMatchingStack(stack)
                    results += stackMatched
                    stack.amount -= stackMatched.amount()
                    continue@ingredient
                }
            }
            return listOf()
        }
        return results
    }*/

    //    Item    //

    /**
     * [ItemInstance]を[ItemStack]に変換します。
     */
    @JvmName("unwrapItem")
    @JvmStatic
    fun unwrap(instance: TypedInstance<Item>): ItemStack = unwrapData(instance).resultOrPartial(RagiumAPI.LOGGER::error).getOrDefault(ItemStack.EMPTY)

    /**
     * [ItemInstance]を[ItemStack]に変換します。
     * @since 26.1.17
     */
    @JvmName("unwrapDataItem")
    @JvmStatic
    fun unwrapData(instance: TypedInstance<Item>): DataResult<ItemStack> = when (instance) {
        is ItemInstance -> when (instance) {
            is ItemStack -> instance.copy().dataResult()
            is ItemStackTemplate -> instance.create().dataResult()
            else -> DataResult.error({ "Unknown to unwrap item instance: $instance" }, ItemStack(instance.typeHolder(), instance.count()))
        }

        is ItemResource -> instance.toStack().dataResult()

        else -> DataResult.error({ "Unknown to unwrap item instance: $instance" }, ItemStack(instance.typeHolder()))
    }

    /**
     * アイテムの[TypedInstance]が空かどうか判定します。
     */
    @JvmName("isEmptyItem")
    @JvmStatic
    fun isEmpty(instance: TypedInstance<Item>): Boolean = when (instance) {
        is ItemInstance -> when (instance) {
            is ItemStack -> instance.isEmpty
            is ItemStackTemplate -> false
            else -> instance.typeHolder().isAir || instance.count() <= 0
        }

        is ItemResource -> instance.isEmpty

        else -> instance.typeHolder().isAir
    }

    /**
     * @since 26.1.13
     */
    @JvmName("isEmptyItems")
    @JvmStatic
    fun isEmpty(instances: Iterable<TypedInstance<Item>>): Boolean = instances.none() || instances.all(::isEmpty)

    /**
     * @since 26.1.7
     */
    @JvmStatic
    fun copyWithCount(instance: ItemInstance, newCount: Int): ItemInstance =
        copyWithCountData(instance, newCount).resultOrPartial(RagiumAPI.LOGGER::error).getOrDefault(ItemStack.EMPTY)

    /**
     * @since 26.1.17
     */
    @JvmStatic
    fun copyWithCountData(instance: ItemInstance, newCount: Int): DataResult<ItemInstance> = when (instance) {
        is ItemStack -> instance.copyWithCount(newCount).dataResult()
        is ItemStackTemplate -> instance.withCount(newCount).dataResult()
        else -> DataResult.error({ "Unknown to copy item instance: $instance" }, ItemStackTemplate(instance.typeHolder(), newCount))
    }

    /*/**
     * @since 26.1.11
     */
    @JvmName("matchItems")
    @JvmStatic
    fun match(ingredients: Iterable<HTItemIngredient>, inputs: Iterable<ItemInstance>): Boolean {
        if (ingredients.none()) return true
        val combined: List<ItemStack> = inputs
            .fold(mutableMapOf()) { map: MutableMap<ItemResource, Int>, instance: ItemInstance ->
                val resource: ItemResource = unwrap(instance).let(ItemResource::of)
                if (!resource.isEmpty) {
                    map.compute(resource) { _, old: Int? -> (old ?: 0) + instance.count() }
                }
                map
            }.map { (resource: ItemResource, count: Int) -> resource.toStack(count) }
        if (combined.isEmpty()) return false
        ingredient@for (ingredient: HTItemIngredient in ingredients) {
            for (stack: ItemStack in combined) {
                if (ingredient.test(stack)) {
                    stack.count -= ingredient.getMatchingStack(stack).count()
                    continue@ingredient
                }
            }
            return false
        }
        return true
    }

    /**
     * @since 26.1.11
     */
    @JvmName("getMatchingItems")
    @JvmStatic
    fun getMatchingStacks(ingredients: Iterable<HTItemIngredient>, inputs: Iterable<ItemInstance>): List<ItemInstance> {
        if (ingredients.none()) return listOf()
        val combined: List<ItemStack> = inputs
            .fold(mutableMapOf()) { map: MutableMap<ItemResource, Int>, instance: ItemInstance ->
                val resource: ItemResource = unwrap(instance).let(ItemResource::of)
                if (!resource.isEmpty) {
                    map.compute(resource) { _, old: Int? -> (old ?: 0) + instance.count() }
                }
                map
            }.map { (resource: ItemResource, count: Int) -> resource.toStack(count) }
        if (combined.isEmpty()) return listOf()
        val results: MutableList<ItemInstance> = mutableListOf()
        ingredient@for (ingredient: HTItemIngredient in ingredients) {
            for (stack: ItemStack in combined) {
                if (ingredient.test(stack)) {
                    val stackMatched: ItemInstance = ingredient.getMatchingStack(stack)
                    results += stackMatched
                    stack.count -= stackMatched.count()
                    continue@ingredient
                }
            }
            return listOf()
        }
        return results
    }*/
}
