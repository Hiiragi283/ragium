package hiiragi283.ragium.client.gui.widget

import hiiragi283.lib.gui.HTBounds
import hiiragi283.lib.gui.HTGuiAccess
import hiiragi283.lib.gui.widget.HTAbstractWidgetRenderer
import hiiragi283.lib.resource.vanillaId
import hiiragi283.ragium.common.gui.widget.HTSwitchWidget
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier

class HTSwitchWidgetRenderer(gui: HTGuiAccess, widget: HTSwitchWidget) : HTAbstractWidgetRenderer<HTSwitchWidget>(gui, widget) {
    companion object {
        @JvmField
        val SPRITE_DISABLED: Identifier = vanillaId("container", "beacon", "cancel")

        @JvmField
        val SPRITE_ENABLED: Identifier = vanillaId("container", "beacon", "confirm")
    }

    override fun render(bounds: HTBounds, graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        val (x: Int, y: Int, width: Int, height: Int) = bounds
        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            when {
                widget.isActive -> SPRITE_ENABLED
                else -> SPRITE_DISABLED
            },
            width,
            height,
            0,
            0,
            x,
            y,
            width,
            height,
        )
    }
}
