package hiiragi283.ragium.data.recipe.compat

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTMaterialKey
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.RagiumMaterial
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.world.item.Item
import net.neoforged.neoforge.common.Tags
import rearth.oritech.init.BlockContent
import rearth.oritech.init.FluidContent
import rearth.oritech.init.ItemContent
import rearth.oritech.init.TagContent
import java.util.concurrent.CompletableFuture

class RagiumOritechRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider.Integration(packOutput, future, RagiumAPI.MOD_ID, "oritech") {
    override fun exportValues() {
        alloying()
        crushing()

        plastic()

        // Turbofuel
        RagiumRecipeBuilders.mixing {
            itemIngredient { +dustOrGem(OritechMaterial.FLUXITE) }
            fluidIngredient { +holderSet(TagContent.DIESEL) }
            result { +FluidContent.STILL_FUEL }
            time /= 4
        }.save(exporter)
        // Silicon Wash
        RagiumRecipeBuilders.mixing {
            itemIngredient { +holderSet(Tags.Items.GRAVELS) }
            fluidIngredient { +holderSet(TagContent.NAPHTHA) }
            result {
                +FluidContent.STILL_SILICON_WASH
                amount = 250 // 50?
            }
            time = 80
            recipeId suffix "_from_gravel"
        }.save(exporter)
        RagiumRecipeBuilders.mixing {
            itemIngredient { +holderSet(CommonTagPrefixes.DUST, RagiumMaterial.Gem.QUARTZ) }
            fluidIngredient { +holderSet(TagContent.NAPHTHA) }
            result { +FluidContent.STILL_SILICON_WASH }
            time /= 4
            recipeId suffix "_from_quartz"
        }.save(exporter)

        // Basic Battery
        RagiumRecipeBuilders.bathing {
            itemIngredient { +holderSet(CommonTagPrefixes.INGOT, HTMaterialKey("steel")) }
            fluidIngredient { +holderSet(TagContent.SULFURIC_ACID) }
            result {
                +ItemContent.BASIC_BATTERY
                count = 2
            }
            time /= 4
        }.save(exporter)
        // Advanced Battery
        RagiumRecipeBuilders.bathing {
            itemIngredient { items { +ItemContent.DUBIOUS_CONTAINER } }
            fluidIngredient { +holderSet(TagContent.SULFURIC_ACID) }
            result {
                +ItemContent.ADVANCED_BATTERY
                count = 8
            }
            time /= 2
        }.save(exporter)
        // Silicon Wafer
        RagiumRecipeBuilders.bathing {
            itemIngredient { items { +ItemContent.CARBON_FIBRE_STRANDS } }
            fluidIngredient { fluids { +FluidContent.STILL_SILICON_WASH } }
            result {
                +ItemContent.SILICON_WAFER
                count = 4
            }
            time /= 2
        }.save(exporter)
        RagiumRecipeBuilders.alloying {
            ingredient {
                +dustOrIngot(RagiumMaterial.Chemical.SILICON)
                count = 2
            }
            ingredient { items { +ItemContent.CARBON_FIBRE_STRANDS } }
            result {
                +ItemContent.SILICON_WAFER
                count = 4
            }
            time /= 2
        }.save(exporter)
    }

    private fun alloying() {
        // Adamant
        RagiumRecipeBuilders.alloying {
            ingredient { +dustOrIngot(RagiumMaterial.Metal.NICKEL) }
            ingredient { +dustOrGem(RagiumMaterial.Gem.DIAMOND) }
            result { +ItemContent.ADAMANT_INGOT }
            condition { modLoaded() }
        }.save(exporter)
        // Biosteel
        RagiumRecipeBuilders.alloying {
            ingredient { +dustOrIngot(RagiumMaterial.Metal.IRON) }
            ingredient { items { +ItemContent.RAW_BIOPOLYMER } }
            result { +ItemContent.BIOSTEEL_INGOT }
            condition { modLoaded() }
        }.save(exporter)
        // Duratium
        RagiumRecipeBuilders.alloying {
            ingredient { +dustOrIngot(RagiumMaterial.Metal.PLATINUM) }
            ingredient { +dustOrIngot(RagiumMaterial.Alloy.NETHERITE) }
            result { +ItemContent.DURATIUM_INGOT }
            condition { modLoaded() }
        }.save(exporter)
        // Energite
        RagiumRecipeBuilders.alloying {
            ingredient { +dustOrIngot(RagiumMaterial.Metal.NICKEL) }
            ingredient { +dustOrGem(OritechMaterial.FLUXITE) }
            result { +ItemContent.ENERGITE_INGOT }
            condition { modLoaded() }
        }.save(exporter)
    }

