package dev.anvilcraft.pigsplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntry;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.AdjustablePowerConverterBlock;
import dev.anvilcraft.pigsplus.block.AutoAnvilDropperBlock;
import dev.anvilcraft.pigsplus.block.AutoChickenBlock;
import dev.anvilcraft.pigsplus.block.AutoJewelCraftingTableBlock;
import dev.anvilcraft.pigsplus.block.AutoRoyalGrindstoneBlock;
import dev.anvilcraft.pigsplus.block.AutoRoyalSmithingTableBlock;
import dev.anvilcraft.pigsplus.block.BeamHeatConverterBlock;
import dev.anvilcraft.pigsplus.block.BlockBreakerBlock;
import dev.anvilcraft.pigsplus.block.BrassSinkBlock;
import dev.anvilcraft.pigsplus.block.BuddingEchoShardBlock;
import dev.anvilcraft.pigsplus.block.ChainSmithingTableBlock;
import dev.anvilcraft.pigsplus.block.EchoClusterBlock;
import dev.anvilcraft.pigsplus.block.ElectricEnchantingTableBlock;
import dev.anvilcraft.pigsplus.block.EnchantedGeneratorBlock;
import dev.anvilcraft.pigsplus.block.ExperienceInterfaceBlock;
import dev.anvilcraft.pigsplus.block.FakeMengerSpongeBlock;
import dev.anvilcraft.pigsplus.block.MemoryBlockComparatorBlock;
import dev.anvilcraft.pigsplus.block.PecisionMagneticPivotBlock;
import dev.anvilcraft.pigsplus.block.PigAnvilBlock;
import dev.anvilcraft.pigsplus.block.RedstoneConduitBlock;
import dev.anvilcraft.pigsplus.block.ReverseOverflowChuteBlock;
import dev.anvilcraft.pigsplus.block.SensingAnvilDropperBlock;
import dev.anvilcraft.pigsplus.block.SoulboundCampfireBlock;
import dev.anvilcraft.pigsplus.block.VoidAcidCauldronBlock;
import dev.anvilcraft.pigsplus.block.VoidCatalystBlock;
import dev.anvilcraft.pigsplus.block.WeakResinBlock;
import dev.anvilcraft.pigsplus.block.WirelessTransmitterBlock;
import dev.anvilcraft.pigsplus.block.item.ElectricEnchantingTableBlockItem;
import dev.anvilcraft.pigsplus.block.item.LogicAlloyBlockItem;
import dev.anvilcraft.pigsplus.block.item.WeakResinBlockItem;
import dev.anvilcraft.pigsplus.block.item.WirelessTransmitterBlockItem;
import dev.dubhe.anvilcraft.block.item.ChuteBlockItem;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import dev.dubhe.anvilcraft.init.block.ModBlockTags;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItemTags;
import dev.dubhe.anvilcraft.init.item.ModItems;
import dev.dubhe.anvilcraft.util.DataGenUtil;
import dev.dubhe.anvilcraft.util.registrater.ModelProviderUtil;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.neoforged.neoforge.common.Tags;

import static dev.anvilcraft.pigsplus.AnvilCraftPigsPlus.REGISTRATE;

@SuppressWarnings("unused")
public class AddonBlocks {
    public static final BlockEntry<LiquidBlock> VOID_ACID = REGISTRATE
        .block("void_acid", p -> new LiquidBlock(AddonFluids.VOID_ACID.get(), p))
        .properties(it -> it.mapColor(MapColor.COLOR_BLACK)
            .replaceable()
            .noCollission()
            .randomTicks()
            .pushReaction(PushReaction.DESTROY)
            .noLootTable()
            .liquid()
            .sound(SoundType.EMPTY)
            .strength(100.0F))
        .blockstate(ModelProviderUtil::liquid)
        .register();

