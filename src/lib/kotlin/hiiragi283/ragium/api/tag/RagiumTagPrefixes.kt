package hiiragi283.ragium.api.tag

import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.ragium.api.RagiumAPI

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.18
 */
data object RagiumTagPrefixes {
    @JvmField
    val MINING_DRILL = HTTagPrefix("mining_drills", "mining_drills/%s", RagiumAPI.MOD_ID)
}
