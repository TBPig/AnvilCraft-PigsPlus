package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.AbstractAnvilDropperBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class AutoAnvilDropperBlockEntity extends AbstractAnvilDropperBlockEntity {
    private int tickCounter;

    public AutoAnvilDropperBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutoAnvilDropperBlockEntity entity) {
        entity.tick(level, pos, state);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        boolean powered = level.hasNeighborSignal(this.worldPosition);
        this.refreshBlockState(serverLevel, state, powered);
        if (powered) {
            this.tickCounter = 0;
            return;
        }

        if (++this.tickCounter < workInterval()) return;
        this.tickCounter = 0;
        if (serverLevel.isOutsideBuildHeight(pos.below())) return;
        this.triggerAnvilLanding(serverLevel);
    }

    private void refreshBlockState(ServerLevel level, BlockState state, boolean powered) {
        if (state.getValue(AbstractAnvilDropperBlock.POWERED) != powered) {
            BlockState newState = state.setValue(AbstractAnvilDropperBlock.POWERED, powered);
            level.setBlock(this.worldPosition, newState, Block.UPDATE_CLIENTS);
        }
    }

    private static int workInterval() {
        return Math.max(1, AnvilCraftPigsPlus.CONFIG.anvilDropperInterval);
    }
}
