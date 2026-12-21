package dev.anvilcraft.pigsplus.integration.jade.provider.client;

import dev.anvilcraft.pigsplus.integration.jade.provider.AutoAnvilDropperProvider;
import dev.dubhe.anvilcraft.util.FormattingUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;

public enum AutoAnvilDropperClientProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final String STATUS = "tooltip.anvilcraft_pigsplus.working_status";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        int interval = data.getIntOr(AutoAnvilDropperProvider.INTERVAL, 0);
        if (interval <= 0) return;

        float progress = 0;
        Component status;
        if (data.getBooleanOr(AutoAnvilDropperProvider.DISABLED, false)) {
            status = Component.translatable(STATUS + ".off").withStyle(ChatFormatting.RED);
        } else if (data.getBooleanOr(AutoAnvilDropperProvider.WAITING, false)) {
            status = Component.translatable(STATUS + ".waiting_for_materials").withStyle(ChatFormatting.YELLOW);
        } else {
            status = Component.translatable(STATUS + ".on").withStyle(ChatFormatting.GREEN);
            // 短冷却可能小于 Jade 的同步间隔，用周期起点计算两次同步之间的进度。
            long now = accessor.getLevel().getGameTime();
            long elapsed = Math.max(0L, now - data.getLongOr(AutoAnvilDropperProvider.CYCLE_START, now));
            progress = interval == 1 ? 1.0F : (float) (elapsed % interval) / interval;
        }

        String cooldown = FormattingUtil.toFormattedTime(interval, 5);
        tooltip.add(JadeUI.progress(new ProgressView(
            ProgressView.Part.of(progress, 0xFF1E90FF),
            Component.translatable("tooltip.anvilcraft_pigsplus.anvil_dropper.cooldown", cooldown).withColor(0xE0E0E0),
            JadeUI.progressStyle(),
            BoxStyle.nestedBox()
        )));
        tooltip.add(Component.translatable(STATUS, status));
    }

    @Override
    public Identifier getUid() {
        return AutoAnvilDropperProvider.UID;
    }
}
