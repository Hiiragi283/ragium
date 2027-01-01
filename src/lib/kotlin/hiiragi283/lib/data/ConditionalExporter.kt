package hiiragi283.lib.data

import net.minecraft.resources.ResourceKey
import net.neoforged.neoforge.common.conditions.ICondition

/**
 * [ICondition]とともに値を登録する処理を表すインターフェースです。
 * @author Hiiragi Tsubasa
 * @since 26.1.3
 */
fun interface ConditionalExporter<T : Any> {
    /**
     * 値を登録します。
     * @param key 受け取ったID
     * @param value 受け取った値
     * @param conditions 値を読み込む条件の一覧
     */
    fun accept(key: ResourceKey<T>, value: T, conditions: List<ICondition>): ResourceKey<T>

    /**
     * 値を登録します。
     * @param key 受け取ったID
     * @param value 受け取った値
     */
    fun accept(key: ResourceKey<T>, value: T): ResourceKey<T> = accept(key, value, emptyList())

    /**
     * デフォルトの[ICondition]をもつ[ConditionalExporter]を作成します。
     * @param conditions デフォルトの[ICondition]の一覧
     * @since 26.1.20
     */
    fun withConditions(vararg conditions: ICondition): ConditionalExporter<T> = withConditions(conditions.toList())

    /**
     * デフォルトの[ICondition]をもつ[ConditionalExporter]を作成します。
     * @param conditions デフォルトの[ICondition]の一覧
     * @since 26.1.20
     */
    fun withConditions(conditions: Iterable<ICondition>): ConditionalExporter<T> = WithDefault(this, conditions)

    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.20
     */
    private class WithDefault<T : Any>(private val parent: ConditionalExporter<T>, private val defaults: Iterable<ICondition>) :
        ConditionalExporter<T> {
        override fun accept(key: ResourceKey<T>, value: T, conditions: List<ICondition>): ResourceKey<T> =
            parent.accept(key, value, defaults + conditions)

        override fun withConditions(conditions: Iterable<ICondition>): ConditionalExporter<T> = WithDefault(parent, defaults + conditions)
    }
}
