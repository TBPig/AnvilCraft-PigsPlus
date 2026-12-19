package dev.anvilcraft.pigsplus.block.handler;

import dev.anvilcraft.pigsplus.block.entity.WirelessTransmitterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.VoidingResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * 底座只接受输入，直接转发到目标，不占用主动传输的电力和冷却。
 */
public final class WirelessTransmitterHandler<T extends Resource> extends VoidingResourceHandler<T> {
    private final WirelessTransmitterBlockEntity transmitter;
    private final BlockCapability<ResourceHandler<T>, @Nullable Direction> capability;
    private final RootCommitJournal particles;

    public WirelessTransmitterHandler(
        WirelessTransmitterBlockEntity transmitter,
        BlockCapability<ResourceHandler<T>, @Nullable Direction> capability,
        T empty
    ) {
        super(empty);
        this.transmitter = transmitter;
        this.capability = capability;
        this.particles = new RootCommitJournal(transmitter::requestParticles);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, this.size());
        Level level = this.transmitter.getLevel();
        BlockPos pos = this.transmitter.getTargetPos();
        if (level == null || pos == null || !level.isLoaded(pos)) return 0;
        ResourceHandler<T> target = level.getCapability(this.capability, pos, null);
        if (target == null || target == this) return 0;
        int inserted = target.insert(resource, amount, transaction);
        if (inserted > 0) this.particles.updateSnapshots(transaction);
        return inserted;
    }
}
