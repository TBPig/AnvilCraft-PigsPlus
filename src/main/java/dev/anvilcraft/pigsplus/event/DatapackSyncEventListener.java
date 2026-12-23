package dev.anvilcraft.pigsplus.event;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.init.AddonRecipeTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

@EventBusSubscriber(modid = AnvilCraftPigsPlus.MOD_ID)
public class DatapackSyncEventListener {
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(
            AddonRecipeTypes.PRECISION_ELECTROMAGNETIC_PROCESSING_TYPE.get(),
            AddonRecipeTypes.CELESTIAL_REFORMER_TYPE.get(),
            AddonRecipeTypes.SOUL_VINE_GROWTH_TYPE.get(),
            AddonRecipeTypes.BEAM_CASTING_TYPE.get()
        );
    }
}
