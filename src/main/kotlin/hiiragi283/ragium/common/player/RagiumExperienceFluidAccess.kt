package hiiragi283.ragium.common.player

import hiiragi283.lib.player.HTExperienceFluidAccess
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.ragium.common.fluid.RagiumFluids

class RagiumExperienceFluidAccess : HTExperienceFluidAccess {
    override val experience: HTFluidContent get() = RagiumFluids.EXPERIENCE
    override val eldritch: HTFluidContent get() = RagiumFluids.ELDRITCH_FLUX
}
