package hiiragi283.lib.data

import hiiragi283.lib.registry.RegistryKey
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.lib.util.HTBuilderMarker
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.neoforged.neoforge.common.conditions.AndCondition
import net.neoforged.neoforge.common.conditions.ICondition
import net.neoforged.neoforge.common.conditions.NeoForgeConditions
import net.neoforged.neoforge.common.conditions.OrCondition

/**
 * [ICondition]の一覧を作成するビルダークラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
@HTBuilderMarker
@JvmInline
value class ConditionBuilder(private val consumer: (ICondition) -> Unit) {
    /**
     * 指定した[condition]を追加します。
     * @since 26.1.19
     */
    fun add(condition: ICondition) {
        consumer(condition)
    }

    /**
     * [ICondition]の条件を反転して登録する[ConditionBuilder]を作成します。
     * @since 26.1.19
     */
    fun not(): ConditionBuilder = ConditionBuilder { consumer(NeoForgeConditions.not(it)) }

    /**
     * 複数の[ICondition]を論理積で束ねて追加します。
     * @since 26.1.19
     */
    inline fun and(builderAction: ConditionBuilder.() -> Unit) {
        val children: MutableList<ICondition> = mutableListOf()
        ConditionBuilder(children::add).apply(builderAction)
        when (children.size) {
            0 -> return
            1 -> children.first()
            else -> AndCondition(children)
        }.let(::add)
    }

    /**
     * 複数の[ICondition]を論理和で束ねて追加します。
     * @since 26.1.19
     */
    inline fun or(builderAction: ConditionBuilder.() -> Unit) {
        val children: MutableList<ICondition> = mutableListOf()
        ConditionBuilder(children::add).apply(builderAction)
        when (children.size) {
            0 -> return
            1 -> children.first()
            else -> OrCondition(children)
        }.let(::add)
    }

    /**
     * 値がレジストリに登録されているか判定する[ICondition]を追加します。
     */
    fun <T : Any> registered(key: RegistryKey<T>, id: Identifier) {
        add(NeoForgeConditions.registered(key, id))
    }

    /**
     * 値がレジストリに登録されているか判定する[ICondition]を追加します。
     */
    fun <T : Any> registered(key: ResourceKey<T>) {
        add(NeoForgeConditions.registered(key))
    }

    /**
     * [String]と同じIDを持つmodが登録されているか判定する[ICondition]を追加します。
     */
    fun modLoaded(modId: String) {
        add(NeoForgeConditions.modLoaded(modId))
    }

    /**
     * [TagKey]が登録されていないか判定する[ICondition]を追加します。
     */
    fun <T : Any> tagEmpty(tagKey: TagKey<T>) {
        add(NeoForgeConditions.tagEmpty(tagKey))
    }

    /**
     * [TagKey]が登録されているか判定する[ICondition]を追加します。
     */
    fun <T : Any> tagPresent(tagKey: TagKey<T>) {
        add(NeoForgeConditions.not(NeoForgeConditions.tagEmpty(tagKey)))
    }

    /**
     * [TagKey]が登録されているか判定する[ICondition]を追加します。
     * @since 26.1.19
     */
    fun blockTagPresent(prefix: HTTagPrefix, material: HTMaterialLike) {
        tagPresent(prefix.blockTagKey(material))
    }

    /**
     * [TagKey]が登録されているか判定する[ICondition]を追加します。
     * @since 26.1.7
     */
    fun itemTagPresent(prefix: HTTagPrefix, material: HTMaterialLike) {
        tagPresent(prefix.itemTagKey(material))
    }
}
