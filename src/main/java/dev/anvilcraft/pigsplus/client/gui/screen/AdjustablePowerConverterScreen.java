package dev.anvilcraft.pigsplus.client.gui.screen;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.inventory.AdjustablePowerConverterMenu;
import dev.anvilcraft.pigsplus.network.AdjustablePowerConverterUpdatePacket;
import dev.dubhe.anvilcraft.client.gui.component.SliderWidget;
import dev.dubhe.anvilcraft.client.gui.component.TexturedButton;
import dev.dubhe.anvilcraft.constant.Constant;
import dev.dubhe.anvilcraft.constant.SharedTextures;
import dev.dubhe.anvilcraft.util.Callback;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdjustablePowerConverterScreen extends AbstractContainerScreen<AdjustablePowerConverterMenu> {
    public static final Identifier BACKGROUND =
        AnvilCraftPigsPlus.of("textures/gui/container/background/brass_slider_background.png");
    public static final int WIDTH = 176;
    public static final int HEIGHT = 77;
    public static final Identifier BUTTON_MIN = SharedTextures.textureGui("misc/slider_like/button_min");
    public static final Identifier BUTTON_MINUS = SharedTextures.textureGui("misc/slider_like/button_minus");
    public static final Identifier BUTTON_ADD = SharedTextures.textureGui("misc/slider_like/button_add");
    public static final Identifier BUTTON_MAX = SharedTextures.textureGui("misc/slider_like/button_max");

    private @Nullable EditBox valueInput;
    private @Nullable AdjustablePowerConverterSlider slider;
    private List<Integer> sliderValues = List.of(0);
    private int lastValidValue;
    private int maxPower;
    private boolean applyingServerValue;

    public AdjustablePowerConverterScreen(AdjustablePowerConverterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        this.maxPower = Math.max(1, this.maxPower);
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        this.titleLabelY = Constant.SCREEN_TITLE_Y;

        int offsetX = (this.width - this.imageWidth) / 2;
        int offsetY = (this.height - this.imageHeight) / 2;

        this.sliderValues = createSliderValues(this.maxPower);
        this.slider = new AdjustablePowerConverterSlider(
            8 + offsetX,
            31 + offsetY,
            144,
            this.sliderValues,
            this::setValueFromSlider
        );
        this.slider.setValues(this.sliderValues, this.lastValidValue);
        this.addRenderableWidget(this.slider);

        this.addRenderableWidget(new TexturedButton(
            8 + offsetX,
            43 + offsetY,
            16,
            16,
            BUTTON_MIN,
            16,
            16,
            32,
            button -> this.setValueFromButton(-this.maxPower)
        ));
        this.addRenderableWidget(new TexturedButton(
            26 + offsetX,
            43 + offsetY,
            16,
            16,
            BUTTON_MINUS,
            16,
            16,
            32,
            button -> this.stepSlider(-1)
        ));
        this.addRenderableWidget(new TexturedButton(
            134 + offsetX,
            43 + offsetY,
            16,
            16,
            BUTTON_ADD,
            16,
            16,
            32,
            button -> this.stepSlider(1)
        ));
        this.addRenderableWidget(new TexturedButton(
            152 + offsetX,
            43 + offsetY,
            16,
            16,
            BUTTON_MAX,
            16,
            16,
            32,
            button -> this.setValueFromButton(this.maxPower)
        ));

        this.valueInput = new EditBox(this.font, offsetX + 50, offsetY + 47, 76, 8, Component.literal("value"));
        this.valueInput.setCanLoseFocus(true);
        this.valueInput.setTextColor(-1);
        this.valueInput.setTextColorUneditable(-1);
        this.valueInput.setBordered(false);
        this.valueInput.setMaxLength(12);
        this.valueInput.setResponder(this::onValueChanged);
        this.applyingServerValue = true;
        try {
            this.valueInput.setValue(String.valueOf(this.lastValidValue));
        } finally {
            this.applyingServerValue = false;
        }
        this.addRenderableWidget(this.valueInput);
        this.setInitialFocus(this.valueInput);
    }

    public void initFromServer(int value, int max) {
        this.maxPower = Math.max(1, max);
        this.lastValidValue = Math.clamp(value, -this.maxPower, this.maxPower);
        this.sliderValues = createSliderValues(this.maxPower);
        this.applyingServerValue = true;
        try {
            if (this.slider != null) {
                this.slider.setValues(this.sliderValues, this.lastValidValue);
            }
            if (this.valueInput != null) {
                this.valueInput.setValue(String.valueOf(this.lastValidValue));
            }
        } finally {
            this.applyingServerValue = false;
        }
    }

    public void setValueFromButton(int value) {
        this.setValueFromSlider(Math.clamp(value, -this.maxPower, this.maxPower));
    }

    private void stepSlider(int step) {
        if (this.slider == null) return;
        this.slider.step(step);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && this.slider != null) {
            this.slider.onClick(event, doubleClick);
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (event.button() == 0 && this.slider != null) {
            this.slider.onDrag(event, dragX, dragY);
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && this.slider != null) {
            this.slider.onReleased();
        }
        return super.mouseReleased(event);
    }

    private void setValueFromSlider(int value) {
        this.lastValidValue = value;
        if (this.valueInput != null) {
            this.valueInput.setValue(String.valueOf(value));
        } else {
            ClientPacketDistributor.sendToServer(new AdjustablePowerConverterUpdatePacket(value));
        }
    }

    private void onValueChanged(String value) {
        if (this.applyingServerValue) return;
        if (value.isEmpty() || value.equals("-")) return;
        if (!value.matches("^-?[0-9]+$")) {
            this.resetValueInput();
            return;
        }
        long parsed;
        try {
            parsed = Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return;
        }
        long clamped = Math.clamp(parsed, -(long) this.maxPower, this.maxPower);
        if (parsed != clamped) {
            if (this.valueInput != null) {
                this.valueInput.setValue(String.valueOf(clamped));
            }
            return;
        }
        this.lastValidValue = (int) clamped;
        if (this.slider != null) {
            this.slider.setValues(this.sliderValues, this.lastValidValue);
        }
        ClientPacketDistributor.sendToServer(new AdjustablePowerConverterUpdatePacket(this.lastValidValue));
    }

    private void resetValueInput() {
        if (this.valueInput != null) {
            this.valueInput.setValue(String.valueOf(this.lastValidValue));
        }
    }

    private static List<Integer> createSliderValues(int maxPower) {
        List<Integer> positive = new ArrayList<>();
        int[] mantissas = {1, 4, 16, 64, 256};
        for (long scale = 1L; scale <= maxPower; scale *= 1000L) {
            for (int mantissa : mantissas) {
                long value = mantissa * scale;
                if (value > maxPower) break;
                positive.add((int) value);
            }
        }
        if (positive.isEmpty() || positive.getLast() != maxPower) {
            positive.add(maxPower);
        }
        List<Integer> values = new ArrayList<>(positive.size() * 2 + 1);
        for (int i = positive.size() - 1; i >= 0; i--) {
            values.add(-positive.get(i));
        }
        values.add(0);
        values.addAll(positive);
        return List.copyOf(values);
    }

    private static String formatPower(int value) {
        long magnitude = Math.abs((long) value);
        String sign = value < 0 ? "-" : "";
        if (magnitude < 1000) return sign + magnitude;
        long unitValue = 1000L;
        int unitIndex = 0;
        String[] units = {"k", "M", "G", "T"};
        while (unitValue * 1000L <= magnitude && unitIndex < units.length - 1) {
            unitValue *= 1000L;
            unitIndex++;
        }
        double scaled = (double) magnitude / unitValue;
        String number;
        if (scaled >= 100.0) {
            number = String.format(Locale.ROOT, "%.0f", scaled);
        } else if (scaled >= 10.0) {
            number = trimDecimal(String.format(Locale.ROOT, "%.1f", scaled));
        } else {
            number = trimDecimal(String.format(Locale.ROOT, "%.2f", scaled));
        }
        return sign + number + units[unitIndex];
    }

    private static String trimDecimal(String value) {
        if (!value.contains(".")) return value;
        return value.replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        guiGraphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
        guiGraphics.text(
            this.font,
            Component.translatable(
                "screen.anvilcraft_pigsplus.adjustable_power_converter.value",
                formatPower(this.lastValidValue),
                formatPower(this.maxPower)
            ),
            30,
            16,
            0xFF404040,
            false
        );
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(
            RenderPipelines.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256
        );
    }

    private static final class AdjustablePowerConverterSlider extends SliderWidget {
        private List<Integer> values;

        private AdjustablePowerConverterSlider(int x, int y, int length, List<Integer> values, Callback<Integer> callback) {
            super(x, y, 0, Math.max(1, values.size() - 1), length, callback);
            this.values = values;
        }

        private void setValues(List<Integer> values, int selected) {
            this.values = values;
            this.setValue(selected);
        }

        private int nearestIndex(int selected) {
            int index = 0;
            long bestDistance = Long.MAX_VALUE;
            for (int i = 0; i < this.values.size(); i++) {
                long distance = Math.abs((long) this.values.get(i) - selected);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    index = i;
                }
            }
            return index;
        }

        private int getIndex() {
            if (this.values.size() <= 1) return 0;
            return (int) Math.round(this.getProportion() * (this.values.size() - 1));
        }

        @Override
        public int getValue() {
            return this.values.get(this.getIndex());
        }

        @Override
        public void setValue(int value) {
            int index = this.nearestIndex(value);
            if (this.values.size() > 1) {
                this.setProportion((double) index / (this.values.size() - 1));
            }
        }

        private void step(int step) {
            int index = Math.clamp(this.getIndex() + step, 0, this.values.size() - 1);
            this.setValueWithUpdate(this.values.get(index));
        }
    }
}
