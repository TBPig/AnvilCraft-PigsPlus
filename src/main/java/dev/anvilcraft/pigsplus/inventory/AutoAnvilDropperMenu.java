package dev.anvilcraft.pigsplus.inventory;

import dev.anvilcraft.pigsplus.block.entity.AutoAnvilDropperBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AutoAnvilDropperMenu extends AbstractContainerMenu {
    private static final List<Integer> STEPS = List.of(1, -1, 5, -5, 20, -20, 100, -100, 1200, -1200, 6000, -6000);
    public static final int TOGGLE_DETECTION = STEPS.size();

    private final @Nullable AutoAnvilDropperBlockEntity dropper;
    private final DataSlot interval = this.addDataSlot(DataSlot.standalone());
    private final DataSlot detection = this.addDataSlot(DataSlot.standalone());

    public AutoAnvilDropperMenu(MenuType<?> type, int containerId, @Nullable AutoAnvilDropperBlockEntity dropper) {
        super(type, containerId);
        this.dropper = dropper;
        this.syncSettings();
    }

    public static int stepButton(int delta) {
        return STEPS.indexOf(delta);
    }

    public int getInterval() {
        return Math.max(1, this.interval.get());
    }

    public boolean detectsContainer() {
        return this.detection.get() != 0;
    }

    private void syncSettings() {
        if (this.dropper == null) return;
        this.interval.set(this.dropper.getInterval());
        this.detection.set(this.dropper.detectsContainer() ? 1 : 0);
    }

    @Override
    public void broadcastChanges() {
        this.syncSettings();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (this.dropper == null || player.isSpectator() || !this.stillValid(player)) return false;
        if (buttonId == TOGGLE_DETECTION) {
            this.dropper.toggleDetection();
        } else if (buttonId >= 0 && buttonId < STEPS.size()) {
            this.dropper.setInterval(this.dropper.getInterval() + STEPS.get(buttonId));
        } else {
            return false;
        }
        this.broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.dropper == null || Container.stillValidBlockEntity(this.dropper, player);
    }
}
