package dev.anvilcraft.pigsplus.inventory;

import dev.dubhe.anvilcraft.api.itemhandler.ReadOnlyItemResourceHandler;
import dev.dubhe.anvilcraft.block.multipart.AbstractMultiPartBlock;
import dev.dubhe.anvilcraft.init.ModDataAttachments;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItemTags;
import dev.dubhe.anvilcraft.inventory.AdjacentSmithingMenu;
import dev.dubhe.anvilcraft.inventory.SmithingTemplateFavorites;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 支持多个模板槽从相邻容器临时借用锻造模板的菜单基类。
 *
 * <p>原版 AnvilCraft 的 {@link AdjacentSmithingMenu} 固定管理 0 号模板槽。本类继续继承它以复用
 * 模板目录扫描、收藏排序和网络同步，同时独立管理由子类声明的多个模板槽。</p>
 */
public abstract class BetterAdjacentSmithingMenu extends AdjacentSmithingMenu {
    private final Level templateLevel;
    private final Player menuPlayer;
    private final int[] templateSlots;
    private final List<@Nullable BorrowedTemplate> borrowedTemplates;
    private final DataSlot borrowedTemplateMask;
    private final DataSlot transcendenceFlag;

    @Nullable
    private List<ItemStack> unlimitedTemplates;

    @Nullable
    private BlockPos tablePos;

    protected BetterAdjacentSmithingMenu(
        MenuType<?> type,
        int containerId,
        Inventory playerInventory,
        ContainerLevelAccess access,
        ItemCombinerMenuSlotDefinition slotDefinition,
        int... templateSlots
    ) {
        super(type, containerId, playerInventory, access, slotDefinition);
        if (templateSlots.length == 0 || templateSlots.length > Integer.SIZE) {
            throw new IllegalArgumentException("Template slot count must be between 1 and " + Integer.SIZE);
        }
        this.templateLevel = playerInventory.player.level();
        this.menuPlayer = playerInventory.player;
        this.templateSlots = templateSlots.clone();
        this.validateTemplateSlots();
        this.borrowedTemplates = new ArrayList<>(templateSlots.length);
        for (int ignored : templateSlots) {
            this.borrowedTemplates.add(null);
        }
        this.borrowedTemplateMask = DataSlot.standalone();
        this.addDataSlot(this.borrowedTemplateMask);
        this.transcendenceFlag = DataSlot.standalone();
        this.addDataSlot(this.transcendenceFlag);
        access.execute((level, pos) -> this.tablePos = pos.immutable());
        this.updateTranscendenceNeighbor();
    }

    @Override
    public List<ItemStack> getAdjacentTemplates() {
        List<ItemStack> templates = new ArrayList<>(this.hasUnlimitedTemplateSource()
            ? this.collectUnlimitedTemplates() : super.getAdjacentTemplates());
        // 借用后来源容器可能已空，面板必须保留可点击的归还入口。
        for (int templateSlot : this.templateSlots) {
            ItemStack stack = this.inputSlots.getItem(templateSlot);
            if (!stack.isEmpty() && this.isBorrowedTemplateSlot(templateSlot)) {
                addUniqueTemplate(templates, stack);
            }
        }
        List<Identifier> favorites = this.getFavoriteTemplates();
        if (!favorites.isEmpty()) {
            templates.sort(Comparator.comparingInt(stack -> {
                int index = favorites.indexOf(itemId(stack));
                return index < 0 ? Integer.MAX_VALUE : index;
            }));
        }
        return templates;
    }

    /**
     * 相邻有超限锻造台时解锁全部模板。
     *
     * <p>模板面板同步的只是“目录”，真实的借用物品仍需从相邻容器取走。超限锻造台本身不提供任何容器，
     * 所以此处展示的每个模板都通过 {@link #tryBorrowFreeTemplate} 按模板种类“虚拟借用”，菜单关闭时统一
     * 丢弃，不会凭空生成或吞没物品。</p>
     */
    private boolean hasUnlimitedTemplateSource() {
        return this.transcendenceFlag.get() == 1;
    }

