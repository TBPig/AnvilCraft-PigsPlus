package dev.anvilcraft.pigsplus.block.item;

import dev.dubhe.anvilcraft.block.item.ResinBlockItem;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class WeakResinBlockItem extends ResinBlockItem {
    public WeakResinBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        if (level.isClientSide() || player == null || ResinBlockItem.hasMob(stack)
            || !(level.getBlockEntity(context.getClickedPos()) instanceof SpawnerBlockEntity)) {
            return super.useOn(context);
        }

        BlockHitResult hit = new BlockHitResult(
            context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside()
        );
        return captureInResinBlock(level, stack,
            resinBlock -> super.useOn(new UseOnContext(level, player, context.getHand(), resinBlock, hit)));
    }

    public static InteractionResult useEntity(Player player, Entity target, ItemStack stack) {
        if (!(target instanceof Mob mob && canMobBeSaved(mob, player, stack))) {
            return InteractionResult.PASS;
        }
        saveMobInItem(player.level(), mob, player, stack);
        return InteractionResult.SUCCESS;
    }

    public static boolean canMobBeSaved(Mob entity, @Nullable Player player, @Nullable ItemStack stack) {
        if (player != null && player.getAbilities().instabuild) return true;

        if (stack != null && ResinBlockItem.hasMob(stack)) return false;

        return !(entity.getBbHeight() > 2.0 || entity.getBbWidth() > 1.5);
    }

    @SuppressWarnings("UnusedReturnValue")
    public static ItemStack saveMobInItem(Level level, Mob entity, @Nullable Player player, ItemStack stack) {
        return captureInResinBlock(level, stack, resinBlock -> ResinBlockItem.saveMobInItem(level, entity, player, resinBlock));
    }

    private static <T> T captureInResinBlock(Level level, ItemStack stack, Function<ItemStack, T> capture) {
        ItemStack resinBlock = stack.transmuteCopy(ModBlocks.RESIN_BLOCK.get(), 1);
        if (level.isClientSide()) return capture.apply(resinBlock);

        // 先腾出最后一块弱树脂占用的物品栏槽位，让捕获结果能放回物品栏。
        stack.shrink(1);
        try {
            return capture.apply(resinBlock);
        } finally {
            // 捕获成功时，AnvilCraft 会从传入的物品栈分出一块树脂。
            if (!resinBlock.isEmpty()) stack.grow(1);
        }
    }
}
