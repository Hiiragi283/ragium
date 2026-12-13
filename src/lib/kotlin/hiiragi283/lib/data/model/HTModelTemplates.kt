package hiiragi283.lib.data.model

import hiiragi283.lib.HTConstants
import hiiragi283.ragium.api.RagiumAPI
import net.minecraft.client.data.models.model.TextureMapping
import net.minecraft.client.data.models.model.TextureSlot
import net.minecraft.client.data.models.model.TexturedModel
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplate
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder

/**
 * Hiiragi Seriesで使用される[ExtendedModelTemplate]をまとめたクラスです。
 *
 * 参照 : [Minecraft - TexturedModel][TexturedModel]
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
data object HTModelTemplates {
    /**
     * @since 26.1.17
     */
    @JvmField
    val BATTERY_TEMPLATE: ExtendedModelTemplate = ExtendedModelTemplateBuilder.builder()
        .parent(RagiumAPI.id(HTConstants.BLOCK, "battery_template"))
        .requiredTextureSlot(Slots.INNER)
        .requiredTextureSlot(Slots.OUTER)
        .build()

    @JvmField
    val FLUID_BLOCK: ExtendedModelTemplate = ExtendedModelTemplateBuilder.builder()
        .requiredTextureSlot(TextureSlot.PARTICLE)
        .build()

    /**
     * @since 26.1.7
     */
    @JvmField
    val TANK_TEMPLATE: ExtendedModelTemplate = ExtendedModelTemplateBuilder.builder()
        .parent(RagiumAPI.id(HTConstants.BLOCK, "tank_template"))
        .requiredTextureSlot(TextureSlot.TOP)
        .requiredTextureSlot(TextureSlot.SIDE)
        .build()

    /**
     * @since 26.1.12
     */
    @JvmField
    val DYNAMO_TEMPLATE: ExtendedModelTemplate = ExtendedModelTemplateBuilder.builder()
        .parent(RagiumAPI.id(HTConstants.BLOCK, "dynamo_template"))
        .requiredTextureSlot(TextureSlot.TOP)
        .requiredTextureSlot(TextureSlot.SIDE)
        .build()

    /**
     * Hiiragi Seriesで使用される[TextureSlot]をまとめたクラスです。
     *
     * 参照 : [Minecraft - TextureSlot][TextureSlot]
     * @author Hiiragi Tsubasa
     * @since 26.1.17
     */
    data object Slots {
        @JvmField
        val INNER: TextureSlot = TextureSlot.create("inner")

        @JvmField
        val OUTER: TextureSlot = TextureSlot.create("outer")
    }

    /**
     * Hiiragi Seriesで使用される[TexturedModel.Provider]をまとめたクラスです。
     *
     * 参照 : [Minecraft - TexturedModel.Provider][TexturedModel.Provider]
     * @author Hiiragi Tsubasa
     * @since 26.1.7
     */
    data object Providers {
        /**
         * @since 26.1.17
         */
        @JvmField
        val BATTERY_TEMPLATE: TexturedModel.Provider = TexturedModel.createDefault(
            { block: Block ->
                buildTextureMapping {
                    put(Slots.INNER, TextureMapping.getBlockTexture(block, "_inner"))
                    put(Slots.OUTER, TextureMapping.getBlockTexture(block, "_outer"))
                }
            },
            HTModelTemplates.BATTERY_TEMPLATE,
        )

        @JvmField
        val TANK_TEMPLATE: TexturedModel.Provider = TexturedModel.createDefault(TextureMapping::cubeTop, HTModelTemplates.TANK_TEMPLATE)

        /**
         * @since 26.1.12
         */
        @JvmField
        val DYNAMO_TEMPLATE: TexturedModel.Provider = TexturedModel.createDefault(TextureMapping::cubeTop, HTModelTemplates.DYNAMO_TEMPLATE)
    }
}
