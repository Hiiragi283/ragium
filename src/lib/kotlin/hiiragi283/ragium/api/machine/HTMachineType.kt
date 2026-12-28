package hiiragi283.ragium.api.machine

import hiiragi283.lib.data.lang.HTLangName
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.ragium.api.RagiumAPI

/**
 * Ragiumで追加される機械のカテゴリを表すクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
@JvmRecord
data class HTMachineType(override val materialName: String) :
    HTMaterialLike,
    Comparable<HTMachineType> {
    companion object {
        @JvmField
        val GENERATOR_PREFIX = HTTagPrefix("generators", "generators/%s", RagiumAPI.MOD_ID)

        @JvmField
        val PROCESSOR_PREFIX = HTTagPrefix("processors", "processor/%s", RagiumAPI.MOD_ID)

        @JvmField
        val MECHANICAL: HTMachineType = HTMachineType("mechanical")

        @JvmField
        val HEAT: HTMachineType = HTMachineType("heat")

        @JvmField
        val CHEMICAL: HTMachineType = HTMachineType("chemical")

        @JvmField
        val RESOURCE: HTMachineType = HTMachineType("resource")

        @JvmField
        val ELECTRONICS: HTMachineType = HTMachineType("electronics")

        @JvmField
        val ARCANE: HTMachineType = HTMachineType("arcane")

        @JvmField
        val entries: Sequence<HTMachineType> = sequenceOf(MECHANICAL, HEAT, CHEMICAL, RESOURCE, ELECTRONICS, ARCANE)

        @JvmField
        val TRANSLATED_NAMES: Map<HTMachineType, HTLangName> = mapOf(
            MECHANICAL to HTLangName("Mechanical", "機械加工"),
            HEAT to HTLangName("Heat", "熱"),
            CHEMICAL to HTLangName("Chemical", "化学"),
            RESOURCE to HTLangName("Resource", "資源"),
            ELECTRONICS to HTLangName("Electronics", "電子"),
            ARCANE to HTLangName("Arcane", "神秘"),
        )
    }

    override fun compareTo(other: HTMachineType): Int = this.materialName.compareTo(other.materialName)
}
