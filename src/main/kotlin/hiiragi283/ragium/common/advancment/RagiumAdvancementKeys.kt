package hiiragi283.ragium.common.advancment

import hiiragi283.lib.advancement.AdvancementKey
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants

data object RagiumAdvancementKeys {
    @JvmStatic
    private fun create(path: String): AdvancementKey = AdvancementKey(RagiumAPI.id(path))

    @JvmStatic
    private fun create(vararg path: String): AdvancementKey = AdvancementKey(RagiumAPI.id(*path))

    @JvmField
    val ROOT: AdvancementKey = create("root")

    @JvmField
    val SOOTY_IRON: AdvancementKey = create("sooty_iron")

    // Mechanical
    @JvmField
    val MECHANICAL_MACHINE_PARTS: AdvancementKey = create("machine_parts", "mechanical")

    @JvmField
    val ASSEMBLER: AdvancementKey = create(RagiumConstants.ASSEMBLER)

    @JvmField
    val CRUSHER: AdvancementKey = create(RagiumConstants.CRUSHER)

    @JvmField
    val UPGRADE_STATION: AdvancementKey = create("upgrade_station")

    // Heat
    @JvmField
    val HEAT_MACHINE_PARTS: AdvancementKey = create("machine_parts", "heat")

    @JvmField
    val ALLOY_SMELTER: AdvancementKey = create(RagiumConstants.ALLOY_SMELTER)

    @JvmField
    val BLACK_STEEL: AdvancementKey = create("black_steel")

    @JvmField
    val FREEZER: AdvancementKey = create(RagiumConstants.FREEZER)

    @JvmField
    val MELTER: AdvancementKey = create(RagiumConstants.MELTER)

    // Chemical
    @JvmField
    val CHEMICAL_MACHINE_PARTS: AdvancementKey = create("machine_parts", "chemical")

    @JvmField
    val CHEMICAL_BATH: AdvancementKey = create(RagiumConstants.CHEMICAL_BATH)

    @JvmField
    val SULFURIC_ACID: AdvancementKey = create("sulfuric_acid")
}
