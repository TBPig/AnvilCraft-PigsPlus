package dev.anvilcraft.pigsplus.event;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class LegacyAnvilDropperMigration {
    public static final Identifier LEGACY_ID = AnvilCraftPigsPlus.of("sensing_anvil_dropper");

    private LegacyAnvilDropperMigration() {
    }

    // 首次加载即迁移。各版本发布后至少保留 6 个月，移除前需考虑未加载区块和离线玩家。
    public static void registerAliases(RegisterEvent event) {
        var key = event.getRegistryKey();
        if (key == Registries.BLOCK || key == Registries.ITEM || key == Registries.BLOCK_ENTITY_TYPE) {
            event.getRegistry().addAlias(LEGACY_ID, AnvilCraftPigsPlus.of("auto_anvil_dropper"));
        }
    }
}
