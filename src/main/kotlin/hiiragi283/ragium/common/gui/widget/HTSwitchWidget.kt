package hiiragi283.ragium.common.gui.widget

import hiiragi283.lib.gui.HTBounds
import hiiragi283.lib.gui.sync.HTBoolSyncSlot
import hiiragi283.lib.gui.widget.HTAbstractWidget
import hiiragi283.lib.gui.widget.HTCursorInteractiveWidget
import hiiragi283.lib.gui.widget.HTWidget
import hiiragi283.lib.gui.widget.HTWidgetType
import hiiragi283.ragium.common.network.HTInteractWithCursorPayload
import net.neoforged.neoforge.transfer.access.ItemAccess

class HTSwitchWidget :
    HTAbstractWidget,
    HTCursorInteractiveWidget {
    private val slot: HTBoolSyncSlot

    constructor(slot: HTBoolSyncSlot, bounds: HTBounds) : super(bounds) {
        this.slot = slot
    }

    constructor(slot: HTBoolSyncSlot, x: Int, y: Int, width: Int, height: Int) : super(x, y, width, height) {
        this.slot = slot
    }

    val isActive: Boolean get() = slot.amountAsBool

    override fun mouseClicked(access: HTWidget.MenuAccess, mouseX: Double, mouseY: Double, button: Int) {
        HTInteractWithCursorPayload.sendPayload(this, access)
    }

    override fun interactWithCursor(access: ItemAccess) {
        slot.amountAsBool = !slot.amountAsBool
    }

    override fun getType(): HTWidgetType<*> = RagiumWidgetTypes.SWITCH.get()
}
