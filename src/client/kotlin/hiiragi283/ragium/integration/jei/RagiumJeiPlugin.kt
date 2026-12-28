package hiiragi283.ragium.integration.jei

import hiiragi283.lib.HTPhysicalSideHelper
import hiiragi283.lib.gui.HTBackgroundType
import hiiragi283.lib.integration.jei.HTJeiDrawables
import hiiragi283.lib.integration.jei.HTJeiPlugin
import hiiragi283.lib.integration.jei.category.HTCatalysedSingleToSingleViewerRecipeCategory
import hiiragi283.lib.integration.jei.category.HTDoubleToSingleViewerRecipeCategory
import hiiragi283.lib.integration.jei.category.HTFluidSeparatingRecipeCategory
import hiiragi283.lib.integration.jei.category.HTSingleToItemAndFluidViewerRecipeCategory
import hiiragi283.lib.integration.jei.category.HTSingleToMultiViewerRecipeCategory
import hiiragi283.lib.integration.jei.category.HTSingleToSingleViewerRecipeCategory
import hiiragi283.lib.integration.jei.ingredient.HTIngredientTypes
import hiiragi283.lib.item.HTPotionBasedItem
import hiiragi283.lib.item.alchemy.HTPotionHelper
import hiiragi283.lib.recipe.RecipeKey
import hiiragi283.lib.recipe.base.HTProgressData
import hiiragi283.lib.recipe.display.HTDisplayableContent
import hiiragi283.lib.recipe.display.displayOrEmpty
import hiiragi283.lib.recipe.viewer.HTCatalysedSingleToSingleViewerRecipe
import hiiragi283.lib.recipe.viewer.HTDoubleToSingleViewerRecipe
import hiiragi283.lib.recipe.viewer.HTSingleToItemAndFluidViewerRecipe
import hiiragi283.lib.recipe.viewer.HTViewerRecipeHelper
import hiiragi283.lib.registry.asHolderSequence
import hiiragi283.lib.util.getLeftList
import hiiragi283.lib.util.getOrNull
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.RagiumDataComponents
import hiiragi283.ragium.api.recipe.RTEnchantingRecipe
import hiiragi283.ragium.api.recipe.RTFluidReactingRecipe
import hiiragi283.ragium.api.recipe.RTItemReactingRecipe
import hiiragi283.ragium.api.recipe.RTPrintingRecipe
import hiiragi283.ragium.api.recipe.RagiumRecipeLookups
import hiiragi283.ragium.api.recipe.tank.HTTankDrainingRecipe
import hiiragi283.ragium.api.recipe.tank.HTTankFillingRecipe
import hiiragi283.ragium.api.text.RagiumTranslation
import hiiragi283.ragium.client.gui.screen.HTWidgetContainerScreen
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.integration.jei.category.RTFluidReactingRecipeCategory
import hiiragi283.ragium.integration.jei.category.RTItemReactingRecipeCategory
import hiiragi283.ragium.integration.jei.category.RTPlantingRecipeCategory
import hiiragi283.ragium.recipe.viewer.RTFluidReactingViewerRecipe
import hiiragi283.ragium.recipe.viewer.RTItemReactingViewerRecipe
import mezz.jei.api.JeiPlugin
import mezz.jei.api.constants.RecipeTypes
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.helpers.IPlatformFluidHelper
import mezz.jei.api.neoforge.NeoForgeTypes
import mezz.jei.api.registration.IAdvancedRegistration
import mezz.jei.api.registration.IExtraIngredientRegistration
import mezz.jei.api.registration.IGuiHandlerRegistration
import mezz.jei.api.registration.IModIngredientRegistration
import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import mezz.jei.api.registration.ISubtypeRegistration
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.Item
import net.neoforged.neoforge.fluids.FluidStack
import kotlin.jvm.optionals.getOrNull

