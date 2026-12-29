package hiiragi283.lib.data.texture

import com.google.common.hash.Hashing
import hiiragi283.lib.HTConstants
import hiiragi283.lib.resource.modifyPath
import hiiragi283.lib.resource.toId
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.ARGB
import net.minecraft.util.Util
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.nio.file.Path
import java.util.concurrent.CompletableFuture
import javax.imageio.ImageIO

/**
 * @author codex
 * @since 26.1.19
 */
abstract class HTTextureProvider(output: PackOutput, val modId: String, val existingResources: ResourceManager) : DataProvider {
    companion object {
        @JvmStatic
        private val PALETTE_REGEX = Regex("\\s+")
    }

    private val pathProvider: PackOutput.PathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, HTConstants.TEXTURES)
    private val textures: MutableMap<Identifier, BufferedImage> = hashMapOf()

    @Suppress("DEPRECATION")
    final override fun run(cache: CachedOutput): CompletableFuture<*> {
        generate { id: Identifier, image: BufferedImage -> check(textures.put(id, image) == null) { "Duplicate texture: $id" } }
        return CompletableFuture.allOf(
            *textures.entries.map { (id: Identifier, image: BufferedImage) ->
                val path: Path = pathProvider.file(id, "png")
                CompletableFuture.runAsync(
                    {
                        try {
                            val bytes: ByteArray = encode(image)
                            cache.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes))
                        } catch (e: IOException) {
                            DataProvider.LOGGER.error("Failed to save file to {}", path, e)
                        }
                    },
                    Util.backgroundExecutor(),
                )
            }.toTypedArray(),
        )
    }

    protected abstract fun generate(output: (Identifier, BufferedImage) -> Unit)

    private fun encode(image: BufferedImage): ByteArray = ByteArrayOutputStream().use { stream: ByteArrayOutputStream ->
        check(ImageIO.write(image, "png", stream)) { "Failed to encode PNG" }
        stream.toByteArray()
    }

    override fun getName(): String = "Textures - $modId"

    //    Texture    //

    protected fun id(path: String): Identifier = modId.toId(path)

    protected fun id(path: String, vararg path1: String): Identifier = modId.toId(path, *path1)

    protected fun readTexture(id: Identifier): Result<BufferedImage> = runCatching {
        id.modifyPath { "textures/$it.png" }
            .let(existingResources::open)
            .use { stream: InputStream -> requireNotNull(ImageIO.read(stream)) { "Failed to read texture: $id" } }
    }

    protected fun createImage(width: Int, height: Int, builderAction: BufferedImage.() -> Unit): BufferedImage =
        BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB).apply(builderAction)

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

    // mapPixels
    protected fun BufferedImage.mapPixels(transform: (Int) -> Int): BufferedImage {
        val pixels: IntArray = getRGB(0, 0, width, height, null, 0, width)
        for (index: Int in pixels.indices) {
            pixels[index] = transform(pixels[index])
        }
        return createImage(width, height) { setRGB(0, 0, width, height, pixels, 0, width) }
    }

    protected fun BufferedImage.multiplyColor(color: Int): BufferedImage = mapPixels { pixel: Int -> ARGB.multiply(pixel, ARGB.opaque(color)) }

    protected fun BufferedImage.replacePalette(palette: Map<Int, Int>): BufferedImage = mapPixels { pixel: Int ->
        val rgb: Int = pixel and 0xFFFFFF
        val replaced: Int = palette[rgb] ?: rgb
        ARGB.color(ARGB.alpha(pixel), replaced)
    }

    protected fun BufferedImage.gradientMap(
        shadow: Int,
        highlight: Int,
        min: Int = 0,
        max: Int = 255,
        lerp: (Float, Int, Int) -> Int = ARGB::srgbLerp,
    ): BufferedImage = mapPixels { pixel: Int ->
        val brightness: Int = ARGB.red(pixel)
        val brightness1: Float = normalize(brightness, min, max)
        val color: Int = lerp(brightness1, shadow, highlight)
        ARGB.color(ARGB.alpha(pixel), color)
    }

    //    Color    //

    private val colorCache: MutableMap<Identifier, IntArray> = hashMapOf()

    protected fun getOrCreateColors(id: Identifier): IntArray = colorCache.computeIfAbsent(id) { _ ->
        existingResources.open(id.modifyPath { "palettes/$it.gpl" }).use { inputStream: InputStream ->
            inputStream.bufferedReader().use { bufferedReader: BufferedReader ->
                val lines: List<String> = bufferedReader.lines().toList()
                val paletteId = "GIMP Palette"
                check(lines.firstOrNull() == paletteId) { "First line must be \"$paletteId\"" }
                lines
                    .filterNot { it == paletteId || it.startsWith("Name") || it.startsWith("Columns") }
                    .map { it.split(PALETTE_REGEX, limit = 4).take(3).map(String::toInt) }
                    .map { (red: Int, green: Int, blue: Int) -> ARGB.color(red, green, blue) }
                    .toIntArray()
            }
        }
    }

    fun normalize(pixel: Int, min: Int, max: Int): Float {
        require(min <= max)
        if (min == max) return 0.5f
        return ((pixel - min).toFloat() / (max - min)).coerceIn(0f, 1f)
    }
}
