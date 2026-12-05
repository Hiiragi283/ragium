package hiiragi283.lib.renderer.state

import hiiragi283.lib.gui.HTGuiRenderHelper
import hiiragi283.lib.transfer.fluid.HTFluidView
import hiiragi283.lib.transfer.fluid.getFluidStack
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.neoforged.neoforge.transfer.fluid.FluidResource

/**
 * Hiiragi Seriesで使用される，液体の描画に必要なデータをまとめたオブジェクトを表すインターフェースです。
 * @author Hiiragi Tsubasa
 * @since 26.1.7
 */
sealed interface HTFluidContentRenderState {
    /**
     * 液体のスプライト
     *
     * `null`の場合は描画されません。
     */
    val sprite: TextureAtlasSprite?

    /**
     * 液体の色
     */
    val color: Int

    /**
     * 液体の充填率
     */
    val fillingLevel: Float

    /**
     * 液体が空気より軽いか
     */
    val isLighterThanAir: Boolean

    /**
     * [HTFluidView]から情報を取得します。
     * @param view 液体の取得元
     */
    fun extractRenderState(view: HTFluidView)

    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.17
     */
    class ForBlockEntity :
        BlockEntityRenderState(),
        HTFluidContentRenderState {
        override var sprite: TextureAtlasSprite? = null
        override var color: Int = -1
        override var fillingLevel: Float = 0f
        override var isLighterThanAir: Boolean = false

        override fun extractRenderState(view: HTFluidView) {
            if (view.isEmpty) {
                sprite = null
                color = -1
                fillingLevel = 0f
                isLighterThanAir = false
                return
            }
            val resource: FluidResource = view.resource

            this.fillingLevel = view.currentFilledLevel
            HTGuiRenderHelper.getSpriteAndColor(view.getFluidStack())?.let { (sprite: TextureAtlasSprite, color: Int) ->
                this.sprite = sprite
                this.color = color
            }
            this.isLighterThanAir = resource.fluidType.isLighterThanAir
        }
    }

    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.17
     */
    class ForItemStack(val baseModelState: ItemStackRenderState) : HTFluidContentRenderState {
        override var sprite: TextureAtlasSprite? = null
        override var color: Int = -1
        override var fillingLevel: Float = 0f
        override var isLighterThanAir: Boolean = false

        override fun extractRenderState(view: HTFluidView) {
            if (view.isEmpty) {
                sprite = null
                color = -1
                fillingLevel = 0f
                isLighterThanAir = false
                return
            }
            val resource: FluidResource = view.resource

            this.fillingLevel = view.currentFilledLevel
            HTGuiRenderHelper.getSpriteAndColor(view.getFluidStack())?.let { (sprite: TextureAtlasSprite, color: Int) ->
                this.sprite = sprite
                this.color = color
            }
            this.isLighterThanAir = resource.fluidType.isLighterThanAir
        }
    }
}
