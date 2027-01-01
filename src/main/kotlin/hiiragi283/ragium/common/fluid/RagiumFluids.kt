package hiiragi283.ragium.common.fluid

import hiiragi283.lib.HTConstants
import hiiragi283.lib.color.HTColoredCollection
import hiiragi283.lib.registry.HTFluidContent
import hiiragi283.lib.registry.HTFluidContentRegister
import hiiragi283.lib.resource.toId
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.lib.util.Identity
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.common.item.HTPotionBucketItem
import hiiragi283.ragium.common.item.component.RagiumConsumables
import net.minecraft.core.component.DataComponents
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Items
import net.minecraft.world.level.pathfinder.PathType
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.common.SoundActions
import net.neoforged.neoforge.fluids.BaseFlowingFluid
import net.neoforged.neoforge.fluids.FluidType

data object RagiumFluids {
    @JvmField
    val REGISTER = HTFluidContentRegister(RagiumAPI.MOD_ID)

    @JvmStatic
    fun register(eventBus: IEventBus) {
        REGISTER.addAlias("calcium_hydroxide_solution", "limewater")
        REGISTER.addAlias(RagiumAPI.id("molten_blaze"), vanillaId("lava"))
        REGISTER.addAlias("chloride", "chlorine")
        REGISTER.addAlias("wood_tar", "creosote")
        REGISTER.addAlias("coal_tar", "creosote")
        REGISTER.addAlias("bleach", "chlorine")
        REGISTER.addAlias("ammonia", "nitric_acid")
        REGISTER.addAlias("sodium_hydroxide_solution", "alkali_hydroxide_solution")
        REGISTER.addAlias("natural_gas", "synthetic_gas")
        REGISTER.addAlias("resin", "glue")
        REGISTER.addAlias("synthetic_resin", "glue")
        REGISTER.addAlias("chlorine", "hydrogen_chloride")
        REGISTER.addAlias(RagiumAPI.id("salt_water"), vanillaId("water"))
        REGISTER.addAlias("enchanted_experience", "eldritch_flux")

        REGISTER.register(eventBus)
    }

    @JvmStatic
    private fun create(fill: SoundEvent, empty: SoundEvent): FluidType.Properties = FluidType.Properties
        .create()
        .sound(SoundActions.BUCKET_FILL, fill)
        .sound(SoundActions.BUCKET_EMPTY, empty)

    @JvmStatic
    private fun liquid(): FluidType.Properties = create(SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY)

    @JvmStatic
    private fun gaseous(): FluidType.Properties = liquid().canSwim(false).canExtinguish(false).supportsBoating(false).density(-1000)

    @JvmStatic
    private fun molten(lightLevel: Int = 15, temp: Int = 1300): FluidType.Properties =
        create(SoundEvents.BUCKET_FILL_LAVA, SoundEvents.BUCKET_EMPTY_LAVA)
            .lightLevel(lightLevel)
            .temperature(temp)

    @JvmStatic
    private val STICK_PROPERTY: Identity<BaseFlowingFluid.Properties> = { it.slopeFindDistance(4).levelDecreasePerBlock(2) }

    //    Vanilla    //

    @JvmField
    val EXPERIENCE: HTFluidContent.Flowing = REGISTER.registerFlowing("experience") { properties = liquid() }

    @JvmField
    val POTION: HTFluidContent.Virtual = REGISTER.registerVirtual(HTConstants.POTION) {
        properties = liquid()
        typeFactory = ::HTPotionFluidType
        bucketFactory = ::HTPotionBucketItem
        bucketProperties = {
            it
                .component(DataComponents.CONSUMABLE, RagiumConsumables.FLUID_BUCKET)
                .component(DataComponents.POTION_DURATION_SCALE, 4f)
                .usingConvertsTo(Items.BUCKET)
        }
    }

