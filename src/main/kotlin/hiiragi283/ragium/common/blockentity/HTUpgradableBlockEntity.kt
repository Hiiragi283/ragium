package hiiragi283.ragium.common.blockentity

import hiiragi283.lib.HTConstants
import hiiragi283.ragium.api.data.RagiumDataComponents
import hiiragi283.ragium.api.machine.HTMachineUpgrade
import hiiragi283.ragium.api.machine.HTMachineUpgradeHelper
import hiiragi283.ragium.api.machine.HTMachineUpgradeList
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

abstract class HTUpgradableBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : HTConfigurableBlockEntity(type, pos, state) {
    lateinit var upgradeList: HTMachineUpgradeList
        private set

    val combinedUpgrade: HTMachineUpgrade get() = upgradeList.combinedUpgrade

    override fun initializeVariables(listener: Runnable) {
        super.initializeVariables(listener)
        upgradeList = HTMachineUpgradeList.EMPTY
    }

    override fun writeValue(output: ValueOutput) {
        super.writeValue(output)
        output.store(HTConstants.UPGRADES, HTMachineUpgradeList.CODEC, upgradeList)
    }

    override fun readValue(input: ValueInput) {
        super.readValue(input)
        input.read(HTConstants.UPGRADES, HTMachineUpgradeList.CODEC).ifPresent(::upgradeList::set)
    }

    override fun writeReducedUpdateTag(output: ValueOutput) {
        super.writeReducedUpdateTag(output)
        output.store(HTConstants.UPGRADES, HTMachineUpgradeList.CODEC, upgradeList)
    }

    override fun readUpdateTag(input: ValueInput) {
        super.readUpdateTag(input)
        input.read(HTConstants.UPGRADES, HTMachineUpgradeList.CODEC).ifPresent(::upgradeList::set)
    }

    override fun applyImplicitComponents(components: DataComponentGetter) {
        super.applyImplicitComponents(components)
        upgradeList = HTMachineUpgradeHelper.getUpgrades(components)
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        components.set(RagiumDataComponents.UPGRADES, upgradeList)
    }
}
