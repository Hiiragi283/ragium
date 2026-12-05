package hiiragi283.lib.renderer.state

import hiiragi283.lib.transfer.energy.HTEnergyView
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.item.ItemStackRenderState

/**
 * Hiiragi Seriesで使用される，エネルギーの描画に必要なデータをまとめたオブジェクトを表すインターフェースです。
 * @author Hiiragi Tsubasa
 * @since 26.1.17
 */
sealed interface HTEnergyContentRenderState {
    /**
     * エネルギーの充填率
     */
    val fillingLevel: Float

    /**
     * [HTEnergyView]から情報を取得します。
     * @param view エネルギーの取得元
     */
    fun extractRenderState(view: HTEnergyView)

    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.17
     */
    class ForBlockEntity :
        BlockEntityRenderState(),
        HTEnergyContentRenderState {
        override var fillingLevel: Float = 0f
            private set

        override fun extractRenderState(view: HTEnergyView) {
            fillingLevel = view.filledLevel
        }
    }

    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.17
     */
    class ForItemStack(val baseModelState: ItemStackRenderState) : HTEnergyContentRenderState {
        override var fillingLevel: Float = 0f
            private set

        override fun extractRenderState(view: HTEnergyView) {
            fillingLevel = view.filledLevel
        }
    }
}
