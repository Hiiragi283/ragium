package hiiragi283.ragium.client

import hiiragi283.lib.HTConstants
import hiiragi283.lib.capability.HTEnergyCapabilities
import hiiragi283.lib.capability.HTFluidCapabilities
import hiiragi283.lib.event.HTRegisterWidgetRendererEvent
import hiiragi283.lib.fluid.FluidStackTintSource
import hiiragi283.lib.fluid.HTFluidModelRegister
import hiiragi283.lib.gui.HTGuiAccess
import hiiragi283.lib.gui.HTSpriteRenderHelper
import hiiragi283.lib.item.alchemy.HTPotionHelper
import hiiragi283.lib.mod.HTClientMod
import hiiragi283.lib.network.HTPayloadHandlers
import hiiragi283.lib.resource.vanillaId
import hiiragi283.lib.text.HTCommonTranslation
import hiiragi283.lib.text.Text
import hiiragi283.lib.transfer.energy.HTEnergyView
import hiiragi283.lib.transfer.fluid.HTFluidView
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.RagiumDataComponents
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.client.gui.screen.HTWidgetContainerScreen
import hiiragi283.ragium.client.gui.screen.tooltip.HTMemoryDiscClientTooltipComponent
import hiiragi283.ragium.client.gui.widget.HTArrowWidgetRenderer
import hiiragi283.ragium.client.gui.widget.HTEnchantmentWidgetRenderer
import hiiragi283.ragium.client.gui.widget.HTEnergySlotWidgetRenderer
import hiiragi283.ragium.client.gui.widget.HTFluidWidgetRenderer
import hiiragi283.ragium.client.gui.widget.HTItemWidgetRenderer
import hiiragi283.ragium.client.gui.widget.HTSolarWidgetRenderer
import hiiragi283.ragium.client.gui.widget.HTSwitchWidgetRenderer
import hiiragi283.ragium.client.gui.widget.HTWidgetRendererManager
import hiiragi283.ragium.client.renderer.HTBatteryBlockEntityRenderer
import hiiragi283.ragium.client.renderer.HTBatteryItemRenderer
import hiiragi283.ragium.client.renderer.HTTankBlockEntityRenderer
import hiiragi283.ragium.client.renderer.HTTankItemRenderer
import hiiragi283.ragium.client.renderer.multiblock.HTMultiblockPreviewRenderer
import hiiragi283.ragium.common.blockentity.RagiumBlockEntityTypes
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.gui.factory.HTBlockWidgetHolderContext
import hiiragi283.ragium.common.gui.widget.HTTextureWidget
import hiiragi283.ragium.common.gui.widget.RagiumWidgetTypes
import hiiragi283.ragium.common.item.tooltip.HTMemoryDiscTooltipComponent
import hiiragi283.ragium.common.network.HTUpdateBlockEntityPacket
import hiiragi283.ragium.common.network.HTUpdateMenuPacket
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.util.ARGB
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent
import net.neoforged.neoforge.common.tooltip.TooltipAppender
import net.neoforged.neoforge.common.tooltip.TooltipLocation
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.transfer.fluid.FluidResource
import java.awt.Color
import java.util.function.Consumer

@Mod(value = RagiumAPI.MOD_ID, dist = [Dist.CLIENT])
data object RagiumClient : HTClientMod() {
    override fun initialize(eventBus: IEventBus, container: ModContainer) {
        eventBus.addListener { event: RegisterClientTooltipComponentFactoriesEvent ->
            event.register(HTMemoryDiscTooltipComponent::class.java, ::HTMemoryDiscClientTooltipComponent)
        }
        eventBus.addListener(::registerTooltipAppenders)
        eventBus.addListener(::registerSpecialModelRenderer)

        configScreen(container)

        RagiumAPI.LOGGER.info("Ragium Client has been initialized!")
    }

    override fun clientSetup(event: FMLClientSetupEvent) {
        HTWidgetRendererManager.init()
    }

    override fun registerClientPayload(event: RegisterClientPayloadHandlersEvent) {
        event.register(HTUpdateBlockEntityPacket.TYPE, HTPayloadHandlers::handleS2C)
        event.register(HTUpdateMenuPacket.TYPE, HTPayloadHandlers::handleS2C)
    }

