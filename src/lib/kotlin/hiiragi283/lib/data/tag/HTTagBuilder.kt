package hiiragi283.lib.data.tag

import hiiragi283.lib.resource.HTSimpleValueWithKey
import hiiragi283.lib.util.HTBuilderMarker
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagEntry
import net.minecraft.tags.TagKey

/**
 * [HTTagsProvider]で使用されるタグのビルダークラスです。
 * @param R レジストリの要素のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
@HTBuilderMarker
interface HTTagBuilder<R : Any> {
    /**
     * 指定した[entry]を追加します。
     * @since 26.1.19
     */
    fun addEntry(entry: TagEntry)

    /**
     * [tagKey]に対して、新しい[HTTagBuilder]を返します。
     * @since 26.1.19
     */
    fun createChild(tagKey: TagKey<R>): HTTagBuilder<R>

    /**
     * 指定した要素をタグに追加します。
     * @param key 要素のキー
     * @param type このエントリの依存関係
     */
    fun add(key: ResourceKey<R>, type: HTTagDependType = HTTagDependType.REQUIRED) {
        add(key.identifier(), type)
    }

    /**
     * 指定した要素をタグに追加します。
     * @param value 要素のキーを提供する[HTSimpleValueWithKey]
     * @param type このエントリの依存関係
     */
    fun add(value: HTSimpleValueWithKey<R>, type: HTTagDependType = HTTagDependType.REQUIRED) {
        add(value.key(), type)
    }

    /**
     * 指定した要素をタグに追加します。
     * @param id 要素のID
     * @param type このエントリの依存関係
     */
    fun add(id: Identifier, type: HTTagDependType = HTTagDependType.REQUIRED) {
        when (type) {
            HTTagDependType.REQUIRED -> TagEntry.element(id)
            HTTagDependType.OPTIONAL -> TagEntry.optionalElement(id)
        }.let(::addEntry)
    }

    /**
     * 指定した子タグをタグに追加します。
     * @param child 子タグ
     * @param type このエントリの依存関係
     */
    fun addTag(child: TagKey<R>, type: HTTagDependType = HTTagDependType.REQUIRED) {
        addTag(child.location, type)
    }

    /**
     * 指定した子タグをタグに追加します。
     * @param child 子タグ
     * @param type このエントリの依存関係
     * @since 26.1.19
     */
    fun addTag(child: TagKey<R>, type: HTTagDependType = HTTagDependType.REQUIRED, builderAction: HTTagBuilder<R>.() -> Unit) {
        this.createChild(child).apply(builderAction)
        addTag(child.location, type)
    }

    /**
     * 指定した子タグをタグに追加します。
     * @param id 子タグのID
     * @param type このエントリの依存関係
     */
    fun addTag(id: Identifier, type: HTTagDependType = HTTagDependType.REQUIRED) {
        when (type) {
            HTTagDependType.REQUIRED -> TagEntry.tag(id)
            HTTagDependType.OPTIONAL -> TagEntry.optionalTag(id)
        }.let(::addEntry)
    }
}
