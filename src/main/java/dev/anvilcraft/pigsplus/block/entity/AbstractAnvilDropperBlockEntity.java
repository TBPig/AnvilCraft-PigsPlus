package dev.anvilcraft.pigsplus.block.entity;

import dev.dubhe.anvilcraft.api.event.AnvilEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;

public abstract class AbstractAnvilDropperBlockEntity extends BlockEntity {
    private static final float FALL_DISTANCE = 1.0F;

    protected AbstractAnvilDropperBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    protected void triggerAnvilLanding(ServerLevel level) {
        FallingBlockEntity anvil = new FallingBlockEntity(EntityType.FALLING_BLOCK, level);
        CompoundTag anvilTag = new CompoundTag();
        anvilTag.put("BlockState", NbtUtils.writeBlockState(Blocks.ANVIL.defaultBlockState()));
        anvil.load(anvilTag);
        anvil.setPos(this.worldPosition.getX() + 0.5, this.worldPosition.getY(), this.worldPosition.getZ() + 0.5);
        anvil.fallDistance = FALL_DISTANCE;
        NeoForge.EVENT_BUS.post(new AnvilEvent.OnLand(level, this.worldPosition, anvil, FALL_DISTANCE));
    }
}
