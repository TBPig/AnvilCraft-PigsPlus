package dev.anvilcraft.pigsplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.lib.v2.util.predicate.BlockStatePredicate;
import dev.anvilcraft.lib.v2.util.predicate.ChanceBlockState;
import dev.anvilcraft.lib.v2.util.predicate.ItemIngredientPredicate;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonItems;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModDataComponentPredicates;
import dev.dubhe.anvilcraft.item.property.predicate.ItemSavedEntityPredicate;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.ItemCompressRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.ItemInjectRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.SolidLiquidRecipe;
import dev.dubhe.anvilcraft.recipe.mineral.AroundRequirement;
import dev.dubhe.anvilcraft.recipe.mineral.MineralFountainActiveRecipe;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;

public class RecipeHandler {
    public static void init(RegistrumRecipeProvider provider) {
        VanillaRecipesLoader.init(provider);
        SuperHeatingRecipeLoader.init(provider);
        TimeWarpRecipeLoader.init(provider);
        MultipleToOneSmithingRecipeLoader.init(provider);
        PrecisionElectromagneticProcessingLoader.init(provider);
        SoulVineGrowthRecipeLoader.init(provider);
        BeamCastingRecipeLoader.init(provider);
        ProceduralProcessRecipeLoader.init(provider);
        CelestialReformerRecipeLoader.init(provider);
        AddonSpecialCelestialBodyRecipeLoader.init(provider);

        MineralFountainActiveRecipe.builder()
            .fromBlock(BlockStatePredicate.builder().of(Blocks.DEEPSLATE).build())
            .require(new AroundRequirement(BlockStatePredicate.builder().of(AddonBlocks.CHAOTIC_RAW_ORE_BLOCK.get()).build(), 4))
            .toBlock(new ChanceBlockState(AddonBlocks.DEEPSLATE_CHAOTIC_ORE.get().defaultBlockState(), 1.0F))
            .save(provider, AnvilCraftPigsPlus.of("mineral_fountain_active/deepslate_chaotic_ore"));

        ItemInjectRecipe.builder()
            .requires(Items.ECHO_SHARD)
            .inputBlock(Blocks.BUDDING_AMETHYST)
            .resultBlock(AddonBlocks.BUDDING_ECHO_SHARD)
            .save(provider, AnvilCraftPigsPlus.of("item_inject/budding_echo_shard"));

        ItemCompressRecipe.builder()
            .requires(AddonItems.KARAKURI_COMPONENT, 2)
            .requires(
                ItemIngredientPredicate
                    .of(ModBlocks.RESIN_BLOCK.asItem())
                    .hasComponents(new DataComponentMatchers(
                        DataComponentExactPredicate.builder().build(),
                        Map.of(ModDataComponentPredicates.SAVED_ENTITY.get(), ItemSavedEntityPredicate.of(EntityTypes.CHICKEN))
                    ))
                    .build()
            )
            .result(AddonBlocks.AUTO_CHICKEN)
            .save(provider, AnvilCraftPigsPlus.of("item_compress/auto_chicken"));

        SolidLiquidRecipe.builder()
            .cauldron(Blocks.WATER_CAULDRON)
            .consume(250)
            .requires(AddonItems.ENDER_SEED)
            .result(Items.ENDER_PEARL)
            .save(provider, AnvilCraftPigsPlus.of("bulging/water_to_ender_pearl"));

        SolidLiquidRecipe.builder()
            .cauldron(ModBlocks.EXP_FLUID_CAULDRON.get())
            .consume(250)
            .requires(AddonItems.ENDER_SEED)
            .result(Items.ENDER_PEARL, 3)
            .save(provider, AnvilCraftPigsPlus.of("bulging/exp_fluid_to_ender_pearl"));
    }
}
