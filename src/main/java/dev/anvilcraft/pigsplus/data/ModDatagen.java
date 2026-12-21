package dev.anvilcraft.pigsplus.data;

import dev.anvilcraft.lib.v2.integration.IntegrationHook;
import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.data.advancement.AddonAdvancementHandler;
import dev.anvilcraft.pigsplus.data.lang.LangHandler;
import dev.anvilcraft.pigsplus.data.provider.AddonParticleDescriptionProvider;
import dev.anvilcraft.pigsplus.data.recipe.RecipeHandler;
import dev.anvilcraft.pigsplus.data.tags.BlockTagLoader;
import dev.anvilcraft.pigsplus.data.tags.EnchantmentTagLoader;
import dev.anvilcraft.pigsplus.data.tags.ItemTagLoader;
import dev.anvilcraft.pigsplus.init.enchantment.AddonEnchantments;
import dev.anvilcraft.pigsplus.integration.curios.CuriosCompat;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import static dev.anvilcraft.pigsplus.AnvilCraftPigsPlus.REGISTRATE;

@EventBusSubscriber(modid = AnvilCraftPigsPlus.MOD_ID)
public class ModDatagen {
    /**
     * 初始化生成器
     */
    public static void init() {
        var genInit = REGISTRATE.getDataGenInitializer();
        genInit.add(Registries.ENCHANTMENT, AddonEnchantments::bootstrap);

        REGISTRATE.addDataGenerator(ProviderType.LANG, LangHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.RECIPE, RecipeHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.ADVANCEMENT, AddonAdvancementHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.BLOCK_TAGS, BlockTagLoader::init);
        REGISTRATE.addDataGenerator(ProviderType.ENCHANTMENT_TAGS, EnchantmentTagLoader::init);
        REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, ItemTagLoader::init);
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(AddonParticleDescriptionProvider::new);
        if (CuriosCompat.isLoaded()) {
            event.addProvider(ModCuriosProvider::new);
        }

        IntegrationHook.setEvent(event);
    }
}
