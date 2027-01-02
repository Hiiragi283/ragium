package hiiragi283.ragium.common.item.component

import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.ragium.api.material.RagiumMaterial
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ToolMaterial

data object RagiumToolMaterials {
    @JvmField
    val SOOTY_IRON: ToolMaterial = copyOf(ToolMaterial.IRON, CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.SOOTY_IRON, durability = 500)

    @JvmField
    val STEEL: ToolMaterial = copyOf(ToolMaterial.IRON, CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.INVAR, durability = 1000)

    @JvmField
    val INVAR: ToolMaterial = copyOf(ToolMaterial.IRON, CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.INVAR, durability = 750, speed = 8f)

    @JvmField
    val BLACK_STEEL: ToolMaterial = copyOf(ToolMaterial.DIAMOND, CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.BLACK_STEEL)

    @JvmStatic
    fun copyOf(
        parent: ToolMaterial,
        prefix: HTTagPrefix,
        material: HTMaterialLike,
        durability: Int = parent.durability,
        speed: Float = parent.speed,
        attackDamageBonus: Float = parent.attackDamageBonus,
        enchantmentValue: Int = parent.enchantmentValue,
    ): ToolMaterial = copyOf(parent, prefix.itemTagKey(material), durability, speed, attackDamageBonus, enchantmentValue)

    @JvmStatic
    fun copyOf(
        parent: ToolMaterial,
        repairItems: TagKey<Item>,
        durability: Int = parent.durability,
        speed: Float = parent.speed,
        attackDamageBonus: Float = parent.attackDamageBonus,
        enchantmentValue: Int = parent.enchantmentValue,
    ): ToolMaterial = ToolMaterial(parent.incorrectBlocksForDrops, durability, speed, attackDamageBonus, enchantmentValue, repairItems)
}
