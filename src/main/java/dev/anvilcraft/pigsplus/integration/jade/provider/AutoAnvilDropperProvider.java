package dev.anvilcraft.pigsplus.integration.jade.provider;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.AutoAnvilDropperBlock;
import dev.anvilcraft.pigsplus.block.entity.AutoAnvilDropperBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum AutoAnvilDropperProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = AnvilCraftPigsPlus.of("auto_anvil_dropper");
    public static final String INTERVAL = "dropperInterval";
    public static final String CYCLE_START = "dropperCycleStart";
    public static final String DISABLED = "dropperDisabled";
    public static final String WAITING = "dropperWaiting";

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof AutoAnvilDropperBlockEntity dropper)) return;
        BlockState state = dropper.getBlockState();
        tag.putInt(INTERVAL, dropper.getInterval());
        tag.putLong(CYCLE_START, accessor.getLevel().getGameTime() - dropper.getTickCounter());
        tag.putBoolean(DISABLED, dropper.isDisabled(accessor.getLevel(), state));
        tag.putBoolean(WAITING, dropper.detectsContainer() && !state.getValue(AutoAnvilDropperBlock.HAS_CONTENT));
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
