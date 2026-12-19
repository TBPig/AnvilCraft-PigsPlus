package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.AutoRoyalGrindstoneBlock;
import dev.dubhe.anvilcraft.api.itemhandler.ItemHandlerUtil;
import dev.dubhe.anvilcraft.api.power.IPowerConsumer;
import dev.dubhe.anvilcraft.api.power.PowerGrid;
import dev.dubhe.anvilcraft.block.entity.BaseMachineBlockEntity;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

@Getter
public abstract class AutoMachineBlockEntity extends BaseMachineBlockEntity implements IPowerConsumer {
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    @Getter
    private final int inputPower = 16;
    @Setter
    @Getter
    @Nullable
    private PowerGrid grid;
    protected boolean poweredBefore = false;
    protected int cooldown = 0;
    @Getter
    private final int id;
    protected final ItemStacksResourceHandler itemHandler;

    protected AutoMachineBlockEntity(BlockEntityType<? extends BlockEntity> type, BlockPos pos, BlockState state, int inventorySize) {
        super(type, pos, state);
        this.id = COUNTER.incrementAndGet();
        this.itemHandler = this.createItemHandler(inventorySize);
    }

    protected abstract ItemStacksResourceHandler createItemHandler(int size);

    public void tick(Level level, BlockPos pos) {
        this.flushState(level, pos);
        BlockState state = level.getBlockState(pos);
        level.updateNeighbourForOutputSignal(pos, state.getBlock());
        boolean powered = state.getValue(BlockStateProperties.POWERED);
        // 红石信号上升沿且冷却完毕，尝试进行自动加工
        this.cooldown = Math.max(0, this.cooldown - 1);
        if (powered && !this.poweredBefore && !level.isClientSide() && this.cooldown == 0) {
            if (this.work(level)) this.cooldown = AnvilCraftPigsPlus.CONFIG.autoMachineCooldown;
        }
        this.poweredBefore = powered;
    }

    protected abstract boolean work(Level level);

    protected boolean exportItem(ItemStack result) {
        return this.exportItem(result, List.of());
    }

    protected boolean exportItem(ItemStack result, List<ItemStack> byproducts) {
        Direction direction = this.getDirection();
        Level level = Objects.requireNonNull(this.getLevel());
        ResourceHandler<ItemResource> handler = level.getCapability(
            Capabilities.Item.BLOCK,
            this.getBlockPos().relative(direction),
            direction.getOpposite()
        );
        if (handler != null) {
            // 尝试向容器插入物品
            ItemStack remained = ItemHandlerUtil.insertItem(handler, result, true);
            if (!remained.isEmpty()) return false;

            ItemHandlerUtil.insertItem(handler, result, false);
            for (ItemStack byproduct : byproducts) {
                remained = ItemHandlerUtil.insertItem(handler, byproduct, true);
                if (remained.isEmpty()) {
                    ItemHandlerUtil.insertItem(handler, byproduct, false);
                } else {
                    // 强制向世界喷出物品
                    this.spawnItemEntity(byproduct);
                }
            }
        } else {
            // 尝试向世界喷出物品
            Vec3 center = this.getBlockPos().relative(direction).getCenter();
            AABB aabb = new AABB(center.add(-0.125, -0.125, -0.125), center.add(0.125, 0.125, 0.125));
            if (!level.noCollision(aabb)) return false;

            this.spawnItemEntity(result);
            for (ItemStack byproduct : byproducts) {
                this.spawnItemEntity(byproduct);
            }
        }
        return true;
    }

    protected void spawnItemEntity(ItemStack stack) {
        if (stack.isEmpty()) return;
        Vec3 center = this.getBlockPos().relative(this.getDirection()).getCenter();
        Vector3f step = this.getDirection().step();
        Level level = this.getLevel();
        if (level == null) return;
        ItemEntity itemEntity =
            new ItemEntity(level, center.x, center.y, center.z, stack, 0.25 * step.x, 0.25 * step.y, 0.25 * step.z);
        itemEntity.setDefaultPickUpDelay();
        level.addFreshEntity(itemEntity);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveWithoutMetadata(provider);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.itemHandler.serialize(output.child("Inventory"));
        output.putBoolean("PoweredBefore", this.poweredBefore);
        output.putInt("Cooldown", this.cooldown);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.itemHandler.deserialize(input.childOrEmpty("Inventory"));
        this.poweredBefore = input.getBooleanOr("PoweredBefore", false);
        this.cooldown = input.getIntOr("Cooldown", 0);
    }

    public int getRedstoneSignal() {
        int strength = 0;
        for (int index = 0; index < this.itemHandler.size(); index++) {
            if (!this.itemHandler.getResource(index).isEmpty()) {
                strength++;
            }
        }
        return Mth.clamp(strength, 0, 15);
    }

    @Override
    public BlockPos getPos() {
        return this.getBlockPos();
    }

    @Override
    public @Nullable Level getCurrentLevel() {
        return this.getLevel();
    }


    @Override
    public Direction getDirection() {
        if (this.level == null) return Direction.UP;
        BlockState state = this.level.getBlockState(this.getBlockPos());
        if (!state.is(this.getBlock())) return Direction.UP;
        return state.getValue(AutoRoyalGrindstoneBlock.FACING);
    }

    @Override
    public void setDirection(Direction direction) {
        BlockPos pos = this.getBlockPos();
        Level level = this.getLevel();
        if (null == level) return;
        BlockState state = level.getBlockState(pos);
        if (!state.is(this.getBlock())) return;
        level.setBlockAndUpdate(pos, state.setValue(AutoRoyalGrindstoneBlock.FACING, direction));
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null) {
            ItemHandlerUtil.dropAllToPos(this.itemHandler, this.level, this.getPos().getCenter());
        }
    }

    public abstract Block getBlock();
}
