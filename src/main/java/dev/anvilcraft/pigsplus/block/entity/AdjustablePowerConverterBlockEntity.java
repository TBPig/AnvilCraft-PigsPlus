package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.inventory.AdjustablePowerConverterMenu;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.api.power.IPowerConsumer;
import dev.dubhe.anvilcraft.api.power.IPowerProducer;
import dev.dubhe.anvilcraft.api.power.PowerComponentInfo;
import dev.dubhe.anvilcraft.api.power.PowerComponentType;
import dev.dubhe.anvilcraft.api.power.PowerGrid;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

@Getter
public class AdjustablePowerConverterBlockEntity extends BlockEntity
    implements IPowerConsumer, IPowerProducer, MenuProvider {
    private @Nullable PowerGrid grid;
    private int powerTarget = 16;
    private boolean working;
    private int time = 0;

    public final SimpleEnergyHandler feEnergy = new SimpleEnergyHandler(128000000);

    public AdjustablePowerConverterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.feEnergy.serialize(output.child("feEnergy"));
        output.putInt("powerTarget", this.powerTarget);
        output.putBoolean("working", this.working);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.feEnergy.deserialize(input.childOrEmpty("feEnergy"));
        int limit = getMaxPowerTarget();
        this.powerTarget = Math.clamp(input.getIntOr("powerTarget", 16), -limit, limit);
        this.working = input.getBooleanOr("working", false);
    }

    @Override
    public @Nullable Level getCurrentLevel() {
        return this.getLevel();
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

    @Override
    public int getOutputPower() {
        return this.working ? Math.max(this.powerTarget, 0) : 0;
    }

    @Override
    public int getInputPower() {
        return Math.max(-this.powerTarget, 0);
    }

    @Override
    public PowerComponentType getComponentType() {
        return this.powerTarget >= 0 ? PowerComponentType.PRODUCER : PowerComponentType.CONSUMER;
    }

    @Override
    public PowerComponentInfo toPowerComponentInfo() {
        return IPowerConsumer.super.toPowerComponentInfo();
    }

    @Override
    public int getRange() {
        return 2;
    }

    @Override
    public void gridTick() {
        if (this.powerTarget < 0) {
            this.working = this.grid != null && this.grid.isWorking();
        }
    }

    public void clientTick() {
        this.time++;
    }

    public void tick(Level level, BlockPos pos) {
        this.flushState(level, pos);
        if (level.isClientSide()) return;

        int amount = (int) Math.min(Integer.MAX_VALUE,
            Math.abs((long) this.powerTarget) * AnvilCraft.CONFIG.machines.powerConverter.efficiency);
        if (this.powerTarget >= 0) {
            boolean wasWorking = this.working;
            try (Transaction transaction = Transaction.openRoot()) {
                this.working = this.feEnergy.extract(amount, transaction) == amount;
                if (this.working) transaction.commit();
            }
            if (wasWorking != this.working && this.grid != null) this.grid.markChanged();
        } else {
            if (this.working && this.grid != null && this.grid.isWorking()) {
                try (Transaction transaction = Transaction.openRoot()) {
                    this.feEnergy.insert(amount, transaction);
                    transaction.commit();
                }
            }
            this.outputFE(level);
        }
        this.setChanged();
    }

    private void outputFE(Level level) {
        for (Direction direction : Direction.values()) {
            if (this.feEnergy.getAmountAsInt() <= 0) break;
            BlockPos adjacentPos = this.getBlockPos().relative(direction);
            BlockEntity adjacentBlockEntity = level.getBlockEntity(adjacentPos);
            if (adjacentBlockEntity == null) continue;

            EnergyHandler energyHandler = level.getCapability(Capabilities.Energy.BLOCK, adjacentPos, direction.getOpposite());
            if (energyHandler == null) continue;

            try (Transaction transaction = Transaction.openRoot()) {
                int accepted = energyHandler.insert(this.feEnergy.getAmountAsInt(), transaction);
                if (this.feEnergy.extract(accepted, transaction) == accepted) transaction.commit();
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return AddonBlocks.ADJUSTABLE_POWER_CONVERTER.get().getName();
    }

    public void setTarget(int powerTarget) {
        int limit = getMaxPowerTarget();
        this.powerTarget = Math.clamp(powerTarget, -limit, limit);
        this.working = false;
        if (this.grid != null) this.grid.markChanged();
        this.setChanged();
    }

    public static int getMaxPowerTarget() {
        return Math.max(1, AnvilCraftPigsPlus.CONFIG.adjustablePowerConverterMaxPowerConversion);
    }

    public EnergyHandler getEnergyStorage() {
        return this.feEnergy;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        if (player.isSpectator()) return null;
        return new AdjustablePowerConverterMenu(i, this::setTarget);
    }
}
