package hiiragi283.lib.data.texture

import com.google.common.hash.Hashing
import hiiragi283.lib.resource.modifyPath
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.Util
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.concurrent.CompletableFuture
import javax.imageio.ImageIO

/**
 * @author codex
 * @since 26.1.19
 */
abstract class HTTextureProvider(output: PackOutput, val modId: String, val existingResources: ResourceManager) : DataProvider {
    private val pathProvider: PackOutput.PathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures")

    final override fun run(cache: CachedOutput): CompletableFuture<*> = CompletableFuture.runAsync(
        {
            val generated: MutableSet<Identifier> = mutableSetOf()
            generate { id: Identifier, image: BufferedImage ->
                check(generated.add(id)) { "Duplicate texture: $id" }
                val bytes: ByteArray = encode(image)
                cache.writeIfNeeded(pathProvider.file(id, "png"), bytes, Hashing.sha1().hashBytes(bytes))
            }
        },
        Util.backgroundExecutor(),
    )

    protected abstract fun generate(output: (Identifier, BufferedImage) -> Unit)

    private fun encode(image: BufferedImage): ByteArray = ByteArrayOutputStream().use { stream: ByteArrayOutputStream ->
        check(ImageIO.write(image, "png", stream)) { "Failed to encode PNG" }
        stream.toByteArray()
    }

    override fun getName(): String = "Textures - $modId"

    // Extensions
    protected fun readTexture(id: Identifier): BufferedImage = id.modifyPath { "textures/$it.png" }
        .let(existingResources::open)
        .use { stream: InputStream -> requireNotNull(ImageIO.read(stream)) { "Failed to read texture: $id" } }

    protected inline fun <T> BufferedImage.withGraphics(action: Graphics2D.() -> T): T {
        val graphics: Graphics2D = createGraphics()
        try {
            return graphics.action()
        } finally {
            graphics.dispose()
        }
    }

    protected inline fun <T> BufferedImage.withPixelGraphics(action: Graphics2D.() -> T): T = withGraphics {
        setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR)
        setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF)
        action()
    }
}
