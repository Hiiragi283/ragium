package hiiragi283.lib.registry

import hiiragi283.lib.HTConstants
import hiiragi283.lib.fluid.HTVirtualFluid
import hiiragi283.lib.resource.toId
import hiiragi283.lib.tag.createTagKey
import hiiragi283.lib.util.HTBuilderMarker
import hiiragi283.lib.util.Identity
import hiiragi283.lib.util.identity
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.item.BucketItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.DispenserBlock
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.Fluid
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.fluids.BaseFlowingFluid
import net.neoforged.neoforge.fluids.FluidType
import net.neoforged.neoforge.transfer.fluid.DispenseFluidContainer

/**
 * [液体][Fluid]を登録する[HTDeferredRegister]の補助クラスです。
 * @author Hiiragi Tsubasa
 * @since 26.1.0
 */
class HTFluidContentRegister(modId: String) : RegistryAliasAcceptor {
    private val fluidRegister: HTDeferredRegister<Fluid> = HTDeferredRegister(Registries.FLUID, modId)
    private val typeRegister = HTDeferredFluidTypeRegister(modId)
    private val blockRegister = HTDeferredBlockRegister(modId)
    private val itemRegister = HTDeferredItemRegister(modId)

    /**
     * 登録された液体の一覧を取得します。
     */
    fun asFluidSequence(): Sequence<HTDeferredHolder<Fluid, *>> = fluidRegister.asSequence()

    /**
     * 登録された[FluidType]の一覧を取得します。
     */
    fun asTypeSequence(): Sequence<HTSimpleDeferredFluidType> = typeRegister.asSequence()

    /**
     * 登録された液体ブロックの一覧を取得します。
     */
    fun asBlockSequence(): Sequence<HTSimpleDeferredBlock> = blockRegister.asSequence()

    /**
     * 登録された液体入りバケツの一覧を取得します。
     */
    fun asItemSequence(): Sequence<HTSimpleDeferredItem> = itemRegister.asSequence()

    /**
     * 登録された[HTFluidContent]の一覧
     */
    val entries: Set<HTFluidContent> field: MutableSet<HTFluidContent> = ObjectLinkedOpenHashSet()

    /**
     * 登録された[HTFluidContent]の一覧を取得します。
     */
    fun asSequence(): Sequence<HTFluidContent> = entries.asSequence()

    private val contentsCache: MutableMap<ResourceKey<Fluid>, HTFluidContent> = Object2ObjectLinkedOpenHashMap()

    /**
     * [HTFluidContent]を取得します。
     * @param key 対応する液体の[ResourceKey]
     * @return 対応する[HTFluidContent]がない場合はnull`
     */
    operator fun get(key: ResourceKey<Fluid>): HTFluidContent? = contentsCache[key]

    override fun addAlias(from: Identifier, to: Identifier) {
        typeRegister.addAlias(from, to)

        fluidRegister.addAlias(from, to)
        fluidRegister.addAlias(from.withPrefix("flowing_"), to.withPrefix("flowing_"))

        blockRegister.addAlias(from, to)

        itemRegister.addAlias(from.withSuffix("_bucket"), to.withSuffix("_bucket"))
        itemRegister.addAlias(to.withSuffix("_bucket"), to.withPrefix("bucket/"))
    }

    override fun addAlias(from: String, to: String) {
        typeRegister.addAlias(from, to)

        fluidRegister.addAlias(from, to)
        fluidRegister.addAlias("flowing_$from", "flowing_$to")

        blockRegister.addAlias(from, to)

        itemRegister.addAlias("${from}_bucket", "${to}_bucket")
        itemRegister.addAlias("${to}_bucket", "bucket/$to")
    }

    /**
     * [IEventBus]に登録します。
     */
    fun register(eventBus: IEventBus) {
        fluidRegister.register(eventBus)
        typeRegister.register(eventBus)
        blockRegister.register(eventBus)
        itemRegister.register(eventBus)

        eventBus.addListener { event: FMLCommonSetupEvent ->
            event.enqueueWork {
                for (item: HTSimpleDeferredItem in asItemSequence()) {
                    DispenserBlock.registerBehavior(item, DispenseFluidContainer.getInstance())
                }
            }
        }
    }

    /**
     * 液体源のみの新しい液体を登録します。
     * @param name 液体のIDのパス
     * @param builderAction [VirtualBuilder]を初期化するブロック
     * @return 新しい[HTFluidContent]のインスタンス
     */
    inline fun registerVirtual(name: String, builderAction: VirtualBuilder.() -> Unit): HTFluidContent.Virtual =
        VirtualBuilder(name).apply(builderAction).build()

    /**
     * 液体流をもつの新しい液体を登録します。
     * @param name 液体のIDのパス
     * @param builderAction [FlowingBuilder]を初期化するブロック
     * @return 新しい[HTFluidContent]のインスタンス
     */
    inline fun registerFlowing(name: String, builderAction: FlowingBuilder.() -> Unit): HTFluidContent.Flowing =
        FlowingBuilder(name).apply(builderAction).build()

    //    Builder    //

