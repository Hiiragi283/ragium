package hiiragi283.ragium.common.data

import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.ragium.api.data.HTMemoryDiscDataAccess
import hiiragi283.ragium.common.item.RagiumItems

class RagiumMemoryDiscDataAccess : HTMemoryDiscDataAccess {
    override val memoryDiscItem: HTSimpleDeferredItem get() = RagiumItems.MEMORY_DISC
}
