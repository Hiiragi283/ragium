package hiiragi283.lib.color

import net.minecraft.tags.TagKey
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike

/**
 * 色のバリエーションを持つアイテムをまとめるインターフェースです。
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
interface HTColoredContents : StringRepresentable {
    /**
     * すべての色のアイテムを含むタグ
     */
    val allTag: TagKey<Item>

    /**
     * 色付きアイテムを保持するコレクション
     */
    val items: HTColoredCollection<ItemLike>

    /**
     * 無色のアイテム
     */
    val uncolored: ItemLike? get() = null
}
