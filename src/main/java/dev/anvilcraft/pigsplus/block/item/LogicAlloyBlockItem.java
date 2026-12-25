package dev.anvilcraft.pigsplus.block.item;

import dev.dubhe.anvilcraft.api.tooltip.providers.IItemTooltipProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class LogicAlloyBlockItem extends BlockItem implements IItemTooltipProvider {
    public LogicAlloyBlockItem(Block block, Properties properties) {
        super(block, properties);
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
            "tooltip.anvilcraft_pigsplus.logic_alloy"
        ).withStyle(ChatFormatting.GRAY));
    }
}
