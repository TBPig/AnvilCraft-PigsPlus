package dev.anvilcraft.pigsplus.init;


import dev.anvilcraft.lib.v2.registrum.util.entry.ItemEntry;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.item.BlockBreakerStaffItem;
import dev.anvilcraft.pigsplus.item.GridAdapterItem;
import dev.anvilcraft.pigsplus.item.KarakuriComponentItem;
import dev.anvilcraft.pigsplus.item.LogicAlloyItem;
import dev.anvilcraft.pigsplus.item.MengerSpongeHolyStaffItem;
import dev.anvilcraft.pigsplus.item.MengerSpongeStaffItem;
import dev.anvilcraft.pigsplus.item.MutedSounds;
import dev.anvilcraft.pigsplus.item.PortableSilencerItem;
import dev.anvilcraft.pigsplus.item.PortableWirelessChargerItem;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModComponents;
import dev.dubhe.anvilcraft.init.item.ModItemTags;
import dev.dubhe.anvilcraft.init.item.ModItems;
import dev.dubhe.anvilcraft.item.property.component.Eternal;
import dev.dubhe.anvilcraft.util.registrater.DataGenUtil;
import dev.dubhe.anvilcraft.util.registrater.ModelProviderUtil;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.renderer.item.properties.numeric.CustomModelDataProperty;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.Tags;

import static dev.anvilcraft.pigsplus.AnvilCraftPigsPlus.REGISTRATE;

