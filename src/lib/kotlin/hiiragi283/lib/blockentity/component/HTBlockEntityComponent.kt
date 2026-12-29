package hiiragi283.lib.blockentity.component

import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.neoforged.neoforge.common.util.ValueIOSerializable

/**
 * 参考 : [Mekanism - ITileComponent](https://github.com/mekanism/Mekanism/blob/26.4/src/main/java/mekanism/common/tile/component/ITileComponent.java)
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
interface HTBlockEntityComponent : ValueIOSerializable {
    // Network
    /**
     * 更新時に値を書き込みます。
     * @param output 値の書き込み先
     */
    fun writeReducedUpdateTag(output: ValueOutput) {}

    /**
     * 更新時に値を読み取ります。
     * @param input 値の読み取り元
     */
    fun readUpdateTag(input: ValueInput) {}

    // Component
    fun collectImplicitComponents(components: DataComponentMap.Builder) {}

    fun applyImplicitComponents(components: DataComponentGetter) {}

    // Invalidation
    fun onRemoved() {}
}
