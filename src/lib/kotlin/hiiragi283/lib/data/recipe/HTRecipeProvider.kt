package hiiragi283.lib.data.recipe

import hiiragi283.lib.HTComparators
import hiiragi283.lib.HTConstants
import hiiragi283.lib.collection.Nel
import hiiragi283.lib.collection.nelOf
import hiiragi283.lib.collection.toNel
import hiiragi283.lib.color.HTColoredContents
import hiiragi283.lib.data.ConditionalExporter
import hiiragi283.lib.data.ExporterDataProvider
import hiiragi283.lib.data.HolderAcceptor
import hiiragi283.lib.data.buildDataPatch
import hiiragi283.lib.data.recipe.builder.VanillaRecipeBuilders
import hiiragi283.lib.data.recipe.builder.result
import hiiragi283.lib.data.recipe.builder.vanilla.HTSmithingRecipeBuilder
import hiiragi283.lib.data.recipe.ingredient.HTItemIngredientBuilder
import hiiragi283.lib.data.recipe.ingredient.IngredientBuilder
import hiiragi283.lib.item.armor.HTArmorCollection
import hiiragi283.lib.item.tool.HTToolCollection
import hiiragi283.lib.recipe.ingredient.HTMaterialTagsIngredient
import hiiragi283.lib.registry.HTSimpleDeferredItem
import hiiragi283.lib.resource.toId
import hiiragi283.lib.tag.CommonTagPrefixes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.lib.tag.HTMaterialLike
import hiiragi283.lib.tag.HTTagPrefix
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.data.recipe.builder.RagiumRecipeBuilders
import hiiragi283.ragium.api.material.RagiumMaterial
import hiiragi283.ragium.api.material.RagiumMaterialHelper
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.conditions.NeoForgeConditions
import net.neoforged.neoforge.common.crafting.DataComponentIngredient
import net.neoforged.neoforge.common.crafting.DifferenceIngredient
import java.util.concurrent.CompletableFuture

