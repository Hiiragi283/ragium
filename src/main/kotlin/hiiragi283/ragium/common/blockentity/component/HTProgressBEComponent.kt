package hiiragi283.ragium.common.blockentity.component

import hiiragi283.lib.blockentity.component.HTBlockEntityComponent
import hiiragi283.lib.gui.HTSlotHelper
import hiiragi283.lib.gui.sync.HTIntSyncSlot
import hiiragi283.lib.gui.widget.HTWidgetHolder
import hiiragi283.lib.util.fixedFraction
import hiiragi283.ragium.common.gui.widget.HTArrowWidget
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

open class HTProgressBEComponent : HTBlockEntityComponent {
    var progress: Int = 0
    var maxProgress: Int = 0

    fun getProgression(reversed: Boolean): Float = when (reversed) {
        true -> fixedFraction(maxProgress - progress, maxProgress)
        false -> fixedFraction(progress, maxProgress)
    }

    fun addProgressBar(widgetHolder: HTWidgetHolder, x: Int = HTSlotHelper.getSlotPosX(3.75), y: Int = HTSlotHelper.getSlotPosY(1)) {
        widgetHolder += HTArrowWidget.Right({ getProgression(false) }, x, y)
        widgetHolder += HTIntSyncSlot.create(::progress)
        widgetHolder += HTIntSyncSlot.create(::maxProgress)
    }

    fun addReversedProgressBar(widgetHolder: HTWidgetHolder, x: Int = HTSlotHelper.getSlotPosX(3.75), y: Int = HTSlotHelper.getSlotPosY(1)) {
        widgetHolder += HTArrowWidget.Right({ getProgression(true) }, x, y)
        widgetHolder += HTIntSyncSlot.create(::progress)
        widgetHolder += HTIntSyncSlot.create(::maxProgress)
    }

    fun resetProgress() {
        this.maxProgress = -1
        progress = 0
    }

    //    HTBlockEntityComponent    //

    override fun serialize(output: ValueOutput) {
        output.putInt("progress", progress)
        output.putInt("max_progress", maxProgress)
    }

    override fun deserialize(input: ValueInput) {
        input.getInt("max_progress").ifPresent(::maxProgress::set)
        input.getInt("progress").ifPresent(::progress::set)
    }
}
