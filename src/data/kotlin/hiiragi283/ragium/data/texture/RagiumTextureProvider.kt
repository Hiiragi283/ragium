package hiiragi283.ragium.data.texture

import hiiragi283.lib.data.texture.HTTextureProvider
import hiiragi283.ragium.api.RagiumAPI
import net.minecraft.data.PackOutput
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.ResourceManager
import java.awt.image.BufferedImage

class RagiumTextureProvider(output: PackOutput, existingResources: ResourceManager) : HTTextureProvider(output, RagiumAPI.MOD_ID, existingResources) {
    override fun generate(output: (Identifier, BufferedImage) -> Unit) {
    }
}
