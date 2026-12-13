package hiiragi283.ragium.common

import hiiragi283.lib.HTConstants
import hiiragi283.lib.advancement.criterion.HTFluidChangedTrigger
import hiiragi283.lib.data.loot.predicates.HTBlockSetLootCondition
import hiiragi283.lib.gui.sync.HTBoolSyncPayload
import hiiragi283.lib.gui.sync.HTFloatSyncPayload
import hiiragi283.lib.gui.sync.HTFluidSyncPayload
import hiiragi283.lib.gui.sync.HTIntSyncPayload
import hiiragi283.lib.gui.sync.HTItemSyncPayload
import hiiragi283.lib.gui.sync.HTLongSyncPayload
import hiiragi283.lib.item.HTCreativeModeTabHelper
import hiiragi283.lib.mod.HTCommonMod
import hiiragi283.lib.network.HTPayloadHandlers
import hiiragi283.lib.recipe.display.HTMemoryDiscSlotDisplay
import hiiragi283.lib.recipe.display.HTSizedSlotDisplay
import hiiragi283.lib.recipe.ingredient.HTMaterialTagsIngredient
import hiiragi283.lib.recipe.ingredient.HTPotionFluidIngredient
import hiiragi283.lib.recipe.result.HTFluidResult
import hiiragi283.lib.recipe.result.HTItemResult
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.RagiumRegistries
import hiiragi283.ragium.api.data.RagiumDataComponents
import hiiragi283.ragium.api.material.HTItemPart
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.recipe.RagiumRecipeSerializers
import hiiragi283.ragium.api.recipe.RagiumRecipeTypes
import hiiragi283.ragium.api.text.RagiumTranslation
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.effect.RagiumMobEffects
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.gui.factory.HTBlockWidgetHolderContext
import hiiragi283.ragium.common.gui.widget.RagiumWidgetTypes
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.item.alchemy.RagiumPotions
import hiiragi283.ragium.common.network.HTInteractWithCursorPayload
import hiiragi283.ragium.common.network.HTUpdateBlockEntityPacket
import hiiragi283.ragium.common.network.HTUpdateMenuPacket
import hiiragi283.ragium.common.transfer.energy.HTEnergyNetwork
import hiiragi283.ragium.config.RagiumConfig
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.CreativeModeTab
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.config.ModConfig
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension
import net.neoforged.neoforge.event.level.ChunkEvent
import net.neoforged.neoforge.network.registration.PayloadRegistrar
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(RagiumAPI.MOD_ID)
data object Ragium : HTCommonMod() {
    override fun initialize(eventBus: IEventBus, container: ModContainer) {
        eventBus.addListener(::register)
        NeoForge.EVENT_BUS.addListener { event: ChunkEvent.Load -> HTEnergyNetwork.onChunkChanged(event) }
        NeoForge.EVENT_BUS.addListener { event: ChunkEvent.Unload -> HTEnergyNetwork.onChunkChanged(event) }

        RagiumFluids.register(eventBus)
        RagiumBlocks.register(eventBus)
        RagiumItems.register(eventBus)

        RagiumBlockEntityTypes.register(eventBus)
        RagiumMobEffects.register(eventBus)
        RagiumPotions.register(eventBus)

        RagiumWidgetTypes.REGISTER.register(eventBus)

        container.registerConfig(ModConfig.Type.COMMON, RagiumConfig.COMMON_SPEC)
        container.registerConfig(ModConfig.Type.SERVER, RagiumConfig.SERVER_SPEC)

        RagiumAPI.LOGGER.info("Ragium has been initialized!")
    }

