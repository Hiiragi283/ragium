package hiiragi283.lib.multiblock

import hiiragi283.lib.registry.HTSimpleDeferredBlockAndItem
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import java.util.function.BiPredicate

/**
 * マルチブロックの構成要素を表すインターフェースです。
 * @author Hiiragi Tsubasa
 * @since 26.1.20
 */
interface HTMultiblockPart : BiPredicate<BlockGetter, BlockPos> {
    companion object {
        @Suppress("DEPRECATION")
        @JvmStatic
        fun single(block: Block): Single = Single(block.builtInRegistryHolder())

        @JvmStatic
        fun single(block: HTSimpleDeferredBlockAndItem): Single = Single(block.block)
    }

    /**
     * 指定された[getter]と[pos]から、構成要素が適切か判定します。
     */
    override fun test(getter: BlockGetter, pos: BlockPos): Boolean

    /**
     * プレビューに使用される[BlockState]を取得します。
     */
    fun getPreviewState(level: Level, pos: BlockPos): BlockState

    //    Any    //

    /**
     * 常に`true`を返す[HTMultiblockPart]の実装クラスです。
     * @author Hiiragi Tsubasa
     * @since 26.1.20
     */
    data object Any : HTMultiblockPart {
        override fun test(getter: BlockGetter, pos: BlockPos): Boolean = true

        override fun getPreviewState(level: Level, pos: BlockPos): BlockState = Blocks.AIR.defaultBlockState()
    }

    //    Empty    //

    /**
     * 対象座標が空かどうか判定する[HTMultiblockPart]の実装クラスです。
     * @author Hiiragi Tsubasa
     * @since 26.1.20
     */
    data object Empty : HTMultiblockPart {
        override fun test(getter: BlockGetter, pos: BlockPos): Boolean = getter.getBlockState(pos).isAir

        override fun getPreviewState(level: Level, pos: BlockPos): BlockState = Blocks.AIR.defaultBlockState()
    }

    //    Single    //

    /**
     * [Holder]に基づく[HTMultiblockPart]の実装クラスです。
     * @author Hiiragi Tsubasa
     * @since 26.1.20
     */
    @JvmRecord
    data class Single(val block: Holder<Block>) : HTMultiblockPart {
        override fun test(getter: BlockGetter, pos: BlockPos): Boolean = getter.getBlockState(pos).`is`(block)

        override fun getPreviewState(level: Level, pos: BlockPos): BlockState = block.value().defaultBlockState()
    }

    //    Listed    //

    /**
     * [HolderSet]に基づく[HTMultiblockPart]の実装クラスです。
     * @author Hiiragi Tsubasa
     * @since 26.1.20
     */
    @JvmRecord
    data class Listed(val blocks: HolderSet<Block>) : HTMultiblockPart {
        override fun test(getter: BlockGetter, pos: BlockPos): Boolean = getter.getBlockState(pos).`is`(blocks)

        override fun getPreviewState(level: Level, pos: BlockPos): BlockState = when (blocks.size()) {
            0 -> Blocks.AIR.defaultBlockState()

            1 -> blocks.first().value().defaultBlockState()

            else -> {
                val tickRate: Int = level.tickRateManager().tickrate().toInt()
                (blocks.size() * tickRate)
                    .let { level.gameTime % it }
                    .toInt()
                    .let { it / tickRate }
                    .let(blocks::get)
                    .value()
                    .defaultBlockState()
            }
        }
    }
}
