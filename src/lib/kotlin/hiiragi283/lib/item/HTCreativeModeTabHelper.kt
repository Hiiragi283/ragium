package hiiragi283.lib.item

import hiiragi283.lib.resource.toLanguageKey
import hiiragi283.lib.text.translatableText
import hiiragi283.lib.util.printError
import hiiragi283.ragium.api.RagiumAPI
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTab
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.registries.DeferredHolder

/**
 * [CreativeModeTab]の作成を補助するクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object HTCreativeModeTabHelper {
    /**
     * アイテムをクリエタブに追加します。
     * @param parameters レジストリへのアクセスなどのコンテキスト
     * @param output クリエタブに追加するアイテムの登録先
     * @param items クリエタブに追加するアイテムの一覧
     */
    @JvmStatic
    fun addToDisplay(parameters: CreativeModeTab.ItemDisplayParameters, output: CreativeModeTab.Output, items: Sequence<HTItemInstanceLike>) {
        for (item: HTItemInstanceLike in items) {
            addToDisplay(parameters, output, item)
        }
    }

    /**
     * アイテムをクリエタブに追加します。
     * @param parameters レジストリへのアクセスなどのコンテキスト
     * @param output クリエタブに追加するアイテムの登録先
     * @param item クリエタブに追加するアイテム
     */
    @JvmStatic
    fun addToDisplay(parameters: CreativeModeTab.ItemDisplayParameters, output: CreativeModeTab.Output, item: HTItemInstanceLike) {
        val visibility: CreativeModeTab.TabVisibility = when (output) {
            is BuildCreativeModeTabContentsEvent -> CreativeModeTab.TabVisibility.PARENT_TAB_ONLY
            else -> CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
        }
        item.asStack().printError(RagiumAPI.LOGGER).ifSuccess { output.accept(it, visibility) }

        /*val item: Item = stack.item
        if (!item.isEnabled(parameters.enabledFeatures())) return
        if (item is HTSubCreativeTabContents) {
            if (item.shouldAddDefault()) {
                output.accept(stack, visibility)
            }
            item.addItems(holder, parameters, output)
        } else {
            output.accept(stack, visibility)
        }*/
    }

    /**
     * 新しい[クリエタブ][CreativeModeTab]を登録します。
     * @param title クリエタブのタイトル
     * @param icon クリエタブのアイコン
     * @param builder クリエタブの要素を初期化するブロック
     * @return 新しい[DeferredHolder]のインスタンス
     */
    fun createSimpleTab(title: ResourceKey<*>, icon: HTItemInstanceLike, builder: CreativeModeTab.DisplayItemsGenerator): CreativeModeTab =
        CreativeModeTab
            .builder()
            .title(translatableText(title.toLanguageKey()))
            .icon { icon.asStackOrEmpty() }
            .displayItems(builder)
            .build()

    /**
     * 新しい[クリエタブ][CreativeModeTab]を登録します。
     * @param title クリエタブのタイトル
     * @param icon クリエタブのアイコン
     * @param builderAction [CreativeModeTab.Builder]を初期化するブロック
     * @return 新しい[DeferredHolder]のインスタンス
     */
    fun createSimpleTab(title: ResourceKey<*>, icon: HTItemInstanceLike, builderAction: CreativeModeTab.Builder.() -> Unit): CreativeModeTab =
        CreativeModeTab
            .builder()
            .title(translatableText(title.toLanguageKey()))
            .icon { icon.asStackOrEmpty() }
            .apply(builderAction)
            .build()
}
