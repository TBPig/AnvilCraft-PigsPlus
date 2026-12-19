package dev.anvilcraft.pigsplus.integration.jade.provider.client;

import dev.anvilcraft.pigsplus.integration.jade.provider.WirelessTransmitterJadeProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum WirelessTransmitterClientProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag serverData = accessor.getServerData();
        if (serverData.contains("targetPos")) {
            BlockPos target = BlockPos.of(serverData.getLongOr("targetPos", 0));
            tooltip.add(Component.translatable(
                "tooltip.anvilcraft_pigsplus.wireless_transmitter.target",
                target.toShortString()
            ));
        }
    }

    @Override
    public Identifier getUid() {
        return WirelessTransmitterJadeProvider.UID;
    }
}
