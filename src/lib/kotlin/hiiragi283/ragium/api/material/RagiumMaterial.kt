package hiiragi283.ragium.api.material

import hiiragi283.lib.data.lang.HTLangName
import hiiragi283.lib.tag.HTMaterialLike

sealed interface RagiumMaterial :
    HTMaterialLike,
    HTLangName {
    companion object {
        @JvmField
        val entries: Sequence<RagiumMaterial> = sequence {
            yieldAll(Fuel.entries)
            yieldAll(Gem.entries)
            yieldAll(MetalLike.entries)
            yieldAll(DustLike.entries)
        }

        @JvmField
        val COMPARATOR: Comparator<RagiumMaterial> = compareBy(RagiumMaterial::materialName)
    }

    val palette: String get() = materialName

    val textureSet: HTMaterialTextureSet get() = HTMaterialTextureSet.DEFAULT

    enum class Fuel(langName: HTLangName) :
        RagiumMaterial,
        HTLangName by langName {
        // Minecraft
        COAL("Coal", "石炭"),
        CHARCOAL("Charcoal", "木炭"),

        // Common
        COAL_COKE("Coal Coke", "石炭コークス") {
            override val palette: String = "steel"
        },

        /**
         * @since 26.1.7
         */
        PITCH_COKE("Pitch Coke", "ピッチコークス") {
            override val palette: String = "silicon"
        },
        ;

        constructor(enName: String, jaName: String) : this(HTLangName(enName, jaName))

        override val materialName: String = name.lowercase()

        override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet("fuel")
    }

    enum class Gem(langName: HTLangName, override val textureSet: HTMaterialTextureSet) :
        RagiumMaterial,
        HTLangName by langName {
        // Minecraft
        LAPIS("Lapis", "ラピス", HTMaterialTextureSet("lapis")),
        QUARTZ("Quartz", "水晶", HTMaterialTextureSet("quartz", HTMaterialTextureSet.SHINE)),
        AMETHYST("Amethyst", "アメジスト", HTMaterialTextureSet("amethyst")),
        DIAMOND("Diamond", "ダイヤモンド", HTMaterialTextureSet("diamond")),
        EMERALD("Emerald", "エメラルド", HTMaterialTextureSet("emerald")),
        ECHO("Echo", "残響", HTMaterialTextureSet("echo")),
        // PRISMARINE("Prismarine", "プリズマリン"),

        // Common

        /**
         * @since 26.1.8
         */
        CINNABAR("Cinnabar", "辰砂", HTMaterialTextureSet.DULL), // HgS

        /**
         * @since 26.1.7
         */
        FLUORITE("Fluorite", "蛍石", HTMaterialTextureSet.SHINE), // CaF2

        /**
         * @since 26.1.12
         */
        APATITE("Apatite", "燐灰石", HTMaterialTextureSet("lapis", HTMaterialTextureSet.DULL)), // Ca3(PO4)2
        ;

        constructor(enName: String, jaName: String, textureSet: HTMaterialTextureSet) : this(HTLangName(enName, jaName), textureSet)

        override val materialName: String = name.lowercase()
    }

    /**
     * @since 26.1.8
     */
    sealed interface MetalLike : RagiumMaterial {
        companion object {
            @JvmField
            val entries: Sequence<MetalLike> = sequence {
                yieldAll(Metal.entries)
                yieldAll(Alloy.entries)
            }
        }
    }

    enum class Metal(langName: HTLangName) :
        MetalLike,
        HTLangName by langName {
        // Minecraft
        COPPER("Copper", "銅") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.SHINE
        },
        IRON("Iron", "鉄"),
        GOLD("Gold", "金"),

        // Common

        /**
         * @since 26.1.7
         */
        ALUMINUM("Aluminum", "アルミニウム") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.SHINE
        },

        /**
         * @since 26.1.11
         */
        NICKEL("Nickel", "ニッケル"),

        /**
         * 他modとの連携用
         * @since 26.1.19
         */
        ZINC("Zinc", "亜鉛") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        },

        /**
         * @since 26.1.11
         */
        SILVER("Silver", "銀") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.SHINE
        },

        /**
         * 他modとの連携用
         * @since 26.1.20
         */
        PLATINUM("Platinum", "白金") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.MYSTICAL
        },

        /**
         * 他modとの連携用
         * @since 26.1.19
         */
        LEAD("Lead", "鉛") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        },

        // Ragium

        /**
         * @since 26.1.14
         */
        RAGIUM("Ragium", "ラギウム") {
            override val palette: String = "raginite"
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.MYSTICAL
        },
        ;

        constructor(enName: String, jaName: String) : this(HTLangName(enName, jaName))

        override val materialName: String = name.lowercase()

        val isVanilla: Boolean get() = this == COPPER || this == IRON || this == GOLD
    }

    enum class Alloy(langName: HTLangName) :
        MetalLike,
        HTLangName by langName {
        // Minecraft
        NETHERITE("Netherite", "ネザライト"),

        // Common

        /**
         * @since 26.1.11
         */
        CONSTANTAN("Constantan", "コンスタンタン"),

        /**
         * 他modとの連携用
         * @since 26.1.20
         */
        STEEL("Steel", "鋼鉄") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.STEEL
        },

        /**
         * @since 26.1.14
         */
        INVAR("Invar", "インバー") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.STEEL
        },

        /**
         * @since 26.1.20
         */
        STAINLESS_STEEL("Stainless Steel", "ステンレス鋼") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.STEEL
        },

        // Ragium

        /**
         * @since 26.1.3
         */
        SOOTY_IRON("Sooty Iron", "煤鉄") {
            override val palette: String = "black"
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        },

        /**
         * @since 26.1.3
         */
        BLACK_STEEL("Black Steel", "黒鋼") {
            override val palette: String = "black"
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.STEEL
        },
        ;

        constructor(enName: String, jaName: String) : this(HTLangName(enName, jaName))

        override val materialName: String = name.lowercase()
    }

    /**
     * @since 26.1.8
     */
    sealed interface DustLike : RagiumMaterial {
        companion object {
            @JvmField
            val entries: Sequence<DustLike> = sequence {
                yieldAll(Chemical.entries)
                yieldAll(Other.entries)
            }
        }
    }

    enum class Chemical(langName: HTLangName, customName: String?) :
        DustLike,
        HTLangName by langName {
        // Common
        CARBON("Carbon", "炭素") {
            override val palette: String = "black"
        }, // C

        /**
         * @since 26.1.19
         */
        ALKALI_HYDROXIDE("Alkali Hydroxide", "水酸化アルカリ"), // MOH

        /**
         * @since 26.1.19
         */
        ALKALI_CARBONATE("Alkali Carbonate", "炭酸アルカリ"), // M2CO3

        /**
         * @since 26.1.19
         */
        ALKALI_NITRATE("Alkali Nitrate", "硝酸アルカリ"), // MNO3

        /**
         * @since 26.1.19
         */
        ALKALI_SULFATE("Alkali Sulfate", "硫酸アルカリ"), // M2SO4

        SALT("Salt", "食塩") {
            override val palette: String = "white"
        }, // NaCl

        /**
         * @since 26.1.7
         */
        BAUXITE("Bauxite", "ボーキサイト") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        }, // Al2O3

        /**
         * @since 26.1.7
         */
        ALUMINA("Alumina", "アルミナ") {
            override val palette: String = "aluminum"
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        }, // Al2O3

        /**
         * @since 26.1.7
         */
        SILICON("Silicon", "シリコン"), // Si

        SULFUR("Sulfur", "硫黄") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        }, // S

        /**
         * @since 26.1.9
         */
        ASH("Ash", "灰") {
            override val palette: String = "steel"
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        }, // K2CO3

        /**
         * @since 26.1.8
         */
        LIME("Lime", "石灰"), // CaCO3

        /**
         * @since 26.1.8
         */
        QUICK_LIME("Quick Lime", "生石灰") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        }, // CaO

        /**
         * @since 26.1.8
         */
        GYPSUM("Gypsum", "石膏") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        }, // CaSO4

        /**
         * @since 26.1.20
         */
        CHROMIUM("Chromium", "クロム") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.SHINE
        }, // Cr

        /**
         * @since 26.1.17
         */
        ENRICHED_URANIUM("Enriched Uranium", "濃縮ウラン", "uranium/enriched") {
            override val palette: String = "uranium"
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.SHINE
        },

        /**
         * @since 26.1.17
         */
        DEPLETED_URANIUM("Depleted Uranium", "劣化ウラン", "uranium/depleted") {
            override val palette: String = "uranium"
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        },
        ;

        constructor(enName: String, jaName: String, customName: String? = null) : this(HTLangName(enName, jaName), customName)

        override val materialName: String = customName ?: name.lowercase()
    }

    enum class Other(langName: HTLangName) :
        DustLike,
        HTLangName by langName {
        // Minecraft
        WOOD("Wood", "木") {
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        },
        PAPER("Paper", "紙") {
            override val palette: String = "white"
            override val textureSet: HTMaterialTextureSet = HTMaterialTextureSet.DULL
        },

        OBSIDIAN("Obsidian", "黒曜石"),
        REDSTONE("Redstone", "レッドストーン"),
        GLOWSTONE("Glowstone", "グロウストーン"),

        ENDER_PEARL("Ender Pearl", "エンダーパール"),

        // Ragium
        RAGINITE("Raginite", "ラギナイト"),
        ;

        constructor(enName: String, jaName: String) : this(HTLangName(enName, jaName))

        val isPulp: Boolean get() = this == WOOD || this == PAPER

        val hasExistingDust: Boolean get() = this == REDSTONE || this == GLOWSTONE

        override val materialName: String = name.lowercase()
    }
}
