package dev.anvilcraft.pigsplus.util;

import dev.dubhe.anvilcraft.init.block.ModFluids;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class FluidUtil {
    public static int fill(ResourceHandler<FluidResource> handler, TagKey<Fluid> tag, int amount, TransactionContext transaction) {
        for (int tank = 0; tank < handler.size(); tank++) {
            FluidResource fluid = handler.getResource(tank);
            if (!fluid.isEmpty() && fluid.is(tag)) {
                int accepted = handler.insert(fluid, amount, transaction);
                if (accepted > 0) return accepted;
            }
        }
        return handler.insert(FluidResource.of(ModFluids.EXP_FLUID), amount, transaction);
    }

    public static int drain(ResourceHandler<FluidResource> handler, TagKey<Fluid> tag, int amount, TransactionContext transaction) {
        for (int tank = 0; tank < handler.size(); tank++) {
            FluidResource fluid = handler.getResource(tank);
            if (!fluid.isEmpty() && fluid.is(tag)) {
                int accepted = handler.extract(fluid, amount, transaction);
                if (accepted > 0) return accepted;
            }
        }
        return 0;
    }
}
