package hiiragi283.ragium.data.recipe

import hiiragi283.lib.data.recipe.HTRecipeProvider
import hiiragi283.lib.item.alchemy.HTBottleType
import hiiragi283.lib.recipe.RecipeKey
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumConstants
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.recipe.tank.RTEldritchDrainingRecipe
import hiiragi283.ragium.common.recipe.tank.RTMendingDrainingRecipe
import hiiragi283.ragium.common.recipe.tank.RTPotionDrainingRecipe
import hiiragi283.ragium.common.recipe.tank.RTPotionFillingRecipe
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments
import net.neoforged.neoforge.common.Tags
import java.util.concurrent.CompletableFuture

class RagiumTankInteractionRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>) :
    HTRecipeProvider(packOutput, future, RagiumAPI.MOD_ID) {
    override fun exportValues() {
        draining()
        filling()

        // Potion Bottle
        for (bottleType: HTBottleType in HTBottleType.entries) {
            exporter.accept(
                RecipeKey(id(RagiumConstants.TANK_DRAINING, "potion_bottle", bottleType.serializedName)),
                RTPotionDrainingRecipe(bottleType),
            )
            exporter.accept(
                RecipeKey(id(RagiumConstants.TANK_FILLING, "potion_bottle", bottleType.serializedName)),
                RTPotionFillingRecipe(bottleType),
            )
        }
        // Repairing
        exporter.accept(
            RecipeKey(id(RagiumConstants.TANK_DRAINING, "mending", "experience")),
            RTMendingDrainingRecipe(registries.getOrThrow(Enchantments.MENDING)),
        )
        exporter.accept(
            RecipeKey(id(RagiumConstants.TANK_DRAINING, "mending", "eldritch")),
            RTEldritchDrainingRecipe,
        )
    }

    override fun getName(): String = "Tank Interaction Recipes"

    private fun draining() {
        // Glass Bottle + Liquid -> Honey Bottle
        RagiumRecipeBuilders.tankDraining {
            itemIngredient { items { +Items.GLASS_BOTTLE } }
            fluidIngredient {
                +holderSet(RagiumFluids.HONEY)
                amount = 250
            }
            result { +Items.HONEY_BOTTLE }
        }.save(exporter)
        // Glass Bottle + Exp -> Exp Bottle
        RagiumRecipeBuilders.tankDraining {
            itemIngredient { items { +Items.GLASS_BOTTLE } }
            fluidIngredient {
                +holderSet(RagiumFluids.EXPERIENCE)
                amount = 250
            }
            result { +Items.EXPERIENCE_BOTTLE }
        }.save(exporter)

        // Mushroom Stew + Bowl
        RagiumRecipeBuilders.tankDraining {
            itemIngredient { items { +Items.BOWL } }
            fluidIngredient {
                +holderSet(RagiumFluids.MUSHROOM_STEW)
                amount = 250
            }
            result { +Items.MUSHROOM_STEW }
        }.save(exporter)

        // Dirt + Water -> Mud
        RagiumRecipeBuilders.tankDraining {
            itemIngredient { items { +Items.DIRT } }
            fluidIngredient {
                +waterSet()
                amount = 250
            }
            result { +Items.MUD }
        }.save(exporter)
    }

    private fun filling() {
        // Honey Bottle -> Glass Bottle + Liquid
        RagiumRecipeBuilders.tankFilling {
            ingredient { +holderSet(Tags.Items.DRINKS_HONEY) }
            remainder { +Items.GLASS_BOTTLE }
            result {
                +RagiumFluids.HONEY
                amount = 250
            }
            recipeId replace id("honey_from_bottle")
        }.save(exporter)
        // Exp Bottle -> Glass Bottle + Exp
        RagiumRecipeBuilders.tankFilling {
            ingredient { items { +Items.EXPERIENCE_BOTTLE } }
            remainder { +Items.GLASS_BOTTLE }
            result {
                +RagiumFluids.EXPERIENCE
                amount = 250
            }
            recipeId replace id("experience_from_bottle")
        }.save(exporter)

        // Mushroom Stew + Bowl
        RagiumRecipeBuilders.tankFilling {
            ingredient { items { +Items.MUSHROOM_STEW } }
            remainder { +Items.BOWL }
            result {
                +RagiumFluids.MUSHROOM_STEW
                amount = 250
            }
            recipeId replace id("mushroom_stew_from_bowl")
        }.save(exporter)

        // Wet Sponge -> Sponge + Water
        RagiumRecipeBuilders.tankFilling {
            ingredient { items { +Items.WET_SPONGE } }
            remainder { +Items.SPONGE }
            result { water() }
        }.save(exporter)
    }
}
