package dev.anvilcraft.pigsplus.mixin;

import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.dubhe.anvilcraft.block.logistics.chute.ChuteBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让 AnvilCraft 的溜槽判定把反向溢流溜槽视为溜槽。
 *
 * <p>{@link ChuteBlock#isChuteBlock} 里硬编码了 AnvilCraft 的溜槽方块
 */
@Mixin(ChuteBlock.class)
public abstract class ChuteBlockMixin {
    @Inject(method = "isChuteBlock", at = @At("HEAD"), cancellable = true)
    private static void pigsplus$isChuteBlock(Object obj, CallbackInfoReturnable<Boolean> cir) {
        if (obj instanceof BlockState state) {
            if (state.is(AddonBlocks.REVERSE_OVERFLOW_CHUTE.get())) cir.setReturnValue(true);
        } else if (obj instanceof Block block) {
            if (block == AddonBlocks.REVERSE_OVERFLOW_CHUTE.get()) cir.setReturnValue(true);
        }
    }
}
