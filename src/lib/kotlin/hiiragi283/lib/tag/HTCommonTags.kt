package hiiragi283.lib.tag

import hiiragi283.lib.HTConstants
import hiiragi283.lib.color.HTColoredCollection
import hiiragi283.lib.resource.toId
import net.minecraft.tags.BlockTags
import net.minecraft.tags.FluidTags
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.material.Fluid

/**
 * 共通の[TagKey]をまとめたクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object HTCommonTags {
    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.8
     */
    data object BlockItems {
        @JvmField
        val GLASS_BLOCKS_QUARTZ: BlockItemTag = create("glass_blocks", "quartz")

        @JvmField
        val GLASS_PANES_QUARTZ: BlockItemTag = create("glass_panes", "quartz")

        @JvmStatic
        private fun create(path: String, vararg path1: String): BlockItemTag = BlockItemTag(HTConstants.COMMON.toId(path, *path1))
    }

    data object Blocks {
        @JvmStatic
        private fun create(path: String, vararg path1: String): TagKey<Block> = BlockTags.create(HTConstants.COMMON.toId(path, *path1))
    }

    /**
     * @since 26.1.20
     */
    data object Fluids {
        @JvmField
        val DYES: HTColoredCollection<TagKey<Fluid>> = HTColoredCollection { color: DyeColor -> create("dyes", color.serializedName) }

        @JvmField
        val OIL: TagKey<Fluid> = create("oil")

        @JvmStatic
        private fun create(path: String, vararg path1: String): TagKey<Fluid> = FluidTags.create(HTConstants.COMMON.toId(path, *path1))
    }

    data object Items {
        /**
         * @since 26.1.7
         */
        @JvmField
        val COAL_COKE: TagKey<Item> = create("coal_coke")

        /**
         * @since 26.1.19
         */
        @JvmField
        val DOUGHS: TagKey<Item> = create("doughs")

        /**
         * @since 26.1.19
         */
        @JvmField
        val FOODS_DOUGH_WHEAT: TagKey<Item> = create("foods", "dough", "wheat")

        /**
         * @since 26.1.19
         */
        @JvmField
        val FLOUR: TagKey<Item> = create("flour")

        /**
         * @since 26.1.19
         */
        @JvmField
        val FLOURS: TagKey<Item> = create("flours")

        /**
         * @since 26.1.19
         */
        @JvmField
        val FLOURS_WHEAT: TagKey<Item> = create("flours", "wheat")

        @JvmField
        val PAPER: TagKey<Item> = create("paper")

        /**
         * @since 26.1.7
         */
        @JvmField
        val PITCH_COKE: TagKey<Item> = create("pitch_coke")

        @JvmField
        val PLASTICS: TagKey<Item> = create("plastics")

        /**
         * @since 26.1.7
         */
        @JvmField
        val SALTS: TagKey<Item> = create("salts")

        @JvmField
        val SILICON: TagKey<Item> = create("silicon")

        @JvmStatic
        private fun create(path: String, vararg path1: String): TagKey<Item> = ItemTags.create(HTConstants.COMMON.toId(path, *path1))
    }
}
