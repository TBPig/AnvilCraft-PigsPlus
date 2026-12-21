package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.WirelessTransmitterBlock;
import dev.anvilcraft.pigsplus.block.handler.WirelessTransmitterHandler;
import dev.anvilcraft.pigsplus.config.AddonServerConfig;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.api.itemhandler.ItemHandlerUtil;
import dev.dubhe.anvilcraft.api.power.IPowerConsumer;
import dev.dubhe.anvilcraft.api.power.PowerGrid;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

public class WirelessTransmitterBlockEntity extends BlockEntity implements IPowerConsumer {
    public static final int TARGET_VALID = 0;
    public static final int TARGET_TOO_FAR = 1;
    public static final int TARGET_NOT_LOADED = 2;
    public static final int TARGET_IS_AIR = 3;
    public static final int TARGET_IS_SELF = 4;
    public static final int TARGET_INVALID = 5;

    private static final int PARTICLE_COOLDOWN = 8;
    private static final int MAX_PARTICLES = 16;
    private static final float PARTICLE_OFFSET = 0.25F;
    @Nullable
    private PowerGrid grid;
    @Nullable
    private BlockPos targetPos;
    private int transferCooldown = 0;
    private int particleCooldown = 0;
    private boolean particleRequested = false;
    @Getter
    private final ResourceHandler<ItemResource> itemHandler;
    @Getter
    private final ResourceHandler<FluidResource> fluidHandler;

    public WirelessTransmitterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        this.itemHandler = new WirelessTransmitterHandler<>(this, Capabilities.Item.BLOCK, ItemResource.EMPTY);
        this.fluidHandler = new WirelessTransmitterHandler<>(this, Capabilities.Fluid.BLOCK, FluidResource.EMPTY);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.targetPos = input.getLong("TargetPos").map(BlockPos::of).orElse(null);
        this.transferCooldown = input.getIntOr("TransferCooldown", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        if (this.targetPos != null) {
            tag.putLong("TargetPos", this.targetPos.asLong());
        }
        tag.putInt("TransferCooldown", this.transferCooldown);
    }

    public int setTargetPos(BlockPos pos) {
        if (this.level == null) return TARGET_INVALID;
        if (pos.equals(this.getBlockPos())) return TARGET_IS_SELF;
        if (Vec3.atCenterOf(this.getBlockPos()).distanceTo(Vec3.atCenterOf(pos)) > this.getConfig().maxDistance) {
            return TARGET_TOO_FAR;
        }
        if (!this.level.isLoaded(pos)) return TARGET_NOT_LOADED;
        if (this.level.getBlockState(pos).isAir()) return TARGET_IS_AIR;
        this.targetPos = pos.immutable();
        this.setChanged();
        return TARGET_VALID;
    }

    @Nullable
    public BlockPos getTargetPos() {
        return this.targetPos;
    }

    public boolean isBaseSide(@Nullable Direction side) {
        if (side == null) return false;
        BlockState state = this.getBlockState();
        if (!(state.getBlock() instanceof WirelessTransmitterBlock)) return false;
        return side == state.getValue(WirelessTransmitterBlock.FACING).getOpposite();
    }

    public void requestParticles() {
        this.particleRequested = true;
    }

    private void tickParticles(ServerLevel level) {
        if (this.particleCooldown > 0) {
            this.particleCooldown--;
            return;
        }
        if (!this.particleRequested) return;
        this.particleRequested = false;

        BlockPos target = this.targetPos;
        if (target == null) return;
        Vec3 start = Vec3.atCenterOf(this.getBlockPos());
        Vec3 end = Vec3.atCenterOf(target);
        double distance = start.distanceTo(end);
        if (distance <= 0) return;

        int particleCount = Math.min(Mth.ceil(distance), MAX_PARTICLES);
        for (int i = 0; i < particleCount; i++) {
            Vec3 pos = start.lerp(end, level.getRandom().nextDouble()).offsetRandom(level.getRandom(), PARTICLE_OFFSET);
            level.sendParticles(ParticleTypes.PORTAL, pos.x(), pos.y(), pos.z(), 1, 0, 0, 0, 0);
        }
        this.particleCooldown = PARTICLE_COOLDOWN;
    }

    public void tick(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        this.flushState(level, pos);
        this.tickParticles(serverLevel);
        if (this.transferCooldown > 0) {
            this.transferCooldown--;
            this.setChanged();
            return;
        }
        if (this.targetPos == null) return;

        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof WirelessTransmitterBlock)) return;
        if (state.getValue(WirelessTransmitterBlock.OVERLOAD)) return;
        if (!level.isLoaded(this.targetPos)) return;

        BlockPos sourcePos = pos.relative(state.getValue(WirelessTransmitterBlock.FACING).getOpposite());
        if (this.targetPos.equals(sourcePos)) return;
        boolean itemsTransferred = this.transferItems(level, sourcePos, this.targetPos);
        boolean fluidTransferred = this.transferFluid(level, sourcePos, this.targetPos);
        if (itemsTransferred || fluidTransferred) {
            this.particleRequested = true;
            this.transferCooldown = AnvilCraft.CONFIG.machines.chuteMaxCooldown;
            this.setChanged();
        }
    }

    private boolean transferItems(Level level, BlockPos sourcePos, BlockPos targetPos) {
        ResourceHandler<ItemResource> source = level.getCapability(Capabilities.Item.BLOCK, sourcePos, this.getFacing());
        ResourceHandler<ItemResource> target = level.getCapability(Capabilities.Item.BLOCK, targetPos, null);
        if (source == null || target == null) return false;
        return ItemHandlerUtil.exportToTarget(source, this.getConfig().itemTransferAmount, (_, _) -> true, target);
    }

    private boolean transferFluid(Level level, BlockPos sourcePos, BlockPos targetPos) {
        ResourceHandler<FluidResource> source = level.getCapability(Capabilities.Fluid.BLOCK, sourcePos, this.getFacing());
        ResourceHandler<FluidResource> target = level.getCapability(Capabilities.Fluid.BLOCK, targetPos, null);
        return ResourceHandlerUtil.moveFirst(source, target, _ -> true, this.getConfig().fluidTransferAmount, null) != null;
    }

    private Direction getFacing() {
        if (this.level == null) return Direction.NORTH;
        BlockState state = this.level.getBlockState(this.getBlockPos());
        if (!(state.getBlock() instanceof WirelessTransmitterBlock)) return Direction.NORTH;
        return state.getValue(WirelessTransmitterBlock.FACING);
    }

    private AddonServerConfig.WirelessTransmitter getConfig() {
        return AnvilCraftPigsPlus.CONFIG.wirelessTransmitter;
    }

    @Override
    public int getInputPower() {
        return this.getConfig().power;
    }

    @Override
    public @Nullable Level getCurrentLevel() {
        return this.level;
    }

    @Override
    public BlockPos getPos() {
        return this.getBlockPos();
    }

    @Override
    public void setGrid(@Nullable PowerGrid grid) {
        this.grid = grid;
    }

    @Override
    public @Nullable PowerGrid getGrid() {
        return this.grid;
    }
}