@JeiPlugin
class RagiumJeiPlugin : HTJeiPlugin(RagiumAPI.MOD_ID) {
    companion object {
        @JvmStatic
        private fun listItems(): Sequence<Holder.Reference<Item>> = HTPhysicalSideHelper
            .filteredLookup(BuiltInRegistries.ITEM)
            .asHolderSequence()
    }

    override fun registerItemSubtypes(registration: ISubtypeRegistration) {
        // Potion-Based Item
        listItems()
            .map(Holder<Item>::value)
            .forEach { item: Item ->
                if (item is HTPotionBasedItem) {
                    registration.registerFromDataComponentTypes(item, DataComponents.POTION_CONTENTS)
                }
            }

        // Tanks
        registration.registerFromDataComponentTypes(RagiumBlocks.CREATIVE_TANK.asItem(), RagiumDataComponents.FLUID)
    }

    override fun <T : Any> registerFluidSubtypes(registration: ISubtypeRegistration, platformFluidHelper: IPlatformFluidHelper<T>) {
        registration.registerSubtypeInterpreter(
            NeoForgeTypes.FLUID_STACK,
            RagiumFluids.POTION.getOrThrow(),
        ) { stack: FluidStack, _ -> HTPotionHelper.getContentsNotEmpty(stack) }
    }

    override fun registerIngredients(registration: IModIngredientRegistration) {
        HTIngredientTypes.register(registration)
    }

    override fun registerExtraIngredients(registration: IExtraIngredientRegistration) {
        registration.addExtraIngredients(
            NeoForgeTypes.FLUID_STACK,
            HTPhysicalSideHelper
                .filteredLookup(BuiltInRegistries.POTION)
                .asHolderSequence()
                .filterNot(HTPotionHelper::isWater)
                .mapNotNull { HTPotionHelper.createFluid(it).getOrNull()?.create() }
                .toList(),
        )
    }