    /**
     * 扫描相邻方块，若存在超限锻造台则把标志位同步给客户端，让模板面板常驻显示。
     */
    private void updateTranscendenceNeighbor() {
        if (this.templateLevel.isClientSide()) return;
        boolean adjacent = this.hasTranscendenceNeighbor();
        boolean removed = !adjacent && this.hasUnlimitedTemplateSource();
        this.transcendenceFlag.set(adjacent ? 1 : 0);
        if (removed) {
            this.unlimitedTemplates = null;
            for (BorrowedTemplate template : this.borrowedTemplates) {
                if (template != null && template.sourcePos() == null) {
                    this.returnBorrowedTemplate(template, true);
                }
            }
        }
    }

    private boolean hasTranscendenceNeighbor() {
        if (this.tablePos == null) return false;
        for (Direction direction : Direction.values()) {
            if (this.templateLevel.getBlockState(this.tablePos.relative(direction)).is(ModBlocks.TRANSCENDENCE_SMITHING_TABLE.get())) {
                return true;
            }
        }
        return false;
    }

    private List<ItemStack> collectUnlimitedTemplates() {
        if (this.unlimitedTemplates == null) {
            this.unlimitedTemplates = BuiltInRegistries.ITEM.stream()
                .map(Item::getDefaultInstance)
                .filter(stack -> !stack.isEmpty())
                .filter(stack -> stack.isItemEnabled(this.templateLevel.enabledFeatures()))
                .filter(BetterAdjacentSmithingMenu::isTemplateItem)
                .filter(this::isUsableTemplate)
                .map(stack -> stack.copyWithCount(1))
                .toList();
        }
        return this.unlimitedTemplates.isEmpty() ? super.getAdjacentTemplates() : this.unlimitedTemplates;
    }

    private static boolean isTemplateItem(ItemStack stack) {
        return stack.getItem() instanceof SmithingTemplateItem || stack.is(ModItemTags.TEMPLATES);
    }

    /// 超限锻造台只提供虚拟模板目录，相邻容器里没有真实物品可借。
    /// 这里按模板种类把物品放入模板槽并标记为借用，关闭菜单时由
    /// [#returnBorrowedTemplate] 统一丢弃，避免凭空生成物品。
    private void tryBorrowFreeTemplate(int templateIndex, Identifier template) {
        if (!this.hasUnlimitedTemplateSource()) return;
        int inputSlot = this.templateSlots[templateIndex];
        ItemStack stack = BuiltInRegistries.ITEM.getValue(template).getDefaultInstance().copyWithCount(1);
        if (!isTemplateItem(stack) || !this.isUsableTemplate(stack)) return;
        this.borrowedTemplates.set(templateIndex, BorrowedTemplate.free(inputSlot, stack.copy()));
        this.setBorrowedTemplateSlot(templateIndex, true);
        this.inputSlots.setItem(inputSlot, stack);
    }

