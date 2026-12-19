package dev.anvilcraft.pigsplus.client.jade;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.ui.Element;

/**
 * Jade 中直接绘制普通纹理的图标元素。
 */
public class TextureElement extends Element {
    private final Identifier texture;

    public TextureElement(Identifier texture, int width, int height) {
        this.texture = texture;
        this.width = width;
        this.height = height;
    }

    @Override
    public Component getNarration() {
        return Component.empty();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.blit(
            RenderPipelines.GUI_TEXTURED,
            this.texture,
            this.getX(),
            this.getY(),
            0,
            0,
            this.width,
            this.height,
            this.width,
            this.height
        );
    }
}
