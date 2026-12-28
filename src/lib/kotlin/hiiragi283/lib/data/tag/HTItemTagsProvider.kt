package hiiragi283.lib.data.tag

import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.tag.HTTagPrefix
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.world.item.Item
import java.util.concurrent.CompletableFuture

/**
 * [Item]向けの[HTTagBuilder]の拡張クラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
abstract class HTItemTagsProvider : HTTagsProvider<Item> {
    constructor(
        output: PackOutput,
        lookupProvider: CompletableFuture<HolderLookup.Provider>,
        parentProvider: CompletableFuture<TagLookup<Item>>,
        modId: String,
    ) : super(output, Registries.ITEM, lookupProvider, parentProvider, modId)

    constructor(
        output: PackOutput,
        lookupProvider: CompletableFuture<HolderLookup.Provider>,
        modId: String,
    ) : super(output, Registries.ITEM, lookupProvider, modId)

    //    Extensions    //

    /**
     * 新しい[HTTagBuilder]のインスタンスを作成します。
     * @param prefix タグのプレフィックス
     * @param material タグの種類を表す素材
     * @since 26.1.19
     */
    protected fun useBuilder(prefix: HTTagPrefix, material: HTMaterialLike, builderAction: HTTagBuilder<Item>.() -> Unit) {
        useBuilder(prefix.rawCommonTag.item) {
            addTag(prefix.itemTagKey(material), builderAction = builderAction)
        }
    }

    /**
     * @since 26.1.7
     */
    protected fun HTTagBuilder<Item>.add(blockItem: HTSimpleDeferredBlockAndItem, type: HTTagDependType = HTTagDependType.REQUIRED) {
        this.add(blockItem.item, type)
    }

    /**
     * @since 26.1.19
     */
    protected fun HTTagBuilder<Item>.addTag(prefix: HTTagPrefix, material: HTMaterialLike, type: HTTagDependType = HTTagDependType.REQUIRED) {
        this.addTag(prefix.itemTagKey(material), type)
    }
}
