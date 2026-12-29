package hiiragi283.lib.multiblock

import net.minecraft.core.Direction

/**
 * マルチブロックの構造を生成するインターフェースです。
 *
 * 参照 : [TechReborn - MultiblockWriter](https://github.com/TechReborn/TechReborn/blob/26.4.1/RebornCore/src/main/java/reborncore/common/blockentity/MultiblockWriter.java)
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
fun interface HTMultiblockAcceptor {
    fun add(x: Int, y: Int, z: Int, part: HTMultiblockPart): HTMultiblockAcceptor

    // Extensions

    /**
     * 指定した範囲内を[part]で埋めます。
     */
    fun fill(x: IntRange, y: IntRange, z: IntRange, part: HTMultiblockPart): HTMultiblockAcceptor = apply {
        for (i: Int in x) {
            for (j: Int in y) {
                for (k: Int in z) {
                    add(i, j, k, part)
                }
            }
        }
    }

    /**
     * x軸方向でリング状に配置します。
     */
    fun ringX(x: Int, y: IntRange, z: IntRange, part: HTMultiblockPart, hole: HTMultiblockPart): HTMultiblockAcceptor = apply {
        for (i: Int in y) {
            for (j: Int in z) {
                if ((i == y.first || i == y.last) && (j == z.first || j == z.last)) {
                    add(x, i, j, part)
                } else {
                    add(x, i, j, hole)
                }
            }
        }
    }

    /**
     * y軸方向でリング状に配置します。
     */
    fun ringY(x: IntRange, y: Int, z: IntRange, part: HTMultiblockPart, hole: HTMultiblockPart): HTMultiblockAcceptor = apply {
        for (i: Int in x) {
            for (j: Int in z) {
                if ((i == x.first || i == x.last) && (j == z.first || j == z.last)) {
                    add(i, y, j, part)
                } else {
                    add(i, y, j, hole)
                }
            }
        }
    }

    /**
     * z軸方向でリング状に配置します。
     */
    fun ringZ(x: IntRange, y: IntRange, z: Int, part: HTMultiblockPart, hole: HTMultiblockPart): HTMultiblockAcceptor = apply {
        for (i: Int in x) {
            for (j: Int in y) {
                if ((i == x.first || i == x.last) && (j == y.first || j == y.last)) {
                    add(i, j, z, part)
                } else {
                    add(i, j, z, hole)
                }
            }
        }
    }

    /**
     * 指定した数値だけ座標を移動します。
     */
    fun translate(offsetX: Int, offsetY: Int, offsetZ: Int): HTMultiblockAcceptor =
        HTMultiblockAcceptor { x: Int, y: Int, z: Int, part: HTMultiblockPart -> add(x + offsetX, y + offsetY, z + offsetZ, part) }

    /**
     * 時計回りに構造を回転します。
     */
    fun rotate(): HTMultiblockAcceptor = HTMultiblockAcceptor { x: Int, y: Int, z: Int, part: HTMultiblockPart -> add(-z, y, x, part) }

    fun rotate(direction: Direction): HTMultiblockAcceptor = when (direction) {
        Direction.NORTH -> this.rotate().rotate().rotate()
        Direction.WEST -> this.rotate().rotate()
        Direction.SOUTH -> this.rotate()
        else -> this
    }
}
