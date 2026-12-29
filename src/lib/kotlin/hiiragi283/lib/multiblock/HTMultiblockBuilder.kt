package hiiragi283.lib.multiblock

import net.minecraft.core.BlockPos

/**
 * マルチブロックに含まれる座標を取得する[HTMultiblockAcceptor]の実装クラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
class HTMultiblockBuilder(private val origin: BlockPos) : HTMultiblockAcceptor {
    val positions: Set<BlockPos> field: MutableSet<BlockPos> = mutableSetOf()

    override fun add(x: Int, y: Int, z: Int, part: HTMultiblockPart): HTMultiblockBuilder = apply { positions += origin.offset(x, y, z) }
}
