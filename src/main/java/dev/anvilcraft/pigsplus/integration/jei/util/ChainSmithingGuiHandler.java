package dev.anvilcraft.pigsplus.integration.jei.util;

import dev.anvilcraft.pigsplus.client.gui.screen.ChainSmithingScreen;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.renderer.Rect2i;

import java.util.List;

public final class ChainSmithingGuiHandler implements IGuiContainerHandler<ChainSmithingScreen> {
    // 与 AnvilCraft 的相邻锻造模板面板布局保持一致。
    private static final int PANEL_WIDTH = 73;
    private static final int PANEL_HEIGHT = 130;
    private static final int PANEL_RIGHT_BORDER = 67;
    private static final int PANEL_TOP_OFFSET = 30;

    @Override
    public List<Rect2i> getGuiExtraAreas(ChainSmithingScreen screen) {
        if (screen.getMenu().getAdjacentTemplates().isEmpty()) return List.of();
        return List.of(new Rect2i(
            screen.getGuiLeft() - PANEL_RIGHT_BORDER,
            screen.getGuiTop() + PANEL_TOP_OFFSET,
            PANEL_WIDTH,
            PANEL_HEIGHT
        ));
    }
}
