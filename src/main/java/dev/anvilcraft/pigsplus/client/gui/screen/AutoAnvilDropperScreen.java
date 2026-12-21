package dev.anvilcraft.pigsplus.client.gui.screen;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.inventory.AutoAnvilDropperMenu;
import dev.dubhe.anvilcraft.client.gui.component.SwitchableButton;
import dev.dubhe.anvilcraft.client.gui.component.TextWidget;
import dev.dubhe.anvilcraft.client.gui.component.TexturedButton;
import dev.dubhe.anvilcraft.constant.Constant;
import dev.dubhe.anvilcraft.constant.SharedTextures;
import dev.dubhe.anvilcraft.util.FormattingUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AutoAnvilDropperScreen extends AbstractContainerScreen<AutoAnvilDropperMenu> {
    private static final Identifier BACKGROUND =
        AnvilCraftPigsPlus.of("textures/gui/container/background/auto_anvil_dropper.png");
    private static final String LANG = "screen.anvilcraft_pigsplus.auto_anvil_dropper.";
    private static final int INTERVAL_X = 102;
    private static final int INTERVAL_Y = 36;
    private static final int INTERVAL_WIDTH = 36;
    private static final int ROW_HEIGHT = 12;
    private static final int BUTTON_SIZE = 10;

    private @Nullable SwitchableButton detection;

    public AutoAnvilDropperScreen(AutoAnvilDropperMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 77);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        this.titleLabelY = Constant.SCREEN_TITLE_Y;

        this.addRenderableOnly(new TextWidget(
            this.leftPos + INTERVAL_X + 2, this.topPos + INTERVAL_Y + 2, INTERVAL_WIDTH - 4, 9,
            this.font, () -> Component.literal(FormattingUtil.toFormattedTime(this.menu.getInterval(), 5))
        ).setRenderMode(TextWidget.RenderMode.SCALED));
        this.addTimeColumn(0, "t", 1);
        this.addTimeColumn(1, "s", 20);
        this.addTimeColumn(2, "m", 1200);
        this.detection = this.addRenderableWidget(new SwitchableButton(
            this.leftPos + 39, this.topPos + 34, 16, 16,
            List.of(SharedTextures.BUTTON_NO, SharedTextures.BUTTON_YES), 16, 16, 32,
            (button, index) -> this.sendButton(AutoAnvilDropperMenu.TOGGLE_DETECTION),
            List.of(Component.translatable(LANG + "off"), Component.translatable(LANG + "on"))
        ));
        this.detection.setCurrent(this.menu.detectsContainer() ? 1 : 0);
    }

    private void addTimeColumn(int column, String unit, int ticks) {
        int columnWidth = INTERVAL_WIDTH / 3;
        int x = INTERVAL_X + column * columnWidth + (columnWidth - BUTTON_SIZE) / 2;
        this.addTimeButton(x, INTERVAL_Y - ROW_HEIGHT + 1, "add_" + unit, ticks);
        this.addTimeButton(x, INTERVAL_Y + ROW_HEIGHT + 1, "minus_" + unit, -ticks);
    }

    private void addTimeButton(int x, int y, String texture, int ticks) {
        this.addRenderableWidget(new TexturedButton(
            this.leftPos + x, this.topPos + y, BUTTON_SIZE, BUTTON_SIZE,
            SharedTextures.textureGui("machine/pulse_generator/button_" + texture), BUTTON_SIZE, BUTTON_SIZE, 20,
            button -> this.adjustInterval(this.minecraft.hasShiftDown() ? ticks * 5 : ticks),
            Component.literal((ticks > 0 ? "+" : "") + ticks + " gt")
        ));
    }

    private void adjustInterval(int delta) {
        this.sendButton(AutoAnvilDropperMenu.stepButton(delta));
    }

    private void sendButton(int buttonId) {
        if (this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.detection != null) this.detection.setCurrent(this.menu.detectsContainer() ? 1 : 0);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0 && this.isHovering(
            INTERVAL_X, INTERVAL_Y - ROW_HEIGHT, INTERVAL_WIDTH, ROW_HEIGHT * 3, mouseX, mouseY
        )) {
            int delta = this.minecraft.hasControlDown() ? 20 : this.minecraft.hasShiftDown() ? 1200 : 1;
            this.adjustInterval(scrollY > 0 ? delta : -delta);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }
}
