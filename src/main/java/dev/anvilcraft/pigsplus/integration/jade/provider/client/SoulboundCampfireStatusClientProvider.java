package dev.anvilcraft.pigsplus.integration.jade.provider.client;

import dev.anvilcraft.pigsplus.integration.jade.provider.SoulboundCampfireStatusProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum SoulboundCampfireStatusClientProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        tooltip.add(Component.translatable(
            "tooltip.anvilcraft_pigsplus.working_status",
            Component.translatable(accessor.getServerData().getBooleanOr("working", false)
                ? "tooltip.anvilcraft_pigsplus.working_status.working"
                : "tooltip.anvilcraft_pigsplus.working_status.idle")
        ));
    }

    @Override
    public Identifier getUid() {
        return SoulboundCampfireStatusProvider.UID;
    }
}