    private fun register(event: RegisterEvent) {
        event.register(Registries.CREATIVE_MODE_TAB) { helper ->
            helper.register(
                RagiumAPI.id("common"),
                HTCreativeModeTabHelper.createSimpleTab(
                    RagiumTranslation.RAGIUM,
                    RagiumItems.getOrThrow(HTItemPart.INGOT, RagiumMaterial.Metal.RAGIUM),
                ) { parameters: CreativeModeTab.ItemDisplayParameters, output: CreativeModeTab.Output ->
                    // Items
                    HTCreativeModeTabHelper.addToDisplay(parameters, output, items = RagiumItems.REGISTER.asSequence())
                    // Blocks
                    HTCreativeModeTabHelper.addToDisplay(
                        parameters,
                        output,
                        items = RagiumBlocks.REGISTER.asItemSequence(),
                    )
                    // Fluids
                    HTCreativeModeTabHelper.addToDisplay(
                        parameters,
                        output,
                        items = RagiumFluids.REGISTER.asItemSequence(),
                    )
                },
            )
        }
        event.register(Registries.DATA_COMPONENT_TYPE) { helper ->
            helper.register(RagiumAPI.id(HTConstants.ENERGY), RagiumDataComponents.ENERGY)
            helper.register(RagiumAPI.id(HTConstants.FLUID), RagiumDataComponents.FLUID)
            helper.register(RagiumAPI.id("memory_disc_data"), RagiumDataComponents.MEMORY_DISC_DATA)
            helper.register(RagiumAPI.id("owner_id"), RagiumDataComponents.OWNER_ID)
            helper.register(RagiumAPI.id(HTConstants.UPGRADE), RagiumDataComponents.UPGRADE)
            helper.register(RagiumAPI.id(HTConstants.UPGRADES), RagiumDataComponents.UPGRADES)
        }
        event.register(Registries.MENU) { helper ->
            helper.register(
                HTBlockWidgetHolderContext.MENU_TYPE.id,
                IMenuTypeExtension.create(HTBlockWidgetHolderContext::create),
            )
            // helper.register(HTItemWidgetHolderContext.MENU_TYPE.getId(), IMenuTypeExtension.create(HTItemWidgetHolderContext::create)) TODO
        }
        event.register(Registries.RECIPE_SERIALIZER) { helper ->
            RagiumRecipeSerializers.allSerializers.forEach(helper::register)
        }
        event.register(Registries.RECIPE_TYPE) { helper ->
            RagiumRecipeTypes.allTypes.forEach(helper::register)
        }
        event.register(Registries.SLOT_DISPLAY) { helper ->
            helper.register(RagiumAPI.id("memory_disc"), HTMemoryDiscSlotDisplay.TYPE)
            helper.register(RagiumAPI.id("sized"), HTSizedSlotDisplay.TYPE)
        }
        event.register(Registries.TRIGGER_TYPE) { helper ->
            helper.register(RagiumAPI.id("fluid_changed"), HTFluidChangedTrigger)
        }
        event.register(Registries.LOOT_CONDITION_TYPE) { helper ->
            helper.register(RagiumAPI.id("block_set"), HTBlockSetLootCondition.CODEC)
        }

        event.register(NeoForgeRegistries.Keys.INGREDIENT_TYPES) { helper ->
            helper.register(RagiumAPI.id("material_tags"), HTMaterialTagsIngredient.TYPE)
        }
        event.register(NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES) { helper ->
            helper.register(RagiumAPI.id(HTConstants.POTION), HTPotionFluidIngredient.TYPE)
        }
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES) { helper ->
            helper.register(RagiumAPI.id("energy_network"), HTEnergyNetwork.TYPE)
        }

        event.register(RagiumRegistries.Keys.FLUID_RESULT_TYPE) { helper ->
            helper.register(RagiumAPI.id("simple"), HTFluidResult.SimpleEntry.TYPE)
            helper.register(RagiumAPI.id(HTConstants.POTION), HTFluidResult.PotionEntry.TYPE)
        }
        event.register(RagiumRegistries.Keys.ITEM_RESULT_TYPE) { helper ->
            helper.register(RagiumAPI.id("simple"), HTItemResult.SimpleEntry.TYPE)
            helper.register(RagiumAPI.id(HTConstants.TAG), HTItemResult.TagEntry.TYPE)
            helper.register(RagiumAPI.id("enchanted_book"), HTItemResult.EnchantedBookEntry.TYPE)
        }
        event.register(RagiumRegistries.Keys.SYNCABLE_SLOT_TYPE) { helper ->
            helper.register(RagiumAPI.id("boolean"), HTBoolSyncPayload.TYPE)
            helper.register(RagiumAPI.id("integer"), HTIntSyncPayload.TYPE)
            helper.register(RagiumAPI.id("long"), HTLongSyncPayload.TYPE)
            helper.register(RagiumAPI.id("float"), HTFloatSyncPayload.TYPE)

            helper.register(RagiumAPI.id(HTConstants.ITEM), HTItemSyncPayload.TYPE)
            helper.register(RagiumAPI.id(HTConstants.FLUID), HTFluidSyncPayload.TYPE)
        }
    }

    override fun commonSetup(event: FMLCommonSetupEvent) {
        RagiumCommon.initialize(event)
    }

    override fun registerPayload(registrar: PayloadRegistrar) {
        registrar.playToClient(HTUpdateBlockEntityPacket.TYPE, HTUpdateBlockEntityPacket.STREAM_CODEC)
        registrar.playToClient(HTUpdateMenuPacket.TYPE, HTUpdateMenuPacket.STREAM_CODEC)

        registrar.playToServer(HTInteractWithCursorPayload.TYPE, HTInteractWithCursorPayload.STREAM_CODEC, HTPayloadHandlers::handleC2S)
    }
}
