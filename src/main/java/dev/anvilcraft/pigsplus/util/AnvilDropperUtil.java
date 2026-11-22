package dev.anvilcraft.pigsplus.util;

import dev.dubhe.anvilcraft.api.fluid.IFluidHandlerHolder;
import dev.dubhe.anvilcraft.api.itemhandler.IItemHandlerHolder;
import dev.dubhe.anvilcraft.util.CauldronUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public final class AnvilDropperUtil {
    private AnvilDropperUtil() {
    }

    /**
     * Returns false only when the block is a container that currently holds neither an item nor any fluid.
     */
    public static boolean hasProcessableContent(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        boolean container = state.is(BlockTags.CAULDRONS);
        if (container && CauldronUtil.currentLevel(state) > 0) return true;
        if (!level.getEntitiesOfClass(ItemEntity.class, new AABB(pos)).isEmpty()) return true;

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof Container itemContainer) {
            container = true;
            if (!itemContainer.isEmpty()) return true;
        }
        if (blockEntity instanceof IItemHandlerHolder itemHandlerHolder) {
            container = true;
            if (hasItem(itemHandlerHolder.getItemHandler())) return true;
        }
        if (blockEntity instanceof IFluidHandlerHolder fluidHandlerHolder) {
            container = true;
            if (hasFluid(fluidHandlerHolder.getFluidHandler())) return true;
        }
        if (blockEntity instanceof IItemHandler itemHandler) {
            container = true;
            if (hasItem(itemHandler)) return true;
        }
        if (blockEntity instanceof IFluidHandler fluidHandler) {
            container = true;
            if (hasFluid(fluidHandler)) return true;
        }

        IItemHandler capabilityItemHandler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        if (capabilityItemHandler != null) {
            container = true;
            if (hasItem(capabilityItemHandler)) return true;
        }
        IFluidHandler capabilityFluidHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null);
        if (capabilityFluidHandler != null) {
            container = true;
            if (hasFluid(capabilityFluidHandler)) return true;
        }
        return !container;
    }

    private static boolean hasItem(IItemHandler itemHandler) {
        for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
            if (!itemHandler.getStackInSlot(slot).isEmpty()) return true;
        }
        return false;
    }

    private static boolean hasFluid(IFluidHandler fluidHandler) {
        for (int tank = 0; tank < fluidHandler.getTanks(); tank++) {
            if (!fluidHandler.getFluidInTank(tank).isEmpty()) return true;
        }
        return false;
    }
}
