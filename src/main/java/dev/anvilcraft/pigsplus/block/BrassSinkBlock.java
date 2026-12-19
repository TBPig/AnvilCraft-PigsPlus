package dev.anvilcraft.pigsplus.block;

import dev.dubhe.anvilcraft.api.fluid.FluidBottleInteraction;
import dev.dubhe.anvilcraft.api.hammer.IHammerRemovable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.transfer.InfiniteResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class BrassSinkBlock extends Block implements IHammerRemovable {
    public static final Lazy<InfiniteResourceHandler<FluidResource>> WATER =
        Lazy.of(() -> new InfiniteResourceHandler<>(FluidResource.of(Fluids.WATER)));

    public BrassSinkBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        if (FluidBottleInteraction.tryInteract(player, hand, WATER.get(), level, pos)) {
            return InteractionResult.SUCCESS;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            if (!FluidUtil.interactWithFluidHandler(player, hand, pos, WATER.get(), transaction)) return InteractionResult.PASS;
            transaction.commit();
            return InteractionResult.SUCCESS;
        }
    }
}
