package hiiragi283.ragium.data.lang

import hiiragi283.lib.data.lang.HTLangProvider
import hiiragi283.lib.data.lang.HTLangTypes
import hiiragi283.lib.tag.HTCommonTags
import hiiragi283.lib.text.HTCommonTranslation
import hiiragi283.ragium.api.RagiumAPI
import hiiragi283.ragium.api.tag.RagiumTags
import hiiragi283.ragium.api.text.RagiumTranslation
import hiiragi283.ragium.common.advancment.RagiumAdvancementKeys
import hiiragi283.ragium.common.block.RagiumBlocks
import hiiragi283.ragium.common.effect.RagiumMobEffects
import hiiragi283.ragium.common.fluid.RagiumFluids
import hiiragi283.ragium.common.item.RagiumCreativeModeTabs
import hiiragi283.ragium.common.item.RagiumItems
import hiiragi283.ragium.common.item.alchemy.RagiumPotions
import hiiragi283.ragium.integration.jade.HTMachineOwnerProvider
import hiiragi283.ragium.integration.jade.HTMachineUpgradeProvider
import net.minecraft.data.PackOutput

class RagiumJapaneseLangProvider(output: PackOutput) :
    HTLangProvider(output, RagiumAPI.MOD_ID, HTLangTypes.JA_JP),
    RagiumLangProvider {
    override fun addTranslations() {
        addPatternTranslations(this)

        // Advancement
        add(RagiumAdvancementKeys.ROOT, "ラギウム", "ラギウムへようこそ!")
        add(RagiumAdvancementKeys.UPGRADE_STATION, "ビルドアップ", "強化ステーションを作る")

        add(RagiumAdvancementKeys.SOOTY_IRON, "大理石のように", "煤鉄インゴットを作る")
        add(RagiumAdvancementKeys.STEEL, "不変", "インバーインゴットを作る")
        add(RagiumAdvancementKeys.BLACK_STEEL, "TFCではない…", "黒鋼インゴットを作る")

        add(RagiumAdvancementKeys.ASSEMBLER, "ガッチャーンコ！", "組立機を作る")
        add(RagiumAdvancementKeys.CRUSHER, "カタストロム・クラッシャー", "破砕機を作る")
        add(RagiumAdvancementKeys.PULVERIZER, "パルバライズ！", "粉砕機を作る")

        add(RagiumAdvancementKeys.SMELTER, "電動かまど", "製錬炉を作る")
        add(RagiumAdvancementKeys.ALLOY_SMELTER, "ガッチャーンコ！ファイヤー！", "合金炉を作る")

        add(RagiumAdvancementKeys.CHEMICAL_REACTOR, "ベストマッチ！", "化学反応室を作る")
        add(RagiumAdvancementKeys.PLASTIC, "Plas-Tic", "溶融プラスチックを手に入れる")

        add(RagiumAdvancementKeys.BREWERY, "工場のお薬屋さん", "醸造機を作る")

        add(RagiumAdvancementKeys.SCANNER, "スキャニングチャージ！", "レーザースキャナを作る")
        add(RagiumAdvancementKeys.RECONSTRUCTOR, "原子ではない…", "再構築機を作る")
        add(RagiumAdvancementKeys.ELDRITCH, "せかいのそとへ", "異質な真珠を手に入れる")

        add(RagiumAdvancementKeys.ENCHANTER, "選択的エンチャント", "エンチャンターを作る")

        add(RagiumAdvancementKeys.RAGINITE, "レッドストーンのように", "ラギナイトの粉を手に入れる")
        add(RagiumAdvancementKeys.RAGIUM, "ラギウム、再び", "ラギウムインゴットを作る")
        add(RagiumAdvancementKeys.RAGIUM_SABER, "オールマイティセイバー", "ラギウムセイバーを作る")

        // Block
        add(RagiumBlocks.QUARTZ_GLASS, "クォーツガラス")
        add(RagiumBlocks.QUARTZ_GLASS_PANE, "クォーツガラス板")

        add(RagiumBlocks.WATER_MILL, "水力発電機")
        add(RagiumBlocks.WIND_MILL, "風力発電機")
        add(RagiumBlocks.SOLID_BOILER, "固体燃料ボイラー")
        add(RagiumBlocks.SOLAR_BOILER, "太陽熱ボイラー")
        add(RagiumBlocks.STEAM_DYNAMO, "蒸気ダイナモ")
        add(RagiumBlocks.COMBUSTION_DYNAMO, "燃焼ダイナモ")
        add(RagiumBlocks.NUCLEAR_REACTOR, "原子炉")

        add(RagiumBlocks.ASSEMBLER, "組立機")
        add(RagiumBlocks.CRUSHER, "破砕機")
        add(RagiumBlocks.COMPRESSOR, "圧縮機")
        add(RagiumBlocks.CUTTING_MACHINE, "裁断機")
        add(RagiumBlocks.EXTRACTOR, "抽出機")
        add(RagiumBlocks.PRESS_MACHINE, "プレス機")
        add(RagiumBlocks.PULVERIZER, "粉砕機")
        add(RagiumBlocks.SIFTING_MACHINE, "選別機")

        add(RagiumBlocks.ALLOY_SMELTER, "合金炉")
        add(RagiumBlocks.DRYER, "乾燥機")
        add(RagiumBlocks.FREEZER, "冷凍機")
        add(RagiumBlocks.MELTER, "溶融炉")
        add(RagiumBlocks.PYROLYZER, "熱分解炉")
        add(RagiumBlocks.REFINERY, "精製機")
        add(RagiumBlocks.SMELTER, "製錬炉")

        add(RagiumBlocks.AUTOCLAVE, "オートクレーブ")
        add(RagiumBlocks.CHEMICAL_BATH, "化学浴槽")
        add(RagiumBlocks.CHEMICAL_REACTOR, "化学反応室")
        add(RagiumBlocks.MIXER, "混合機")

        add(RagiumBlocks.BREWERY, "醸造機")
        add(RagiumBlocks.PLANTER, "栽培機")
        add(RagiumBlocks.RESOURCE_MINER, "資源採掘機")
        add(RagiumBlocks.RESOURCE_PUMP, "資源ポンプ")

        add(RagiumBlocks.ELECTROLYZER, "電解機")
        add(RagiumBlocks.PRINTER, "レーザー印刷機")
        add(RagiumBlocks.RECONSTRUCTOR, "再構築機")
        add(RagiumBlocks.SCANNER, "レーザースキャナ")

        add(RagiumBlocks.ENCHANTER, "エンチャンター")

        add(RagiumBlocks.TANK, "可変タンク")
        add(RagiumBlocks.EXPERIENCE_TANK, "経験値タンク")
        add(RagiumBlocks.VOID_TANK, "廃棄タンク")
        add(RagiumBlocks.CREATIVE_TANK, "クリエイティブ用タンク")

        add(RagiumBlocks.ENERGY_PIPE, "エネルギーパイプ")
        add(RagiumBlocks.BATTERY, "可変バッテリー")
        add(RagiumBlocks.CREATIVE_BATTERY, "クリエイティブ用バッテリー")

        add(RagiumBlocks.UPGRADE_STATION, "強化ステーション")

        // Creative Mode Tab
        addFromKey(RagiumCreativeModeTabs.COMMON, "ラギウム - 共通")
        addFromKey(RagiumCreativeModeTabs.FLUID, "ラギウム - 液体")
        addFromKey(RagiumCreativeModeTabs.POTION, "ラギウム - ポーション")

        // Damage Type
        add("death.attack.chemicalBurn", $$"%1$sは化学火傷を負った")
        add("death.attack.chemicalBurn.player", $$"%1$sは%2$sと戦いながら化学火傷を負った")

        // Fluid
        addFluid(RagiumFluids.EXPERIENCE, "経験値")
        // add(RagiumFluids.POTION.getFluidType().descriptionId, "無効なポーション")
        add(RagiumFluids.POTION.bucketHolder, $$"%1$s入りバケツ")
        addFluid(RagiumFluids.HONEY, "ハチミツ")
        addFluid(RagiumFluids.MUSHROOM_STEW, "キノコシチュー")
        addFluid(RagiumFluids.MOLTEN_GLASS, "溶融ガラス")

        // H
        addFluid(RagiumFluids.HYDROGEN, "水素")
        addFluid(RagiumFluids.STEAM, "蒸気")
        // C
        addFluid(RagiumFluids.CARBON_DIOXIDE, "二酸化炭素")
        addFluid(RagiumFluids.CREOSOTE, "クレオソート")
        addFluid(RagiumFluids.SYNTHETIC_GAS, "合成ガス")
        addFluid(RagiumFluids.BLACK_LIQUOR, "黒液")
        addFluid(RagiumFluids.PLANT_OIL, "植物油")
        addFluid(RagiumFluids.ALCOHOL, "アルコール")
        addFluid(RagiumFluids.ALDEHYDE, "アルデヒド")
        addFluid(RagiumFluids.AROMATIC_COMPOUND, "芳香族化合物")
        addFluid(RagiumFluids.CRUDE_OIL, "原油")
        addFluid(RagiumFluids.SULFURIC_NAPHTHA, "硫化ナフサ")
        addFluid(RagiumFluids.NAPHTHA, "ナフサ")
        addFluid(RagiumFluids.SULFURIC_FUEL, "硫化燃料油")
        addFluid(RagiumFluids.FUEL, "燃料油")
        addFluid(RagiumFluids.MOLTEN_PLASTIC, "溶融プラスチック")
        addFluid(RagiumFluids.GLUE, "接着剤")
        // N
        addFluid(RagiumFluids.NITRIC_ACID, "硝酸")
        addFluid(RagiumFluids.LIQUID_EXPLOSIVE, "液体爆薬")
        // O
        addFluid(RagiumFluids.OXYGEN, "酸素")
        // F
        addFluid(RagiumFluids.HYDROGEN_FLUORIDE, "フッ化水素")
        addFluid(RagiumFluids.HYDROFLUORIC_ACID, "フッ化水素酸")
        // Na
        addFluid(RagiumFluids.HYDROXIDE_SOLUTION, "アルカリ水酸化物溶液")
        addFluid(RagiumFluids.SULFATE_SOLUTION, "アルカリ硫酸塩溶液")
        // Al
        addFluid(RagiumFluids.ALUMINA_SOLUTION, "アルミナ水溶液")
        // P
        addFluid(RagiumFluids.PHOSPHORIC_ACID, "リン酸")
        // S
        addFluid(RagiumFluids.HYDROGEN_SULFIDE, "硫化水素")
        addFluid(RagiumFluids.SULFUR_DIOXIDE, "二酸化硫黄")
        addFluid(RagiumFluids.SULFUR_TRIOXIDE, "三酸化硫黄")
        addFluid(RagiumFluids.SULFURIC_ACID, "硫酸")
        // Cl
        addFluid(RagiumFluids.HYDROGEN_CHLORIDE, "塩化水素")
        addFluid(RagiumFluids.HYDROCHLORIC_ACID, "塩酸")
        // Ca
        addFluid(RagiumFluids.LIMEWATER, "石灰水")
        // Cr
        addFluid(RagiumFluids.CHROMIUM_HYDROCHLORIC_SOLUTION, "クロム含有塩酸溶液")
        // Arcane
        addFluid(RagiumFluids.ELDRITCH_FLUX, "異質な流動体")

        // Item
        add(RagiumItems.BAMBOO_CHARCOAL, "竹炭")
        add(RagiumItems.PARTICLE_BOARD, "パーティクルボード")
        add(RagiumItems.CEMENT, "セメント")
        add(RagiumItems.REDSTONE_CIRCUIT_BOARD, "レッドストーン回路基板")
        add(RagiumItems.TAR, "タール")
        add(RagiumItems.STICKY_BALL, "粘着質な塊")
        add(RagiumItems.SOAP, "石鹸")
        add(RagiumItems.PLASTIC_PLATE, "プラスチック板")
        add(RagiumItems.SYNTHETIC_FEATHER, "合成羽")
        add(RagiumItems.SYNTHETIC_LEATHER, "合成牛皮")
        add(RagiumItems.SYNTHETIC_FIBER, "合成繊維")
        add(RagiumItems.SYNTHETIC_RESIN_CLUMP, "合成樹脂")
        // add(RagiumItems.ALCLAD_PLATE, "アルクラッド板")
        add(RagiumItems.FLOUR, "小麦粉")
        add(RagiumItems.DOUGH, "生地")
        add(RagiumItems.BEESWAX, "蜜蠟")
        add(RagiumItems.BIOMASS, "バイオマス")
        add(RagiumItems.SPLASH_BOTTLE, "スプラッシュ瓶")
        add(RagiumItems.LINGERING_BOTTLE, "残留瓶")
        add(RagiumItems.YELLOW_CAKE, "イエローケーキ")
        add(RagiumItems.URANIUM_FUEL_PELLET, "ウラン燃料ペレット")
        add(RagiumItems.URANIUM_FUEL_ROD, "ウラン燃料棒")
        add(RagiumItems.DEPLETED_URANIUM_FUEL_ROD, "使用済みウラン燃料棒")
        add(RagiumItems.CRUDE_SILICON, "粗製シリコン")
        add(RagiumItems.BLANK_CIRCUIT_BOARD, "空の回路基板")
        add(RagiumItems.PHOTOVOLTAIC_CELL, "太陽電池セル")
        add(RagiumItems.BLANK_MUSIC_DISC, "空の音楽ディスク")
        add(RagiumItems.ELDRITCH_PEARL, "エルドリッチパール")
        add(RagiumItems.ELDER_HEART, "エルダーの心臓")
        add(RagiumItems.WITHER_DOLL, "ウィザー人形")
        add(RagiumItems.WITHER_STAR, "ウィザースター")

        add(RagiumItems.BLANK_DIE, "空のプレス型")
        add(RagiumItems.GEAR_DIE, "歯車のプレス型")
        add(RagiumItems.PACKING_DIE, "梱包のプレス型")
        add(RagiumItems.UNPACKING_DIE, "展開のプレス型")
        add(RagiumItems.HEATING_COIL, "加熱コイル")
        add(RagiumItems.BLANK_MOLD, "空の鋳型")
        add(RagiumItems.BALL_MOLD, "ボールの鋳型")
        add(RagiumItems.BLOCK_MOLD, "ブロックの鋳型")
        add(RagiumItems.PLATE_MOLD, "板の鋳型")
        add(RagiumItems.MEMORY_DISC, "メモリーディスク")
        add(RagiumItems.AQUATIC_TICKET, "海洋のチケット")
        add(RagiumItems.DRACONIC_TICKET, "ドラゴンのチケット")
        add(RagiumItems.ENDER_TICKET, "エンダーのチケット")
        add(RagiumItems.NETHER_TICKET, "ネザーのチケット")
        add(RagiumItems.PALE_TICKET, "ペールのチケット")
        add(RagiumItems.SCULK_TICKET, "スカルクのチケット")
        add(RagiumItems.WITHER_TICKET, "ウィザーのチケット")

        add(RagiumItems.MEAT_DUST, "ひき肉")
        add(RagiumItems.MEAT_INGOT, "肉インゴット")
        add(RagiumItems.COOKED_MEAT_INGOT, "焼肉インゴット")

        add(RagiumItems.FORTUNE_PICKAXE, "幸運のツルハシ")
        add(RagiumItems.SILKY_PICKAXE, "シルクタッチのツルハシ")
        add(RagiumItems.RAGIUM_SABER, "ラギウムセイバー")
        add(RagiumItems.POTATO_BATTERY, "ポテトバッテリー")
        add(RagiumItems.RAGI_CRYSTAL, "らぎクリスタル")

        add(RagiumItems.BASIC_UPGRADE, "基本アップグレード")
        add(RagiumItems.ADVANCED_UPGRADE, "発展アップグレード")
        add(RagiumItems.ELITE_UPGRADE, "精鋭アップグレード")
        add(RagiumItems.ULTIMATE_UPGRADE, "究極アップグレード")

        // Mob Effect
        add(RagiumMobEffects.FROSTBITE, "凍傷")
        add(RagiumMobEffects.CHEMICAL_BURN, "化学火傷")

        // Potion
        addPotion(RagiumPotions.FROSTBITE, "凍傷")
        addPotion(RagiumPotions.CHEMICAL_BURN, "化学火傷")

        addCustomPotion("nausea", "吐き気")
        addCustomPotion("blindness", "盲目")
        addCustomPotion("hunger", "空腹")
        addCustomPotion("wither", "衰退")
        addCustomPotion("darkness", "暗闇")
        addCustomPotion("golden_apple", "金リンゴ")
        addCustomPotion("enchanted_golden_apple", "エンチャントされた金リンゴ")

        // Tag - Common
        add(HTCommonTags.BlockItems.GLASS_BLOCKS_QUARTZ, "水晶ガラスブロック")
        add(HTCommonTags.BlockItems.GLASS_PANES_QUARTZ, "水晶ガラス板")

        add(HTCommonTags.Items.COAL_COKE, "石炭コークス")
        add(HTCommonTags.Items.DOUGHS, "生地")
        add(HTCommonTags.Items.FOODS_DOUGH_WHEAT, "小麦の生地")
        add(HTCommonTags.Items.FLOUR, "小麦粉")
        add(HTCommonTags.Items.FLOURS, "小麦粉")
        add(HTCommonTags.Items.FLOURS_WHEAT, "小麦の小麦粉")
        add(HTCommonTags.Items.PAPER, "紙")
        add(HTCommonTags.Items.PITCH_COKE, "ピッチコークス")
        add(HTCommonTags.Items.SALTS, "塩")
        add(HTCommonTags.Items.SILICON, "シリコン")
        // Tag - Ragium
        add(RagiumTags.BlockItems.DECORATIONS_MACHINE, "装飾（機械）")
        add(RagiumTags.BlockItems.QUARTZ_BLOCKS, "水晶ブロック")
        add(RagiumTags.BlockItems.STORAGES_CREATIVE, "クリエイティブ用ストレージ")

        add(RagiumTags.Fluids.ALCOHOLS, "アルコール類")
        add(RagiumTags.Fluids.ALDEHYDES, "アルデヒド類")
        add(RagiumTags.Fluids.ELDRITCH, "異質")
        add(RagiumTags.Fluids.OIL_PETROLEUM, "石油由来の油")
        add(RagiumTags.Fluids.OIL_PLANT, "植物由来の油")

        add(RagiumTags.Items.COALS, "石炭")
        add(RagiumTags.Items.COKES, "コークス")
        add(RagiumTags.Items.DOUGHS, "生地")
        add(RagiumTags.Items.FLOURS, "小麦粉")
        add(RagiumTags.Items.MOLDS, "鋳型")
        add(RagiumTags.Items.PLASTICS, "プラスチック")
        add(RagiumTags.Items.PRESS_DIES, "プレス型")
        add(RagiumTags.Items.SHOW_ENERGY_TOOLTIPS, "エネルギーのツールチップを表示")
        add(RagiumTags.Items.SHOW_FLUID_TOOLTIPS, "液体のツールチップを表示")
        add(RagiumTags.Items.SMELTING_FLUXES, "精錬用の融剤")
        add(RagiumTags.Items.SOOTY_IRON_TOOL_MATERIALS, "煤鉄ツールの素材")
        add(RagiumTags.Items.SUPPORT_UPGRADES, "アップグレードをサポート")
        add(RagiumTags.Items.WAXES, "ワックス")

        // Text - Lib
        add(HTCommonTranslation.ERROR, "エラー")
        add(HTCommonTranslation.INFINITE, "無限")
        add(HTCommonTranslation.NONE, "なし")
        add(HTCommonTranslation.EMPTY, "空")

        add(HTCommonTranslation.DOWN, "下")
        add(HTCommonTranslation.UP, "上")
        add(HTCommonTranslation.NORTH, "北")
        add(HTCommonTranslation.SOUTH, "南")
        add(HTCommonTranslation.WEST, "西")
        add(HTCommonTranslation.EAST, "東")

        add(HTCommonTranslation.INVALID_PACKET_S2C, $$"サーバー側からの不正なパケットを受信しました: %1$s")
        add(HTCommonTranslation.INVALID_PACKET_C2S, $$"クライアント側からの不正なパケットを受信しました: %1$s")

        add(HTCommonTranslation.PROGRESS, $$"進捗率: %1$s %%")
        add(HTCommonTranslation.SECONDS, $$"%1$s 秒 (%2$s ticks)")

        add(HTCommonTranslation.BIOME, $$"バイオーム: %1$s")
        add(HTCommonTranslation.ENCHANTMENT_POWER, $$"エンチャントパワー: %1$s")
        add(HTCommonTranslation.SOLAR_POWER, $$"太陽光レベル: %1$s")

        add(HTCommonTranslation.TOOLTIP_INTRINSIC_ENCHANTMENT, $$"常に少なくとも%1$sがあります")
        add(HTCommonTranslation.TOOLTIP_SHOW_DESCRIPTION, "シフトキーを押して説明を表示")
        add(HTCommonTranslation.TOOLTIP_SHOW_DETAILS, "シフトキーを押して詳細を表示")

        add(HTCommonTranslation.DATAPACK_WIP, "開発中の要素を有効にします")
        // Text - Ragium
        add(RagiumTranslation.RAGIUM, "ラギウム")

        add(RagiumTranslation.CONFIG_ENERGY_CAPACITY, "エネルギー容量")
        add(RagiumTranslation.CONFIG_ENERGY_RATE, "エネルギー使用速度")

        add(RagiumTranslation.RECIPE_CATEGORY_TANK_DRAINING, "タンクからの搬出")
        add(RagiumTranslation.RECIPE_CATEGORY_TANK_FILLING, "タンクへの搬入")

        add(RagiumTranslation.RECIPE_CATEGORY_ASSEMBLING, "組立")
        add(RagiumTranslation.RECIPE_CATEGORY_COMPRESSING, "圧縮")
        add(RagiumTranslation.RECIPE_CATEGORY_CRUSHING, "破砕")
        add(RagiumTranslation.RECIPE_CATEGORY_CUTTING, "切断")
        add(RagiumTranslation.RECIPE_CATEGORY_EXTRACTING, "抽出")
        add(RagiumTranslation.RECIPE_CATEGORY_PRESSING, "プレス加工")
        add(RagiumTranslation.RECIPE_CATEGORY_SIFTING, "ふるい分け")

        add(RagiumTranslation.RECIPE_CATEGORY_ALLOYING, "合金")
        add(RagiumTranslation.RECIPE_CATEGORY_DRYING, "乾燥")
        add(RagiumTranslation.RECIPE_CATEGORY_FREEZING, "冷凍")
        add(RagiumTranslation.RECIPE_CATEGORY_MELTING, "溶融")
        add(RagiumTranslation.RECIPE_CATEGORY_PYROLYZING, "熱分解")
        add(RagiumTranslation.RECIPE_CATEGORY_REFINING, "蒸留")
        add(RagiumTranslation.RECIPE_CATEGORY_SMELTING, "精錬")

        add(RagiumTranslation.RECIPE_CATEGORY_AUTOCLAVING, "オートクレーブ")
        add(RagiumTranslation.RECIPE_CATEGORY_BATHING, "化学洗浄")
        add(RagiumTranslation.RECIPE_CATEGORY_MIXING, "混合")
        add(RagiumTranslation.RECIPE_CATEGORY_FLUID_REACTING, "化学反応 - 流体")
        add(RagiumTranslation.RECIPE_CATEGORY_ITEM_REACTING, "化学反応 - アイテム")

        add(RagiumTranslation.RECIPE_CATEGORY_BREWING, "醸造")
        add(RagiumTranslation.RECIPE_CATEGORY_PLANTING, "栽培")
        add(RagiumTranslation.RECIPE_CATEGORY_FLUID_MINING, "資源採掘 - 流体")
        add(RagiumTranslation.RECIPE_CATEGORY_ITEM_MINING, "資源採掘 - アイテム")

        add(RagiumTranslation.RECIPE_CATEGORY_ELECTROLYZING, "電気分解")
        add(RagiumTranslation.RECIPE_CATEGORY_PRINTING, "レーザー印刷")
        add(RagiumTranslation.RECIPE_CATEGORY_RECONSTRUCTING, "再構築")

        add(RagiumTranslation.RECIPE_CATEGORY_ENCHANTING, "エンチャント")

        add(RagiumTranslation.TOOLTIPS_SULFUR, "石炭鉱石からドロップします")
        add(RagiumTranslation.TOOLTIPS_CINNABAR, "レッドストーン鉱石からドロップします")
        add(RagiumTranslation.TOOLTIPS_APATITE, "ラピスラズリ鉱石からドロップします")
        add(RagiumTranslation.TOOLTIPS_CARBON, "ダイヤモンド鉱石からドロップします")
        add(RagiumTranslation.TOOLTIPS_FLUORITE, "水晶鉱石からドロップします")
        add(RagiumTranslation.TOOLTIPS_FORTUNE_PICKAXE, "常に幸運Ⅲの効果を与えます")
        add(RagiumTranslation.TOOLTIPS_SILKY_PICKAXE, "常にシルクタッチの効果を与えます")

        add(RagiumTranslation.TOOLTIPS_FLUID_WIDGET, "液体コンテナを持ってクリックすると出し入れが可能です")

        add(RagiumTranslation.TOOLTIPS_INTEGRATION_CONTENT, "この要素はmod連携用です")
        add(RagiumTranslation.TOOLTIPS_MEMORY_DISC_DATA, $$"スキャン済み: %1$s")
        add(RagiumTranslation.TOOLTIPS_UPGRADE_SPEED, $$"処理速度: %1$s")
        add(RagiumTranslation.TOOLTIPS_UPGRADE_EFFICIENCY, $$"エネルギー効率: %1$s")
        add(RagiumTranslation.TOOLTIPS_UPGRADE_CAPACITY, $$"エネルギー容量: %1$s")

        // Jade Config
        addJadeConfig(HTMachineOwnerProvider.ID, "Machine Owner")
        addJadeConfig(HTMachineUpgradeProvider.ID, "Machine Upgrades")
    }
}
