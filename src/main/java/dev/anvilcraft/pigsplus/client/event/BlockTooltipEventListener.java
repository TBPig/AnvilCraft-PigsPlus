package dev.anvilcraft.pigsplus.client.event;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.AdjustablePowerConverterBlock;
import dev.anvilcraft.pigsplus.block.AutoAnvilDropperBlock;
import dev.anvilcraft.pigsplus.block.AutoMachineBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = AnvilCraftPigsPlus.MOD_ID, value = Dist.CLIENT)
public final class BlockTooltipEventListener {
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof BlockItem item)) return;
        switch (item.getBlock()) {
            case AutoAnvilDropperBlock dropper -> dropper.appendTooltip(event.getToolTip());
            case AdjustablePowerConverterBlock converter -> converter.appendTooltip(event.getToolTip());
            case AutoMachineBlock ignored -> event.getToolTip().add(
                Component.translatable("tooltip.anvilcraft_pigsplus.auto_machine").withStyle(ChatFormatting.GRAY)
            );
            default -> { }
        }
    }
}
