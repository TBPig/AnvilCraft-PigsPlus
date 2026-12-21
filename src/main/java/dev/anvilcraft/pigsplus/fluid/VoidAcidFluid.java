package dev.anvilcraft.pigsplus.fluid;

import dev.anvilcraft.pigsplus.init.AddonBlockTags;
import dev.dubhe.anvilcraft.fluid.WaterMovementFlowingFluid;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import java.util.function.Supplier;

import static dev.anvilcraft.pigsplus.AnvilCraftPigsPlus.CONFIG;

public class VoidAcidFluid extends WaterMovementFlowingFluid {
    public VoidAcidFluid(Properties properties, Supplier<? extends LiquidBlock> block) {
        super(properties, block, 10, 4, 1, 0.01);
    }

    @Override
    public void randomTick(ServerLevel level, BlockPos pos, FluidState state, RandomSource random) {
        super.randomTick(level, pos, state, random);

        if (!CONFIG.voidAcidDestroy) return;

        for (Direction direction : Direction.values()) {
            BlockPos targetPos = pos.relative(direction);
            BlockState targetState = level.getBlockState(targetPos);

            if (targetState.is(AddonBlockTags.VOID_ACID_IMMUNE)) continue;
            if (targetState.isAir()) continue;
            float hardness = targetState.getDestroySpeed(level, targetPos);
            if (hardness < 0.0f) continue;

            float probability = 1f / (hardness + 2.0f);
            if (random.nextFloat() < probability) {
                level.destroyBlock(targetPos, false);
                if (random.nextFloat() < 0.1f) {
                    level.setBlock(targetPos, ModBlocks.VOID_STONE.getDefaultState(), Block.UPDATE_ALL);
                } else if (random.nextFloat() < 0.01f) {
                    level.setBlock(targetPos, ModBlocks.VOID_MATTER_BLOCK.getDefaultState(), Block.UPDATE_ALL);
                }
            }
        }
    }
}