    /**
     * [HTFluidContent]のビルダークラスです。
     * @param FLUID 液体のクラス
     * @param CONTENT 出力する[HTFluidContent]のクラス
     * @author Hiiragi Tsubasa
     * @since 26.1.0
     */
    @HTBuilderMarker
    abstract inner class Builder<FLUID : Fluid, CONTENT : HTFluidContent>(protected val name: String) {
        // Required
        /**
         * [FluidType]のプロパティ
         */
        lateinit var properties: FluidType.Properties

        /**
         * [FluidType]を作るブロック
         */
        var typeFactory: (FluidType.Properties) -> FluidType = ::FluidType

        /**
         * 液体入りバケツを作るブロック
         */
        var bucketFactory: ItemWithContextFactory<Fluid, Item> = ::BucketItem

        /**
         * 液体入りバケツのプロパティ
         */
        var bucketProperties: Identity<Item.Properties> = identity()

        /**
         * 液体の共通タグ
         */
        var fluidTag: Identifier = HTConstants.COMMON.toId(name)

        /**
         * 液体入りバケツの共通タグ
         */
        var bucketTag: Identifier = HTConstants.COMMON.toId("buckets", name)
        // Optional

        fun build(): CONTENT {
            // Fluid Type
            val typeHolder: HTSimpleDeferredFluidType = typeRegister.registerType(
                name,
                properties.descriptionId("block.${typeRegister.namespace}.$name").isWaterLike(true),
                typeFactory,
            )
            // Fluid Holder
            val sourceHolder: HTDeferredHolder<Fluid, FLUID> = HTDeferredHolder(fluidRegister.createKey(name))
            // Bucket Item
            val bucketName = "bucket/$name"
            val bucketHolder: HTSimpleDeferredItem = itemRegister.registerItem(
                bucketName,
                { bucketFactory(sourceHolder.get(), it) },
                { bucketProperties(it).stacksTo(1).craftRemainder(Items.BUCKET) },
            )
            itemRegister.addAlias("${name}_bucket", bucketName)
            val content: CONTENT = createContent(
                typeHolder,
                sourceHolder,
                bucketHolder,
                Registries.FLUID.createTagKey(fluidTag),
                Registries.ITEM.createTagKey(bucketTag),
            )
            entries += content
            contentsCache[sourceHolder.key] = content
            if (content is HTFluidContent.Flowing) {
                contentsCache[content.flowingHolder.key] = content
            }
            return content
        }

        protected abstract fun createContent(
            typeHolder: HTSimpleDeferredFluidType,
            sourceHolder: HTDeferredHolder<Fluid, FLUID>,
            bucketHolder: HTSimpleDeferredItem,
            fluidTag: TagKey<Fluid>,
            bucketTag: TagKey<Item>,
        ): CONTENT
    }

    /**
     * [HTFluidContent.Virtual]向けの[Builder]の実装クラスです。
     * @author Hiiragi Tsubasa
     * @since 26.1.0
     */
    inner class VirtualBuilder(name: String) : Builder<HTVirtualFluid, HTFluidContent.Virtual>(name) {
        override fun createContent(
            typeHolder: HTSimpleDeferredFluidType,
            sourceHolder: HTDeferredHolder<Fluid, HTVirtualFluid>,
            bucketHolder: HTSimpleDeferredItem,
            fluidTag: TagKey<Fluid>,
            bucketTag: TagKey<Item>,
        ): HTFluidContent.Virtual {
            // Content
            fluidRegister.register(name) { _ -> HTVirtualFluid(typeHolder, bucketHolder) }
            return HTFluidContent.Virtual(
                typeHolder,
                sourceHolder,
                bucketHolder,
                fluidTag,
                bucketTag,
            )
        }
    }

    /**
     * [HTFluidContent.Flowing]向けの[Builder]の実装クラスです。
     * @author Hiiragi Tsubasa
     * @since 26.1.0
     */
    inner class FlowingBuilder(name: String) : Builder<BaseFlowingFluid, HTFluidContent.Flowing>(name) {
        /**
         * 液体のプロパティ
         */
        var fluidProperties: Identity<BaseFlowingFluid.Properties> = identity()

        /**
         * 液体源を作るブロック
         */
        var sourceFactory: (BaseFlowingFluid.Properties) -> BaseFlowingFluid.Source = BaseFlowingFluid::Source

        /**
         * 液体流を作るブロック
         */
        var flowingFactory: (BaseFlowingFluid.Properties) -> BaseFlowingFluid.Flowing = BaseFlowingFluid::Flowing

        /**
         * 液体ブロックを作成するブロック
         *
         * `null`の場合，液体ブロックは作成されません。
         */
        var blockFactory: ((BaseFlowingFluid, BlockBehaviour.Properties) -> LiquidBlock)? = ::LiquidBlock

        override fun createContent(
            typeHolder: HTSimpleDeferredFluidType,
            sourceHolder: HTDeferredHolder<Fluid, BaseFlowingFluid>,
            bucketHolder: HTSimpleDeferredItem,
            fluidTag: TagKey<Fluid>,
            bucketTag: TagKey<Item>,
        ): HTFluidContent.Flowing {
            // Liquid Block
            val blockHolder: HTDeferredBlock<LiquidBlock>? = blockFactory?.let {
                blockRegister.registerBlock(
                    name,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER),
                ) { prop: BlockBehaviour.Properties -> it(sourceHolder.get(), prop) }
            }
            // Fluid
            val flowingHolder: HTDeferredHolder<Fluid, BaseFlowingFluid.Flowing> =
                HTDeferredHolder(fluidRegister.createKey("flowing_$name"))
            val fluidProperties: BaseFlowingFluid.Properties = BaseFlowingFluid
                .Properties(typeHolder, sourceHolder, flowingHolder)
                .let(fluidProperties)
                .bucket(bucketHolder)
            blockHolder?.let(fluidProperties::block)
            fluidRegister.register(name) { _ -> sourceFactory(fluidProperties) }
            fluidRegister.register(flowingHolder.id.path) { _ -> flowingFactory(fluidProperties) }
            // Content
            return HTFluidContent.Flowing(
                typeHolder,
                sourceHolder,
                bucketHolder,
                fluidTag,
                bucketTag,
                flowingHolder,
                blockHolder,
            )
        }
    }
}
