package dev.anvilcraft.pigsplus.event;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class LegacyAnvilDropperMigration {
    public static final ResourceLocation LEGACY_ID = AnvilCraftPigsPlus.of("sensing_anvil_dropper");

    private LegacyAnvilDropperMigration() {
    }

    public static void registerAliases(RegisterEvent event) {
        var key = event.getRegistryKey();
        if (key == Registries.BLOCK || key == Registries.ITEM || key == Registries.BLOCK_ENTITY_TYPE) {
            event.getRegistry().addAlias(LEGACY_ID, AnvilCraftPigsPlus.of("auto_anvil_dropper"));
        }
    }
}
