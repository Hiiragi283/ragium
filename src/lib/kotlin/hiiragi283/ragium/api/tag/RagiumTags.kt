package hiiragi283.ragium.api.tag

import hiiragi283.lib.tag.BlockItemTag
import hiiragi283.ragium.api.RagiumAPI
import net.minecraft.tags.FluidTags
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.level.material.Fluid

/**
 * Ragiumで使用される[TagKey]をまとめたクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object RagiumTags {
    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.5
     */
    data object BlockItems {
        /**
         * @since 26.1.14
         */
        @JvmField
        val DECORATIONS_MACHINE: BlockItemTag = create("decorations/machine")

        @JvmField
        val QUARTZ_BLOCKS: BlockItemTag = create("quartz_blocks")

        /**
         * @since 26.1.7
         */
        @JvmField
        val STORAGES_CREATIVE: BlockItemTag = create("storages", "creative")

        @JvmStatic
        private fun create(path: String, vararg path1: String): BlockItemTag = BlockItemTag(RagiumAPI.id(path, *path1))
    }

    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.5
     */
    data object Fluids {
        /**
         * @since 26.1.8
         */
        @JvmField
        val ALCOHOLS: TagKey<Fluid> = create("alcohols")

        /**
         * @since 26.1.8
         */
        @JvmField
        val ALDEHYDES: TagKey<Fluid> = create("aldehydes")

        /**
         * @since 26.1.20
         */
        @JvmField
        val ELDRITCH: TagKey<Fluid> = create("eldritch")

        /**
         * @since 26.1.20
         */
        @JvmField
        val OIL_PETROLEUM: TagKey<Fluid> = create("oil", "petroleum")

        /**
         * @since 26.1.20
         */
        @JvmField
        val OIL_PLANT: TagKey<Fluid> = create("oil", "plant")

        @JvmStatic
        private fun create(path: String, vararg path1: String): TagKey<Fluid> = FluidTags.create(RagiumAPI.id(path, *path1))
    }

    /**
     * @author Hiiragi Tsubasa
     * @since 26.1.0
     */
    data object Items {
        /**
         * @since 26.1.7
         */
        @JvmField
        val COALS: TagKey<Item> = create("coals")

        /**
         * @since 26.1.7
         */
        @JvmField
        val COKES: TagKey<Item> = create("cokes")

        /**
         * @since 26.1.19
         */
        @JvmField
        val DOUGHS: TagKey<Item> = create("doughs")

        /**
         * @since 26.1.19
         */
        @JvmField
        val FLOURS: TagKey<Item> = create("flours")

        /**
         * @since 26.1.8
         */
        @JvmField
        val MOLDS: TagKey<Item> = create("molds")

        /**
         * @since 26.1.20
         */
        @JvmField
        val PLASTICS: TagKey<Item> = create("plastics")

        /**
         * @since 26.1.11
         */
        @JvmField
        val PRESS_DIES: TagKey<Item> = create("press_dies")

        /**
         * @since 26.1.14
         */
        @JvmField
        val SHOW_ENERGY_TOOLTIPS: TagKey<Item> = create("show_energy_tooltips")

        /**
         * @since 26.1.7
         */
        @JvmField
        val SHOW_FLUID_TOOLTIPS: TagKey<Item> = create("show_fluid_tooltips")

        /**
         * @since 26.1.8
         */
        @JvmField
        val SMELTING_FLUXES: TagKey<Item> = create("smelting_fluxes")

        @JvmField
        val SOOTY_IRON_TOOL_MATERIALS: TagKey<Item> = create("sooty_iron_tool_materials")

        /**
         * @since 26.1.9
         */
        @JvmField
        val SUPPORT_UPGRADES: TagKey<Item> = create("support_upgrades")

        /**
         * @since 26.1.13
         */
        @JvmField
        val WAXES: TagKey<Item> = create("waxes")

        @JvmStatic
        private fun create(path: String, vararg path1: String): TagKey<Item> = ItemTags.create(RagiumAPI.id(path, *path1))
    }
}
