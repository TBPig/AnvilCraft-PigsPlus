package dev.anvilcraft.pigsplus.data.lang;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class ItemLang {
    public static void init(RegistrumLangProvider provider) {
        provider.add("tooltip.anvilcraft_pigsplus.auto_machine", "Performs one operation on a redstone signal, consumes 16 kW");
        provider.add(
            "tooltip.anvilcraft_pigsplus.anvil_dropper.interval",
            "Strikes the block below every %s gt by default"
        );
        provider.add(
            "tooltip.anvilcraft_pigsplus.anvil_dropper.powered",
            "Stops while receiving a redstone signal"
        );
        provider.add(
            "tooltip.anvilcraft_pigsplus.anvil_dropper.detection",
            "Can pause when the container below is empty"
        );
        provider.add(
            "tooltip.anvilcraft_pigsplus.anvil_dropper.air_gap",
            "Leave at most one air block between the dropper and its target"
        );
        provider.add(
            "tooltip.anvilcraft_pigsplus.logic_alloy",
            "A next-generation alloy refined through 325 tests. Its structure naturally forms computational units, "
                + "offering high melting point, low resistance, and excellent biocompatibility."
        );
        provider.add("tooltip.anvilcraft_pigsplus.adjustable_power_converter", "Adjustable bidirectional conversion, 1 kW ⇔ %d FE/t");
        provider.add("tooltip.anvilcraft_pigsplus.wireless_transmitter", "Transmits items or fluids wirelessly, consumes %d kW");
        provider.add(
            "tooltip.anvilcraft_pigsplus.block_breaker_staff",
            "Left-click a block to break it and collect its drops. Hold %s to open the container mode wheel."
        );
        provider.add("tooltip.anvilcraft_pigsplus.block_breaker_staff.mode", "Container protection: %s");
        provider.add("tooltip.anvilcraft_pigsplus.block_breaker_staff.protecting", "Enabled");
        provider.add("tooltip.anvilcraft_pigsplus.block_breaker_staff.not_protecting", "Disabled");
        provider.add("tooltip.anvilcraft_pigsplus.menger_sponge_staff", "Remove a large amount of liquid");
        provider.add("tooltip.anvilcraft_pigsplus.portable_wireless_charger", "When backpack, it consumes %d kW and generates %d FE/t");
        provider.add("tooltip.anvilcraft_pigsplus.portable_wireless_charger.configure", "Right-click to configure conversion");
        provider.add(
            "tooltip.anvilcraft_pigsplus.portable_silencer",
            "While carried in the inventory or a Curios slot, mutes the selected sounds for the holder"
        );
        provider.add("tooltip.anvilcraft_pigsplus.portable_silencer.configure", "Right-click to choose muted sounds");
        provider.add("tooltip.anvilcraft_pigsplus.grid_adapter.mode", "Mode: %s");
        provider.add(
            "tooltip.anvilcraft_pigsplus.grid_adapter.use",
            "Right-click to configure. Shift + right-click an FE block to toggle it. Hold %s to open the mode wheel."
        );
        provider.add("tooltip.anvilcraft_pigsplus.grid_adapter.power", "Conversion: %s kW / max %s");
        provider.add("tooltip.anvilcraft_pigsplus.grid_adapter.configure", "Right-click to configure conversion");
        provider.add(
            "tooltip.anvilcraft_pigsplus.enchanted_generator.moved",
            "This block has been moved to Anvilcraft: Extra Power. Please stop using it."
        );
        provider.add("tooltip.anvilcraft_pigsplus.wireless_transmitter.pos_set", "Will transmit to %s");
        provider.add(
            "tooltip.anvilcraft_pigsplus.wireless_transmitter.use",
            "Right-click a block to bind a target, then place it against an item or fluid container"
        );
    }
}
