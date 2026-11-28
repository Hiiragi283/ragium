package hiiragi283.lib.recipe.display

import com.mojang.serialization.MapCodec
import hiiragi283.ragium.api.data.HTMemoryDiscData
import hiiragi283.ragium.api.data.HTMemoryDiscDataAccess
import hiiragi283.ragium.api.data.RagiumDataComponents
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.context.ContextMap
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.display.DisplayContentsFactory
import net.minecraft.world.item.crafting.display.SlotDisplay
import java.util.stream.Stream

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.13
 */
@JvmRecord
data class HTMemoryDiscSlotDisplay(val data: SlotDisplay) : SlotDisplay {
    companion object {
        @JvmField
        val CODEC: MapCodec<HTMemoryDiscSlotDisplay> =
            SlotDisplay.CODEC.fieldOf("data").xmap(::HTMemoryDiscSlotDisplay, HTMemoryDiscSlotDisplay::data)

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, HTMemoryDiscSlotDisplay> =
            SlotDisplay.STREAM_CODEC.map(::HTMemoryDiscSlotDisplay, HTMemoryDiscSlotDisplay::data)

        @JvmField
        val TYPE: SlotDisplay.Type<HTMemoryDiscSlotDisplay> = SlotDisplay.Type(CODEC, STREAM_CODEC)
    }

    override fun <T : Any> resolve(context: ContextMap, builder: DisplayContentsFactory<T>): Stream<T> =
        if (builder is DisplayContentsFactory.ForStacks<T>) {
            data.resolve(context, SlotDisplay.ItemStackContentsFactory.INSTANCE)
                .map(HTMemoryDiscData::from)
                .map { data: HTMemoryDiscData? ->
                    val result: ItemStack = HTMemoryDiscDataAccess.INSTANCE.memoryDiscItem.asStackOrEmpty()
                    result[RagiumDataComponents.MEMORY_DISC_DATA] = data
                    result
                }.map(builder::forStack)
        } else {
            Stream.empty()
        }

    override fun type(): SlotDisplay.Type<out SlotDisplay> = TYPE
}
