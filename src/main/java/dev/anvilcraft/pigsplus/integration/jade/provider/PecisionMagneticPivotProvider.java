package dev.anvilcraft.pigsplus.integration.jade.provider;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.entity.PecisionMagneticPivotBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum PecisionMagneticPivotProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = AnvilCraftPigsPlus.of("precision_magnetic_pivot");

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof PecisionMagneticPivotBlockEntity entity) {
            tag.putInt("time", entity.getTime());
            tag.putInt("frictionCount", entity.getFrictionCount());
            tag.putInt("clockwise", entity.getClockwise());
            if (entity.getPreDirection() != null) {
                tag.putString("preDirection", entity.getPreDirection().getName());
            }
        }
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
