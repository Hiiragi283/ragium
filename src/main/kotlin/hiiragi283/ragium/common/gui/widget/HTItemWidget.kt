package hiiragi283.ragium.common.gui.widget

import hiiragi283.lib.capability.HTItemCapabilities
import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.gui.HTBounds
import hiiragi283.lib.gui.widget.HTCursorInteractiveWidget
import hiiragi283.lib.gui.widget.HTWidget
import hiiragi283.lib.gui.widget.HTWidgetType
import hiiragi283.lib.recipe.widget.HTGhostWidget
import hiiragi283.lib.recipe.widget.HTIngredientWidget
import hiiragi283.lib.transfer.HTTransferAccess
import hiiragi283.lib.transfer.access.HTItemSlotItemAccess
import hiiragi283.lib.transfer.item.HTItemSlot
import hiiragi283.lib.transfer.item.HTItemStackHolder
import hiiragi283.ragium.common.gui.slot.HTItemContainerSlot
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.transfer.access.ItemAccess

private typealias ItemStackSetter = (ItemStack) -> Unit

sealed class HTItemWidget(val backgroundType: HTBackgroundType) :
    HTWidget,
    HTIngredientWidget {
    abstract fun getStack(): ItemStack

    final override fun getType(): HTWidgetType<*> = RagiumWidgetTypes.ITEM.get()

    final override fun getIngredient(): ItemStack = getStack()

    //    Container    //

    class Container(val slot: Slot, backgroundType: HTBackgroundType) : HTItemWidget(backgroundType) {
        companion object {
            @JvmStatic
            fun <T> create(slot: T, x: Int, y: Int, backgroundType: HTBackgroundType): Container where T : HTItemSlot, T : HTItemStackHolder =
                Container(HTItemContainerSlot.create(slot, x, y), backgroundType)

            @JvmStatic
            operator fun <T> invoke(
                slot: T,
                x: Int,
                y: Int,
                backgroundType: HTBackgroundType,
            ): Container where T : HTItemSlot, T : HTItemStackHolder = create(slot, x, y, backgroundType)
        }

        override fun getStack(): ItemStack = slot.item

        override val bounds: HTBounds = HTBounds.createSlot(slot.x - 1, slot.y - 1)

        override fun onInit(access: HTWidget.Access) {
            access.isActive = false
        }

        override fun toString(): String = "HTItemWidget.Container(slot=$slot, backgroundType=$backgroundType)"
    }

    //    Fake    //

    class Fake(
        private val stackGetter: () -> ItemStack,
        private val stackSetter: (ItemAccess) -> Unit,
        override val bounds: HTBounds,
        backgroundType: HTBackgroundType,
        val isGhost: Boolean,
    ) : HTItemWidget(backgroundType),
        HTCursorInteractiveWidget,
        HTGhostWidget {
        override fun getStack(): ItemStack = stackGetter()

        override fun interactWithCursor(access: ItemAccess) {
            if (isGhost) {
                val slot: HTItemSlot = HTItemCapabilities.getSlot(access, 0) ?: return
                HTItemSlotItemAccess(slot, HTTransferAccess.MANUAL).let(stackSetter)
            }
        }

        override fun getGhostConsumer(): HTGhostWidget.ItemConsumer = HTGhostWidget.ItemConsumer { stack: Any ->
            if (stack is ItemStack) {
                ItemAccess.forStack(stack).let(stackSetter)
            }
        }

        override fun toString(): String = "HTItemWidget.Fake(bounds=$bounds, stack=${getStack()}, backgroundType=$backgroundType, isGhost=$isGhost)"
    }
}
