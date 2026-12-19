package dev.anvilcraft.pigsplus.util;

import dev.dubhe.anvilcraft.api.fluid.IFluidResourceHandlerHolder;
import dev.dubhe.anvilcraft.api.itemhandler.IItemResourceHandlerHolder;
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
import net.neoforged.neoforge.transfer.ResourceHandler;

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
        if (blockEntity instanceof IItemResourceHandlerHolder itemHandlerHolder) {
            container = true;
            if (hasContent(itemHandlerHolder.getItemHandler())) return true;
        }
        if (blockEntity instanceof IFluidResourceHandlerHolder fluidHandlerHolder) {
            container = true;
            if (hasContent(fluidHandlerHolder.getFluidHandler())) return true;
        }
        if (blockEntity instanceof ResourceHandler<?> handler) {
            container = true;
            if (hasContent(handler)) return true;
        }

        var capabilityItemHandler = level.getCapability(Capabilities.Item.BLOCK, pos, null);
        if (capabilityItemHandler != null) {
            container = true;
            if (hasContent(capabilityItemHandler)) return true;
        }
        var capabilityFluidHandler = level.getCapability(Capabilities.Fluid.BLOCK, pos, null);
        if (capabilityFluidHandler != null) {
            container = true;
            if (hasContent(capabilityFluidHandler)) return true;
        }
        return !container;
    }

    private static boolean hasContent(ResourceHandler<?> handler) {
        for (int slot = 0; slot < handler.size(); slot++) {
            if (handler.getAmountAsLong(slot) > 0) return true;
        }
        return false;
    }
}
