package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.AbstractAnvilDropperBlock;
import dev.anvilcraft.pigsplus.block.SensingAnvilDropperBlock;
import dev.anvilcraft.pigsplus.util.AnvilDropperUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SensingAnvilDropperBlockEntity extends AbstractAnvilDropperBlockEntity {
    private int tickCounter;

    public SensingAnvilDropperBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SensingAnvilDropperBlockEntity entity) {
        entity.tick(level, pos, state);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        boolean powered = serverLevel.hasNeighborSignal(this.worldPosition);
        this.refreshPoweredState(serverLevel, state, powered);
        if (powered) {
            this.tickCounter = 0;
            return;
        }

        if (++this.tickCounter < workInterval()) return;
        this.tickCounter = 0;
        boolean hasContent = AnvilDropperUtil.hasProcessableContent(serverLevel, pos.below());
        this.refreshContentState(serverLevel, pos, hasContent);
        if (serverLevel.isOutsideBuildHeight(pos.below())) return;
        if (!hasContent) return;
        this.triggerAnvilLanding(serverLevel);
    }

    private void refreshPoweredState(ServerLevel level, BlockState state, boolean powered) {
        if (state.getValue(AbstractAnvilDropperBlock.POWERED) != powered) {
            BlockState newState = state.setValue(AbstractAnvilDropperBlock.POWERED, powered);
            level.setBlock(this.worldPosition, newState, Block.UPDATE_CLIENTS);
        }
    }

    private void refreshContentState(ServerLevel level, BlockPos pos, boolean hasContent) {
        BlockState state = level.getBlockState(pos);
        if (state.getValue(SensingAnvilDropperBlock.HAS_CONTENT) != hasContent) {
            BlockState newState = state.setValue(SensingAnvilDropperBlock.HAS_CONTENT, hasContent);
            level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
        }
    }

    private static int workInterval() {
        return Math.max(1, AnvilCraftPigsPlus.CONFIG.anvilDropperInterval);
    }
}
