package hiiragi283.ragium.api.data

import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.ragium.api.RagiumAPI

/**
 * @author Hiiragi Tsubasa
 * @since 26.1.14
 */
interface HTMemoryDiscDataAccess {
    companion object {
        @JvmField
        val INSTANCE: HTMemoryDiscDataAccess = RagiumAPI.getService()
    }

    val memoryDiscItem: HTSimpleDeferredItem
}
