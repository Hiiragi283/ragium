package hiiragi283.ragium.common.advancment

import hiiragi283.lib.advancement.AdvancementKey
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.machine.HTMachineType
import hiiragi283.ragium.api.material.RagiumMaterial

data object RagiumAdvancementKeys {
    @JvmStatic
    private fun create(path: String): AdvancementKey = AdvancementKey(RagiumAPI.id(path))

    @JvmStatic
    private fun create(path: String, vararg path1: String): AdvancementKey = AdvancementKey(RagiumAPI.id(path, *path1))

    @JvmStatic
    private fun create(material: HTMaterialLike): AdvancementKey = create(material.materialName)

    @JvmField
    val ROOT: AdvancementKey = create("root")

    @JvmField
    val UPGRADE_STATION: AdvancementKey = create("upgrade_station")

    @JvmField
    val MACHINE_PARTS: Map<HTMachineType, AdvancementKey> = HTMachineType.entries
        .associateWith { machineType: HTMachineType -> create("machine_parts", machineType.materialName) }

    @JvmField
    val SOOTY_IRON: AdvancementKey = create(RagiumMaterial.Alloy.SOOTY_IRON)

    @JvmField
    val INVAR: AdvancementKey = create(RagiumMaterial.Alloy.INVAR)

    @JvmField
    val BLACK_STEEL: AdvancementKey = create(RagiumMaterial.Alloy.BLACK_STEEL)

    // Mechanical
    @JvmField
    val ASSEMBLER: AdvancementKey = create(RagiumConstants.ASSEMBLER)

    @JvmField
    val CRUSHER: AdvancementKey = create(RagiumConstants.CRUSHER)

    @JvmField
    val PULVERIZER: AdvancementKey = create(RagiumConstants.PULVERIZER)

    // Heat
    @JvmField
    val SMELTER: AdvancementKey = create(RagiumConstants.SMELTER)

    @JvmField
    val ALLOY_SMELTER: AdvancementKey = create(RagiumConstants.ALLOY_SMELTER)

    // Chemical
    @JvmField
    val CHEMICAL_REACTOR: AdvancementKey = create(RagiumConstants.CHEMICAL_REACTOR)

    @JvmField
    val PLASTIC: AdvancementKey = create("plastic")

    // Resource
    @JvmField
    val BREWERY: AdvancementKey = create(RagiumConstants.BREWERY)

    // Electric
    @JvmField
    val SCANNER: AdvancementKey = create(RagiumConstants.SCANNER)

    @JvmField
    val RECONSTRUCTOR: AdvancementKey = create(RagiumConstants.RECONSTRUCTOR)

    @JvmField
    val ELDRITCH: AdvancementKey = create("eldritch")

    // Arcane
    @JvmField
    val ENCHANTER: AdvancementKey = create(RagiumConstants.ENCHANTER)

    // End Game
    @JvmField
    val RAGINITE: AdvancementKey = create(RagiumMaterial.Other.RAGINITE)

    @JvmField
    val RAGIUM: AdvancementKey = create(RagiumMaterial.Metal.RAGIUM)

    @JvmField
    val RAGIUM_SABER: AdvancementKey = create("ragium_saber")
}
