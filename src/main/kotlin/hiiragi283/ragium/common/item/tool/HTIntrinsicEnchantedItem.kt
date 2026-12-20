package hiiragi283.ragium.common.item.tool

import hiiragi283.lib.item.component.buildItemEnchantments
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemInstance
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments

class HTIntrinsicEnchantedItem(private val key: ResourceKey<Enchantment>, properties: Properties) : Item(properties) {
    override fun supportsEnchantment(stack: ItemStack, enchantment: Holder<Enchantment>): Boolean =
        super.supportsEnchantment(stack, enchantment) && !enchantment.`is`(key)

    override fun getEnchantmentLevel(stack: ItemInstance, enchantment: Holder<Enchantment>): Int = when {
        enchantment.`is`(key) -> enchantment.value().maxLevel
        else -> super.getEnchantmentLevel(stack, enchantment)
    }

    override fun getAllEnchantments(stack: ItemStack, lookup: HolderLookup.RegistryLookup<Enchantment>): ItemEnchantments =
        buildItemEnchantments(super.getAllEnchantments(stack, lookup)) {
            val holder: Holder.Reference<Enchantment> = lookup.getOrThrow(key)
            set(holder, holder.value().maxLevel)
        }
}
