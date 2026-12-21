package dev.anvilcraft.pigsplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonItems;
import dev.anvilcraft.pigsplus.recipe.PrecisionElectromagneticProcessingRecipe;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItemTags;
import dev.dubhe.anvilcraft.init.item.ModItems;
import net.neoforged.neoforge.common.Tags;

public class PrecisionElectromagneticProcessingLoader {
    public static void init(RegistrumRecipeProvider provider) {
        PrecisionElectromagneticProcessingRecipe.builder()
            .requires(provider.getItems(), ModItemTags.BRASS_INGOTS)
            .requires(provider.getItems(), Tags.Items.DUSTS_REDSTONE, 3)
            .result(AddonItems.KARAKURI_COMPONENT)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/karakuri_component"));
        PrecisionElectromagneticProcessingRecipe.builder()
            .fluid(AddonBlocks.VOID_ACID_CAULDRON.get())
            .consume(250)
            .requires(provider.getItems(), ModItemTags.BRASS_INGOTS)
            .requires(provider.getItems(), Tags.Items.DUSTS_REDSTONE, 3)
            .result(AddonItems.KARAKURI_COMPONENT, 3)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/karakuri_component_2"));

        PrecisionElectromagneticProcessingRecipe.builder()
            .requires(provider.getItems(), ModItemTags.COPPER_NUGGETS, 3)
            .requires(provider.getItems(), Tags.Items.GEMS_QUARTZ)
            .requires(ModItems.HARDENED_RESIN)
            .result(ModItems.PROCESSOR, 2)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/processor"));
        PrecisionElectromagneticProcessingRecipe.builder()
            .fluid(AddonBlocks.VOID_ACID_CAULDRON.get())
            .consume(250)
            .requires(provider.getItems(), ModItemTags.COPPER_NUGGETS, 3)
            .requires(provider.getItems(), Tags.Items.GEMS_QUARTZ)
            .requires(ModItems.HARDENED_RESIN)
            .result(ModItems.PROCESSOR, 6)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/processor_2"));

        PrecisionElectromagneticProcessingRecipe.builder()
            .requires(provider.getItems(), ModItemTags.COPPER_NUGGETS, 2)
            .requires(provider.getItems(), Tags.Items.DUSTS_REDSTONE)
            .requires(ModItems.HARDENED_RESIN)
            .result(ModItems.CIRCUIT_BOARD, 8)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/circuit_board"));
        PrecisionElectromagneticProcessingRecipe.builder()
            .fluid(AddonBlocks.VOID_ACID_CAULDRON.get())
            .consume(250)
            .requires(provider.getItems(), ModItemTags.COPPER_NUGGETS, 2)
            .requires(provider.getItems(), Tags.Items.DUSTS_REDSTONE)
            .requires(ModItems.HARDENED_RESIN)
            .result(ModItems.CIRCUIT_BOARD, 24)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/circuit_board_2"));

        PrecisionElectromagneticProcessingRecipe.builder()
            .requires(provider.getItems(), Tags.Items.INGOTS_COPPER, 3)
            .requires(provider.getItems(), ModItemTags.STORAGE_BLOCKS_MAGNET)
            .requires(AddonItems.KARAKURI_COMPONENT)
            .result(AddonBlocks.PRECISION_MAGNETIC_PIVOT)
            .save(provider);

        PrecisionElectromagneticProcessingRecipe.builder()
            .requires(provider.getItems(), Tags.Items.INGOTS_COPPER, 2)
            .requires(provider.getItems(), Tags.BlockItems.GLASS_BLOCKS.item(), 2)
            .requires(provider.getItems(), ModItemTags.MAGNET_INGOTS, 3)
            .result(ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK)
            .save(provider);

        PrecisionElectromagneticProcessingRecipe.builder()
            .requires(provider.getItems(), Tags.Items.ENDER_PEARLS)
            .requires(provider.getItems(), ModItemTags.MAGNET_INGOTS, 2)
            .result(ModItems.MAGNET, 2)
            .save(provider);

        PrecisionElectromagneticProcessingRecipe.builder()
            .requires(provider.getItems(), Tags.BlockItems.STORAGE_BLOCKS_IRON.item())
            .requires(AddonItems.KARAKURI_COMPONENT)
            .requires(provider.getItems(), Tags.Items.GEMS_QUARTZ)
            .result(AddonItems.UNIVERSAL_REDSTONE_COMPONENT)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/universal_redstone_component"));
        PrecisionElectromagneticProcessingRecipe.builder()
            .fluid(AddonBlocks.VOID_ACID_CAULDRON.get())
            .consume(500)
            .requires(provider.getItems(), Tags.BlockItems.STORAGE_BLOCKS_IRON.item())
            .requires(AddonItems.KARAKURI_COMPONENT)
            .requires(provider.getItems(), Tags.Items.GEMS_QUARTZ)
            .result(AddonItems.UNIVERSAL_REDSTONE_COMPONENT, 4)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/universal_redstone_component_2"));
        PrecisionElectromagneticProcessingRecipe.builder()
            .fluid(AddonBlocks.VOID_ACID_CAULDRON.get())
            .consume(1000)
            .requires(ModBlocks.HEAVY_IRON_BLOCK)
            .requires(AddonItems.LOGIC_ALLOY_INGOT,4)
            .result(AddonItems.UNIVERSAL_REDSTONE_COMPONENT, 32)
            .save(provider, AnvilCraftPigsPlus.of("precision_electromagnetic_processing/universal_redstone_component_3"));
    }
}