    override fun registerWidgetRenderer(event: HTRegisterWidgetRendererEvent) {
        event.register(RagiumWidgetTypes.ARROW_RIGHT.get(), HTArrowWidgetRenderer<*>::Right)
        event.register(RagiumWidgetTypes.ARROW_LEFT.get(), HTArrowWidgetRenderer<*>::Left)
        event.register(RagiumWidgetTypes.ENCHANTMENT.get(), ::HTEnchantmentWidgetRenderer)
        event.register(RagiumWidgetTypes.ENERGY.get(), ::HTEnergySlotWidgetRenderer)
        event.register(RagiumWidgetTypes.FLUID.get(), ::HTFluidWidgetRenderer)
        event.register(RagiumWidgetTypes.ITEM.get(), ::HTItemWidgetRenderer)
        event.register(RagiumWidgetTypes.SOLAR.get(), ::HTSolarWidgetRenderer)
        event.register(RagiumWidgetTypes.SWITCH.get(), ::HTSwitchWidgetRenderer)
        event.register(RagiumWidgetTypes.TEXTURE.get()) { gui: HTGuiAccess, widget: HTTextureWidget ->
            Renderable { graphics: GuiGraphicsExtractor, _, _, _ ->
                val (x: Int, y: Int, width: Int, height: Int) = widget.bounds
                HTSpriteRenderHelper.blit(
                    graphics,
                    widget.textureId,
                    gui.getLeftPos() + x - 1,
                    gui.getTopPos() + y - 1,
                    width,
                    height,
                )
            }
        }
    }

