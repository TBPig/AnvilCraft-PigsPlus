package dev.anvilcraft.pigsplus.integration.jade.provider.client;

import dev.anvilcraft.pigsplus.block.entity.PecisionMagneticPivotBlockEntity;
import dev.anvilcraft.pigsplus.integration.jade.provider.PecisionMagneticPivotProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum PecisionMagneticPivotClientProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag serverData = accessor.getServerData();

        int time = serverData.getIntOr("time", 0);
        tooltip.add(Component.translatable(
            "tooltip.anvilcraft_pigsplus.working_status",
            Component.translatable(PecisionMagneticPivotBlockEntity.isWorking(time)
                ? "tooltip.anvilcraft_pigsplus.working_status.working"
                : "tooltip.anvilcraft_pigsplus.working_status.idle")
        ));

        tooltip.add(Component.translatable(
            "tooltip.anvilcraft_pigsplus.precision_magnetic_pivot.friction_count",
            serverData.getIntOr("frictionCount", 0)
        ));

        int clockwise = serverData.getIntOr("clockwise", 0);
        String clockKey;
        if (clockwise == 1) {
            clockKey = "tooltip.anvilcraft_pigsplus.precision_magnetic_pivot.clockwise.clockwise";
        } else if (clockwise == -1) {
            clockKey = "tooltip.anvilcraft_pigsplus.precision_magnetic_pivot.clockwise.counter_clockwise";
        } else {
            clockKey = "tooltip.anvilcraft_pigsplus.precision_magnetic_pivot.clockwise.none";
        }
        tooltip.add(Component.translatable(
            "tooltip.anvilcraft_pigsplus.precision_magnetic_pivot.clockwise",
            Component.translatable(clockKey)
        ));

        if (serverData.contains("preDirection")) {
            tooltip.add(Component.translatable(
                "tooltip.anvilcraft_pigsplus.precision_magnetic_pivot.pre_direction",
                serverData.getStringOr("preDirection", "")
            ));
        } else {
            tooltip.add(Component.translatable(
                "tooltip.anvilcraft_pigsplus.precision_magnetic_pivot.pre_direction",
                Component.translatable("tooltip.anvilcraft_pigsplus.precision_magnetic_pivot.pre_direction.none")
            ));
        }
    }

    @Override
    public Identifier getUid() {
        return PecisionMagneticPivotProvider.UID;
    }
}
