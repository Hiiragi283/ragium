package hiiragi283.lib.data.tag

import hiiragi283.lib.collection.SetMultiMapBuilder
import hiiragi283.lib.registry.RegistryKey
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.minecraft.tags.TagEntry
import net.minecraft.tags.TagKey
import java.util.concurrent.CompletableFuture

/**
 * Hiiragi Seriesで使用される[TagsProvider]の拡張クラスです。
 * @param T レジストリの要素のクラス
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
abstract class HTTagsProvider<T : Any> : TagsProvider<T> {
    companion object {
        /**
         * タグの生成時に使用されるソーター
         */
        @JvmField
        val COMPARATOR: Comparator<TagEntry> = Comparator
            .comparing(TagEntry::isRequired)
            .thenComparing(TagEntry::isTag, Comparator.reverseOrder())
            .thenComparing(TagEntry::getId)
    }

    constructor(
        output: PackOutput,
        registryKey: RegistryKey<T>,
        lookupProvider: CompletableFuture<HolderLookup.Provider>,
        parentProvider: CompletableFuture<TagLookup<T>>,
        modId: String,
    ) : super(output, registryKey, lookupProvider, parentProvider, modId)

    constructor(
        output: PackOutput,
        registryKey: RegistryKey<T>,
        lookupProvider: CompletableFuture<HolderLookup.Provider>,
        modId: String,
    ) : super(output, registryKey, lookupProvider, modId)

    private val entryCache = SetMultiMapBuilder<TagKey<T>, TagEntry>(Object2ObjectLinkedOpenHashMap()) {
        sortedSetOf(COMPARATOR)
    }

    final override fun addTags(registries: HolderLookup.Provider) {
        appendTags(registries)

        for ((tagKey: TagKey<T>, entries: Set<TagEntry>) in entryCache.build()) {
            entries
                .distinctBy(TagEntry::toString)
                .forEach { entry: TagEntry -> getOrCreateRawBuilder(tagKey).add(entry) }
        }
    }

    /**
     * 生成するタグを登録します。
     */
    protected abstract fun appendTags(registries: HolderLookup.Provider)

    /**
     * 新しい[HTTagBuilder]のインスタンスを作成します。
     * @param tagKey 生成対象のタグ
     * @param builderAction 作成した[HTTagBuilder]に対するブロック
     * @since 26.1.19
     */
    protected inline fun useBuilder(tagKey: TagKey<T>, builderAction: HTTagBuilder<T>.() -> Unit): HTTagBuilder<T> =
        createBuilder(tagKey).apply(builderAction)

    /**
     * 新しい[HTTagBuilder]のインスタンスを作成します。
     * @param tagKey 生成対象のタグ
     * @since 26.1.19
     */
    protected fun createBuilder(tagKey: TagKey<T>): HTTagBuilder<T> = object : HTTagBuilder<T> {
        override fun addEntry(entry: TagEntry) {
            entryCache.put(tagKey, entry)
        }

        override fun createChild(tagKey: TagKey<T>): HTTagBuilder<T> = createBuilder(tagKey)
    }
}