/**
 * Hiiragi Seriesで使用される，レシピ向けの[ExporterDataProvider]の拡張クラスです。
 * 参照 : [Minecraft - RecipeProvider][net.minecraft.data.recipes.RecipeProvider]
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
abstract class HTRecipeProvider(packOutput: PackOutput, future: CompletableFuture<HolderLookup.Provider>, modId: String) :
    ExporterDataProvider<Recipe<*>>(packOutput, future, Registries.RECIPE, modId, Recipe.CONDITIONAL_CODEC) {
    // Ingredient
    /**
     * @since 26.1.19
     */
    protected fun ingredient(tagKey: TagKey<Item>): Ingredient = Ingredient.of(holderSet(tagKey))

    /**
     * @since 26.1.19
     */
    protected fun ingredient(prefix: HTTagPrefix, material: HTMaterialLike): Ingredient = Ingredient.of(holderSet(prefix, material))

    /**
     * @since 26.1.7
     */
    protected fun materialTags(tags: Nel<TagKey<Item>>): HTMaterialTagsIngredient = HTMaterialTagsIngredient(tags)

    /**
     * @since 26.1.7
     */
    protected fun materialTags(prefixes: Nel<HTTagPrefix>, materials: Nel<HTMaterialLike>): HTMaterialTagsIngredient = materialTags(
        prefixes
            .flatMap { prefix: HTTagPrefix -> materials.map(prefix::itemTagKey) }
            .toSortedSet(HTComparators.TAG_KEY)
            .toNel(),
    )

    /**
     * @since 26.1.7
     */
    protected fun materialTags(prefixes: Nel<HTTagPrefix>, material: HTMaterialLike): HTMaterialTagsIngredient =
        materialTags(prefixes.map { it.itemTagKey(material) })

    /**
     * @since 26.1.7
     */
    protected fun materialTags(prefix: HTTagPrefix, materials: Nel<HTMaterialLike>): HTMaterialTagsIngredient =
        materialTags(materials.map(prefix::itemTagKey))

    /**
     * @since 26.1.7
     */
    protected fun dustOrGem(material: HTMaterialLike): HTMaterialTagsIngredient =
        materialTags(nelOf(CommonTagPrefixes.DUST, CommonTagPrefixes.GEM), material)

    /**
     * @since 26.1.7
     */
    protected fun dustOrIngot(material: HTMaterialLike): HTMaterialTagsIngredient =
        materialTags(nelOf(CommonTagPrefixes.DUST, CommonTagPrefixes.INGOT), material)

    /**
     * @since 26.1.14
     */
    protected fun nonDamaged(items: HolderSet<Item>): Ingredient =
        DataComponentIngredient.of(false, buildDataPatch { set(DataComponents.DAMAGE, 0) }, items)

    /**
     * @since 26.1.14
     */
    protected inline fun nonDamaged(builderAction: HolderAcceptor.ItemSetBuilder.() -> Unit): Ingredient =
        nonDamaged(HolderAcceptor.buildItemSet(builderAction))

    /**
     * @since 26.1.19
     */
    protected inline fun difference(base: IngredientBuilder.() -> Unit, substruct: IngredientBuilder.() -> Unit) =
        DifferenceIngredient.of(IngredientBuilder.build(base), IngredientBuilder.build(substruct))

    // Builder

    /**
     * @since 26.1.9
     */
    protected inline fun netheriteUpgrading(builderAction: HTSmithingRecipeBuilder.() -> Unit) {
        VanillaRecipeBuilders.smithing {
            template { items { +Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE } }
            addition { +holderSet(CommonTagPrefixes.INGOT, RagiumMaterial.Alloy.NETHERITE) }
            builderAction()
        }.save(exporter)
    }

    /**
     * @since 26.1.20
     */
    protected fun coloring(contents: HTColoredContents) {
        contents.uncolored?.let { uncolored: ItemLike ->
            // Bleaching
            RagiumRecipeBuilders.assembling {
                ingredient { +holderSet(contents.allTag) }
                ingredient { items { +HTSimpleDeferredItem(RagiumAPI.id("soap")) } }
                result { +uncolored.asItem() }
                time /= 4
                recipeId replace id("uncolored/${contents.serializedName}")
            }.save(exporter)
            // Coloring
            for (color: DyeColor in DyeColor.entries) {
                val name: String = color.serializedName
                RagiumRecipeBuilders.bathing {
                    itemIngredient { items { +uncolored.asItem() } }
                    fluidIngredient {
                        +holderSet(HTCommonTags.Fluids.DYES[color])
                        amount /= 8
                    }
                    result { +contents.items[color].asItem() }
                    time /= 4
                    recipeId replace id("$name/${contents.serializedName}")
                }.save(exporter)
            }
        } ?: run {
            // Coloring
            for (color: DyeColor in DyeColor.entries) {
                RagiumRecipeBuilders.bathing {
                    itemIngredient { +holderSet(contents.allTag) }
                    fluidIngredient {
                        +holderSet(HTCommonTags.Fluids.DYES[color])
                        amount /= 8
                    }
                    result { +contents.items[color].asItem() }
                    time /= 4
                    recipeId replace id("${color.serializedName}/${contents.serializedName}")
                }.save(exporter)
            }
        }
    }

    // Recycling

    /**
     * @since 26.1.20
     */
    protected fun recycleMaterial(
        outputCount: Int,
        suffix: String,
        dust: ItemLike? = null,
        gem: ItemLike? = null,
        ingot: ItemLike? = null,
        ingredient: HTItemIngredientBuilder.() -> Unit,
    ) {
        // Crushing
        dust?.let {
            RagiumRecipeBuilders.crushing {
                ingredient(ingredient)
                result {
                    +it.asItem()
                    count = outputCount
                }
                recipeId suffix suffix
            }.save(exporter)
        }
        // Cutting
        gem?.let {
            RagiumRecipeBuilders.cutting {
                ingredient(ingredient)
                result {
                    +it.asItem()
                    count = outputCount
                }
                recipeId suffix suffix
            }.save(exporter)
        }
        // Alloying
        ingot?.let {
            RagiumRecipeBuilders.alloying {
                ingredient(ingredient)
                ingredient { +holderSet(Tags.Items.SANDS) }
                result {
                    +it.asItem()
                    count = outputCount
                }
                recipeId suffix suffix
            }.save(exporter)
        }
    }

    /**
     * @since 26.1.20
     */
    protected fun recycleArmor(armors: HTArmorCollection<ItemLike>, dust: ItemLike? = null, gem: ItemLike? = null, ingot: ItemLike? = null) {
        // XX Armor -> XX Dust
        recycleMaterial(5, "_from_helmet", dust, gem, ingot) { +nonDamaged { +armors.helmet.asItem() } }
        recycleMaterial(8, "_from_chestplate", dust, gem, ingot) { +nonDamaged { +armors.chestplate.asItem() } }
        recycleMaterial(7, "_from_leggings", dust, gem, ingot) { +nonDamaged { +armors.leggings.asItem() } }
        recycleMaterial(4, "_from_boots", dust, gem, ingot) { +nonDamaged { +armors.boots.asItem() } }
    }

    /**
     * @since 26.1.20
     */
    protected fun recycleTool(tools: HTToolCollection<ItemLike>, dust: ItemLike? = null, gem: ItemLike? = null, ingot: ItemLike? = null) {
        // XX Tool -> XX Dust + Sawdust
        recycleMaterial(1, "_from_shovel", dust, gem, ingot) { +nonDamaged { +tools.shovel.asItem() } }
        recycleMaterial(3, "_from_pickaxe", dust, gem, ingot) { +nonDamaged { +tools.pickaxe.asItem() } }
        recycleMaterial(3, "_from_axe", dust, gem, ingot) { +nonDamaged { +tools.axe.asItem() } }
        recycleMaterial(2, "_from_hoe", dust, gem, ingot) { +nonDamaged { +tools.hoe.asItem() } }
        recycleMaterial(2, "_from_sword", dust, gem, ingot) { +nonDamaged { +tools.sword.asItem() } }
    }

    /**
     * @since 26.1.20
     */
    protected fun recycleEquipment(
        tools: HTToolCollection<ItemLike>,
        armors: HTArmorCollection<ItemLike>,
        dust: ItemLike? = null,
        gem: ItemLike? = null,
        ingot: ItemLike? = null,
    ) {
        recycleArmor(armors, dust, gem, ingot)
        recycleTool(tools, dust, gem, ingot)
    }

    /**
     * @since 26.1.20
     */
    protected fun recycleMaterial(
        material: HTMaterialLike,
        outputCount: Int,
        suffix: String,
        dust: ItemLike? = RagiumMaterialHelper.INSTANCE.getDust(material),
        gem: ItemLike? = RagiumMaterialHelper.INSTANCE.getGem(material),
        ingot: ItemLike? = RagiumMaterialHelper.INSTANCE.getIngot(material),
        ingredient: HTItemIngredientBuilder.() -> Unit,
    ) {
        // Crushing
        dust?.let {
            RagiumRecipeBuilders.crushing {
                ingredient(ingredient)
                result {
                    +it.asItem()
                    count = outputCount
                }
                recipeId suffix suffix
            }.save(exporter)
        }
        // Cutting
        gem?.let {
            RagiumRecipeBuilders.cutting {
                ingredient(ingredient)
                result {
                    +it.asItem()
                    count = outputCount
                }
                recipeId suffix suffix
            }.save(exporter)
        }
        // Alloying
        ingot?.let {
            RagiumRecipeBuilders.alloying {
                ingredient(ingredient)
                ingredient { +holderSet(Tags.Items.SANDS) }
                result {
                    +it.asItem()
                    count = outputCount
                }
                recipeId suffix suffix
            }.save(exporter)
        }
    }

    /**
     * @since 26.1.20
     */
    protected fun recycleArmor(
        material: HTMaterialLike,
        armors: HTArmorCollection<ItemLike>,
        dust: ItemLike? = RagiumMaterialHelper.INSTANCE.getDust(material),
        gem: ItemLike? = RagiumMaterialHelper.INSTANCE.getGem(material),
        ingot: ItemLike? = RagiumMaterialHelper.INSTANCE.getIngot(material),
    ) {
        // XX Armor -> XX Dust
        recycleMaterial(material, 5, "_from_helmet", dust, gem, ingot) { +nonDamaged { +armors.helmet.asItem() } }
        recycleMaterial(material, 8, "_from_chestplate", dust, gem, ingot) { +nonDamaged { +armors.chestplate.asItem() } }
        recycleMaterial(material, 7, "_from_leggings", dust, gem, ingot) { +nonDamaged { +armors.leggings.asItem() } }
        recycleMaterial(material, 4, "_from_boots", dust, gem, ingot) { +nonDamaged { +armors.boots.asItem() } }
    }

    /**
     * @since 26.1.20
     */
    protected fun recycleTool(
        material: HTMaterialLike,
        tools: HTToolCollection<ItemLike>,
        dust: ItemLike? = RagiumMaterialHelper.INSTANCE.getDust(material),
        gem: ItemLike? = RagiumMaterialHelper.INSTANCE.getGem(material),
        ingot: ItemLike? = RagiumMaterialHelper.INSTANCE.getIngot(material),
    ) {
        // XX Tool -> XX Dust + Sawdust
        recycleMaterial(material, 1, "_from_shovel", dust, gem, ingot) { +nonDamaged { +tools.shovel.asItem() } }
        recycleMaterial(material, 3, "_from_pickaxe", dust, gem, ingot) { +nonDamaged { +tools.pickaxe.asItem() } }
        recycleMaterial(material, 3, "_from_axe", dust, gem, ingot) { +nonDamaged { +tools.axe.asItem() } }
        recycleMaterial(material, 2, "_from_hoe", dust, gem, ingot) { +nonDamaged { +tools.hoe.asItem() } }
        recycleMaterial(material, 2, "_from_sword", dust, gem, ingot) { +nonDamaged { +tools.sword.asItem() } }
    }

    /**
     * @since 26.1.20
     */
    protected fun recycleEquipment(
        material: HTMaterialLike,
        tools: HTToolCollection<ItemLike>,
        armors: HTArmorCollection<ItemLike>,
        dust: ItemLike? = RagiumMaterialHelper.INSTANCE.getDust(material),
        gem: ItemLike? = RagiumMaterialHelper.INSTANCE.getGem(material),
        ingot: ItemLike? = RagiumMaterialHelper.INSTANCE.getIngot(material),
    ) {
        recycleArmor(material, armors, dust, gem, ingot)
        recycleTool(material, tools, dust, gem, ingot)
    }

    //    Integration    //

    abstract class Integration(
        packOutput: PackOutput,
        future: CompletableFuture<HolderLookup.Provider>,
        modId: String,
        protected val integrationModId: String,
    ) : HTRecipeProvider(packOutput, future, modId) {
        private val builtInIds: Set<String> = HTConstants.getBuiltInIdSet(modId)

        fun integrationId(path: String): Identifier = integrationModId.toId(path)

        fun integrationId(path: String, vararg path1: String): Identifier = integrationModId.toId(path, *path1)

        final override fun modifyId(id: Identifier): Identifier {
            val namespace: String = id.namespace
            val path: List<String> = id.path.split("/", limit = 2)
            return if (namespace in builtInIds) {
                id(path[0], integrationModId, path[1])
            } else {
                id(path[0], namespace, path[1])
            }
        }

        override fun initExporter(default: ConditionalExporter<Recipe<*>>): ConditionalExporter<Recipe<*>> =
            default.withConditions(NeoForgeConditions.modLoaded(integrationModId))

        override fun getName(): String = "Integration Recipes - $integrationModId"
    }
}
