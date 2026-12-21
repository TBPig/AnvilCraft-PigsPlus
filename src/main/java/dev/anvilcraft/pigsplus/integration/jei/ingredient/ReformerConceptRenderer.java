package dev.anvilcraft.pigsplus.integration.jei.ingredient;

import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ReformerConceptRenderer implements IIngredientRenderer<ReformerConcept> {
    @Override
    @SuppressWarnings("removal")
    public void render(GuiGraphicsExtractor guiGraphics, ReformerConcept ingredient) {
        guiGraphics.blit(
            GuiPipeline.TEXTURED,
            ingredient.icon(),
            0,
            0,
            0,
            0,
            16,
            16,
            16,
            16
        );
    }

    @Override
    public List<Component> getTooltip(
        ReformerConcept ingredient,
        Item.TooltipContext tooltipContext,
        @Nullable Player player,
        TooltipFlag tooltipFlag
    ) {
        return List.of(Component.translatable(ingredient.translationKey()));
    }
}
