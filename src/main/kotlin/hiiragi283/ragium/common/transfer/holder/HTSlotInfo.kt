package hiiragi283.ragium.common.transfer.holder

import com.mojang.serialization.Codec
import hiiragi283.lib.serialization.codec.HTCodecs
import net.minecraft.ChatFormatting
import net.minecraft.util.StringRepresentable

enum class HTSlotInfo(val canInsert: Boolean, val canExtract: Boolean, val color: ChatFormatting) : StringRepresentable {
    BOTH(true, true, ChatFormatting.LIGHT_PURPLE),
    INPUT(true, false, ChatFormatting.GOLD),
    OUTPUT(false, true, ChatFormatting.AQUA),
    NONE(false, false, ChatFormatting.GRAY),
    ;

    companion object {
        @JvmField
        val CODEC: Codec<HTSlotInfo> = HTCodecs.stringEnum(HTSlotInfo::getSerializedName)
    }

    override fun getSerializedName(): String = name.lowercase()
}
