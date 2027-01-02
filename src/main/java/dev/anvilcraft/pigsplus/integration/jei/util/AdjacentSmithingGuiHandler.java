package dev.anvilcraft.pigsplus.integration.jei.util;

import dev.dubhe.anvilcraft.client.gui.screen.AdjacentSmithingScreen;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.renderer.Rect2i;

import java.util.List;

/**
 * 向 JEI 声明相邻锻造模板面板占用的区域，避免 JEI 侧栏遮挡模板条目。
 */
public final class AdjacentSmithingGuiHandler<T extends AdjacentSmithingScreen<?>>
    implements IGuiContainerHandler<T> {
    private static final int PANEL_WIDTH = 73;
    private static final int PANEL_HEIGHT = 130;
    private static final int PANEL_RIGHT_BORDER = 67;
    private static final int PANEL_TOP_OFFSET = 30;

    @Override
    public List<Rect2i> getGuiExtraAreas(T screen) {
        if (screen.getMenu().getAdjacentTemplates().isEmpty()) return List.of();
        return List.of(new Rect2i(
            screen.getLeftPos() - PANEL_RIGHT_BORDER,
            screen.getTopPos() + PANEL_TOP_OFFSET,
            PANEL_WIDTH,
            PANEL_HEIGHT
        ));
    }
}