    @Override
    public boolean isBorrowedTemplate(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (int templateSlot : this.templateSlots) {
            ItemStack borrowedStack = this.inputSlots.getItem(templateSlot);
            if (this.isBorrowedTemplateSlot(templateSlot)
                && !borrowedStack.isEmpty()
                && stack.is(borrowedStack.getItem())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void broadcastChanges() {
        this.updateTranscendenceNeighbor();
        super.broadcastChanges();
    }

    @Override
    public boolean selectTemplateForTransfer(ServerPlayer player, ItemStack template) {
        if (player != this.menuPlayer || !this.stillValid(player) || !this.isUsableTemplate(template)) return false;
        this.updateTranscendenceNeighbor();
        for (int slot : this.templateSlots) {
            if (ItemStack.isSameItemSameComponents(this.inputSlots.getItem(slot), template)) return true;
        }
        int index = this.firstAvailableTemplateIndex();
        if (index < 0) return false;
        int slot = this.templateSlots[index];
        if (this.findBorrowedTemplate(itemId(template)) == null && this.containsVisibleTemplate(itemId(template))) {
            this.borrowTemplate(index, itemId(template));
            if (ItemStack.isSameItemSameComponents(this.inputSlots.getItem(slot), template)) return true;
            BorrowedTemplate borrowed = this.borrowedTemplates.get(index);
            if (borrowed != null) this.returnBorrowedTemplate(borrowed, true);
        }
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            if (!ItemStack.isSameItemSameComponents(player.getInventory().getItem(i), template)) continue;
            this.inputSlots.setItem(slot, player.getInventory().removeItem(i, 1));
            return true;
        }
        return false;
    }

    @Override
    public void handleTemplateAction(Player player, Identifier template, boolean toggleFavorite) {
        if (!(player instanceof ServerPlayer) || player != this.menuPlayer || this.tablePos == null || !this.stillValid(player)) return;
        this.updateTranscendenceNeighbor();
        if (!this.containsVisibleTemplate(template)) return;

        if (toggleFavorite) {
            SmithingTemplateFavorites favorites = player.getData(ModDataAttachments.SMITHING_TEMPLATE_FAVORITES);
            player.setData(ModDataAttachments.SMITHING_TEMPLATE_FAVORITES, favorites.toggle(template));
            return;
        }

        BorrowedTemplate borrowedTemplate = this.findBorrowedTemplate(template);
        if (borrowedTemplate != null) {
            this.returnBorrowedTemplate(borrowedTemplate, true);
            return;
        }

        int templateIndex = this.firstAvailableTemplateIndex();
        if (templateIndex >= 0) this.borrowTemplate(templateIndex, template);
    }

    private void borrowTemplate(int templateIndex, Identifier template) {
        ExtractedTemplate extracted = this.extractTemplate(template);
        if (extracted == null) {
            this.tryBorrowFreeTemplate(templateIndex, template);
            return;
        }

        int inputSlot = this.templateSlots[templateIndex];
        this.borrowedTemplates.set(templateIndex, new BorrowedTemplate(
            inputSlot,
            extracted.sourcePos(),
            extracted.sourceSlot(),
            extracted.stack().copyWithCount(1),
            extracted.sourceBlockEntity()
        ));
        this.setBorrowedTemplateSlot(templateIndex, true);
        this.inputSlots.setItem(inputSlot, extracted.stack());
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput clickType, Player player) {
        this.updateTranscendenceNeighbor();
        if (this.isBorrowedTemplateSlot(slotId)) return;
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (this.isBorrowedTemplateSlot(index)) return ItemStack.EMPTY;
        if (index > this.getResultSlot() && index < this.slots.size()) {
            ItemStack stack = this.getSlot(index).getItem();
            if (this.wouldMergeIntoBorrowedTemplate(stack)) return ItemStack.EMPTY;
        }
        return super.quickMoveStack(player, index);
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        if (this.isBorrowedTemplateSlot(slot)) return false;
        return slot.container != this.resultSlots && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return !this.isBorrowedTemplateSlot(slot) && super.canDragTo(slot);
    }

    @Override
    public void removed(Player player) {
        if (!this.templateLevel.isClientSide()) {
            for (BorrowedTemplate borrowedTemplate : new ArrayList<>(this.borrowedTemplates)) {
                if (borrowedTemplate != null) {
                    this.returnBorrowedTemplate(borrowedTemplate, false);
                }
            }
        }
        super.removed(player);
    }

    protected final boolean isBorrowedTemplateSlot(int slot) {
        int templateIndex = this.getTemplateIndex(slot);
        return templateIndex >= 0 && this.isBorrowedTemplateIndex(templateIndex);
    }

    private boolean isBorrowedTemplateSlot(Slot slot) {
        for (int templateSlot : this.templateSlots) {
            if (slot == this.getSlot(templateSlot)) {
                return this.isBorrowedTemplateSlot(templateSlot);
            }
        }
        return false;
    }

    private void validateTemplateSlots() {
        for (int index = 0; index < this.templateSlots.length; index++) {
            int slot = this.templateSlots[index];
            if (slot < 0 || slot >= this.getResultSlot()) {
                throw new IllegalArgumentException("Invalid template slot: " + slot);
            }
            for (int previous = 0; previous < index; previous++) {
                if (this.templateSlots[previous] == slot) {
                    throw new IllegalArgumentException("Duplicate template slot: " + slot);
                }
            }
        }
    }

    private boolean containsVisibleTemplate(Identifier template) {
        return this.getAdjacentTemplates().stream().anyMatch(stack -> matchesTemplate(stack, template));
    }

    private int firstAvailableTemplateIndex() {
        for (int index = 0; index < this.templateSlots.length; index++) {
            int slot = this.templateSlots[index];
            if (this.borrowedTemplates.get(index) == null && this.inputSlots.getItem(slot).isEmpty()) {
                return index;
            }
        }
        return -1;
    }

    @Nullable
    private BorrowedTemplate findBorrowedTemplate(Identifier template) {
        for (BorrowedTemplate borrowedTemplate : this.borrowedTemplates) {
            if (borrowedTemplate != null && itemId(borrowedTemplate.stack()).equals(template)) {
                return borrowedTemplate;
            }
        }
        return null;
    }

    private boolean wouldMergeIntoBorrowedTemplate(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (int templateSlot : this.templateSlots) {
            if (!this.isBorrowedTemplateSlot(templateSlot)) continue;
            ItemStack borrowedStack = this.inputSlots.getItem(templateSlot);
            if (ItemStack.isSameItemSameComponents(stack, borrowedStack)) return true;
        }
        return false;
    }

    private int getTemplateIndex(int slot) {
        for (int index = 0; index < this.templateSlots.length; index++) {
            if (this.templateSlots[index] == slot) return index;
        }
        return -1;
    }

    private boolean isBorrowedTemplateIndex(int templateIndex) {
        return (this.borrowedTemplateMask.get() & 1 << templateIndex) != 0;
    }

    private void setBorrowedTemplateSlot(int templateIndex, boolean borrowed) {
        int mask = this.borrowedTemplateMask.get();
        this.borrowedTemplateMask.set(
            borrowed ? mask | 1 << templateIndex : mask & ~(1 << templateIndex)
        );
    }

    @Nullable
    private ExtractedTemplate extractTemplate(Identifier template) {
        if (this.tablePos == null) return null;
        for (Direction direction : Direction.values()) {
            BlockPos sourcePos = this.tablePos.relative(direction);
            ResourceHandler<ItemResource> handler = this.getItemHandler(sourcePos);
            if (handler == null) continue;
            for (int slot = 0; slot < handler.size(); slot++) {
                ItemResource resource = handler.getResource(slot);
                if (resource.isEmpty()) continue;
                ItemStack stack = resource.toStack(1);
                if (!matchesTemplate(stack, template) || !this.isUsableTemplate(stack)) continue;
                BlockEntity source = this.sourceEntity(sourcePos);
                try (Transaction transaction = Transaction.openRoot()) {
                    int extracted = handler instanceof ReadOnlyItemResourceHandler readOnly
                        ? readOnly.extractBypass(slot, resource, 1, transaction)
                        : handler.extract(slot, resource, 1, transaction);
                    if (extracted != 1) continue;
                    transaction.commit();
                    return new ExtractedTemplate(sourcePos.immutable(), slot, stack, source);
                }
            }
        }
        return null;
    }

    private void returnBorrowedTemplate(BorrowedTemplate borrowedTemplate, boolean notifyMenu) {
        int inputSlot = borrowedTemplate.inputSlot();
        int templateIndex = this.getTemplateIndex(inputSlot);
        if (templateIndex < 0 || this.borrowedTemplates.get(templateIndex) != borrowedTemplate) return;

        ItemStack stack = this.inputSlots.getItem(inputSlot);
        this.borrowedTemplates.set(templateIndex, null);
        this.setBorrowedTemplateSlot(templateIndex, false);
        if (stack.isEmpty() || !ItemStack.isSameItemSameComponents(stack, borrowedTemplate.stack())) return;

        ItemStack returnedStack = stack.copyWithCount(1);
        if (stack.getCount() == 1) {
            if (notifyMenu) {
                this.inputSlots.setItem(inputSlot, ItemStack.EMPTY);
            } else {
                this.inputSlots.removeItemNoUpdate(inputSlot);
            }
        } else {
            stack.shrink(1);
            if (notifyMenu) {
                this.inputSlots.setItem(inputSlot, stack);
            }
        }

        if (borrowedTemplate.sourcePos() == null) return;
        ResourceHandler<ItemResource> handler =
            this.sourceEntity(borrowedTemplate.sourcePos()) == borrowedTemplate.sourceBlockEntity()
                ? this.getItemHandler(borrowedTemplate.sourcePos())
                : null;
        this.returnToHandlerOrDrop(handler, borrowedTemplate.sourceSlot(), returnedStack);
    }

    @Nullable
    private ResourceHandler<ItemResource> getItemHandler(BlockPos pos) {
        ResourceHandler<ItemResource> handler = this.templateLevel.getCapability(Capabilities.Item.BLOCK, pos, null);
        if (handler != null) return handler;
        if (this.templateLevel.getBlockEntity(pos) instanceof Container container) {
            return VanillaContainerWrapper.of(container);
        }
        return null;
    }

    @Nullable
    private BlockEntity sourceEntity(BlockPos pos) {
        BlockState state = this.templateLevel.getBlockState(pos);
        if (state.getBlock() instanceof AbstractMultiPartBlock<?> block) {
            pos = block.getMainPartPos(pos, state);
        }
        return this.templateLevel.getBlockEntity(pos);
    }

    private void returnToHandlerOrDrop(
        @Nullable ResourceHandler<ItemResource> handler, int preferredSlot, ItemStack stack
    ) {
        ItemStack remainder = stack;
        if (handler != null && preferredSlot >= 0 && preferredSlot < handler.size()) {
            remainder = insert(handler, preferredSlot, remainder);
        }
        if (handler != null && !(handler instanceof ReadOnlyItemResourceHandler) && !remainder.isEmpty()) {
            for (int slot = 0; slot < handler.size() && !remainder.isEmpty(); slot++) {
                if (slot == preferredSlot) continue;
                remainder = insert(handler, slot, remainder);
            }
        }
        if (remainder.isEmpty()) return;
        BlockPos dropPos = this.tablePos == null ? this.menuPlayer.blockPosition() : this.tablePos;
        Containers.dropItemStack(
            this.templateLevel,
            dropPos.getX() + 0.5,
            dropPos.getY() + 1.0,
            dropPos.getZ() + 0.5,
            remainder
        );
    }

    private static ItemStack insert(ResourceHandler<ItemResource> handler, int slot, ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler instanceof ReadOnlyItemResourceHandler readOnly
                ? readOnly.insertBypass(slot, ItemResource.of(stack), stack.getCount(), transaction)
                : handler.insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
            if (inserted > 0) transaction.commit();
            return inserted == stack.getCount()
                ? ItemStack.EMPTY
                : stack.copyWithCount(stack.getCount() - inserted);
        }
    }

    private static boolean matchesTemplate(ItemStack stack, Identifier template) {
        return !stack.isEmpty() && itemId(stack).equals(template);
    }

    private static Identifier itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    private static void addUniqueTemplate(List<ItemStack> templates, ItemStack stack) {
        if (templates.stream().anyMatch(existing -> existing.is(stack.getItem()))) return;
        templates.add(stack.copyWithCount(1));
    }

    private record BorrowedTemplate(
        int inputSlot,
        @Nullable BlockPos sourcePos,
        int sourceSlot,
        ItemStack stack,
        @Nullable BlockEntity sourceBlockEntity
    ) {
        private static BorrowedTemplate free(int inputSlot, ItemStack stack) {
            return new BorrowedTemplate(inputSlot, null, -1, stack, null);
        }
    }

    private record ExtractedTemplate(
        BlockPos sourcePos,
        int sourceSlot,
        ItemStack stack,
        @Nullable BlockEntity sourceBlockEntity
    ) {
    }
}
