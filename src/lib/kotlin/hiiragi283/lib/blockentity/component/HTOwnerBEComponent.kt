package hiiragi283.lib.blockentity.component

import hiiragi283.lib.serialization.codec.HTCodecs
import hiiragi283.ragium.api.data.RagiumDataComponents
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import java.util.UUID

class HTOwnerBEComponent : HTBlockEntityComponent {
    companion object {
        const val KEY = "owner"
    }

    var ownerId: UUID? = null

    override fun serialize(output: ValueOutput) {
        output.storeNullable(KEY, HTCodecs.UUID, ownerId)
    }

    override fun deserialize(input: ValueInput) {
        input.read(KEY, HTCodecs.UUID).ifPresent(::ownerId::set)
    }

    override fun writeReducedUpdateTag(output: ValueOutput) {
        output.storeNullable(KEY, HTCodecs.UUID, ownerId)
    }

    override fun readUpdateTag(input: ValueInput) {
        input.read(KEY, HTCodecs.UUID).ifPresent(::ownerId::set)
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        components[RagiumDataComponents.OWNER_ID] = ownerId
    }

    override fun applyImplicitComponents(components: DataComponentGetter) {
        components.get(RagiumDataComponents.OWNER_ID)?.let(::ownerId::set)
    }
}