    private fun crushing() {
        // XX Dust
        setOf(
            Triple(CommonTagPrefixes.INGOT, OritechMaterial.ADAMANT, ItemContent.ADAMANT_DUST),
            Triple(CommonTagPrefixes.INGOT, OritechMaterial.BIOSTEEL, ItemContent.BIOSTEEL_DUST),
            Triple(CommonTagPrefixes.INGOT, OritechMaterial.DURATIUM, ItemContent.DURATIUM_DUST),
            Triple(CommonTagPrefixes.INGOT, OritechMaterial.ENERGITE, ItemContent.ENERGITE_DUST),
        ).forEach { (prefix: HTTagPrefix, material: OritechMaterial, output: Holder<Item>) ->
            RagiumRecipeBuilders.crushing {
                ingredient { +holderSet(prefix, material) }
                result { +output }
                condition {
                    modLoaded()
                    itemTagPresent(prefix, material)
                }
            }.save(exporter)
        }
    }

    // Contents
    private fun plastic() {
        // Raw Biopolymer
        RagiumRecipeBuilders.bathing {
            itemIngredient {
                items {
                    +ItemContent.PACKED_WHEAT
                    +BlockContent.BIOMASS.asItem()
                    +ItemContent.SOLID_BIOFUEL
                }
            }
            fluidIngredient {
                +waterSet()
                amount /= 4
            }
            result { +ItemContent.RAW_BIOPOLYMER }
            time /= 4
        }.save(exporter)
        RagiumRecipeBuilders.bathing {
            itemIngredient { items { +ItemContent.RAW_BIOPOLYMER } }
            fluidIngredient {
                +waterSet()
                amount /= 2
            }
            result { +ItemContent.PLASTIC_SHEET }
            time /= 2
            recipeId suffix "_from_bio"
        }.save(exporter)
        RagiumRecipeBuilders.bathing {
            itemIngredient { items { +ItemContent.RAW_BIOPOLYMER } }
            fluidIngredient {
                fluids { +FluidContent.STILL_MINERAL_SLURRY }
                amount /= 4
            }
            result {
                +ItemContent.PLASTIC_SHEET
                count = 2
            }
            time /= 2
            recipeId suffix "_from_bio_better"
        }.save(exporter)
        // Polymer Resin
        RagiumRecipeBuilders.bathing {
            itemIngredient { +holderSet(Tags.Items.SANDS) }
            fluidIngredient {
                +holderSet(TagContent.NAPHTHA)
                amount = 100
            }
            result {
                +ItemContent.POLYMER_RESIN
                count = 2
            }
            time /= 4
            recipeId suffix "_by_naphtha"
        }.save(exporter)
        RagiumRecipeBuilders.bathing {
            itemIngredient { +holderSet(Tags.Items.SANDS) }
            fluidIngredient {
                +holderSet(TagContent.BIOFUEL)
                amount = 100
            }
            result { +ItemContent.POLYMER_RESIN }
            time /= 2
            recipeId suffix "_by_biofuel"
        }.save(exporter)
        RagiumRecipeBuilders.bathing {
            itemIngredient { items { +ItemContent.POLYMER_RESIN } }
            fluidIngredient {
                +waterSet()
                amount /= 2
            }
            result {
                +ItemContent.PLASTIC_SHEET
                count = 2
            }
            time /= 5
            recipeId suffix "_from_resin"
        }.save(exporter)
        RagiumRecipeBuilders.bathing {
            itemIngredient { items { +ItemContent.POLYMER_RESIN } }
            fluidIngredient {
                fluids { +FluidContent.STILL_MINERAL_SLURRY }
                amount /= 4
            }
            result {
                +ItemContent.PLASTIC_SHEET
                count = 4
            }
            time /= 5
            recipeId suffix "_from_resin_better"
        }.save(exporter)
    }

    //    OritechMaterial    //

    enum class OritechMaterial : HTMaterialLike {
        // Alloy
        ADAMANT,
        BIOSTEEL,
        DURATIUM,
        ENERGITE,

        // Gem
        FLUXITE,

        // Other
        BIOMASS,
        ;

        override val materialName: String = name.lowercase()
    }
}
