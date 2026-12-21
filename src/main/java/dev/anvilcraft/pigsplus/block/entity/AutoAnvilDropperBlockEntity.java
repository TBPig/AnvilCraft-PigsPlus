package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.AutoAnvilDropperBlock;
import dev.anvilcraft.pigsplus.event.LegacyAnvilDropperMigration;
import dev.anvilcraft.pigsplus.init.AddonMenuTypes;
import dev.anvilcraft.pigsplus.inventory.AutoAnvilDropperMenu;
import dev.anvilcraft.pigsplus.util.AnvilDropperUtil;
import dev.dubhe.anvilcraft.api.event.AnvilEvent;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

public class AutoAnvilDropperBlockEntity extends BlockEntity implements MenuProvider {
    private static final float FALL_DISTANCE = 1.0F;
    private static final int MAX_INTERVAL = 24000;
    @Getter
    private int interval = defaultInterval();
    private boolean detectContainer;
    @Getter
    private int tickCounter;

    public AutoAnvilDropperBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public static int defaultInterval() {
        return Math.clamp(AnvilCraftPigsPlus.CONFIG.anvilDropperInterval, 1, MAX_INTERVAL);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("interval", this.interval);
        output.putBoolean("detectContainer", this.detectContainer);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.interval = Math.clamp(input.getIntOr("interval", defaultInterval()), 1, MAX_INTERVAL);
        boolean wasSensing = LegacyAnvilDropperMigration.LEGACY_ID.toString().equals(input.getStringOr("id", ""));
        this.detectContainer = input.getBooleanOr("detectContainer", wasSensing);
        this.tickCounter = 0;
    }

    public void setInterval(int interval) {
        int value = Math.clamp(interval, 1, MAX_INTERVAL);
        if (this.interval == value) return;
        this.interval = value;
        this.tickCounter = 0;
        this.setChanged();
    }

    public boolean detectsContainer() {
        return this.detectContainer;
    }

    public boolean isDisabled(Level level, BlockState state) {
        return state.getValue(AutoAnvilDropperBlock.POWERED) || level.isOutsideBuildHeight(this.getContainerPos(level));
    }

    public void toggleDetection() {
        this.detectContainer = !this.detectContainer;
        if (this.level instanceof ServerLevel serverLevel) {
            this.updateIndicator(serverLevel, this.getBlockState());
        }
        this.setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutoAnvilDropperBlockEntity entity) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        boolean powered = level.hasNeighborSignal(pos);
        if (state.getValue(AutoAnvilDropperBlock.POWERED) != powered) {
            state = state.setValue(AutoAnvilDropperBlock.POWERED, powered);
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
        if (entity.isDisabled(level, state)) {
            entity.tickCounter = 0;
            return;
        }

        if (++entity.tickCounter < entity.interval) {
            // Keep the lamp responsive even with a multi-minute interval.
            if (entity.detectContainer && entity.tickCounter % 20 == 0) {
                entity.updateIndicator(serverLevel, state);
            }
            return;
        }
        entity.tickCounter = 0;
        if (entity.updateIndicator(serverLevel, state)) {
            entity.triggerAnvilLanding(serverLevel);
        }
    }

    private boolean updateIndicator(ServerLevel level, BlockState state) {
        boolean ready = !this.detectContainer || AnvilDropperUtil.hasProcessableContent(level, this.getContainerPos(level));
        if (state.getValue(AutoAnvilDropperBlock.HAS_CONTENT) != ready) {
            level.setBlock(this.worldPosition, state.setValue(AutoAnvilDropperBlock.HAS_CONTENT, ready), Block.UPDATE_CLIENTS);
        }
        return ready;
    }

    // A single air block directly beneath the dropper shifts both targets down by one block.
    private BlockPos getAnvilLandingPos(Level level) {
        BlockPos below = this.worldPosition.below();
        return level.getBlockState(below).isAir() ? below : this.worldPosition;
    }

    private BlockPos getContainerPos(Level level) {
        return this.getAnvilLandingPos(level).below();
    }

    private void triggerAnvilLanding(ServerLevel level) {
        BlockPos landingPos = this.getAnvilLandingPos(level);
        FallingBlockEntity anvil = new FallingBlockEntity(EntityTypes.FALLING_BLOCK, level);
        CompoundTag anvilTag = new CompoundTag();
        anvilTag.put("BlockState", NbtUtils.writeBlockState(Blocks.ANVIL.defaultBlockState()));
        anvil.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), anvilTag));
        anvil.setPos(landingPos.getX() + 0.5, landingPos.getY(), landingPos.getZ() + 0.5);
        anvil.fallDistance = FALL_DISTANCE;
        NeoForge.EVENT_BUS.post(new AnvilEvent.OnLand(level, landingPos, anvil, FALL_DISTANCE));
    }

    @Override
    public Component getDisplayName() {
        return this.getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        if (player.isSpectator()) return null;
        return new AutoAnvilDropperMenu(AddonMenuTypes.AUTO_ANVIL_DROPPER.get(), containerId, this);
    }
}
