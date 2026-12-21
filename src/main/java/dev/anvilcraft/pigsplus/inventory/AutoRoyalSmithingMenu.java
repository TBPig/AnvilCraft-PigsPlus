package dev.anvilcraft.pigsplus.inventory;

import dev.anvilcraft.pigsplus.block.entity.AutoRoyalSmithingTableBlockEntity;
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
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

@Getter
public class AutoRoyalSmithingMenu extends AutoMachineMenu {
    public final AutoRoyalSmithingTableBlockEntity blockEntity;
    @Getter
    private final Slot resultSlot;
    private final RecipePropertySet baseItemTest;
    private final RecipePropertySet templateItemTest;
    private final RecipePropertySet additionItemTest;

    public AutoRoyalSmithingMenu(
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
    public AutoRoyalSmithingMenu(MenuType<?> menuType, int containerId, Inventory inventory, BlockEntity blockEntity) {
        super(menuType, containerId, inventory, blockEntity);
        AutoRoyalSmithingMenu.checkContainerSize(inventory, 9);
        this.blockEntity = (AutoRoyalSmithingTableBlockEntity) blockEntity;
        this.baseItemTest = this.level.recipeAccess().propertySet(RecipePropertySet.SMITHING_BASE);
        this.templateItemTest = this.level.recipeAccess().propertySet(RecipePropertySet.SMITHING_TEMPLATE);
        this.additionItemTest = this.level.recipeAccess().propertySet(RecipePropertySet.SMITHING_ADDITION);
        this.addMachine();
        this.resultSlot = this.addSlot(new ReadOnlySlot(new SimpleContainer(1), 0, 106, 48));

        this.onChanged();
        this.addSlotListener(this);
    }

    @Override
    protected int get_te_inventory_slot_count() {
        return 3;
    }

    protected void addMachine() {
        ItemStacksResourceHandler handler = this.blockEntity.getItemHandler();
        this.addSlot(new ResourceHandlerSlot(handler, handler::set, 0, 8, 48, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(handler, handler::set, 1, 44, 48, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(handler, handler::set, 2, 62, 48, Slot.Section.INPUT));
    }

    @Override
    protected void onChanged() {
        if (!this.level.isClientSide()) this.resultSlot.set(this.blockEntity.getResult());
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
            ContainerLevelAccess.create(this.level, this.blockEntity.getPos()),
            player,
            AddonBlocks.AUTO_ROYAL_SMITHING_TABLE_BLOCK.get()
        );
    }

    // 移动物品到可用槽位
    protected boolean moveItemToActiveSlot(ItemStack stack) {
        int start_index = TE_INVENTORY_FIRST_SLOT_INDEX;
        int count = stack.getCount();
        // 检查是否为模板材料
        if (this.templateItemTest.test(stack)) {
            this.moveItemStackTo(stack, start_index, start_index + 1, false);
        }
        // 检查是否为基础物品
        else if (this.baseItemTest.test(stack)) {
            this.moveItemStackTo(stack, start_index + 1, start_index + 2, false);
        }
        // 检查是否为添加材料
        else if (this.additionItemTest.test(stack)) {
            this.moveItemStackTo(stack, start_index + 2, start_index + 3, false);
        }
        return stack.getCount() < count;
    }
}
