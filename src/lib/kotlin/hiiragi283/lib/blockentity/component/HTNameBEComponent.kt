package hiiragi283.lib.blockentity.component

import hiiragi283.lib.serialization.codec.HTCodecs
import hiiragi283.lib.text.Text
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.component.DataComponents
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class HTNameBEComponent : HTBlockEntityComponent {
    companion object {
        const val KEY = "custom_name"
    }

    var customName: Text? = null
        private set

    override fun serialize(output: ValueOutput) {
        output.storeNullable(KEY, HTCodecs.TEXT, this.customName)
    }

    override fun deserialize(input: ValueInput) {
        input.read(KEY, HTCodecs.TEXT).ifPresent(::customName::set)
    }

    override fun writeReducedUpdateTag(output: ValueOutput) {
        output.storeNullable(KEY, HTCodecs.TEXT, this.customName)
    }

    override fun readUpdateTag(input: ValueInput) {
        input.read(KEY, HTCodecs.TEXT).ifPresent(::customName::set)
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        components[DataComponents.CUSTOM_NAME] = customName
    }

    override fun applyImplicitComponents(components: DataComponentGetter) {
        components.get(DataComponents.CUSTOM_NAME)?.let(::customName::set)
    }
}
