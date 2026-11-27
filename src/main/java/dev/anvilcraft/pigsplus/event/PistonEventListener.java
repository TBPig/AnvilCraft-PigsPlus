package dev.anvilcraft.pigsplus.event;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.entity.PecisionMagneticPivotBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.PistonEvent;

import java.util.List;

@EventBusSubscriber(modid = AnvilCraftPigsPlus.MOD_ID)
public class PistonEventListener {
    @SubscribeEvent
    public static void onPistonPre(PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) return;
        PistonStructureResolver resolver = event.getStructureHelper();
        if (resolver == null || !resolver.resolve()) return;

        PecisionMagneticPivotBlockEntity.onPistonMoveBlocks(
            level,
            List.copyOf(resolver.getToPush()),
            resolver.getPushDirection()
        );
    }
}
