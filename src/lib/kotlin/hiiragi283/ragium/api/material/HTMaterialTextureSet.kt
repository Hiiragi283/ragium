package hiiragi283.ragium.api.material

import hiiragi283.ragium.api.RagiumAPI
import net.minecraft.resources.Identifier
import java.awt.image.BufferedImage

/**
 * テクスチャを生成する際のプリセットを表すクラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
interface HTMaterialTextureSet {
    companion object {
        @JvmField
        val DEFAULT: HTMaterialTextureSet = Default

        @JvmField
        val DULL = HTMaterialTextureSet("dull", DEFAULT)

        @JvmField
        val SHINE = HTMaterialTextureSet("shine", DEFAULT)

        /**
         * @since 26.1.19
         */
        @JvmField
        val STEEL = HTMaterialTextureSet("steel", SHINE)

        @JvmField
        val MYSTICAL = HTMaterialTextureSet("mystical", SHINE)
    }

    fun getPartTexture(part: HTPart, factory: (Identifier) -> Result<BufferedImage>): Result<BufferedImage>

    data object Default : HTMaterialTextureSet {
        override fun getPartTexture(part: HTPart, factory: (Identifier) -> Result<BufferedImage>): Result<BufferedImage> =
            RagiumAPI.id("material_set", "default", part.textureName).let(factory)
    }

    @JvmRecord
    data class Delegated(val name: String, val parent: HTMaterialTextureSet) : HTMaterialTextureSet {
        override fun getPartTexture(part: HTPart, factory: (Identifier) -> Result<BufferedImage>): Result<BufferedImage> =
            RagiumAPI.id("material_set", name, part.textureName)
                .let(factory)
                .recoverCatching {
                    parent.getPartTexture(part, factory).getOrThrow()
                }
    }
}

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
fun HTMaterialTextureSet(name: String): HTMaterialTextureSet = HTMaterialTextureSet(name, HTMaterialTextureSet.DEFAULT)

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.19
 */
fun HTMaterialTextureSet(name: String, parent: HTMaterialTextureSet): HTMaterialTextureSet = HTMaterialTextureSet.Delegated(name, parent)
