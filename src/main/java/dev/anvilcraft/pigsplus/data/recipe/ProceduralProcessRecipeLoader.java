package dev.anvilcraft.pigsplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.lib.v2.util.predicate.BlockStatePredicate;
import dev.anvilcraft.lib.v2.util.predicate.ChanceBlockState;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.BeamHeatConverterBlock;
import dev.anvilcraft.pigsplus.block.PecisionMagneticPivotBlock;
import dev.anvilcraft.pigsplus.block.SoulboundCampfireBlock;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonItems;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.block.state.IrradiatorType;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItems;
import dev.dubhe.anvilcraft.recipe.anvil.procedural.ProceduralProcessRecipeBuilder;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.BlockCompressRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.BlockProcessingRecipe;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.ItemInjectRecipe;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.List;

public class ProceduralProcessRecipeLoader {
    public static void init(RegistrumRecipeProvider provider) {
        // 时空超算
        ProceduralProcessRecipeBuilder.of(ModBlocks.ADVANCED_COMPARATOR.get())
            .addStep(precisionProcessing(ModBlocks.ADVANCED_COMPARATOR.get()))
            .addStep(
                BlockProcessingRecipe.builder()
                    .fakeNeutronIrradiation(ModBlocks.WIP_BLOCK.get(), IrradiatorType.TIME)
                    .result(ModBlocks.WIP_BLOCK.get())
                    .buildRecipe()
            )
            .addStep(
                BlockProcessingRecipe.builder()
                    .fakeNeutronIrradiation(ModBlocks.WIP_BLOCK.get(), IrradiatorType.SPACE)
                    .result(ModBlocks.WIP_BLOCK.get())
                    .buildRecipe()
            )
            .result(ModBlocks.SPACETIME_SUPERCOMPUTER)
            .icon(new ItemStackTemplate(ModBlocks.SPACETIME_SUPERCOMPUTER.asItem()))
            .displayedModels(
                AnvilCraft.of("spacetime_supercomputer_wip"),
                AnvilCraft.of("spacetime_supercomputer_wip_2"),
                AnvilCraft.of("spacetime_supercomputer_wip_3")
            )
            .save(
                provider, AnvilCraftPigsPlus.of(
                    "procedural_process/spacetime_supercomputer_from_advanced_comparator_with_precision_magnetic_pivot"
                )
            );

        // 余烬金属
        ProceduralProcessRecipeBuilder.of(Blocks.NETHERITE_BLOCK)
            .addStep(beamCasting(Blocks.NETHERITE_BLOCK))
            .addStep(
                BlockCompressRecipe.builder()
                    .input(ModBlocks.OIL_CAULDRON.get())
                    .input(ModBlocks.WIP_BLOCK.get())
                    .result(ModBlocks.WIP_BLOCK.get())
                    .buildRecipe()
            )
            .addStep(
                ItemInjectRecipe.builder()
                    .inputBlock(ModBlocks.WIP_BLOCK.get())
                    .requires(ModItems.EARTH_CORE_SHARD)
                    .resultBlock(ModBlocks.WIP_BLOCK.get())
                    .result(ModItems.EMBER_METAL_INGOT, 7)
                    .result(Items.CAULDRON)
                    .buildRecipe()
            )
            .result(ModBlocks.EMBER_METAL_BLOCK)
            .icon(new ItemStackTemplate(ModBlocks.EMBER_METAL_BLOCK.asItem()))
            .save(provider, AnvilCraftPigsPlus.of("procedural_process/ember_metal_block"));

        // 逻辑合金块
        ProceduralProcessRecipeBuilder.of(ModBlocks.TUNGSTEN_BLOCK.get())
            .addStep(precisionProcessing(ModBlocks.TUNGSTEN_BLOCK.get()))
            .addStep(
                ItemInjectRecipe.builder()
                    .inputBlock(ModBlocks.WIP_BLOCK.get())
                    .requires(AddonItems.KARAKURI_COMPONENT.get())
                    .resultBlock(ModBlocks.WIP_BLOCK.get())
                    .buildRecipe()
            )
            .addStep(processing(ModBlocks.WIP_BLOCK.get(), AddonBlocks.SOULBOUND_CAMPFIRE.get(), SoulboundCampfireBlock.LIT))
            .addStep(
                ItemInjectRecipe.builder()
                    .inputBlock(ModBlocks.WIP_BLOCK.get())
                    .requires(AddonItems.KARAKURI_COMPONENT.get())
                    .resultBlock(ModBlocks.WIP_BLOCK.get())
                    .buildRecipe()
            )
            .addStep(beamCasting(ModBlocks.WIP_BLOCK.get()))
            .result(AddonBlocks.LOGIC_ALLOY_BLOCK)
            .icon(new ItemStackTemplate(AddonBlocks.LOGIC_ALLOY_BLOCK.asItem()))
            .save(provider, AnvilCraftPigsPlus.of("procedural_process/logic_alloy_block"));
    }

    private static BlockProcessingRecipe precisionProcessing(Block input) {
        return processing(input, AddonBlocks.PRECISION_MAGNETIC_PIVOT.get(), PecisionMagneticPivotBlock.LIT);
    }

    private static BlockProcessingRecipe beamCasting(Block input) {
        return processing(input, AddonBlocks.BEAM_HEAT_CONVERTER.get(), BeamHeatConverterBlock.WORKING);
    }

    private static BlockProcessingRecipe processing(Block input, Block machine, BooleanProperty active) {
        return new BlockProcessingRecipe(
            List.of(
                BlockStatePredicate.builder().of(input).build(),
                BlockStatePredicate.builder().of(machine).with(active, true).build()
            ),
            new ChanceBlockState(ModBlocks.WIP_BLOCK.get().defaultBlockState(), 1.0F)
        );
    }
}