    @JvmField
    val DYES: HTColoredCollection<HTFluidContent.Flowing> = HTColoredCollection { color: DyeColor ->
        val name: String = color.serializedName
        REGISTER.registerFlowing("${name}_dye") {
            properties = liquid()
            typeFactory = { prop: FluidType.Properties -> HTDyedFluidType(color, prop) }
            fluidTag = HTCommonTags.Fluids.DYES[color].location()
            bucketTag = HTConstants.COMMON.toId("buckets", "dye", name)
        }
    }

    @JvmField
    val HONEY: HTFluidContent.Flowing = REGISTER.registerFlowing("honey") {
        properties = create(SoundEvents.HONEY_BLOCK_PLACE, SoundEvents.HONEY_BLOCK_BREAK)
        fluidProperties = STICK_PROPERTY
    }

    @JvmField
    val MUSHROOM_STEW: HTFluidContent.Virtual = REGISTER.registerVirtual("mushroom_stew") { properties = liquid() }

    @JvmField
    val MOLTEN_GLASS: HTFluidContent.Virtual = REGISTER.registerVirtual("molten_glass") { properties = molten() }

    //    Chemical    //

    // 1st
    // H
    @JvmField
    val HYDROGEN: HTFluidContent.Virtual = REGISTER.registerVirtual("hydrogen") { properties = gaseous() }

    @JvmField
    val STEAM: HTFluidContent.Virtual = REGISTER.registerVirtual("steam") { properties = gaseous() }

    // 2rd
    // C
    @JvmField
    val CARBON_DIOXIDE: HTFluidContent.Virtual = REGISTER.registerVirtual("carbon_dioxide") { properties = gaseous() }

    @JvmField
    val CREOSOTE: HTFluidContent.Virtual = REGISTER.registerVirtual("creosote") { properties = liquid() }

    @JvmField
    val SYNTHETIC_GAS: HTFluidContent.Virtual = REGISTER.registerVirtual("synthetic_gas") { properties = gaseous() }

    @JvmField
    val BLACK_LIQUOR: HTFluidContent.Virtual = REGISTER.registerVirtual("black_liquor") { properties = liquid() }

    @JvmField
    val PLANT_OIL: HTFluidContent.Virtual = REGISTER.registerVirtual("plant_oil") { properties = liquid() }

    @JvmField
    val ALCOHOL: HTFluidContent.Virtual = REGISTER.registerVirtual("alcohol") { properties = liquid() }

    @JvmField
    val ALDEHYDE: HTFluidContent.Virtual = REGISTER.registerVirtual("aldehyde") { properties = liquid() }

    @JvmField
    val AROMATIC_COMPOUND: HTFluidContent.Flowing = REGISTER.registerFlowing("aromatic_compound") {
        properties = liquid()
        typeFactory = { HTExplosiveFluidType(3f, it) }
    }

    @JvmField
    val CRUDE_OIL: HTFluidContent.Flowing = REGISTER.registerFlowing("crude_oil") {
        properties = molten()
            .canSwim(false)
            .pathType(PathType.LAVA)
            .density(3000)
            .viscosity(6000)
            .motionScale(0.0001)
        typeFactory = { HTExplosiveFluidType(2f, it) }

        fluidProperties = STICK_PROPERTY
    }

    @JvmField
    val SULFURIC_NAPHTHA: HTFluidContent.Flowing = REGISTER.registerFlowing("sulfuric_naphtha") {
        properties = liquid()
        typeFactory = { HTExplosiveFluidType(3f, it) }
    }

    @JvmField
    val NAPHTHA: HTFluidContent.Flowing = REGISTER.registerFlowing("naphtha") {
        properties = liquid()
        typeFactory = { HTExplosiveFluidType(3f, it) }
    }

    @JvmField
    val SULFURIC_FUEL: HTFluidContent.Flowing = REGISTER.registerFlowing("sulfuric_fuel") {
        properties = liquid()
        typeFactory = { HTExplosiveFluidType(4f, it) }
    }