    override fun registerFluidModels(register: HTFluidModelRegister) {
        register.register(RagiumFluids.POTION) {
            dull()
            tintSource = FluidStackTintSource { stack: FluidStack ->
                ARGB.opaque(HTPotionHelper.getContentsOrEmpty(stack).color)
            }
        }
        register.register(RagiumFluids.EXPERIENCE) {
            transparent()
            colorTint(Color(0x99ff00))
        }
        for (color: DyeColor in DyeColor.entries) {
            register.register(RagiumFluids.DYES[color]) {
                dull()
                color.textureDiffuseColor.let(::colorTint)
            }
        }
        register.register(RagiumFluids.HONEY) {
            still = Material(vanillaId(HTConstants.BLOCK, "honey_block_top"), true)
        }
        register.register(RagiumFluids.MUSHROOM_STEW) {
            dull()
            colorTint(Color(0xcc9966))
        }
        register.register(RagiumFluids.MOLTEN_GLASS) {
            molten()
            colorTint(Color(0xffffff))
        }

        // H
        register.register(RagiumFluids.HYDROGEN) {
            transparent()
            colorTint(Color(0x003399))
        }
        register.register(RagiumFluids.STEAM) {
            transparent()
            colorTint(Color(0xccffff))
        }
        // C
        register.register(RagiumFluids.CARBON_DIOXIDE) {
            transparent()
            colorTint(Color(0x336699))
        }
        register.register(RagiumFluids.CREOSOTE) {
            dull()
            colorTint(Color(0x663333))
        }
        register.register(RagiumFluids.SYNTHETIC_GAS) {
            transparent()
            colorTint(Color(0xcccccc))
        }
        register.register(RagiumFluids.BLACK_LIQUOR) {
            dull()
            colorTint(Color(0x333333))
        }
        register.register(RagiumFluids.PLANT_OIL) {
            transparent()
            colorTint(Color(0x669900))
        }
        register.register(RagiumFluids.ALCOHOL) {
            transparent()
            colorTint(Color(0xccccff))
        }
        register.register(RagiumFluids.ALDEHYDE) {
            transparent()
            colorTint(Color(0xcc99ff))
        }
        register.register(RagiumFluids.AROMATIC_COMPOUND) {
            transparent()
            colorTint(Color(0xffcc99))
        }
        register.register(RagiumFluids.CRUDE_OIL) {
            molten()
            colorTint(Color(0x333333))
        }
        register.register(RagiumFluids.SULFURIC_NAPHTHA) {
            dull()
            colorTint(Color(0xff6600))
        }
        register.register(RagiumFluids.NAPHTHA) {
            transparent()
            colorTint(Color(0xff6600))
        }
        register.register(RagiumFluids.SULFURIC_FUEL) {
            dull()
            colorTint(Color(0xff9900))
        }
        register.register(RagiumFluids.FUEL) {
            transparent()
            colorTint(Color(0xff9900))
        }
        register.register(RagiumFluids.MOLTEN_PLASTIC) {
            molten()
            colorTint(Color(0xccccdd))
        }
        register.register(RagiumFluids.GLUE) {
            transparent()
            colorTint(Color(0xff6633))
        }
        // N
        register.register(RagiumFluids.NITRIC_ACID) {
            dull()
            colorTint(Color(0x9999cc))
        }
        register.register(RagiumFluids.LIQUID_EXPLOSIVE) {
            dull()
            colorTint(Color(0xcc3333))
        }
        // O
        register.register(RagiumFluids.OXYGEN) {
            transparent()
            colorTint(Color(0x3399cc))
        }
        // F
        register.register(RagiumFluids.HYDROGEN_FLUORIDE) {
            transparent()
            colorTint(Color(0x33cc66))
        }
        register.register(RagiumFluids.HYDROFLUORIC_ACID) {
            dull()
            colorTint(Color(0x33cc66))
        }

        // Na
        register.register(RagiumFluids.HYDROXIDE_SOLUTION) {
            dull()
            colorTint(Color(0x003366))
        }
        register.register(RagiumFluids.SULFATE_SOLUTION) {
            dull()
            colorTint(Color(0x336666))
        }
        // Al
        register.register(RagiumFluids.ALUMINA_SOLUTION) {
            transparent()
            colorTint(Color(0xffcccc))
        }
        // P
        register.register(RagiumFluids.PHOSPHORIC_ACID) {
            dull()
            colorTint(Color(0xffcc99))
        }
        // S
        register.register(RagiumFluids.HYDROGEN_SULFIDE) {
            transparent()
            colorTint(Color(0xcc6633))
        }
        register.register(RagiumFluids.SULFUR_DIOXIDE) {
            transparent()
            colorTint(Color(0x996600))
        }
        register.register(RagiumFluids.SULFUR_TRIOXIDE) {
            transparent()
            colorTint(Color(0xcc9900))
        }
        register.register(RagiumFluids.SULFURIC_ACID) {
            dull()
            colorTint(Color(0xcc9900))
        }
        // Cl
        register.register(RagiumFluids.HYDROGEN_CHLORIDE) {
            transparent()
            colorTint(Color(0x99cc66))
        }
        register.register(RagiumFluids.HYDROCHLORIC_ACID) {
            dull()
            colorTint(Color(0x99cc66))
        }

        // Ca
        register.register(RagiumFluids.LIMEWATER) {
            dull()
            colorTint(Color(0x006699))
        }
        // Cr
        register.register(RagiumFluids.CHROMIUM_HYDROCHLORIC_SOLUTION) {
            dull()
            colorTint(Color(0x66cc99))
        }

        // Arcane
        register.register(RagiumFluids.ELDRITCH_FLUX) {
            molten()
            colorTint(Color(0x6633cc))
        }
    }

    override fun registerScreens(event: RegisterMenuScreensEvent) {
        event.register(HTBlockWidgetHolderContext.MENU_TYPE.get(), ::HTWidgetContainerScreen)
    }

    override fun registerEntityRenderer(event: EntityRenderersEvent.RegisterRenderers) {
        event.registerBlockEntityRenderer(RagiumBlockEntityTypes.TANK.get(), ::HTTankBlockEntityRenderer)
        event.registerBlockEntityRenderer(RagiumBlockEntityTypes.EXPERIENCE_TANK.get(), ::HTTankBlockEntityRenderer)
        event.registerBlockEntityRenderer(RagiumBlockEntityTypes.CREATIVE_TANK.get(), ::HTTankBlockEntityRenderer)

        event.registerBlockEntityRenderer(RagiumBlockEntityTypes.BATTERY.get(), ::HTBatteryBlockEntityRenderer)
        event.registerBlockEntityRenderer(RagiumBlockEntityTypes.CREATIVE_BATTERY.get(), ::HTBatteryBlockEntityRenderer)

        event.registerBlockEntityRenderer(RagiumBlockEntityTypes.COKE_OVEN.get(), ::HTMultiblockPreviewRenderer)
    }

