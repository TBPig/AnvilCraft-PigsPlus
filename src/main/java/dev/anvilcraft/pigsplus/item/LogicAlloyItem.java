package dev.anvilcraft.pigsplus.item;

import dev.dubhe.anvilcraft.api.tooltip.providers.IItemTooltipProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class LogicAlloyItem extends Item implements IItemTooltipProvider {
    public LogicAlloyItem(Properties properties) {
        super(properties);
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
