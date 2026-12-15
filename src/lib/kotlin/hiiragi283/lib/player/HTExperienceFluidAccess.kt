package hiiragi283.lib.player

import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.ragium.api.RagiumAPI

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.18
 */
interface HTExperienceFluidAccess {
    companion object {
        @JvmField
        val INSTANCE: HTExperienceFluidAccess = RagiumAPI.getService()
    }

    val experience: HTFluidContent
    val eldritch: HTFluidContent
}