    @JvmField
    val FUEL: HTFluidContent.Flowing = REGISTER.registerFlowing("fuel") {
        properties = liquid()
        typeFactory = { HTExplosiveFluidType(4f, it) }
    }

    @JvmField
    val MOLTEN_PLASTIC: HTFluidContent.Virtual = REGISTER.registerVirtual("molten_plastic") { properties = molten() }

    @JvmField
    val GLUE: HTFluidContent.Flowing = REGISTER.registerFlowing("glue") { properties = liquid() }

    // N
    @JvmField
    val NITRIC_ACID: HTFluidContent.Flowing = REGISTER.registerFlowing("nitric_acid") { properties = liquid() }

    @JvmField
    val LIQUID_EXPLOSIVE: HTFluidContent.Flowing = REGISTER.registerFlowing("liquid_explosive") {
        properties = liquid()
        typeFactory = { HTExplosiveFluidType(6f, it) }
    }

    // O
    @JvmField
    val OXYGEN: HTFluidContent.Virtual = REGISTER.registerVirtual("oxygen") { properties = gaseous() }

    // F
    @JvmField
    val HYDROGEN_FLUORIDE: HTFluidContent.Virtual = REGISTER.registerVirtual("hydrogen_fluoride") { properties = gaseous() }

    @JvmField
    val HYDROFLUORIC_ACID: HTFluidContent.Flowing = REGISTER.registerFlowing("hydrofluoric_acid") { properties = liquid() }

    // 3rd
    // Na
    @JvmField
    val HYDROXIDE_SOLUTION: HTFluidContent.Flowing = REGISTER.registerFlowing("alkali_hydroxide_solution") { properties = liquid() }

    @JvmField
    val SULFATE_SOLUTION: HTFluidContent.Flowing = REGISTER.registerFlowing("alkali_sulfate_solution") { properties = liquid() }

    // Al
    @JvmField
    val ALUMINA_SOLUTION: HTFluidContent.Virtual = REGISTER.registerVirtual("alumina_solution") { properties = liquid() }

    // P
    @JvmField
    val PHOSPHORIC_ACID: HTFluidContent.Virtual = REGISTER.registerVirtual("phosphoric_acid") { properties = liquid() }

    // S
    @JvmField
    val HYDROGEN_SULFIDE: HTFluidContent.Virtual = REGISTER.registerVirtual("hydrogen_sulfide") { properties = gaseous() }

    @JvmField
    val SULFUR_DIOXIDE: HTFluidContent.Virtual = REGISTER.registerVirtual("sulfur_dioxide") { properties = gaseous() }

    @JvmField
    val SULFUR_TRIOXIDE: HTFluidContent.Virtual = REGISTER.registerVirtual("sulfur_trioxide") { properties = gaseous() }

    @JvmField
    val SULFURIC_ACID: HTFluidContent.Flowing = REGISTER.registerFlowing("sulfuric_acid") {
        properties = liquid()
        fluidProperties = STICK_PROPERTY
    }

    // Cl
    @JvmField
    val HYDROGEN_CHLORIDE: HTFluidContent.Virtual = REGISTER.registerVirtual("hydrogen_chloride") {
        properties = gaseous()
    }

    @JvmField
    val HYDROCHLORIC_ACID: HTFluidContent.Flowing = REGISTER.registerFlowing("hydrochloric_acid") {
        properties = liquid()
    }

    // 4th
    // Ca
    @JvmField
    val LIMEWATER: HTFluidContent.Flowing = REGISTER.registerFlowing("limewater") { properties = liquid() }

    // Cr
    @JvmField
    val CHROMIUM_HYDROCHLORIC_SOLUTION: HTFluidContent.Flowing = REGISTER.registerFlowing("chromium_hydrochloric_solution") { properties = liquid() }

    //    Arcane    //

    @JvmField
    val ELDRITCH_FLUX: HTFluidContent.Flowing = REGISTER.registerFlowing("eldritch_flux") { properties = liquid() }
}
