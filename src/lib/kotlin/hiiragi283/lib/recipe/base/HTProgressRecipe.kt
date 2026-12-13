package hiiragi283.lib.recipe.base

import com.mojang.serialization.codecs.RecordCodecBuilder

/**
 * 処理時間を提供するインターフェースです。
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
interface HTProgressRecipe {
    companion object {
        @JvmStatic
        fun <T : HTProgressRecipe> progressCodec(): RecordCodecBuilder<T, HTProgressData> =
            HTProgressData.CODEC.forGetter(HTProgressRecipe::progressData)
    }

    val progressData: HTProgressData
}
