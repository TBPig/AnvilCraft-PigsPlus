package dev.anvilcraft.pigsplus.block.entity;

import dev.dubhe.anvilcraft.api.item.IDiskCloneable;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class MemoryBlockComparatorBlockEntity extends BlockEntity implements IDiskCloneable {
    @Getter
    private BlockState rememberedState = Blocks.AIR.defaultBlockState();

    public MemoryBlockComparatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public void setRememberedState(BlockState state) {
        this.rememberedState = state;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.storeDiskData(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.rememberedState = input.read("remembered_state", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
    }

    @Override
    public void storeDiskData(ValueOutput output) {
        output.store("remembered_state", BlockState.CODEC, this.rememberedState);
    }

    @Override
    public void applyDiskData(ValueInput input) {
        input.read("remembered_state", BlockState.CODEC).ifPresent(this::setRememberedState);
        if (this.level != null && !this.level.isClientSide()) {
            this.level.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 2);
        }
    }
}
