package dev.anvilcraft.pigsplus.client.gui.component;

import dev.anvilcraft.pigsplus.client.gui.screen.PortableSilencerScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class SilencerSoundButton extends Button {
    private final Identifier texture;
    private final int index;
    private final int variant;
    private final PortableSilencerScreen parent;

    public SilencerSoundButton(
        int x,
        int y,
        int index,
        int variant,
        OnPress onPress,
        PortableSilencerScreen parent,
        Identifier texture
    ) {
        super(x, y, 112, 15, Component.empty(), onPress, var -> parent.getSoundTextAt(index, variant).copy());
        this.index = index;
        this.variant = variant;
        this.parent = parent;
        this.texture = texture;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        Identifier soundId = this.parent.getSoundIdAt(this.index, this.variant);
        if (soundId == null) return;
        guiGraphics.blit(
            RenderPipelines.GUI_TEXTURED, this.texture, this.getX(), this.getY(), 0, this.isHovered() ? 15 : 0,
            this.width, this.height, 112, 30
        );
        String searchText = this.parent.getFilterText();
        Component message;
        if (searchText.startsWith("#") || searchText.startsWith("~")) {
            message = this.parent.getSoundTextAt(this.index, this.variant);
        } else {
            message = highlighted(
                this.parent.getSoundTextAt(this.index, this.variant).getString(),
                searchText,
                ChatFormatting.WHITE,
                ChatFormatting.YELLOW
            );
        }
        this.setMessage(message);
        this.extractDefaultLabel(guiGraphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        if (this.isHovered()) {
            Component soundIdText = this.tooltipLine(
                soundId,
                soundId.toString(),
                searchText.replaceFirst("#", ""),
                ChatFormatting.GRAY
            );
            guiGraphics.setTooltipForNextFrame(
                List.of(message.getVisualOrderText(), soundIdText.getVisualOrderText()),
                mouseX,
                mouseY
            );
        }
    }

    /**
     * 鼠标悬停时在声音 id 后补上本次统计到的播放次数，方便确认排序依据。
     */
    private Component tooltipLine(
        Identifier soundId,
        String original,
        String highlightedText,
        ChatFormatting baseFormatting
    ) {
        int count = this.parent.getPlayCount(soundId);
        if (count <= 0) return highlighted(original, highlightedText, baseFormatting, ChatFormatting.YELLOW);
        return Component.empty()
            .append(highlighted(original, highlightedText, baseFormatting, ChatFormatting.YELLOW))
            .append(Component.literal(" x" + count).withStyle(ChatFormatting.DARK_GRAY));
    }

    private static Component highlighted(
        String original,
        String highlighted,
        ChatFormatting originalFormatting,
        ChatFormatting highlightFormatting
    ) {
        if (highlighted.isEmpty()) {
            return Component.literal(original).withStyle(originalFormatting);
        }
        try {
            String[] parts = original.split(Pattern.quote(highlighted), -1);
            List<Component> components = new ArrayList<>();
            for (String s : parts) {
                components.add(Component.literal(s).copy().setStyle(Style.EMPTY.applyFormat(originalFormatting)));
            }
            return ComponentUtils.formatList(
                components,
                Component.literal(highlighted).withStyle(highlightFormatting)
            );
        } catch (Throwable e) {
            return Component.literal(original);
        }
    }

    public int getIndex() {
        return this.index;
    }
}
