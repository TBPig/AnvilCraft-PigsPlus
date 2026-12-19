package dev.anvilcraft.pigsplus.client.gui.screen;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.inventory.ChainSmithingMenu;
import dev.dubhe.anvilcraft.client.gui.screen.AdjacentSmithingScreen;
import dev.dubhe.anvilcraft.constant.Constant;
import dev.dubhe.anvilcraft.constant.SharedTextures;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;
import java.util.Optional;

public class ChainSmithingScreen extends AdjacentSmithingScreen<ChainSmithingMenu> {
    private static final Identifier SMITHING_LOCATION =
        AnvilCraftPigsPlus.of("textures/gui/container/background/chain_smithing_table.png");
    private static final Identifier EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM =
        Identifier.withDefaultNamespace("container/slot/smithing_template_armor_trim");
    private static final Identifier EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE =
        Identifier.withDefaultNamespace("container/slot/smithing_template_netherite_upgrade");
    private static final Component MISSING_TEMPLATE_TOOLTIP =
        Component.translatable("container.upgrade.missing_template_tooltip");
    private static final Component ERROR_TOOLTIP = Component.translatable("container.upgrade.error_tooltip");
    private static final List<Identifier> EMPTY_SLOT_SMITHING_TEMPLATES =
        List.of(EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM, EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE);
    private final List<CyclingSlotBackground> templateIcons = List.of(
        new CyclingSlotBackground(0),
        new CyclingSlotBackground(1),
        new CyclingSlotBackground(2),
        new CyclingSlotBackground(3)
    );
    private final CyclingSlotBackground baseIcon = new CyclingSlotBackground(4);
    private final List<CyclingSlotBackground> additionalIcons = List.of(
        new CyclingSlotBackground(5),
        new CyclingSlotBackground(6),
        new CyclingSlotBackground(7),
        new CyclingSlotBackground(8)
    );

    public ChainSmithingScreen(
        ChainSmithingMenu menu,
        Inventory playerInventory,
        Component title
    ) {
        super(menu, playerInventory, title, SMITHING_LOCATION);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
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
        Optional<SmithingTemplateItem> firstTemplate = this.getTemplateItem();
        this.templateIcons.forEach(icon -> icon.tick(EMPTY_SLOT_SMITHING_TEMPLATES));
        this.baseIcon.tick(firstTemplate.map(SmithingTemplateItem::getBaseSlotEmptyIcons).orElse(List.of()));
        for (int i = 0; i < ChainSmithingMenu.MAX; i++) {
            this.additionalIcons.get(i).tick(this.getTemplateItem(i).or(() -> firstTemplate)
                .map(SmithingTemplateItem::getAdditionalSlotEmptyIcons).orElse(List.of()));
        }
    }

    private Optional<SmithingTemplateItem> getTemplateItem() {
        for (int i = 0; i < ChainSmithingMenu.MAX; i++) {
            Optional<SmithingTemplateItem> template = this.getTemplateItem(i);
            if (template.isPresent()) return template;
        }
        return Optional.empty();
    }

    private Optional<SmithingTemplateItem> getTemplateItem(int i) {
        ItemStack itemStack = this.menu.getSlot(i).getItem();
        if (!itemStack.isEmpty() && itemStack.getItem() instanceof SmithingTemplateItem smithingTemplateItem) {
            return Optional.of(smithingTemplateItem);
        }
        return Optional.empty();
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractContents(graphics, mouseX, mouseY, a);
        this.extractOnboardingTooltips(graphics, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        this.templateIcons.forEach(icon -> icon.extractRenderState(this.menu, graphics, a, this.leftPos, this.topPos));
        this.baseIcon.extractRenderState(this.menu, graphics, a, this.leftPos, this.topPos);
        this.additionalIcons.forEach(icon -> icon.extractRenderState(this.menu, graphics, a, this.leftPos, this.topPos));
    }

    @Override
    protected void extractErrorIcon(GuiGraphicsExtractor graphics, int x, int y) {
        if (this.hasRecipeError()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, SharedTextures.ERROR_SPRITE, x + 131, y + 38, 0, 0, 16, 16, 16, 16);
        }
    }

    private void extractOnboardingTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Optional<Component> optional = Optional.empty();
        if (this.hasRecipeError() && this.isHovering(131, 38, 16, 16, mouseX, mouseY)) {
            optional = Optional.of(ERROR_TOOLTIP);
        }
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem()) {
            int index = this.hoveredSlot.index;
            if (index < ChainSmithingMenu.MAX) {
                optional = Optional.of(MISSING_TEMPLATE_TOOLTIP);
            } else if (index == 4) {
                optional = this.getTemplateItem().map(SmithingTemplateItem::getBaseSlotDescription);
            } else if (index >= 5 && index <= 8) {
                optional = this.getTemplateItem(index - 5).or(this::getTemplateItem)
                    .map(SmithingTemplateItem::getAdditionSlotDescription);
            }
        }
        optional.ifPresent(component -> graphics.setTooltipForNextFrame(
            this.font,
            this.font.split(component, 115),
            mouseX,
            mouseY
        ));
    }

    private boolean hasRecipeError() {
        if (!this.menu.getSlot(4).hasItem() || this.menu.getSlot(this.menu.getResultSlot()).hasItem()) return false;
        boolean hasTemplate = false;
        boolean hasAddition = false;
        for (int i = 0; i < ChainSmithingMenu.MAX; i++) {
            hasTemplate |= this.menu.getSlot(i).hasItem();
            hasAddition |= this.menu.getSlot(i + 5).hasItem();
        }
        return hasAddition && (hasTemplate || !this.menu.getAdjacentTemplates().isEmpty());
    }
}
