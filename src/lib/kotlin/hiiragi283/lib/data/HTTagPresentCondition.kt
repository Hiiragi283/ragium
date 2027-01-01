package hiiragi283.lib.data

import com.mojang.serialization.MapCodec
import hiiragi283.lib.serialization.codec.HTCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.neoforged.neoforge.common.conditions.ICondition

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
@JvmRecord
data class HTTagPresentCondition<T : Any>(val tagKey: TagKey<T>) : ICondition {
    companion object {
        @JvmField
        val CODEC: MapCodec<HTTagPresentCondition<*>> = HTCodecs.recordMap { instance ->
            instance.group(
                Identifier.CODEC.optionalFieldOf("registry", Registries.ITEM.identifier()).forGetter { it.tagKey.registry().identifier() },
                Identifier.CODEC.fieldOf("tag").forGetter { it.tagKey.location },
            ).apply(instance) { registry: Identifier, location: Identifier -> HTTagPresentCondition<Any>(registry, location) }
        }
    }

    private constructor(registry: Identifier, location: Identifier) : this(TagKey.create(ResourceKey.createRegistryKey(registry), location))

    override fun test(context: ICondition.IContext): Boolean = context.isTagLoaded(tagKey)

    override fun codec(): MapCodec<HTTagPresentCondition<*>> = CODEC
}
