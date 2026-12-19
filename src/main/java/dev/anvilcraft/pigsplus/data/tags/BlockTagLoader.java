package dev.anvilcraft.pigsplus.data.tags;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumTagsProvider;
import dev.anvilcraft.pigsplus.init.AddonBlockTags;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.integration.ae2.Ae2BlockTags;
import dev.dubhe.anvilcraft.init.block.ModBlockTags;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class BlockTagLoader {
    public static void init(RegistrumTagsProvider<Block> provider) {
        provider.rawBuilder(AddonBlockTags.VOID_ACID_IMMUNE)
            .addElement(BuiltInRegistries.BLOCK.getKey(Blocks.AIR))
            .addElement(BuiltInRegistries.BLOCK.getKey(Blocks.CAVE_AIR))
            .addElement(BuiltInRegistries.BLOCK.getKey(Blocks.VOID_AIR))
            .addElement(BuiltInRegistries.BLOCK.getKey(Blocks.BEDROCK))
            .addElement(AddonBlocks.VOID_ACID.getId())
            .addElement(ModBlocks.NEGATIVE_MATTER_BLOCK.getId())
            .addElement(ModBlocks.VOID_ENERGY_COLLECTOR.getId())
            .addElement(ModBlocks.VOID_STONE.getId())
            .addElement(ModBlocks.VOID_MATTER_BLOCK.getId())
            .addElement(ModBlocks.TRANSCENDIUM_BLOCK.getId());

        provider.rawBuilder(Ae2BlockTags.GROWTH_ACCELERATABLE)
            .addElement(AddonBlocks.BUDDING_ECHO_SHARD.getId());

        provider.rawBuilder(ModBlockTags.SLIDING_RAIL_STOP_LIKE)
            .addElement(AddonBlocks.PRECISION_MAGNETIC_PIVOT.getId())
            .addElement(AddonBlocks.SOULBOUND_CAMPFIRE.getId())
            .addElement(AddonBlocks.BEAM_HEAT_CONVERTER.getId());
    }
}
