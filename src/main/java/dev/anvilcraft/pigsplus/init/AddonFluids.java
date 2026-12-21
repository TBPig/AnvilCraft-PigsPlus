package dev.anvilcraft.pigsplus.init;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.fluid.VoidAcidFluid;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, AnvilCraftPigsPlus.MOD_ID);

    public static final DeferredHolder<Fluid, VoidAcidFluid> VOID_ACID = FLUIDS.register(
        "void_acid",
        () -> new VoidAcidFluid(Fluid.Properties.of()
            .descriptionId("block.anvilcraft_pigsplus.void_acid")
            .bucketItem(AddonItems.VOID_ACID_BUCKET.key())
            .drag(0.8F)
            .fallDistanceMultiplier(0.0F)
            .explosionResistance(100.0F)
            .randomTicking()
            .soundEvent(SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY),
            AddonBlocks.VOID_ACID
        )
    );

    public static void register(IEventBus eventBus) {
        FLUIDS.addAlias(AnvilCraftPigsPlus.of("flowing_void_acid"), VOID_ACID.getId());
        FLUIDS.register(eventBus);
    }
}
