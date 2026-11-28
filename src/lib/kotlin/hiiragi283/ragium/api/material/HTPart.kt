package hiiragi283.ragium.api.material

import hiiragi283.lib.data.lang.HTLangPatternProvider
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.tag.HTTagPrefix

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
sealed interface HTPart : HTLangPatternProvider {
    val tagPrefix: HTTagPrefix

    fun createName(material: HTMaterialLike): String
}

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.5
 */
sealed interface HTBlockPart : HTPart {
    companion object {
        @JvmField
        val entries: Sequence<HTBlockPart> = sequence {
            yieldAll(HTOreBlockPart.entries)
            yieldAll(HTStorageBlockPart.entries)
        }
    }
}

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.5
 */
enum class HTOreBlockPart(provider: HTLangPatternProvider) :
    HTBlockPart,
    HTLangPatternProvider by provider {
    STONE("%s Ore", "%s鉱石"),
    DEEPSLATE("Deepslate %s Ore", "深層%s鉱石"),
    NETHER("Nether %s Ore", "ネザー%s鉱石"),
    END("End %s Ore", "エンド%s鉱石"),
    ;

    constructor(enPattern: String, jaPattern: String) : this(HTLangPatternProvider(enPattern, jaPattern))

    override val tagPrefix: HTTagPrefix = CommonTagPrefixes.ORE

    override fun createName(material: HTMaterialLike): String = buildString {
        when (this@HTOreBlockPart) {
            STONE -> append("ore/")
            DEEPSLATE -> append("deepslate_ore/")
            NETHER -> append("nether_ore/")
            END -> append("end_ore/")
        }
        append(material.materialName)
    }
}

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.5
 */
enum class HTStorageBlockPart(provider: HTLangPatternProvider) :
    HTBlockPart,
    HTLangPatternProvider by provider {
    RAW("Block of Raw %s", "%sの原石ブロック"),
    DEFAULT("Block of %s", "%sブロック"),
    ;

    constructor(enPattern: String, jaPattern: String) : this(HTLangPatternProvider(enPattern, jaPattern))

    override val tagPrefix: HTTagPrefix = CommonTagPrefixes.STORAGE_BLOCK

    override fun createName(material: HTMaterialLike): String = buildString {
        append("storage_block/")
        if (this@HTStorageBlockPart == RAW) {
            append("raw_")
        }
        append(material.materialName)
    }
}

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
enum class HTItemPart(private val idPattern: String, override val tagPrefix: HTTagPrefix, provider: HTLangPatternProvider) :
    HTPart,
    HTLangPatternProvider by provider {
    // Ore
    RAW("raw_%s", CommonTagPrefixes.RAW_MATERIALS, "Raw %s", "%sの原石"),

    /**
     * @since 26.1.13
     */
    CRUSHED_ORES("crushed_%s_ore", CommonTagPrefixes.CRUSHED_ORES, "Crushed %s Ore", "粉砕された%s鉱石"),

    // Dust
    DUST("%s_dust", CommonTagPrefixes.DUST, "%s Dust", "%sの粉"),

    /**
     * @since 26.1.13
     */
    SMALL_DUST("small_%s_dust", CommonTagPrefixes.SMALL_DUST, "Small %s Dust", "小さな%sの粉"),

    // Base
    GEM("%s", CommonTagPrefixes.GEM, HTLangPatternProvider.IDENTITY),
    INGOT("%s_ingot", CommonTagPrefixes.INGOT, "%s Ingot", "%sインゴット"),

    // Small Base
    TINY("tiny_%s", CommonTagPrefixes.TINY, "Tiny %s", "小さな%s"),
    NUGGET("%s_nugget", CommonTagPrefixes.NUGGET, "%s Nugget", "%sナゲット"),

    // Part
    GEAR("%s_gear", CommonTagPrefixes.GEAR, "%s Gear", "%sの歯車"),
    ;

    constructor(idPattern: String, tagPrefix: HTTagPrefix, enPattern: String, jaPattern: String) : this(
        idPattern,
        tagPrefix,
        HTLangPatternProvider(enPattern, jaPattern),
    )

    override fun createName(material: HTMaterialLike): String = idPattern.replace("%s", material.materialName)
}
