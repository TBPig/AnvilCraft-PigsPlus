package dev.anvilcraft.pigsplus.init;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;

@EventBusSubscriber(modid = AnvilCraftPigsPlus.MOD_ID)
public class AddonInteractionMaps {
    public static final CauldronInteraction.Dispatcher VOID_ACID = new CauldronInteraction.Dispatcher();
    private static final Identifier VOID_ACID_ID = AnvilCraftPigsPlus.of("void_acid");

    @SubscribeEvent
    public static void registerDispatchers(RegisterCauldronInteractionEvent.Dispatcher event) {
        event.register(VOID_ACID_ID, VOID_ACID);
    }

    @SubscribeEvent
    public static void registerInteractions(RegisterCauldronInteractionEvent.Interaction event) {
        event.register(
            VOID_ACID_ID,
            Items.BUCKET,
            (state, level, pos, player, hand, stack) -> CauldronInteractions.fillBucket(
                state,
                level,
                pos,
                player,
                hand,
                stack,
                new ItemStack(AddonItems.VOID_ACID_BUCKET.get()),
                s -> AddonBlocks.VOID_ACID_CAULDRON.get().isFull(s),
                SoundEvents.BUCKET_FILL
            )
        );

        event.register(
            Identifier.withDefaultNamespace("empty"),
            AddonItems.VOID_ACID_BUCKET.get(),
            (state, level, pos, player, hand, stack) -> CauldronInteractions.emptyBucket(
                level,
                pos,
                player,
                hand,
                stack,
                AddonBlocks.VOID_ACID_CAULDRON.get().fullFilled(),
                SoundEvents.BUCKET_EMPTY
            )
        );
    }
}
