package dev.anvilcraft.pigsplus.integration.jade.provider;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.entity.BeamHeatConverterBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum BeamHeatConverterProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = AnvilCraftPigsPlus.of("beam_heat_converter");

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof BeamHeatConverterBlockEntity entity) {
            tag.putInt("cycleIndex", entity.getCycleIndex());
            tag.putInt("laserLevel", entity.getLaserLevel());
            tag.putBoolean("working", entity.isWorking());
        }
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
