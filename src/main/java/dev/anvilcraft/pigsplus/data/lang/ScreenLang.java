package dev.anvilcraft.pigsplus.data.lang;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;

public class ScreenLang {
    public static void init(RegistrumLangProvider provider) {
        provider.add("screen.anvilcraft_pigsplus.auto_anvil_dropper.interval", "Drop interval");
        provider.add("screen.anvilcraft_pigsplus.auto_anvil_dropper.detection", "Check container");
        provider.add("screen.anvilcraft_pigsplus.auto_anvil_dropper.off", "Ignore the container below");
        provider.add("screen.anvilcraft_pigsplus.auto_anvil_dropper.on", "Pause when the container below is empty");
        provider.add("screen.anvilcraft_pigsplus.block_breaker_staff.protect_containers", "Protect containers");
        provider.add("screen.anvilcraft_pigsplus.block_breaker_staff.break_containers", "Break containers");
        provider.add("screen.anvilcraft_pigsplus.grid_adapter.input", "Input: AnvilCraft Power -> FE");
        provider.add("screen.anvilcraft_pigsplus.grid_adapter.output", "Output: FE -> AnvilCraft Power");
        provider.add("screen.anvilcraft_pigsplus.grid_adapter.title", "Grid Adapter");
        provider.add("screen.anvilcraft_pigsplus.grid_adapter.max", "MAX");
        provider.add("screen.anvilcraft_pigsplus.grid_adapter.value", "Conversion (kW): %s / %s");
        provider.add("screen.anvilcraft_pigsplus.portable_wireless_charger.title", "Portable Wireless Charger");
        provider.add("screen.anvilcraft_pigsplus.portable_wireless_charger.value", "Conversion (kW): %s / %s");
        provider.add("screen.anvilcraft_pigsplus.portable_silencer.title", "Portable Silencer");
        provider.add("screen.anvilcraft_pigsplus.portable_silencer.search", "Search");
        provider.add("screen.anvilcraft_pigsplus.portable_silencer.refresh", "Refresh Order");
        provider.add("screen.anvilcraft_pigsplus.adjustable_power_converter.value", "Conversion (kW): %s / %s");
        provider.add("screen.anvilcraft_pigsplus.experience_interface.value", "Experience target: %s / %s");
        provider.add("screen.anvilcraft.cfa.megastructure.planetary_reformer", "Planetary Reformer");
        provider.add("screen.anvilcraft.cfa.megastructure.star_reformer", "Star Reformer");
        provider.add("screen.anvilcraft.cfa.megastructure.planetary_reformer.usage", "Consume resources to reform the celestial body.");
        provider.add("screen.anvilcraft.cfa.megastructure.star_reformer.usage", "Consume resources to reform the celestial body.");
        provider.add("screen.anvilcraft.cfa.class.special.fulgora", "Fulgora");
    }
}