    public static final BlockEntry<VoidAcidCauldronBlock> VOID_ACID_CAULDRON = REGISTRATE
        .block("void_acid_cauldron", VoidAcidCauldronBlock::new)
        .initialProperties(() -> Blocks.CAULDRON)
        .blockstate(DataGenUtil::noExtraModelOrState)
        .loot((tables, block) -> tables.dropOther(block, Items.CAULDRON))
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.CAULDRONS)
        .onRegister(block -> Item.BY_BLOCK.put(block, Items.CAULDRON))
        .register();

    public static final BlockEntry<PigAnvilBlock> PIG_ANVIL = REGISTRATE
        .block("pig_anvil", PigAnvilBlock::new)
        .initialProperties(() -> Blocks.CHERRY_PLANKS)
        .properties(p -> p.noOcclusion().isValidSpawn(Blocks::never))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .item()
        .tag(ItemTags.ANVIL)
        .build()
        .tag(BlockTags.ANVIL, BlockTags.MINEABLE_WITH_AXE, ModBlockTags.CANT_BROKEN_ANVIL)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
            .pattern("AAA")
            .pattern(" B ")
            .pattern("BBB")
            .define('A', Items.STRIPPED_CHERRY_WOOD)
            .define('B', Items.CHERRY_PLANKS)
            .unlockedBy(AnvilCraftDatagen.hasItem(Items.STRIPPED_CHERRY_WOOD), AnvilCraftDatagen.has(Items.STRIPPED_CHERRY_WOOD))
            .save(provider))
        .register();

    public static final BlockEntry<? extends Block> WEAK_RESIN_BLOCK = REGISTRATE
        .block("weak_resin_block", WeakResinBlock::new)
        .lang("Block of Weak Resin")
        .initialProperties(() -> Blocks.SLIME_BLOCK)
        .blockstate(DataGenUtil::noExtraModelOrState)
        .properties(properties -> properties.sound(SoundType.HONEY_BLOCK))
        .item(WeakResinBlockItem::new)
        .build()
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern("SSS")
            .pattern("SES")
            .pattern("SSS")
            .define('S', ModItems.RESIN)
            .define('E', Items.FERMENTED_SPIDER_EYE)
            .unlockedBy(AnvilCraftDatagen.hasItem(ModBlocks.RESIN_BLOCK), AnvilCraftDatagen.has(ModBlocks.RESIN_BLOCK))
            .save(provider))
        .register();

    public static final BlockEntry<VoidCatalystBlock> VOID_CATALYST = REGISTRATE
        .block("void_catalyst", VoidCatalystBlock::new)
        .lang("Void Catalyst")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(BlockBehaviour.Properties::randomTicks)
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
            .pattern(" A ")
            .pattern("ABA")
            .pattern(" A ")
            .define('A', ModBlocks.VOID_MATTER_BLOCK)
            .define('B', AddonItems.KARAKURI_COMPONENT)
            .unlockedBy(AnvilCraftDatagen.hasItem(ModBlocks.VOID_MATTER_BLOCK), AnvilCraftDatagen.has(ModBlocks.VOID_MATTER_BLOCK))
            .save(provider))
        .register();

    public static final BlockEntry<ExperienceInterfaceBlock> EXPERIENCE_INTERFACE = REGISTRATE
        .block("experience_interface", ExperienceInterfaceBlock::new)
        .lang("Experience Interface")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.lightLevel(state -> 5).noOcclusion().emissiveRendering(ModBlocks::always).isValidSpawn(Blocks::never))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
            .pattern("   ")
            .pattern(" E ")
            .pattern("ABA")
            .define('A', AddonItems.KARAKURI_COMPONENT)
            .define('B', ModItemTags.BRASS_INGOTS)
            .define('E', ModItems.EXP_GEM)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT), AnvilCraftDatagen.has(AddonItems.KARAKURI_COMPONENT))
            .unlockedBy(AnvilCraftDatagen.hasItem(ModItems.EXP_GEM), AnvilCraftDatagen.has(ModItems.EXP_GEM))
            .save(provider))
        .register();

    public static final BlockEntry<BrassSinkBlock> BRASS_SINK = REGISTRATE
        .block("brass_sink", BrassSinkBlock::new)
        .lang("Brass Sink")
        .initialProperties(() -> Blocks.CAULDRON)
        .properties(p -> p.noOcclusion().isValidSpawn(Blocks::never))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ctx.get())
            .pattern("A")
            .pattern("B")
            .define('A', Items.WATER_BUCKET)
            .define('B', ModBlocks.FLUID_TANK)
            .unlockedBy(AnvilCraftDatagen.hasItem(ModItemTags.BRASS_INGOTS), AnvilCraftDatagen.has(ModItemTags.BRASS_INGOTS))
            .save(provider))
        .register();

    public static final BlockEntry<AutoChickenBlock> AUTO_CHICKEN = REGISTRATE
        .block("auto_chicken", AutoChickenBlock::new)
        .lang("Auto Chicken")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(BlockBehaviour.Properties::noOcclusion)
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .register();

    public static final BlockEntry<RedstoneConduitBlock> REDSTONE_CONDUIT_BLOCK = REGISTRATE
        .block("redstone_conduit_block", RedstoneConduitBlock::new)
        .lang("Redstone Conduit Block")
        .initialProperties(() -> Blocks.STONE)
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .recipe((ctx, provider) ->
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ctx.get(), 32)
                .pattern("HKH")
                .pattern("KSK")
                .pattern("HKH")
                .define('S', AddonItems.KARAKURI_COMPONENT)
                .define('K', Items.REDSTONE)
                .define('H', ModItemTags.BRASS_INGOTS)
                .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT), AnvilCraftDatagen.has(AddonItems.KARAKURI_COMPONENT))
                .save(provider))
        .register();

    public static final BlockEntry<MemoryBlockComparatorBlock> MEMORY_BLOCK_COMPARATOR = REGISTRATE
        .block("memory_block_comparator", MemoryBlockComparatorBlock::new)
        .lang("Memory Block Comparator")
        .initialProperties(() -> Blocks.OBSERVER)
        .properties(p -> p.noOcclusion().isValidSpawn(Blocks::never))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
            .pattern("   ")
            .pattern("ABC")
            .pattern("   ")
            .define('A', Items.OBSERVER)
            .define('B', ModItems.PROCESSOR)
            .define('C', AddonItems.KARAKURI_COMPONENT)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT), AnvilCraftDatagen.has(AddonItems.KARAKURI_COMPONENT))
            .save(provider))
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .register();

    public static final BlockEntry<BlockBreakerBlock> BLOCK_BREAKER = REGISTRATE
        .block("block_breaker", BlockBreakerBlock::new)
        .lang("Block Breaker")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.noOcclusion().isValidSpawn(Blocks::never))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern("AA ")
            .pattern("DCB")
            .pattern("AA ")
            .define('A', Items.COBBLESTONE)
            .define('B', Items.STONECUTTER)
            .define('C', AddonItems.KARAKURI_COMPONENT)
            .define('D', Items.HOPPER)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT), AnvilCraftDatagen.has(AddonItems.KARAKURI_COMPONENT))
            .save(provider))
        .register();

    // 基础属性与溢流溜槽保持一致（AnvilCraft 的溜槽派生自末地石 + 金属音效）。
    // 不能直接 initialProperties(ModBlocks.OVERFLOW_CHUTE)：注册本模组方块时 AnvilCraft 的条目尚未绑定。
    public static final BlockEntry<ReverseOverflowChuteBlock> REVERSE_OVERFLOW_CHUTE = REGISTRATE
        .block("reverse_overflow_chute", ReverseOverflowChuteBlock::new)
        .lang("Reverse Overflow Chute")
        .initialProperties(() -> Blocks.END_STONE)
        .properties(p -> p.sound(SoundType.METAL).noOcclusion().isValidSpawn(Blocks::never))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .item(ChuteBlockItem::new)
        .build()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.ENCHANTMENT_POWER_TRANSMITTER)
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AddonBlocks.REVERSE_OVERFLOW_CHUTE)
            .requires(ModBlocks.OVERFLOW_CHUTE)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.OVERFLOW_CHUTE),
                AnvilCraftDatagen.has(ModBlocks.OVERFLOW_CHUTE)
            )
            .save(provider, AnvilCraftPigsPlus.of("reverse_overflow_chute")))
        .register();

    public static final BlockEntry<PecisionMagneticPivotBlock> PRECISION_MAGNETIC_PIVOT = REGISTRATE
        .block("precision_magnetic_pivot", PecisionMagneticPivotBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern(" A ")
            .pattern("CMC")
            .pattern("CPC")
            .define('A', AddonItems.KARAKURI_COMPONENT)
            .define('C', Tags.Items.STORAGE_BLOCKS_COPPER)
            .define('M', ModItemTags.STORAGE_BLOCKS_MAGNET)
            .define('P', ModItems.PROCESSOR)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT),
                AnvilCraftDatagen.has(AddonItems.KARAKURI_COMPONENT)
            )
            .save(provider))
        .register();

    public static final BlockEntry<SoulboundCampfireBlock> SOULBOUND_CAMPFIRE = REGISTRATE
        .block("soulbound_campfire", p -> new SoulboundCampfireBlock(true, 4, p))
        .initialProperties(() -> Blocks.SOUL_CAMPFIRE)
        .properties(p -> p.lightLevel(state -> state.getValue(CampfireBlock.LIT) ? 10 : 0))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .item()
        .model((ctx, provider) -> provider.generated(ctx::getEntry))
        .build()
        .tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.CAMPFIRES)
        .register();

    public static final BlockEntry<BeamHeatConverterBlock> BEAM_HEAT_CONVERTER = REGISTRATE
        .block("beam_heat_converter", BeamHeatConverterBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p
            .noOcclusion()
            .isValidSpawn(Blocks::never)
            .lightLevel(state -> state.getValue(BeamHeatConverterBlock.WORKING) ? 15 : 0))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern(" A ")
            .pattern("CRC")
            .pattern("CPC")
            .define('A', AddonItems.KARAKURI_COMPONENT)
            .define('C', ModItemTags.STORAGE_BLOCKS_TUNGSTEN)
            .define('R', ModBlocks.LASER_RECEIVER)
            .define('P', ModItems.PROCESSOR)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT),
                AnvilCraftDatagen.has(AddonItems.KARAKURI_COMPONENT)
            )
            .save(provider))
        .register();

    public static final BlockEntry<ChainSmithingTableBlock> CHAIN_SMITHING_TABLE_BLOCK = REGISTRATE
        .block("chain_smithing_table", ChainSmithingTableBlock::new)
        .lang("Chain Smithing Table")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.strength(5.0f, 1200f))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern("   ")
            .pattern("SCS")
            .pattern("KKK")
            .define('S', Blocks.SMITHING_TABLE)
            .define('C', ModBlocks.ROYAL_SMITHING_TABLE)
            .define('K', AddonItems.KARAKURI_COMPONENT)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.ROYAL_SMITHING_TABLE),
                AnvilCraftDatagen.has(ModBlocks.ROYAL_SMITHING_TABLE)
            )
            .save(provider))
        .register();

    public static final BlockEntry<AutoJewelCraftingTableBlock> AUTO_JEWEL_CRAFTING_TABLE_BLOCK = REGISTRATE
        .block("auto_jewel_crafting_table", AutoJewelCraftingTableBlock::new)
        .lang("Auto Jewel Crafting Table")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(BlockBehaviour.Properties::noOcclusion)
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern("GKG")
            .pattern("GJG")
            .pattern("IMI")
            .define('K', AddonItems.KARAKURI_COMPONENT)
            .define('J', ModBlocks.JEWEL_CRAFTING_TABLE)
            .define('M', ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK)
            .define('G', Blocks.GLASS)
            .define('I', Items.IRON_INGOT)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.JEWEL_CRAFTING_TABLE),
                AnvilCraftDatagen.has(ModBlocks.JEWEL_CRAFTING_TABLE)
            )
            .save(provider))
        .register();

    public static final BlockEntry<AutoRoyalSmithingTableBlock> AUTO_ROYAL_SMITHING_TABLE_BLOCK = REGISTRATE
        .block("auto_royal_smithing_table", AutoRoyalSmithingTableBlock::new)
        .lang("Auto Royal Smithing Table")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.strength(5.0f, 1200f).noOcclusion())
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern("GKG")
            .pattern("GRG")
            .pattern("IMI")
            .define('K', AddonItems.KARAKURI_COMPONENT)
            .define('R', ModBlocks.ROYAL_SMITHING_TABLE)
            .define('M', ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK)
            .define('G', Blocks.GLASS)
            .define('I', Items.IRON_INGOT)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.ROYAL_SMITHING_TABLE),
                AnvilCraftDatagen.has(ModBlocks.ROYAL_SMITHING_TABLE)
            )
            .save(provider))
        .register();

    public static final BlockEntry<AutoRoyalGrindstoneBlock> AUTO_ROYAL_GRINDSTONE_BLOCK = REGISTRATE
        .block("auto_royal_grindstone", AutoRoyalGrindstoneBlock::new)
        .lang("Auto Royal Grindstone")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.strength(5.0f, 1200f).noOcclusion())
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern("GKG")
            .pattern("GRG")
            .pattern("IMI")
            .define('K', AddonItems.KARAKURI_COMPONENT)
            .define('R', ModBlocks.ROYAL_GRINDSTONE)
            .define('M', ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK)
            .define('G', Blocks.GLASS)
            .define('I', Items.IRON_INGOT)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.ROYAL_GRINDSTONE),
                AnvilCraftDatagen.has(ModBlocks.ROYAL_GRINDSTONE)
            )
            .save(provider))
        .register();

    public static final BlockEntry<AdjustablePowerConverterBlock> ADJUSTABLE_POWER_CONVERTER = REGISTRATE
        .block("adjustable_power_converter", AdjustablePowerConverterBlock::new)
        .lang("Adjustable Power Converter")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.lightLevel(state -> 9).noOcclusion().isValidSpawn(Blocks::never).emissiveRendering(ModBlocks::always))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
            .pattern("ABA")
            .pattern("BCB")
            .pattern("ABA")
            .define('A', Items.COPPER_INGOT)
            .define('B', ModBlocks.POWER_CONVERTER_BIG)
            .define('C', AddonItems.KARAKURI_COMPONENT)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT), AnvilCraftDatagen.has(AddonItems.KARAKURI_COMPONENT))
            .save(provider))
        .register();

    public static final BlockEntry<WirelessTransmitterBlock> WIRELESS_TRANSMITTER = REGISTRATE
        .block("wireless_transmitter", WirelessTransmitterBlock::new)
        .lang("Wireless Transmitter")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.lightLevel(state -> state.getValue(WirelessTransmitterBlock.OVERLOAD) ? 2 : 10)
            .noOcclusion()
            .isValidSpawn(Blocks::never))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .item(WirelessTransmitterBlockItem::new)
        .build()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get(), 16)
            .pattern("   ")
            .pattern(" E ")
            .pattern("IKI")
            .define('E', AddonItems.ENDER_COMPONENT)
            .define('K', AddonItems.KARAKURI_COMPONENT)
            .define('I', Blocks.IRON_BLOCK)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonItems.ENDER_COMPONENT),
                AnvilCraftDatagen.has(AddonItems.ENDER_COMPONENT)
            )
            .save(provider))
        .register();

    public static final BlockEntry<Block> CHAOTIC_RAW_ORE_BLOCK = REGISTRATE
        .block("chaotic_raw_ore_block", Block::new)
        .lang("Block of Chaotic Raw Ore")
        .initialProperties(() -> Blocks.RAW_IRON_BLOCK)
        .blockstate(DataGenUtil::noExtraModelOrState)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern("XXX")
            .pattern("XXX")
            .pattern("XXX")
            .define('X', AddonItems.CHAOTIC_RAW_ORE)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonItems.CHAOTIC_RAW_ORE),
                AnvilCraftDatagen.has(AddonItems.CHAOTIC_RAW_ORE)
            )
            .save(provider))
        .item()
        .tag(Tags.Items.STORAGE_BLOCKS)
        .build()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, Tags.Blocks.STORAGE_BLOCKS)
        .register();

    public static final BlockEntry<Block> LOGIC_ALLOY_BLOCK = REGISTRATE
        .block("logic_alloy_block", Block::new)
        .lang("Block of Logic Alloy")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.mapColor(MapColor.COLOR_ORANGE).strength(5.0F, 1200.0F))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
            .pattern("XXX")
            .pattern("XXX")
            .pattern("XXX")
            .define('X', AddonItems.LOGIC_ALLOY_INGOT)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonItems.LOGIC_ALLOY_INGOT),
                AnvilCraftDatagen.has(AddonItems.LOGIC_ALLOY_INGOT)
            )
            .save(provider, AnvilCraftPigsPlus.of("logic_alloy_block_from_ingots")))
        .item(LogicAlloyBlockItem::new)
        .tag(Tags.Items.STORAGE_BLOCKS)
        .build()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, Tags.Blocks.STORAGE_BLOCKS)
        .register();

    public static final BlockEntry<Block> DEEPSLATE_CHAOTIC_ORE = REGISTRATE
        .block("deepslate_chaotic_ore", Block::new)
        .initialProperties(() -> Blocks.DEEPSLATE_IRON_ORE)
        .item()
        .tag(Tags.Items.ORES)
        .build()
        .loot((tables, block) -> tables.add(block, tables.createOreDrop(block, AddonItems.CHAOTIC_RAW_ORE.get())))
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, Tags.Blocks.ORES, Tags.Blocks.ORES_IN_GROUND_DEEPSLATE)
        .register();

    public static final BlockEntry<EnchantedGeneratorBlock> ENCHANTMENT_GENERATOR_BLOCK = REGISTRATE
        .block("enchanted_generator", EnchantedGeneratorBlock::new)
        .lang("Enchantment Generator")
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.lightLevel(state -> 9).strength(5.0f, 1200f).noOcclusion().emissiveRendering(ModBlocks::always))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .simpleItem()
        .register();

    public static final BlockEntry<ElectricEnchantingTableBlock> ELECTRIC_ENCHANTING_TABLE_BLOCK = REGISTRATE
        .block("electric_enchanting_table", ElectricEnchantingTableBlock::new)
        .lang("Electric Enchanting Table")
        .initialProperties(() -> Blocks.NETHERITE_BLOCK)
        .properties(p -> p.noOcclusion().isValidSpawn(Blocks::never).explosionResistance(1200))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .item(ElectricEnchantingTableBlockItem::new)
        .build()
        .tag(
            BlockTags.MINEABLE_WITH_PICKAXE,
            BlockTags.NEEDS_DIAMOND_TOOL,
            BlockTags.DRAGON_IMMUNE,
            BlockTags.WITHER_IMMUNE,
            ModBlockTags.COLLISION_IMMUNE
        )
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
            .pattern("ADA")
            .pattern("AEA")
            .pattern("CBC")
            .define('A', AddonItems.SPIRITUAL_COMPONENT)
            .define('B', ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK)
            .define('C', ModBlocks.TRANSCENDENCE_ANVIL)
            .define('D', ModBlocks.ENCHANTED_GOLD_BLOCK)
            .define('E', Blocks.ENCHANTING_TABLE)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.SPIRITUAL_COMPONENT), AnvilCraftDatagen.has(AddonItems.SPIRITUAL_COMPONENT))
            .save(provider)
        )
        .register();

    public static final BlockEntry<AutoAnvilDropperBlock> AUTO_ANVIL_DROPPER = REGISTRATE
        .block("auto_anvil_dropper", AutoAnvilDropperBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.strength(5.0F, 1200.0F))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL)
        .recipe((ctx, provider) ->
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ctx.get())
                .pattern("TLT")
                .pattern("PMP")
                .pattern("TAT")
                .define('L', AddonBlocks.LOGIC_ALLOY_BLOCK)
                .define('T', ModItems.TRANSCENDIUM_INGOT)
                .define('P', ModItems.PROCESSOR)
                .define('M', ModBlocks.HOLLOW_MAGNET_BLOCK)
                .define('A', Items.ANVIL)
                .unlockedBy(AnvilCraftDatagen.hasItem(AddonBlocks.LOGIC_ALLOY_BLOCK), AnvilCraftDatagen.has(AddonBlocks.LOGIC_ALLOY_BLOCK))
                .save(provider))
        .register();

    public static final BlockEntry<SensingAnvilDropperBlock> SENSING_ANVIL_DROPPER = REGISTRATE
        .block("sensing_anvil_dropper", SensingAnvilDropperBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.strength(5.0F, 1200.0F))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL)
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ctx.get())
            .requires(AddonBlocks.AUTO_ANVIL_DROPPER)
            .requires(Items.COMPARATOR)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonBlocks.AUTO_ANVIL_DROPPER),
                AnvilCraftDatagen.has(AddonBlocks.AUTO_ANVIL_DROPPER)
            )
            .save(provider))
        .register();

    public static final BlockEntry<EchoClusterBlock> ECHO_CLUSTER = REGISTRATE
        .block("echo_cluster", EchoClusterBlock::new)
        .lang("Echo Cluster")
        .initialProperties(() -> Blocks.AMETHYST_CLUSTER)
        .properties(p -> p.mapColor(MapColor.COLOR_CYAN).lightLevel((blockState) -> 5))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .loot((tables, block) -> tables.add(block, tables.createOreDrop(block, Items.ECHO_SHARD)))
        .item()
        .model((ctx, prov) ->
            prov.withExistingParent(ctx.getName(), prov.mcLoc("item/generated"))
                .texture("layer0", prov.modLoc("block/" + ctx.getName())))
        .build()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, ModBlockTags.BROKEN_CRYSTALS_CLUSTERS)
        .register();

    public static final BlockEntry<BuddingEchoShardBlock> BUDDING_ECHO_SHARD = REGISTRATE
        .block("budding_echo_shard", BuddingEchoShardBlock::new)
        .lang("Budding Echo Shard")
        .initialProperties(() -> Blocks.BUDDING_AMETHYST)
        .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(3f))
        .simpleItem()
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .loot((tables, block) ->
            tables.add(block, tables.createSilkTouchDispatchTable(block, LootItem.lootTableItem(AddonItems.ECHO_GEODE.get()))))
        .register();

    public static final BlockEntry<FakeMengerSpongeBlock> FAKE_MENGER_SPONGE = REGISTRATE
        .block("fake_menger_sponge", FakeMengerSpongeBlock::new)
        .initialProperties(() -> Blocks.SPONGE)
        .properties(p -> p.noOcclusion().isValidSpawn(Blocks::never))
        .blockstate(DataGenUtil::noExtraModelOrState)
        .tag(BlockTags.MINEABLE_WITH_HOE)
        .register();

    public static void register() {
    }
}