@SuppressWarnings("unused")
public class AddonItems {
    public static final ItemEntry<LogicAlloyItem> LOGIC_ALLOY_INGOT = REGISTRATE
        .item("logic_alloy_ingot", LogicAlloyItem::new)
        .tag(Tags.Items.INGOTS)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(provider.getItems(), RecipeCategory.MISC, ctx.get())
            .pattern("XXX")
            .pattern("XXX")
            .pattern("XXX")
            .define('X', AddonItems.LOGIC_ALLOY_NUGGET)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonItems.LOGIC_ALLOY_NUGGET),
                AnvilCraftDatagen.has(provider.getItems(), AddonItems.LOGIC_ALLOY_NUGGET)
            )
            .save(provider, AnvilCraftPigsPlus.of("logic_alloy_ingot_from_nuggets").toString()))
        .register();

    public static final ItemEntry<LogicAlloyItem> LOGIC_ALLOY_NUGGET = REGISTRATE
        .item("logic_alloy_nugget", LogicAlloyItem::new)
        .tag(Tags.Items.NUGGETS)
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(provider.getItems(), RecipeCategory.MISC, ctx.get(), 9)
            .requires(AddonItems.LOGIC_ALLOY_INGOT)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonItems.LOGIC_ALLOY_INGOT),
                AnvilCraftDatagen.has(provider.getItems(), AddonItems.LOGIC_ALLOY_INGOT)
            )
            .save(provider, AnvilCraftPigsPlus.of("logic_alloy_nugget_from_ingot").toString()))
        .register();

    public static final ItemEntry<KarakuriComponentItem> KARAKURI_COMPONENT = REGISTRATE
        .item("karakuri_component", KarakuriComponentItem::new)
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(provider.getItems(), RecipeCategory.MISC, ctx.get())
            .requires(Items.REDSTONE_BLOCK)
            .requires(ModItemTags.BRASS_INGOTS)
            .requires(ModItemTags.BRASS_INGOTS)
            .requires(ModItemTags.BRASS_INGOTS)
            .unlockedBy(AnvilCraftDatagen.hasItem(ModItemTags.BRASS_INGOTS), AnvilCraftDatagen.has(provider.getItems(), ModItemTags.BRASS_INGOTS))
            .save(provider))
        .register();

    public static final ItemEntry<Item> SPIRITUAL_COMPONENT = REGISTRATE
        .item("spiritual_component", Item::new)
        .register();

    public static final ItemEntry<Item> ENDER_COMPONENT = REGISTRATE
        .item("ender_component", Item::new)
        .register();

    public static final ItemEntry<Item> ENDER_SEED = REGISTRATE
        .item("ender_seed", Item::new)
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(provider.getItems(), RecipeCategory.MISC, ctx.get(), 2)
            .requires(Items.ENDER_PEARL)
            .requires(ModBlocks.END_DUST)
            .unlockedBy(AnvilCraftDatagen.hasItem(ModBlocks.END_DUST), AnvilCraftDatagen.has(provider.getItems(), ModBlocks.END_DUST))
            .save(provider))
        .register();

    public static final ItemEntry<Item> ECHO_GEODE = REGISTRATE
        .item("echo_geode", Item::new)
        .register();

    public static final ItemEntry<Item> CELESTIAL_REFORMER_COMPONENT = REGISTRATE
        .item("celestial_reformer_component", Item::new)
        .properties(properties -> properties
            .fireResistant()
            .rarity(Rarity.EPIC)
            .component(ModComponents.ETERNAL, Eternal.DEFAULT)
        )
        .tag(ModItemTags.EXPLOSION_PROOF)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(provider.getItems(), RecipeCategory.MISC, ctx.get(), 4)
            .pattern("TKT")
            .pattern("K K")
            .pattern("TKT")
            .define('K', AddonItems.KARAKURI_COMPONENT)
            .define('T', ModItems.TRANSCENDIUM_INGOT)
            .unlockedBy(AnvilCraftDatagen.hasItem(ModItems.TRANSCENDIUM_INGOT), AnvilCraftDatagen.has(provider.getItems(), ModItems.TRANSCENDIUM_INGOT))
            .save(provider))
        .register();

    public static final ItemEntry<Item> CHAOTIC_RAW_ORE = REGISTRATE
        .item("chaotic_raw_ore", Item::new)
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(provider.getItems(), RecipeCategory.MISC, ctx.get(), 9)
            .requires(AddonBlocks.CHAOTIC_RAW_ORE_BLOCK)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonBlocks.CHAOTIC_RAW_ORE_BLOCK),
                AnvilCraftDatagen.has(provider.getItems(), AddonBlocks.CHAOTIC_RAW_ORE_BLOCK)
            )
            .save(provider))
        .register();

    public static final ItemEntry<PortableWirelessChargerItem> PORTABLE_WIRELESS_CHARGER = REGISTRATE
        .item("portable_wireless_charger", PortableWirelessChargerItem::new)
        .properties((properties) -> properties.stacksTo(1))
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(provider.getItems(), RecipeCategory.MISC, ctx.get())
            .pattern("SAS")
            .pattern("SBS")
            .pattern("SCS")
            .define('S', Items.COPPER_INGOT)
            .define('A', ModBlocks.POWER_CONVERTER_BIG)
            .define('B', AddonItems.KARAKURI_COMPONENT)
            .define('C', ModBlocks.CHARGER)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT), AnvilCraftDatagen.has(provider.getItems(), AddonItems.KARAKURI_COMPONENT))
            .save(provider))
        .register();

    public static final ItemEntry<PortableSilencerItem> PORTABLE_SILENCER = REGISTRATE
        .item("portable_silencer", PortableSilencerItem::new)
        .properties(properties -> properties
            .stacksTo(1)
            .component(AddonDataComponents.MUTED_SOUNDS, MutedSounds.EMPTY)
        )
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(provider.getItems(), RecipeCategory.MISC, ctx.get())
            .requires(ModBlocks.ACTIVE_SILENCER)
            .requires(AddonItems.KARAKURI_COMPONENT)
            .unlockedBy(AnvilCraftDatagen.hasItem(ModBlocks.ACTIVE_SILENCER), AnvilCraftDatagen.has(provider.getItems(), ModBlocks.ACTIVE_SILENCER))
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT), AnvilCraftDatagen.has(provider.getItems(), AddonItems.KARAKURI_COMPONENT))
            .save(provider))
        .register();

    public static final ItemEntry<GridAdapterItem> GRID_ADAPTER = REGISTRATE
        .item("grid_adapter", GridAdapterItem::new)
        .properties(properties -> properties.stacksTo(1))
        .model(() -> (ctx, generator) -> {
            var input = generator.createFlatItemModel(ctx.get(), ModelTemplates.FLAT_ITEM);
            var output = generator.createFlatItemModel(ctx.get(), "_out", ModelTemplates.FLAT_ITEM);
            generator.itemModelOutput.accept(ctx.get(), ItemModelUtils.rangeSelect(
                new CustomModelDataProperty(0),
                ItemModelUtils.plainModel(input),
                ItemModelUtils.override(ItemModelUtils.plainModel(output), GridAdapterItem.OUTPUT_MODE)
            ));
        })
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(provider.getItems(), RecipeCategory.MISC, ctx.get())
            .pattern(" D ")
            .pattern("ABA")
            .pattern(" C ")
            .define('A', AddonItems.KARAKURI_COMPONENT)
            .define('B', ModItems.MULTIPHASE_MATTER)
            .define('C', AddonBlocks.ADJUSTABLE_POWER_CONVERTER)
            .define('D', Items.LIGHTNING_ROD.weathering().unaffected())
            .unlockedBy(
                AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT),
                AnvilCraftDatagen.has(provider.getItems(), AddonItems.KARAKURI_COMPONENT)
            )
            .save(provider))
        .register();

    public static final ItemEntry<MengerSpongeStaffItem> MENGER_SPONGE_STAFF = REGISTRATE
        .item("menger_sponge_staff", MengerSpongeStaffItem::new)
        .properties((properties) -> properties.stacksTo(1))
        .model(DataGenUtil::onlyInfo)
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(provider.getItems(), RecipeCategory.MISC, ctx.get())
            .requires(ModItems.ANVIL_HAMMER)
            .requires(ModBlocks.MENGER_SPONGE)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.KARAKURI_COMPONENT), AnvilCraftDatagen.has(provider.getItems(), AddonItems.KARAKURI_COMPONENT))
            .save(provider))
        .register();

    public static final ItemEntry<BlockBreakerStaffItem> BLOCK_BREAKER_STAFF = REGISTRATE
        .item("block_breaker_staff", BlockBreakerStaffItem::new)
        .properties((properties) -> properties
            .durability(721)
            .component(AddonDataComponents.BLOCK_BREAKER_STAFF_PROTECT_CONTAINERS, true)
        )
        .tag(ItemTags.DURABILITY_ENCHANTABLE)
        .model(DataGenUtil::onlyInfo)
        .recipe((ctx, provider) -> ShapelessRecipeBuilder.shapeless(provider.getItems(), RecipeCategory.MISC, ctx.get())
            .requires(ModItems.ANVIL_HAMMER)
            .requires(AddonBlocks.BLOCK_BREAKER)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonBlocks.BLOCK_BREAKER), AnvilCraftDatagen.has(provider.getItems(), AddonBlocks.BLOCK_BREAKER))
            .save(provider))
        .register();

    public static final ItemEntry<MengerSpongeHolyStaffItem> MENGER_SPONGE_HOLY_STAFF = REGISTRATE
        .item("menger_sponge_holy_staff", MengerSpongeHolyStaffItem::new)
        .properties(properties -> properties
            .stacksTo(1)
            .fireResistant()
            .rarity(Rarity.EPIC)
            .component(ModComponents.ETERNAL, Eternal.DEFAULT)
        )
        .tag(ModItemTags.EXPLOSION_PROOF)
        .model(DataGenUtil::onlyInfo)
        .recipe((ctx, provider) -> ShapedRecipeBuilder.shaped(provider.getItems(), RecipeCategory.MISC, ctx.get())
            .pattern("BBB")
            .pattern("BAB")
            .pattern("BBB")
            .define('A', AddonItems.MENGER_SPONGE_STAFF)
            .define('B', ModItems.TRANSCENDIUM_NUGGET)
            .unlockedBy(AnvilCraftDatagen.hasItem(AddonItems.MENGER_SPONGE_STAFF), AnvilCraftDatagen.has(provider.getItems(), AddonItems.MENGER_SPONGE_STAFF))
            .unlockedBy(AnvilCraftDatagen.hasItem(ModItems.TRANSCENDIUM_NUGGET), AnvilCraftDatagen.has(provider.getItems(), ModItems.TRANSCENDIUM_NUGGET))
            .save(provider))
        .register();

    public static final ItemEntry<BucketItem> VOID_ACID_BUCKET = REGISTRATE
        .item("void_acid_bucket", props -> new BucketItem(AddonFluids.VOID_ACID.get(), props))
        .initialProperties(() -> new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET))
        .model(ModelProviderUtil::bucket)
        .register();

    public static final ItemEntry<Item> UNIVERSAL_REDSTONE_COMPONENT = REGISTRATE
        .item("universal_redstone_component", Item::new)
        .model(DataGenUtil::onlyInfo)
        .register();

    public static void register() {
    }
}
