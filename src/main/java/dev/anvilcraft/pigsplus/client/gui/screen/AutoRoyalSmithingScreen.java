package dev.anvilcraft.pigsplus.client.gui.screen;

import dev.anvilcraft.pigsplus.inventory.AutoRoyalSmithingMenu;
import dev.dubhe.anvilcraft.constant.Constant;
import dev.dubhe.anvilcraft.constant.SharedTextures;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;
import java.util.Optional;

public class AutoRoyalSmithingScreen extends AbstractContainerScreen<AutoRoyalSmithingMenu> {
    private static final Identifier BACKGROUND =
        SharedTextures.bg("crafting", "royal_smithing_table");
    private static final Identifier EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM =
        Identifier.withDefaultNamespace("container/slot/smithing_template_armor_trim");
    private static final Identifier EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE =
        Identifier.withDefaultNamespace("container/slot/smithing_template_netherite_upgrade");
    private static final Component MISSING_TEMPLATE_TOOLTIP =
        Component.translatable("container.upgrade.missing_template_tooltip");
    private static final Component ERROR_TOOLTIP = Component.translatable("container.upgrade.error_tooltip");
    private static final List<Identifier> EMPTY_SLOT_SMITHING_TEMPLATES =
        List.of(EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM, EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE);

    private static final int TEMPLATE_SLOT = AutoRoyalSmithingMenu.TE_INVENTORY_FIRST_SLOT_INDEX;
    private static final int BASE_SLOT = TEMPLATE_SLOT + 1;
    private static final int ADDITION_SLOT = TEMPLATE_SLOT + 2;

    private final CyclingSlotBackground templateIcon = new CyclingSlotBackground(TEMPLATE_SLOT);
    private final CyclingSlotBackground baseIcon = new CyclingSlotBackground(BASE_SLOT);
    private final CyclingSlotBackground additionalIcon = new CyclingSlotBackground(ADDITION_SLOT);

    public AutoRoyalSmithingScreen(AutoRoyalSmithingMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.getImageWidth() - this.font.width(this.title)) / 2;
        this.titleLabelY = Constant.SCREEN_TITLE_Y;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        Optional<SmithingTemplateItem> optional = this.getTemplateItem();
        this.templateIcon.tick(EMPTY_SLOT_SMITHING_TEMPLATES);
        this.baseIcon.tick(
            optional.map(SmithingTemplateItem::getBaseSlotEmptyIcons).orElse(List.of()));
        this.additionalIcon.tick(
            optional.map(SmithingTemplateItem::getAdditionalSlotEmptyIcons).orElse(List.of()));
    }

    private Optional<SmithingTemplateItem> getTemplateItem() {
        return this.menu.getSlot(TEMPLATE_SLOT).getItem().getItem() instanceof SmithingTemplateItem template
            ? Optional.of(template) : Optional.empty();
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics) {
        super.extractContents(graphics);
        this.extractOnboardingTooltips(graphics, graphics.mouseX(), graphics.mouseY());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(
            GuiPipeline.TEXTURED,
            BACKGROUND,
            this.leftPos,
            this.topPos,
            0,
            0,
            this.getImageWidth(),
            this.getImageHeight(),
            256,
            256
        );

        // 渲染槽位背景图标
        this.templateIcon.extractRenderState(this.menu, graphics, this.leftPos, this.topPos);
        this.baseIcon.extractRenderState(this.menu, graphics, this.leftPos, this.topPos);
        this.additionalIcon.extractRenderState(this.menu, graphics, this.leftPos, this.topPos);
    }

    private void extractOnboardingTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Optional<Component> optional = Optional.empty();
        if (this.hasRecipeError() && this.isHovering(83, 48, 16, 16, mouseX, mouseY)) {
            optional = Optional.of(ERROR_TOOLTIP);
        }
        Slot hoveredSlot = this.getRawHoveredSlot();
        if (hoveredSlot != null && !hoveredSlot.hasItem()) {
            optional = switch (hoveredSlot.index) {
                case TEMPLATE_SLOT -> Optional.of(MISSING_TEMPLATE_TOOLTIP);
                case BASE_SLOT -> this.getTemplateItem().map(SmithingTemplateItem::getBaseSlotDescription);
                case ADDITION_SLOT -> this.getTemplateItem().map(SmithingTemplateItem::getAdditionSlotDescription);
                default -> optional;
            };
        }
        optional.ifPresent(component -> graphics.setTooltipForNextFrame(
            this.font,
            this.font.split(component, 115),
            mouseX,
            mouseY
        ));
    }

    private boolean hasRecipeError() {
        return this.menu.getSlot(TEMPLATE_SLOT).hasItem()
            && this.menu.getSlot(BASE_SLOT).hasItem()
            && this.menu.getSlot(ADDITION_SLOT).hasItem()
            && !this.menu.getResultSlot().hasItem();
    }
}
