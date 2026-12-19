package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.PecisionMagneticPivotBlock;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.dubhe.anvilcraft.api.chargecollector.ChargeCollectorManager;
import dev.dubhe.anvilcraft.util.MagnetUtil;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PecisionMagneticPivotBlockEntity extends BlockEntity {
    @Getter
    private int time = 0;
    @Getter
    private int frictionCount = 0;
    @Getter
    private int clockwise = 0;

    private @Nullable Direction preDirection;

    public PecisionMagneticPivotBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    protected void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);
        this.time = tag.getIntOr("Time", 0);
        this.frictionCount = tag.getIntOr("PushCount", 0);
        this.clockwise = tag.getIntOr("Clockwise", 0);
        String dir = tag.getStringOr("PreDirection", "null");
        this.preDirection = "null".equals(dir) ? null : Direction.byName(dir);
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        tag.putInt("Time", this.time);
        tag.putInt("PushCount", this.frictionCount);
        tag.putInt("Clockwise", this.clockwise);
        tag.putString("PreDirection", this.preDirection != null ? this.preDirection.getName() : "null");
    }

    public @Nullable Direction getPreDirection() {
        return this.preDirection;
    }

    public static void onPistonMoveBlocks(Level level, List<BlockPos> blocks, Direction pushDirection) {
        if (!pushDirection.getAxis().isHorizontal()) return;
        for (BlockPos pos : blocks) {
            if (!MagnetUtil.hasMagnetism(level, pos.below())) continue;
            triggerAdjacentPivots(level, pos, pushDirection);
            // 移动后的位置也触发
            triggerAdjacentPivots(level, pos.relative(pushDirection), pushDirection);
        }
    }

    private static void triggerAdjacentPivots(Level level, BlockPos magnetPos, Direction pushDirection) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos pivotPos = magnetPos.relative(direction);
            if (!(level.getBlockEntity(pivotPos) instanceof PecisionMagneticPivotBlockEntity pivot)) continue;
            pivot.onAdjacentMagnetPushed(direction.getOpposite(), pushDirection);
        }
    }

    public void onAdjacentMagnetPushed(Direction sourceDirection, Direction pushDirection) {
        Level level = this.level;
        if (level == null || level.isClientSide()) return;
        if (!pushDirection.getAxis().isHorizontal()) return;
        if (!sourceDirection.getAxis().isHorizontal()) return;
        if (pushDirection.getAxis() == sourceDirection.getAxis()) return;

        this.friction(pushDirection);
        this.preDirection = pushDirection;
        this.setChanged();

        if (this.frictionCount == 4) {
            this.tryCharge(level);
            this.frictionCount = 0;
            this.time = getMaxTime();
            level.setBlockAndUpdate(
                this.getBlockPos(),
                AddonBlocks.PRECISION_MAGNETIC_PIVOT.getDefaultState().setValue(PecisionMagneticPivotBlock.LIT, true)
            );
        }
    }

    private void tryCharge(Level level) {
        int power = AnvilCraftPigsPlus.CONFIG.precisionMagneticPivotPower;
        int maxTime = getMaxTime();
        int time = maxTime - this.time;
        if (!this.isWorking()) {
            ChargeCollectorManager.charge(power, level, this.getBlockPos());
        } else {
            int p = Math.round(power * Mth.sqrt((float) time / maxTime) * Mth.sqrt((float) (time + 2 * maxTime) / maxTime / 3));
            ChargeCollectorManager.charge(p, level, this.getBlockPos());
        }
    }

    private void friction(Direction pushDirection) {
        if (this.preDirection == null) {
            this.frictionCount = 1;

        } else if (pushDirection == this.preDirection.getClockWise()) {
            if (this.clockwise != -1) {
                this.frictionCount++;
            } else {
                this.frictionCount = 1;
            }
            this.clockwise = 1;

        } else if (pushDirection == this.preDirection.getCounterClockWise()) {
            if (this.clockwise != 1) {
                this.frictionCount++;
            } else {
                this.frictionCount = 1;
            }
            this.clockwise = -1;

        } else if (pushDirection != this.preDirection) {
            this.frictionCount = 1;
            this.clockwise = 0;
        }
    }

    public void tick(ServerLevel serverLevel, BlockPos pos) {
        if (this.time > 0) {
            this.time--;
            if (this.time == 0 && serverLevel.getBlockState(pos).is(AddonBlocks.PRECISION_MAGNETIC_PIVOT)) {
                serverLevel.setBlockAndUpdate(
                    pos,
                    AddonBlocks.PRECISION_MAGNETIC_PIVOT.getDefaultState().setValue(PecisionMagneticPivotBlock.LIT, false)
                );
            }
        }
    }

    public boolean isWorking() {
        return isWorking(this.time);
    }

    public static boolean isWorking(int time) {
        return time > 0;
    }

    public static int getMaxTime() {
        return AnvilCraftPigsPlus.CONFIG.precisionMagneticPivotMaxTime;
    }
}
