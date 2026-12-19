package dev.anvilcraft.pigsplus.data.tags;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumTagsProvider;
import dev.anvilcraft.pigsplus.init.AddonItems;
import dev.anvilcraft.pigsplus.integration.curios.CuriosItemTags;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public class ItemTagLoader {
    public static void init(RegistrumTagsProvider<Item> provider) {
        Identifier silencer = AddonItems.PORTABLE_SILENCER.getId();
        provider.rawBuilder(CuriosItemTags.CHARM)
            .addElement(AddonItems.PORTABLE_WIRELESS_CHARGER.getId())
            .addElement(silencer);
        provider.rawBuilder(CuriosItemTags.BRACELET).addElement(silencer);
        provider.rawBuilder(CuriosItemTags.HANDS).addElement(silencer);
        provider.rawBuilder(CuriosItemTags.RING).addElement(silencer);
    }
}
