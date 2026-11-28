package hiiragi283.ragium.api.data

import net.minecraft.core.TypedInstance
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.world.item.Item

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.14
 */
data object HTMemoryDiscDataHelper {
    @JvmStatic
    fun isDisc(instance: TypedInstance<Item>): Boolean = HTMemoryDiscDataAccess.INSTANCE.memoryDiscItem.isOf(instance)

    @JvmStatic
    fun isNotDisc(instance: TypedInstance<Item>): Boolean = !isDisc(instance)

    @JvmStatic
    fun getData(getter: DataComponentGetter): HTMemoryDiscData? = getter.get(RagiumDataComponents.MEMORY_DISC_DATA)

    @JvmStatic
    fun hasData(getter: DataComponentGetter): Boolean = getter.has(RagiumDataComponents.MEMORY_DISC_DATA)

    @JvmStatic
    fun <T> isBlankDisc(instance: T): Boolean where T : TypedInstance<Item>, T : DataComponentGetter = isDisc(instance) && !hasData(instance)

    @JvmStatic
    fun <T> isWrittenDisc(instance: T): Boolean where T : TypedInstance<Item>, T : DataComponentGetter = isDisc(instance) && hasData(instance)
}
