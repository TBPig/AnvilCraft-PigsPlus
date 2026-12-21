package dev.anvilcraft.pigsplus.inventory;

import dev.anvilcraft.pigsplus.block.entity.AutoJewelCraftingTableBlockEntity;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.dubhe.anvilcraft.inventory.component.ReadOnlySlot;
import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

@Getter
public class AutoJewelCraftingMenu extends AutoMachineMenu {
    public final AutoJewelCraftingTableBlockEntity blockEntity;
    @Getter
    private final Slot resultSlot;

    public AutoJewelCraftingMenu(
        MenuType<?> menuType, int containerId, Inventory inventory, FriendlyByteBuf extraData
    ) {
        this(menuType, containerId, inventory, inventory.player.level().getBlockEntity(extraData.readBlockPos()));
    }

    /**
     * 合成器菜单
     *
     * @param menuType    菜单类型
     * @param containerId 容器id
     * @param inventory   背包
     * @param blockEntity 方块实体
     */
    public AutoJewelCraftingMenu(MenuType<?> menuType, int containerId, Inventory inventory, BlockEntity blockEntity) {
        super(menuType, containerId, inventory, blockEntity);
        AutoJewelCraftingMenu.checkContainerSize(inventory, 9);
        this.blockEntity = (AutoJewelCraftingTableBlockEntity) blockEntity;
        this.addMachine();
        this.resultSlot = this.addSlot(new ReadOnlySlot(new SimpleContainer(1), 0, 134, 51));

        this.onChanged();
        this.addSlotListener(this);
    }

    @Override
    protected int get_te_inventory_slot_count() {
        return 5;
    }

    protected void addMachine() {
        ItemStacksResourceHandler handler = this.blockEntity.getItemHandler();
        this.addSlot(new ResourceHandlerSlot(handler, handler::set, 0, 80, 19, Slot.Section.INPUT));

        for (int i = 0; i < 4; i++) {
            this.addSlot(new ResourceHandlerSlot(handler, handler::set, i + 1, 26 + i * 18, 51, Slot.Section.INPUT));
        }
    }


    @Override
    protected void onChanged() {
        this.blockEntity.onContentChanged();
        this.resultSlot.set(this.blockEntity.getResultStack());
    }


    @Override
    public boolean stillValid(Player player) {
        return stillValid(
            ContainerLevelAccess.create(this.level, this.blockEntity.getPos()),
            player,
            AddonBlocks.AUTO_JEWEL_CRAFTING_TABLE_BLOCK.get()
        );
    }

    @Override
    protected boolean moveItemToActiveSlot(ItemStack stack) {
        int start = TE_INVENTORY_FIRST_SLOT_INDEX;
        int count = stack.getCount();
        this.moveItemStackTo(stack, start, start + this.get_te_inventory_slot_count(), false);
        return stack.getCount() < count;
    }
}
