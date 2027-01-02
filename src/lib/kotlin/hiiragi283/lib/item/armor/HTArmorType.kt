package hiiragi283.lib.item.armor

import hiiragi283.lib.data.lang.HTLangPatternProvider
import hiiragi283.lib.tag.HTMaterialLike
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.Item
import net.minecraft.world.item.equipment.ArmorType

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
enum class HTArmorType(val armorTag: TagKey<Item>, provider: HTLangPatternProvider) :
    StringRepresentable,
    HTLangPatternProvider by provider {
    HELMET(ItemTags.HEAD_ARMOR, "%s Helmet", "%sのヘルメット"),
    CHESTPLATE(ItemTags.CHEST_ARMOR, "%s Chestplate", "%sのチェストプレート"),
    LEGGINGS(ItemTags.LEG_ARMOR, "%s Leggings", "%sのレギンス"),
    BOOTS(ItemTags.FOOT_ARMOR, "%ss Boots", "%sのブーツ"),
    ;

    constructor(armorTag: TagKey<Item>, enPattern: String, jaPattern: String) : this(
        armorTag,
        HTLangPatternProvider(enPattern, jaPattern),
    )

    fun asVanilla(): ArmorType = when (this) {
        HELMET -> ArmorType.HELMET
        CHESTPLATE -> ArmorType.CHESTPLATE
        LEGGINGS -> ArmorType.LEGGINGS
        BOOTS -> ArmorType.BOOTS
    }

    fun createPath(name: String): String = "${name}_$serializedName"

    fun createPath(material: HTMaterialLike): String = createPath(material.materialName)

    override fun getSerializedName(): String = name.lowercase()
}
