package dev.anvilcraft.pigsplus.integration.jade.provider;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.AutoAnvilDropperBlock;
import dev.anvilcraft.pigsplus.block.entity.AutoAnvilDropperBlockEntity;
import dev.dubhe.anvilcraft.util.FormattingUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

public enum AutoAnvilDropperProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final String INTERVAL = "dropperInterval";
    private static final String CYCLE_START = "dropperCycleStart";
    private static final String DISABLED = "dropperDisabled";
    private static final String WAITING = "dropperWaiting";
    private static final String STATUS = "tooltip.anvilcraft_pigsplus.working_status";
    private static final int FOREGROUND = 0xFFE0E0E0;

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
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        int interval = data.getInt(INTERVAL);
        if (interval <= 0) return;

        float progress = 0;
        Component status;
        if (data.getBoolean(DISABLED)) {
            status = Component.translatable(STATUS + ".off").withStyle(ChatFormatting.RED);
        } else if (data.getBoolean(WAITING)) {
            status = Component.translatable(STATUS + ".waiting_for_materials").withStyle(ChatFormatting.YELLOW);
        } else {
            status = Component.translatable(STATUS + ".on").withStyle(ChatFormatting.GREEN);
            // Keep short cycles moving between Jade's server updates.
            long elapsed = Math.max(0L, accessor.getLevel().getGameTime() - data.getLong(CYCLE_START));
            progress = interval == 1 ? 1.0F : (float) (elapsed % interval) / interval;
        }

        IElementHelper helper = IElementHelper.get();
        BoxStyle.GradientBorder box = BoxStyle.GradientBorder.TRANSPARENT.clone();
        box.borderColor = new int[]{FOREGROUND, FOREGROUND, FOREGROUND, FOREGROUND};
        box.borderWidth = 1.0F;
        box.bgColor = 0xFF202020;
        String cooldown = FormattingUtil.toFormattedTime(interval, 5);
        tooltip.add(helper.progress(
            progress,
            Component.translatable("tooltip.anvilcraft_pigsplus.anvil_dropper.cooldown", cooldown),
            helper.progressStyle().color(0xFF1E90FF).textColor(FOREGROUND),
            box,
            true
        ));
        tooltip.add(Component.translatable(STATUS, status));
    }

    @Override
    public ResourceLocation getUid() {
        return AnvilCraftPigsPlus.of("auto_anvil_dropper");
    }
}
