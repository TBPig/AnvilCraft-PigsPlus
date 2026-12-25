package dev.anvilcraft.pigsplus.item;

import dev.dubhe.anvilcraft.api.tooltip.providers.IItemTooltipProvider;
import dev.dubhe.anvilcraft.block.workstation.FishTankBlock;
import dev.dubhe.anvilcraft.block.cauldron.ObsidianCauldronBlock;
import dev.dubhe.anvilcraft.block.entity.FishTankBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.function.Consumer;

import static net.minecraft.world.level.block.Block.dropResources;

public class MengerSpongeStaffItem extends Item implements IItemTooltipProvider {

    public MengerSpongeStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (player.isShiftKeyDown()) return super.useOn(context);

        return this.useStaff(context);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) return InteractionResult.PASS;

        BlockHitResult hitResult = Item.getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hitResult.getType() != HitResult.Type.BLOCK) return InteractionResult.PASS;

        InteractionResult result = this.useStaff(new UseOnContext(level, player, hand, stack, hitResult));
        return result;
    }

    protected InteractionResult useStaff(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player == null) return InteractionResult.PASS;

        BlockPos pos = context.getClickedPos();
        boolean useOnCauldron = removeFluidInCauldron(level, pos);
        if (!useOnCauldron) {
            removeFluidBreadthFirstSearch(level, pos);
        }
        this.afterFluidRemoval(context, useOnCauldron);

        player.getCooldowns().addCooldown(context.getItemInHand(), this.getCooldownTicks());
        return InteractionResult.SUCCESS;
    }

    protected void afterFluidRemoval(UseOnContext context, boolean useOnCauldron) {
    }

    protected int getCooldownTicks() {
        return 4;
    }

    public static boolean removeFluidInCauldron(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof AbstractCauldronBlock abstractCauldronBlock
            && !(abstractCauldronBlock instanceof ObsidianCauldronBlock)) {
            level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            return true;
        }
        if (state.getBlock() instanceof FishTankBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof FishTankBlockEntity fishTank)) return false;

            var handler = fishTank.getFluidHandler();
            if (!handler.getResource(0).isEmpty()) {
                try (Transaction transaction = Transaction.openRoot()) {
                    handler.extract(0, handler.getResource(0), 1000, transaction);
                    transaction.commit();
                }
            }
            return true;
        }
        return false;
    }

    // 与门格海绵方块一致
    public static void removeFluidBreadthFirstSearch(Level level, BlockPos pos) {
        BlockPos.breadthFirstTraversal(
            pos,
            6,
            65,
            (posx, consumer) -> {
                for (Direction direction : Direction.values()) {
                    consumer.accept(posx.relative(direction));
                }
            },
            (checkedPos) -> {
                BlockState blockState = level.getBlockState(checkedPos);
                FluidState fluidState = level.getFluidState(checkedPos);
                if (fluidState.isEmpty()) {
                    return checkedPos.equals(pos)
                            ? BlockPos.TraversalNodeStatus.ACCEPT : BlockPos.TraversalNodeStatus.SKIP;
                }
                Block block = blockState.getBlock();
                if (block instanceof BucketPickup bucketPickup) {
                    if (!bucketPickup
                        .pickupBlock(null, level, checkedPos, blockState)
                        .isEmpty()) {
                        return BlockPos.TraversalNodeStatus.ACCEPT;
                    }
                }

                if (blockState.getBlock() instanceof LiquidBlock) {
                    level.setBlock(checkedPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                } else {
                    if (!blockState.is(Blocks.KELP)
                        && !blockState.is(Blocks.KELP_PLANT)
                        && !blockState.is(Blocks.SEAGRASS)
                        && !blockState.is(Blocks.TALL_SEAGRASS)) {
                        return BlockPos.TraversalNodeStatus.SKIP;
                    }

                    BlockEntity blockEntity =
                        blockState.hasBlockEntity() ? level.getBlockEntity(checkedPos) : null;
                    dropResources(blockState, level, checkedPos, blockEntity);
                    level.setBlock(checkedPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
                return BlockPos.TraversalNodeStatus.ACCEPT;
            }
        );
    }

    @Override
    public void appendItemTooltip(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        tooltipComponents.accept(Component.translatable(
            "tooltip.anvilcraft_pigsplus.menger_sponge_staff"
        ).withStyle(ChatFormatting.GRAY));
    }
}

