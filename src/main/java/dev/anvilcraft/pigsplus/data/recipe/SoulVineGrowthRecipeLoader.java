package dev.anvilcraft.pigsplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonItems;
import dev.anvilcraft.pigsplus.recipe.SoulVineGrowthRecipe;
import dev.dubhe.anvilcraft.init.item.ModFoodItems;
import dev.dubhe.anvilcraft.init.item.ModItemTags;
import dev.dubhe.anvilcraft.init.item.ModItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;

public class SoulVineGrowthRecipeLoader {
    public static void init(RegistrumRecipeProvider provider) {
        SoulVineGrowthRecipe.builder()
            .requires(Items.SOUL_CAMPFIRE)
            .requires(Items.TWISTING_VINES)
            .result(AddonBlocks.SOULBOUND_CAMPFIRE)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(ModItems.COCOA_BUTTER, 16)
            .requires(ModItems.COCOA_POWDER, 12)
            .requires(Items.SUGAR, 4)
            .fluid(NeoForgeMod.MILK.get())
            .consume(1000)
            .result(ModFoodItems.CHOCOLATE, 8)
            .result(ModFoodItems.WHITE_CHOCOLATE, 8)
            .result(ModFoodItems.BLACK_CHOCOLATE, 8)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(provider.getItems(), Tags.Items.BONES)
            .result(Items.BONE_MEAL, 9)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(provider.getItems(), Tags.Items.BONES)
            .requires(provider.getItems(), Tags.Items.CROPS)
            .result(Items.BONE_MEAL, 18)
            .save(provider, "fixed_bone_meal");
        SoulVineGrowthRecipe.builder()
            .requires(provider.getItems(), ModItemTags.RESIN)
            .result(ModItems.HARDENED_RESIN, 3)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(provider.getItems(), ModItemTags.RESIN)
            .fluid(Blocks.WATER_CAULDRON)
            .result(Items.SLIME_BALL, 3)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(Items.SKELETON_SKULL)
            .requires(provider.getItems(), ItemTags.COALS, 2)
            .result(Items.WITHER_SKELETON_SKULL)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(Items.ENDER_EYE)
            .requires(Items.GHAST_TEAR)
            .requires(provider.getItems(), Tags.BlockItems.GLASS_BLOCKS_COLORLESS.item(), 18)
            .result(Items.END_CRYSTAL, 4)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(ModItems.SPONGE_GEMMULE, 4)
            .fluid(Blocks.WATER_CAULDRON)
            .consume(1000)
            .result(ModItems.SPONGE_GEMMULE, 5)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(provider.getItems(), Tags.Items.GEMS_DIAMOND, 2)
            .requires(provider.getItems(), ModItemTags.TRANSCENDIUM_INGOTS)
            .result(AddonItems.SPIRITUAL_COMPONENT, 2)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(provider.getItems(), ItemTags.DIRT)
            .result(Items.SOUL_SOIL)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(provider.getItems(), ItemTags.SAND)
            .result(Items.SOUL_SAND)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(Items.TORCH)
            .result(Items.SOUL_TORCH)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(Items.CAMPFIRE)
            .result(Items.SOUL_CAMPFIRE)
            .save(provider);
        SoulVineGrowthRecipe.builder()
            .requires(Items.LANTERN)
            .result(Items.SOUL_LANTERN)
            .save(provider);
    }
}