    @JvmStatic
    private fun registerTooltipAppenders(event: RegisterTooltipAppendersEvent) {
        event.registerAppender(
            TooltipLocation.HEAD,
        ) { stack: ItemStack, _, _, _, _, builder: Consumer<Text> ->
            if (!stack.`is`(RagiumTags.Items.SHOW_ENERGY_TOOLTIPS)) return@registerAppender
            val view: HTEnergyView = HTEnergyCapabilities.getStorage(stack) ?: return@registerAppender
            val isCreative: Boolean = stack.`is`(RagiumTags.BlockItems.STORAGES_CREATIVE.item)
            // Energy Amount
            val amount: Int = view.amount
            when {
                isCreative -> HTCommonTranslation.STORED_FE.translateColored(ChatFormatting.GRAY, HTCommonTranslation.INFINITE)
                amount <= 0 -> HTCommonTranslation.EMPTY.translateColored(ChatFormatting.RED)
                else -> HTCommonTranslation.STORED_FE.translateColored(ChatFormatting.GRAY, amount)
            }.let(builder::accept)
            // Energy Capacity
            when (isCreative) {
                true -> HTCommonTranslation.CAPACITY.translateColored(ChatFormatting.BLUE, ChatFormatting.GRAY, HTCommonTranslation.INFINITE)
                false -> HTCommonTranslation.CAPACITY_FE.translateColored(ChatFormatting.BLUE, ChatFormatting.GRAY, view.capacity)
            }.let(builder::accept)
        }
        event.registerAppender(
            TooltipLocation.HEAD,
        ) { stack: ItemStack, _, _, _, _, builder: Consumer<Text> ->
            if (!stack.`is`(RagiumTags.Items.SHOW_FLUID_TOOLTIPS)) return@registerAppender
            val view: HTFluidView = HTFluidCapabilities.getSlot(stack, 0) ?: return@registerAppender
            val isCreative: Boolean = stack.`is`(RagiumTags.BlockItems.STORAGES_CREATIVE.item)
            // Fluid Name
            val resource: FluidResource = view.resource
            when {
                resource.isEmpty -> HTCommonTranslation.EMPTY.translateColored(ChatFormatting.RED)

                isCreative -> HTCommonTranslation.STORED.translateColored(
                    ChatFormatting.LIGHT_PURPLE,
                    resource.hoverName,
                    ChatFormatting.GRAY,
                    HTCommonTranslation.INFINITE,
                )

                else -> HTCommonTranslation.STORED_MB.translateColored(
                    ChatFormatting.LIGHT_PURPLE,
                    resource.hoverName,
                    ChatFormatting.GRAY,
                    view.amount,
                )
            }.let(builder::accept)
            // Tank Capacity
            when (isCreative) {
                true -> HTCommonTranslation.CAPACITY.translateColored(ChatFormatting.BLUE, ChatFormatting.GRAY, HTCommonTranslation.INFINITE)
                false -> HTCommonTranslation.CAPACITY_MB.translateColored(ChatFormatting.BLUE, ChatFormatting.GRAY, view.currentCapacity)
            }.let(builder::accept)
        }

        event.registerAppender(
            TooltipLocation.PRE_ITEM_INFO,
            TooltipAppender.createComponentAppender(RagiumDataComponents.ITEM_TOOLTIP),
        )
        event.registerAppender(
            TooltipLocation.PRE_ITEM_INFO,
            TooltipAppender.createComponentAppender(RagiumDataComponents.UPGRADE),
        )
        event.registerAppender(
            TooltipLocation.PRE_ITEM_INFO,
            TooltipAppender.createComponentAppender(RagiumDataComponents.UPGRADES),
        )
    }

    @JvmStatic
    private fun registerSpecialModelRenderer(event: RegisterSpecialModelRendererEvent) {
        event.register(RagiumAPI.id("battery"), HTBatteryItemRenderer.Unbaked.CODEC)
        event.register(RagiumAPI.id("tank"), HTTankItemRenderer.Unbaked.CODEC)
    }
}
