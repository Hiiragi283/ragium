package hiiragi283.lib.tag

/**
 * 共通の[HTTagPrefix]をまとめたクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object CommonTagPrefixes {
    //    Block    //

    @JvmField
    val ORE = HTTagPrefix("ores", "ores/%s")

    @JvmField
    val STORAGE_BLOCK = HTTagPrefix("storage_blocks", "storage_blocks/%s")

    @JvmField
    val RAW_STORAGE_BLOCK = HTTagPrefix("storage_blocks", "storage_blocks/raw_%s")

    //    Item    //

    /**
     * @since 26.1.20
     */
    @JvmField
    val BLEND = HTTagPrefix("blends", "blends/%s")

    /**
     * @since 26.1.14
     */
    @JvmField
    val CIRCUITS = HTTagPrefix("circuits", "circuits/%s")

    /**
     * @since 26.1.13
     */
    @JvmField
    val CRUSHED_ORES = HTTagPrefix("crushed_ores", "crushed_ores/%s")

    @JvmField
    val DUST = HTTagPrefix("dusts", "dusts/%s")

    @JvmField
    val GEAR = HTTagPrefix("gears", "gears/%s")

    @JvmField
    val GEM = HTTagPrefix("gems", "gems/%s")

    @JvmField
    val INGOT = HTTagPrefix("ingots", "ingots/%s")

    @JvmField
    val NUGGET = HTTagPrefix("nuggets", "nuggets/%s")

    @JvmField
    val RAW_MATERIALS = HTTagPrefix("raw_materials", "raw_materials/%s")

    /**
     * @since 26.1.13
     */
    @JvmField
    val SMALL_DUST = HTTagPrefix("small_dusts", "small_dusts/%s")

    @JvmField
    val TINY = HTTagPrefix("tiny", "tiny/%s")
}
