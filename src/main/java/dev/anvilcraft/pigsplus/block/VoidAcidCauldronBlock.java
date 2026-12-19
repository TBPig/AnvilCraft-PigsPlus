package dev.anvilcraft.pigsplus.block;

import dev.anvilcraft.pigsplus.init.AddonInteractionMaps;
import dev.dubhe.anvilcraft.api.hammer.IHammerRemovable;
import dev.dubhe.anvilcraft.block.cauldron.Layered4LevelCauldronBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class VoidAcidCauldronBlock extends Layered4LevelCauldronBlock implements IHammerRemovable {
    public VoidAcidCauldronBlock(Properties properties) {
        super(properties, AddonInteractionMaps.VOID_ACID);
    }

    @Override
    public InteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        CauldronInteraction interaction = this.interactions.get(stack);
        if (interaction == null) {
            return InteractionResult.PASS;
        }
        return interaction.interact(state, level, pos, player, hand, stack);
    }
}
