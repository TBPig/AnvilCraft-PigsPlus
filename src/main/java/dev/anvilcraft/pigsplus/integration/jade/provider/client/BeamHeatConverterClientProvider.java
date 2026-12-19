package dev.anvilcraft.pigsplus.integration.jade.provider.client;

import dev.anvilcraft.pigsplus.integration.jade.provider.BeamHeatConverterProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum BeamHeatConverterClientProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag serverData = accessor.getServerData();
        int cycleIndex = serverData.getIntOr("cycleIndex", 0);
        if (cycleIndex <= 0) {
            return;
        }
        tooltip.add(Component.translatable(
            "tooltip.anvilcraft_pigsplus.beam_heat_converter.cycle",
            cycleIndex
        ));
        tooltip.add(Component.translatable(
            "tooltip.anvilcraft_pigsplus.beam_heat_converter.laser",
            serverData.getIntOr("laserLevel", 0)
        ));
        tooltip.add(Component.translatable(
            "tooltip.anvilcraft_pigsplus.working_status",
            Component.translatable(serverData.getBooleanOr("working", false)
                ? "tooltip.anvilcraft_pigsplus.working_status.working"
                : "tooltip.anvilcraft_pigsplus.working_status.idle")
        ));
    }

    @Override
    public Identifier getUid() {
        return BeamHeatConverterProvider.UID;
    }
}
