package hiiragi283.lib.multiblock

import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockGetter

/**
 * マルチブロックの構造が有効かどうか判定する[HTMultiblockAcceptor]の実装クラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
class HTMultiblockValidator(private val getter: BlockGetter, private val origin: BlockPos) : HTMultiblockAcceptor {
    var isValid: Boolean = true
        private set

    override fun add(x: Int, y: Int, z: Int, part: HTMultiblockPart): HTMultiblockValidator = apply {
        if (isValid) {
            isValid = part.test(getter, origin.offset(x, y, z))
        }
    }
}
