package dev.anvilcraft.pigsplus.data.tags;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumTagsProvider;
import dev.anvilcraft.pigsplus.init.enchantment.AddonEnchantments;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;

public class EnchantmentTagLoader {
    public static void init(RegistrumTagsProvider<Enchantment> provider) {
        provider.rawBuilder(EnchantmentTags.IN_ENCHANTING_TABLE)
            .addOptionalElement(AddonEnchantments.ENDURANCE.identifier());

        provider.rawBuilder(EnchantmentTags.NON_TREASURE)
            .addOptionalElement(AddonEnchantments.ENDURANCE.identifier());

        provider.rawBuilder(EnchantmentTags.ON_RANDOM_LOOT)
            .addOptionalElement(AddonEnchantments.ENDURANCE.identifier());
    }
}
