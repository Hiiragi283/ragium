package hiiragi283.ragium.common.blockentity.component

import hiiragi283.lib.HTConstants
import hiiragi283.lib.blockentity.component.HTBlockEntityComponent
import hiiragi283.ragium.api.data.RagiumDataComponents
import hiiragi283.ragium.api.machine.HTMachineUpgrade
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.api.machine.HTMachineUpgradeList
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class HTUpgradeBEComponent : HTBlockEntityComponent {
    companion object {
        const val KEY: String = HTConstants.UPGRADES
    }

    var upgradeList: HTMachineUpgradeList = HTMachineUpgradeList.EMPTY
    val combinedUpgrade: HTMachineUpgrade get() = upgradeList.combinedUpgrade

    override fun serialize(output: ValueOutput) {
        output.store(KEY, HTMachineUpgradeList.CODEC, upgradeList)
    }

    override fun deserialize(input: ValueInput) {
        input.read(KEY, HTMachineUpgradeList.CODEC).ifPresent(::upgradeList::set)
    }

    override fun writeReducedUpdateTag(output: ValueOutput) {
        output.store(KEY, HTMachineUpgradeList.CODEC, upgradeList)
    }

    override fun readUpdateTag(input: ValueInput) {
        input.read(KEY, HTMachineUpgradeList.CODEC).ifPresent(::upgradeList::set)
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        components.set(RagiumDataComponents.UPGRADES, upgradeList)
    }

    override fun applyImplicitComponents(components: DataComponentGetter) {
        upgradeList = HTMachineUpgradeHelper.getUpgrades(components)
    }
}