    override fun registerCategories(registration: IRecipeCategoryRegistration) {
        val guiHelper: IGuiHelper = registration.jeiHelpers.guiHelper
        HTJeiDrawables.init(guiHelper)

        registration.addRecipeCategories(
            // Tank Interaction
            HTDoubleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.TANK_DRAINING,
                RagiumTranslation.RECIPE_CATEGORY_TANK_DRAINING,
                guiHelper.createDrawableItemLike(RagiumBlocks.TANK),
                HTBackgroundType.INPUT,
            ),
            HTSingleToItemAndFluidViewerRecipeCategory(
                RagiumJeiRecipeTypes.TANK_FILLING,
                RagiumTranslation.RECIPE_CATEGORY_TANK_FILLING,
                guiHelper.createDrawableItemLike(RagiumBlocks.TANK),
            ),
            // Mechanical
            HTDoubleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.ASSEMBLING,
                RagiumTranslation.RECIPE_CATEGORY_ASSEMBLING,
                guiHelper.createDrawableItemLike(RagiumBlocks.ASSEMBLER),
                HTBackgroundType.EXTRA_INPUT,
            ),
            HTSingleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.COMPRESSING,
                RagiumTranslation.RECIPE_CATEGORY_COMPRESSING,
                guiHelper.createDrawableItemLike(RagiumBlocks.COMPRESSOR),
            ),
            HTSingleToMultiViewerRecipeCategory(
                RagiumJeiRecipeTypes.CRUSHING,
                RagiumTranslation.RECIPE_CATEGORY_CRUSHING,
                guiHelper.createDrawableItemLike(RagiumBlocks.CRUSHER),
            ),
            HTSingleToMultiViewerRecipeCategory(
                RagiumJeiRecipeTypes.CUTTING,
                RagiumTranslation.RECIPE_CATEGORY_CUTTING,
                guiHelper.createDrawableItemLike(RagiumBlocks.CUTTING_MACHINE),
            ),
            HTSingleToItemAndFluidViewerRecipeCategory(
                RagiumJeiRecipeTypes.EXTRACTING,
                RagiumTranslation.RECIPE_CATEGORY_EXTRACTING,
                guiHelper.createDrawableItemLike(RagiumBlocks.EXTRACTOR),
            ),
            HTCatalysedSingleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.PRESSING,
                RagiumTranslation.RECIPE_CATEGORY_PRESSING,
                guiHelper.createDrawableItemLike(RagiumBlocks.PRESS_MACHINE),
            ),
            HTSingleToMultiViewerRecipeCategory(
                RagiumJeiRecipeTypes.SIFTING,
                RagiumTranslation.RECIPE_CATEGORY_SIFTING,
                guiHelper.createDrawableItemLike(RagiumBlocks.SIFTING_MACHINE),
            ),
            // Heat
            HTDoubleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.ALLOYING,
                RagiumTranslation.RECIPE_CATEGORY_ALLOYING,
                guiHelper.createDrawableItemLike(RagiumBlocks.ALLOY_SMELTER),
                HTBackgroundType.EXTRA_INPUT,
            ),
            HTSingleToItemAndFluidViewerRecipeCategory(
                RagiumJeiRecipeTypes.DRYING,
                RagiumTranslation.RECIPE_CATEGORY_DRYING,
                guiHelper.createDrawableItemLike(RagiumBlocks.DRYER),
            ),
            HTCatalysedSingleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.FREEZING,
                RagiumTranslation.RECIPE_CATEGORY_FREEZING,
                guiHelper.createDrawableItemLike(RagiumBlocks.FREEZER),
            ),
            HTSingleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.MELTING,
                RagiumTranslation.RECIPE_CATEGORY_MELTING,
                guiHelper.createDrawableItemLike(RagiumBlocks.MELTER),
            ),
            HTSingleToItemAndFluidViewerRecipeCategory(
                RagiumJeiRecipeTypes.PYROLYZING,
                RagiumTranslation.RECIPE_CATEGORY_PYROLYZING,
                guiHelper.createDrawableItemLike(RagiumBlocks.PYROLYZER),
            ),
            HTFluidSeparatingRecipeCategory(
                RagiumJeiRecipeTypes.REFINING,
                RagiumTranslation.RECIPE_CATEGORY_REFINING,
                guiHelper.createDrawableItemLike(RagiumBlocks.REFINERY),
            ),
            HTSingleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.SMELTING,
                RagiumTranslation.RECIPE_CATEGORY_SMELTING,
                guiHelper.createDrawableItemLike(RagiumBlocks.SMELTER),
            ),
            // Chemical
            HTDoubleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.AUTOCLAVING,
                RagiumTranslation.RECIPE_CATEGORY_AUTOCLAVING,
                guiHelper.createDrawableItemLike(RagiumBlocks.AUTOCLAVE),
                HTBackgroundType.INPUT,
            ),
            HTDoubleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.BATHING,
                RagiumTranslation.RECIPE_CATEGORY_BATHING,
                guiHelper.createDrawableItemLike(RagiumBlocks.CHEMICAL_BATH),
                HTBackgroundType.INPUT,
            ),
            HTDoubleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.MIXING,
                RagiumTranslation.RECIPE_CATEGORY_MIXING,
                guiHelper.createDrawableItemLike(RagiumBlocks.MIXER),
                HTBackgroundType.INPUT,
            ),
            RTFluidReactingRecipeCategory(guiHelper),
            RTItemReactingRecipeCategory(guiHelper),
            // Resource
            HTDoubleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.BREWING,
                RagiumTranslation.RECIPE_CATEGORY_BREWING,
                guiHelper.createDrawableItemLike(RagiumBlocks.BREWERY),
                HTBackgroundType.INPUT,
            ),
            RTPlantingRecipeCategory(guiHelper),
            HTSingleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.FLUID_MINING,
                RagiumTranslation.RECIPE_CATEGORY_FLUID_MINING,
                guiHelper.createDrawableItemLike(RagiumBlocks.RESOURCE_PUMP),
            ),
            HTSingleToMultiViewerRecipeCategory(
                RagiumJeiRecipeTypes.ITEM_MINING,
                RagiumTranslation.RECIPE_CATEGORY_ITEM_MINING,
                guiHelper.createDrawableItemLike(RagiumBlocks.RESOURCE_MINER),
            ),
            // Electronics
            HTFluidSeparatingRecipeCategory(
                RagiumJeiRecipeTypes.ELECTROLYZING,
                RagiumTranslation.RECIPE_CATEGORY_ELECTROLYZING,
                guiHelper.createDrawableItemLike(RagiumBlocks.ELECTROLYZER),
            ),
            HTCatalysedSingleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.PRINTING,
                RagiumTranslation.RECIPE_CATEGORY_PRINTING,
                guiHelper.createDrawableItemLike(RagiumBlocks.PRINTER),
            ),
            HTCatalysedSingleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.RECONSTRUCTING,
                RagiumTranslation.RECIPE_CATEGORY_RECONSTRUCTING,
                guiHelper.createDrawableItemLike(RagiumBlocks.RECONSTRUCTOR),
            ),
            // Arcane
            HTDoubleToSingleViewerRecipeCategory(
                RagiumJeiRecipeTypes.ENCHANTING,
                RagiumTranslation.RECIPE_CATEGORY_ENCHANTING,
                guiHelper.createDrawableItemLike(RagiumBlocks.ENCHANTER),
                HTBackgroundType.EXTRA_INPUT,
            ),
        )
    }

    override fun registerRecipes(registration: IRecipeRegistration) {
        // Tank Interaction
        registration.addRecipes(
            RagiumJeiRecipeTypes.TANK_DRAINING,
            RagiumRecipeLookups.TANK_DRAINING,
        ) { (key: RecipeKey, recipe: HTTankDrainingRecipe) ->
            when (recipe) {
                is HTTankDrainingRecipe.Simple -> HTDoubleToSingleViewerRecipe(
                    key.identifier(),
                    recipe.itemIngredient.display(),
                    recipe.fluidIngredient.display(),
                    recipe.result.display(),
                    HTProgressData.time(0),
                )

                else -> null
            }
        }
        registration.addRecipes(
            RagiumJeiRecipeTypes.TANK_FILLING,
            RagiumRecipeLookups.TANK_FILLING,
        ) { (key: RecipeKey, recipe: HTTankFillingRecipe) ->
            when (recipe) {
                is HTTankFillingRecipe.Simple -> HTSingleToItemAndFluidViewerRecipe(
                    key.identifier(),
                    recipe.ingredient.display(),
                    recipe.remainder.getOrNull().displayOrEmpty(),
                    recipe.result.displayOrEmpty(),
                    HTProgressData.time(0),
                )

                else -> null
            }
        }
        // Mechanical
        registration.addRecipes(RagiumJeiRecipeTypes.ASSEMBLING, RagiumRecipeLookups.ASSEMBLING, HTViewerRecipeHelper::itemCombine)
        registration.addRecipes(RagiumJeiRecipeTypes.COMPRESSING, RagiumRecipeLookups.COMPRESSING, HTViewerRecipeHelper::singleToSingle)
        registration.addRecipes(RagiumJeiRecipeTypes.CRUSHING, RagiumRecipeLookups.CRUSHING, HTViewerRecipeHelper::singleToMultiItem)
        registration.addRecipes(RagiumJeiRecipeTypes.CUTTING, RagiumRecipeLookups.CUTTING, HTViewerRecipeHelper::singleToMultiItem)
        registration.addRecipes(RagiumJeiRecipeTypes.EXTRACTING, RagiumRecipeLookups.EXTRACTING, HTViewerRecipeHelper::singleToItemAndFluid)
        registration.addRecipes(RagiumJeiRecipeTypes.PRESSING, RagiumRecipeLookups.PRESSING, HTViewerRecipeHelper::catalysedSingleToSingle)
        registration.addRecipes(RagiumJeiRecipeTypes.SIFTING, RagiumRecipeLookups.SIFTING, HTViewerRecipeHelper::singleToMultiItem)
        // Heat
        registration.addRecipes(RagiumJeiRecipeTypes.ALLOYING, RagiumRecipeLookups.ALLOYING, HTViewerRecipeHelper::itemCombine)
        registration.addRecipes(RagiumJeiRecipeTypes.DRYING, RagiumRecipeLookups.DRYING, HTViewerRecipeHelper::singleToItemAndFluid)
        registration.addRecipes(RagiumJeiRecipeTypes.FREEZING, RagiumRecipeLookups.FREEZING, HTViewerRecipeHelper::catalysedSingleToSingle)
        registration.addRecipes(RagiumJeiRecipeTypes.MELTING, RagiumRecipeLookups.MELTING, HTViewerRecipeHelper::singleToSingle)
        registration.addRecipes(RagiumJeiRecipeTypes.PYROLYZING, RagiumRecipeLookups.PYROLYZING, HTViewerRecipeHelper::singleToItemAndFluid)
        registration.addRecipes(RagiumJeiRecipeTypes.REFINING, RagiumRecipeLookups.REFINING, HTViewerRecipeHelper::fluidSeparating)
        registration.addRecipes(RagiumJeiRecipeTypes.SMELTING, RagiumRecipeLookups.SMELTING, HTViewerRecipeHelper::singleToSingle)
        // Chemical
        registration.addRecipes(RagiumJeiRecipeTypes.AUTOCLAVING, RagiumRecipeLookups.AUTOCLAVING, HTViewerRecipeHelper::itemAndFluidToItem)
        registration.addRecipes(RagiumJeiRecipeTypes.BATHING, RagiumRecipeLookups.BATHING, HTViewerRecipeHelper::itemAndFluidToItem)
        registration.addRecipes(RagiumJeiRecipeTypes.MIXING, RagiumRecipeLookups.MIXING, HTViewerRecipeHelper::itemAndFluidToFluid)
        registration.addRecipes(
            RagiumJeiRecipeTypes.FLUID_REACTING,
            RagiumRecipeLookups.FLUID_REACTING,
        ) { (key: RecipeKey, recipe: RTFluidReactingRecipe) ->
            RTFluidReactingViewerRecipe(
                key.identifier(),
                recipe.ingredients.map(HTDisplayableContent::display),
                recipe.catalyst.display(),
                recipe.result.content.getRight().displayOrEmpty(),
                recipe.result.content.getLeftList().map(HTDisplayableContent::display),
                recipe.progressData,
            )
        }
        registration.addRecipes(
            RagiumJeiRecipeTypes.ITEM_REACTING,
            RagiumRecipeLookups.ITEM_REACTING,
        ) { (key: RecipeKey, recipe: RTItemReactingRecipe) ->
            RTItemReactingViewerRecipe(
                key.identifier(),
                recipe.itemIngredient.display(),
                recipe.fluidIngredient.display(),
                recipe.result.itemDisplay(),
                recipe.result.fluidDisplay(),
                recipe.progressData,
            )
        }
        // Resource
        registration.addRecipes(RagiumJeiRecipeTypes.BREWING, RagiumRecipeLookups.BREWING, HTViewerRecipeHelper::itemAndFluidToFluid)
        registration.addRecipes(RagiumJeiRecipeTypes.PLANTING, RagiumRecipeLookups.PLANTING, HTViewerRecipeHelper::singleToSingle)
        registration.addRecipes(RagiumJeiRecipeTypes.FLUID_MINING, RagiumRecipeLookups.FLUID_MINING, HTViewerRecipeHelper::singleToSingle)
        registration.addRecipes(RagiumJeiRecipeTypes.ITEM_MINING, RagiumRecipeLookups.ITEM_MINING, HTViewerRecipeHelper::singleToMultiItem)
        // Electronics
        registration.addRecipes(RagiumJeiRecipeTypes.ELECTROLYZING, RagiumRecipeLookups.ELECTROLYZING, HTViewerRecipeHelper::fluidSeparating)
        registration.addRecipes(
            RagiumJeiRecipeTypes.PRINTING,
            RagiumRecipeLookups.PRINTING,
        ) { (key: RecipeKey, recipe: RTPrintingRecipe) ->
            HTCatalysedSingleToSingleViewerRecipe(
                key.identifier(),
                recipe.ingredient.display(),
                recipe.catalyst.display(),
                recipe.catalyst.display(),
                recipe.progressData,
            )
        }
        registration.addRecipes(
            RagiumJeiRecipeTypes.RECONSTRUCTING,
            RagiumRecipeLookups.RECONSTRUCTING,
            HTViewerRecipeHelper::catalysedSingleToSingle,
        )
        /*registration.addRecipes(
            RagiumJeiRecipeTypes.PRINTING,
            RagiumRecipeLookups.PRINTING,
        ) { (key: RecipeKey, recipe: RTPrintingRecipe) ->
            HTCatalysedSingleToSingleViewerRecipe(
                key.identifier(),
                recipe.ingredient.display(),
                HTMemoryDiscSlotDisplay(SlotDisplay.ItemSlotDisplay(RagiumItems.MEMORY_DISC), recipe.catalyst.display()),
                recipe.catalyst.display(),
                recipe.progressData,
            )
        }
        registration.addRecipes(
            RagiumJeiRecipeTypes.RECONSTRUCTING,
            RagiumRecipeLookups.RECONSTRUCTING,
        ) { (key: RecipeKey, recipe: HTCatalysedItemToRecipe.BasicItem) ->
            HTCatalysedSingleToSingleViewerRecipe(
                key.identifier(),
                recipe.ingredient.display(),
                HTMemoryDiscSlotDisplay(SlotDisplay.ItemSlotDisplay(RagiumItems.MEMORY_DISC), recipe.catalyst.display()),
                recipe.result.display(),
                recipe.progressData,
            )
        }*/
        // Arcane
        registration.addRecipes(
            RagiumJeiRecipeTypes.ENCHANTING,
            RagiumRecipeLookups.ENCHANTING,
        ) { (key: RecipeKey, recipe: RTEnchantingRecipe) ->
            HTDoubleToSingleViewerRecipe(
                key.identifier(),
                recipe.ingredient.display(),
                RTEnchantingRecipe.BOOK_INGREDIENT.display(),
                recipe.result.display(),
                recipe.progressData,
            )
        }
        // registerDynamicRecipes(registration)
    }

    /*private fun registerDynamicRecipes(registration: IRecipeRegistration) {
        val fluidHelper: IIngredientHelper<FluidStack> =
            registration.ingredientManager.getIngredientHelper(NeoForgeTypes.FLUID_STACK)
        // Mechanical
        registration.addRecipes(
            RagiumJeiRecipeTypes.CENTRIFUGING,
            listPotions()
                .flatMap { potion: Holder.Reference<Potion> ->
                    HTBottleType.entries.map { bottleType: HTBottleType ->
                        RagiumRecipeBuilders.centrifuging {
                            +HTJeiRecipeHelper.fakeItem(
                                bottleType.filledItem.asStackOrEmpty(patch = HTPotionHelper.createPotionPatch(potion))
                            )
                            itemResult { +bottleType.emptyItem }
                            fluidResult {
                                from(HTPotionHelper.createFluid(potion, HTPotionHelper.BOTTLE_AMOUNT).getOrThrow())
                            }
                            progressData = RTPotionBottleCentrifugingRecipe.PROGRESS_DATA
                            recipeId replace potion.getKeyOrThrow()
                                .identifier()
                                .withPrefix("potion_bottle/${bottleType.serializedName}/")
                        }.buildSynthetic()
                    }
                }.map(::HTJeiRecipeHolder)
                .toList()
        )
        registration.addRecipes(
            RagiumJeiRecipeTypes.CENTRIFUGING,
            listFluidStacks(registration.jeiHelpers)
                .mapNotNull { fluid: FluidStack ->
                    val filledBucket: ItemStack = fluid.fluidType.getBucket(fluid)
                    val remainder: HTItemResult =
                        filledBucket.craftingRemainder?.let(::HTItemResult) ?: return@mapNotNull null
                    RagiumRecipeBuilders.centrifuging {
                        ingredient = HTJeiRecipeHelper.fakeItem(filledBucket)
                        +remainder
                        fluidResult { from(fluid) }
                        progressData = RTBucketCentrifugingRecipe.progressData
                    }.buildSynthetic { id: Identifier, recipe: RTCentrifugingRecipe.Basic ->
                        // 液体ポーションなどのバリエーションを持つ液体はIDなしで登録する
                        if (fluidHelper.getUid(fluid, UidContext.Recipe) is List<*>) {
                            HTJeiRecipeHolder(recipe)
                        } else {
                            HTJeiRecipeHolder(id, recipe)
                        }
                    }
                }
        )
        registration.addRecipes(
            RagiumJeiRecipeTypes.FILLING,
            listPotions()
                .flatMap { potion: Holder.Reference<Potion> ->
                    HTBottleType.entries.map { bottleType: HTBottleType ->
                        RagiumRecipeBuilders.filling {
                            itemIngredient { items { +bottleType.emptyItem } }
                            fluidIngredient {
                                +HTPotionFluidIngredient(potion)
                                amount = HTPotionHelper.BOTTLE_AMOUNT
                            }
                            result {
                                bottleType.filledItem
                                    .asTemplate(patch = HTPotionHelper.createPotionPatch(potion))
                                    .getOrThrow()
                                    .let(::from)
                            }
                            progressData = RTPotionBottleFillingRecipe.PROGRESS_DATA
                            recipeId replace potion.getKeyOrThrow()
                                .identifier()
                                .withPrefix("potion_bottle/${bottleType.serializedName}/")
                        }.buildSynthetic()
                    }
                }.map(::HTJeiRecipeHolder)
                .toList()
        )
        registration.addRecipes(
            RagiumJeiRecipeTypes.FILLING,
            listFluidStacks(registration.jeiHelpers)
                .mapNotNull { fluid: FluidStack ->
                    val filledBucket: ItemStack = fluid.fluidType.getBucket(fluid)
                    val remainder: ItemStack = filledBucket.craftingRemainder?.create() ?: return@mapNotNull null
                    RagiumRecipeBuilders.filling {
                        itemIngredient = HTJeiRecipeHelper.fakeItem(remainder)
                        fluidIngredient = HTJeiRecipeHelper.fakeFluid(fluid)
                        result { from(filledBucket) }
                        progressData = RTBucketFillingRecipe.progressData
                    }.buildSynthetic { id: Identifier, recipe: RTFillingRecipe ->
                        // 液体ポーションなどのバリエーションを持つ液体はIDなしで登録する
                        if (fluidHelper.getUid(fluid, UidContext.Recipe) is List<*>) {
                            HTJeiRecipeHolder(recipe)
                        } else {
                            HTJeiRecipeHolder(id, recipe)
                        }
                    }
                }
        )
        // Chemical
    }*/

    override fun registerRecipeCatalysts(registration: IRecipeCatalystRegistration) {
        // Tank Interaction
        registration.addCraftingStation(
            RagiumJeiRecipeTypes.TANK_DRAINING,
            RagiumBlocks.TANK,
            RagiumBlocks.EXPERIENCE_TANK,
            RagiumBlocks.CREATIVE_TANK,
        )
        registration.addCraftingStation(
            RagiumJeiRecipeTypes.TANK_FILLING,
            RagiumBlocks.TANK,
            RagiumBlocks.EXPERIENCE_TANK,
            RagiumBlocks.VOID_TANK,
        )
        // Mechanical
        registration.addCraftingStation(RagiumJeiRecipeTypes.ASSEMBLING, RagiumBlocks.ASSEMBLER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.CRUSHING, RagiumBlocks.PULVERIZER, RagiumBlocks.CRUSHER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.COMPRESSING, RagiumBlocks.COMPRESSOR)
        registration.addCraftingStation(RagiumJeiRecipeTypes.CUTTING, RagiumBlocks.CUTTING_MACHINE)
        registration.addCraftingStation(RagiumJeiRecipeTypes.EXTRACTING, RagiumBlocks.EXTRACTOR)
        registration.addCraftingStation(RagiumJeiRecipeTypes.PRESSING, RagiumBlocks.PRESS_MACHINE)
        registration.addCraftingStation(RagiumJeiRecipeTypes.SIFTING, RagiumBlocks.SIFTING_MACHINE)
        // Heat
        registration.addCraftingStation(RagiumJeiRecipeTypes.ALLOYING, RagiumBlocks.ALLOY_SMELTER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.DRYING, RagiumBlocks.DRYER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.FREEZING, RagiumBlocks.FREEZER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.MELTING, RagiumBlocks.MELTER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.PYROLYZING, RagiumBlocks.PYROLYZER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.REFINING, RagiumBlocks.REFINERY)
        registration.addCraftingStation(RagiumJeiRecipeTypes.SMELTING, RagiumBlocks.SMELTER)
        registration.addCraftingStation(RecipeTypes.SMELTING, RagiumBlocks.SMELTER)
        registration.addCraftingStation(RecipeTypes.BLASTING, RagiumBlocks.SMELTER)
        registration.addCraftingStation(RecipeTypes.SMOKING, RagiumBlocks.SMELTER)
        // Chemical
        registration.addCraftingStation(RagiumJeiRecipeTypes.AUTOCLAVING, RagiumBlocks.AUTOCLAVE)
        registration.addCraftingStation(RagiumJeiRecipeTypes.BATHING, RagiumBlocks.CHEMICAL_BATH)
        registration.addCraftingStation(RagiumJeiRecipeTypes.MIXING, RagiumBlocks.MIXER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.ITEM_REACTING, RagiumBlocks.CHEMICAL_REACTOR)
        // Resource
        registration.addCraftingStation(RagiumJeiRecipeTypes.BREWING, RagiumBlocks.BREWERY)
        registration.addCraftingStation(RagiumJeiRecipeTypes.PLANTING, RagiumBlocks.PLANTER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.FLUID_MINING, RagiumBlocks.RESOURCE_PUMP)
        registration.addCraftingStation(RagiumJeiRecipeTypes.ITEM_MINING, RagiumBlocks.RESOURCE_MINER)
        // Electronics
        registration.addCraftingStation(RagiumJeiRecipeTypes.ELECTROLYZING, RagiumBlocks.ELECTROLYZER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.PRINTING, RagiumBlocks.PRINTER)
        registration.addCraftingStation(RagiumJeiRecipeTypes.RECONSTRUCTING, RagiumBlocks.RECONSTRUCTOR)
        // Arcane
        registration.addCraftingStation(RagiumJeiRecipeTypes.ENCHANTING, RagiumBlocks.ENCHANTER)
    }

    override fun registerGuiHandlers(registration: IGuiHandlerRegistration) {
        registration.addGuiContainerHandler(HTWidgetContainerScreen::class.java, HTWidgetContainerJeiHandler)
        registration.addGhostIngredientHandler(HTWidgetContainerScreen::class.java, HTWidgetContainerJeiHandler)
    }

    override fun registerAdvanced(registration: IAdvancedRegistration) {
        // registration.addRecipeManagerPlugin(HTFluidBucketRecipePlugin)
        // registration.addRecipeManagerPlugin(HTPotionFluidRecipePlugin)
    }
}
