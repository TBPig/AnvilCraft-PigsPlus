package dev.anvilcraft.pigsplus.inventory;

import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonMenuTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.List;

public class ChainSmithingMenu extends BetterAdjacentSmithingMenu {
    private final Level level;
    private final List<RecipeHolder<SmithingRecipe>> selectedRecipes = new ArrayList<>();
    private final List<SmithingRecipeInput> recipeInputs = new ArrayList<>();
    private final List<Integer> usedAdditionSlots = new ArrayList<>();

    public static final int MAX = 4;

    public ChainSmithingMenu(MenuType<ChainSmithingMenu> type, int containerId, Inventory playerInventory) {
        this(type, containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public ChainSmithingMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        this(AddonMenuTypes.CHAIN_SMITHING.get(), containerId, playerInventory, access);
    }

    /**
     * 连锁锻造台菜单
     *
     * @param type            类型
     * @param containerId     容器id
     * @param playerInventory 背包
     * @param access          检查
     */
    public ChainSmithingMenu(
        MenuType<ChainSmithingMenu> type, int containerId, Inventory playerInventory, ContainerLevelAccess access
    ) {
        super(type, containerId, playerInventory, access,
            createInputSlotDefinitions(playerInventory.player.level().recipeAccess()), 0, 1, 2, 3);
        this.level = playerInventory.player.level();
    }

    private static ItemCombinerMenuSlotDefinition createInputSlotDefinitions(RecipeAccess recipes) {
        RecipePropertySet template = recipes.propertySet(RecipePropertySet.SMITHING_TEMPLATE);
        RecipePropertySet base = recipes.propertySet(RecipePropertySet.SMITHING_BASE);
        RecipePropertySet addition = recipes.propertySet(RecipePropertySet.SMITHING_ADDITION);
        return ItemCombinerMenuSlotDefinition.create()
            .withSlot(0, 8, 29, template::test)
            .withSlot(1, 27, 29, template::test)
            .withSlot(2, 8, 48, template::test)
            .withSlot(3, 27, 48, template::test)
            .withSlot(4, 60, 38, base::test)
            .withSlot(5, 93, 29, addition::test)
            .withSlot(6, 112, 29, addition::test)
            .withSlot(7, 93, 48, addition::test)
            .withSlot(8, 112, 48, addition::test)
            .withResultSlot(9, 152, 38)
            .build();
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(AddonBlocks.CHAIN_SMITHING_TABLE_BLOCK.get());
    }

    @Override
    protected boolean isUsableTemplate(ItemStack stack) {
        return this.getSlot(0).mayPlace(stack);
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasStack) {
        if (this.level.isClientSide()) return hasStack;
        if (!hasStack || this.selectedRecipes.isEmpty()) return false;
        for (int i = 0; i < this.selectedRecipes.size(); i++) {
            if (!this.selectedRecipes.get(i).value().matches(this.recipeInputs.get(i), this.level)) {
                return false;
            }
        }
        return this.hasSelectedTemplatesForRecipes();
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
        stack.onCraftedBy(player, stack.getCount());
        this.resultSlots.awardUsedRecipes(player, this.getRelevantItems());

        // Changing the base slot recalculates the recipe and clears the list.
        List<Integer> additions = List.copyOf(this.usedAdditionSlots);
        this.shrinkStackInSlot(4);
        for (int usedAdditionSlot : additions) {
            this.shrinkStackInSlot(usedAdditionSlot);
        }
        this.access.execute((level, blockPos) -> level.levelEvent(1044, blockPos, 0));
    }

    private @Unmodifiable List<ItemStack> getRelevantItems() {
        return List.of(
            this.inputSlots.getItem(0),
            this.inputSlots.getItem(1),
            this.inputSlots.getItem(2),
            this.inputSlots.getItem(3),
            this.inputSlots.getItem(4),
            this.inputSlots.getItem(5),
            this.inputSlots.getItem(6),
            this.inputSlots.getItem(7),
            this.inputSlots.getItem(8)
        );
    }

    private void shrinkStackInSlot(int index) {
        ItemStack itemStack = this.inputSlots.getItem(index);
        if (!itemStack.isEmpty()) {
            itemStack.shrink(1);
            this.inputSlots.setItem(index, itemStack);
        }
    }

    @Override
    public void createResult() {
        if (!(this.level instanceof ServerLevel serverLevel)) return;
        this.resultSlots.setRecipeUsed(null);
        this.resultSlots.setItem(0, ItemStack.EMPTY);
        this.selectedRecipes.clear();
        this.recipeInputs.clear();
        this.usedAdditionSlots.clear();

        // 检查是否有模板、基础物品和材料
        ItemStack baseItem = this.inputSlots.getItem(4);

        List<ItemStack> templates = this.collectAvailableTemplates();

        List<Integer> additionSlots = new ArrayList<>();
        for (int i = 5; i < 9; i++) {
            if (!this.inputSlots.getItem(i).isEmpty()) additionSlots.add(i);
        }
        if (templates.isEmpty() || baseItem.isEmpty() || additionSlots.isEmpty()) return;

        // 判断配方是否存在并更新槽位列表，如果存在便会添加配方并设置结果
        ItemStack resultItem = ItemStack.EMPTY;
        while (true) {
            ItemStack newItem = this.findAndRemoveUsedSlots(serverLevel, templates, baseItem, additionSlots);
            if (newItem.isEmpty()) break;
            baseItem = newItem;
            resultItem = newItem;
        }
        // 设置最终结果
        if (!resultItem.isEmpty()) {
            this.resultSlots.setItem(0, resultItem);
        }
    }

    /**
     * 查找配方并从搜索槽位中移除已使用的槽位
     *
     * @param templates     模板列表
     * @param baseItem      基础物品
     * @param additionSlots 材料槽位列表
     * @return 合成结果，如果无匹配配方则返回空物品
     */
    private ItemStack findAndRemoveUsedSlots(
        ServerLevel serverLevel, List<ItemStack> templates, ItemStack baseItem, List<Integer> additionSlots
    ) {
        for (int templateIndex = 0; templateIndex < templates.size(); templateIndex++) {
            ItemStack template = templates.get(templateIndex);
            for (int additionIndex = 0; additionIndex < additionSlots.size(); additionIndex++) {
                Integer additionSlot = additionSlots.get(additionIndex);
                SmithingRecipeInput input =
                    new SmithingRecipeInput(template, baseItem, this.inputSlots.getItem(additionSlot));
                var match = serverLevel.recipeAccess().getRecipeFor(RecipeType.SMITHING, input, serverLevel);
                if (match.isEmpty()) continue;
                RecipeHolder<SmithingRecipe> recipe = match.get();
                ItemStack result = recipe.value().assemble(input);
                if (result.isEmpty() || !result.isItemEnabled(serverLevel.enabledFeatures())) continue;
                templates.remove(templateIndex);
                additionSlots.remove(additionIndex);
                this.usedAdditionSlots.add(additionSlot);
                this.selectedRecipes.add(recipe);
                this.recipeInputs.add(input);
                this.resultSlots.setRecipeUsed(recipe);
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 收集菜单内四个模板槽的模板副本。
     *
     * <p>配方搜索会从这个列表中移除已使用模板，所以这里统一复制为单个物品，避免修改真实槽位。</p>
     */
    private List<ItemStack> collectAvailableTemplates() {
        List<ItemStack> templates = new ArrayList<>();
        for (int i = 0; i < MAX; i++) {
            ItemStack stack = this.inputSlots.getItem(i);
            if (!stack.isEmpty()) {
                templates.add(stack.copyWithCount(1));
            }
        }
        return templates;
    }

    /**
     * 校验当前结果使用过的每个模板仍然位于模板槽。
     *
     * <p>借用模板已经被实际放入 0-3 号输入槽；这里按数量扣除匹配项，防止一次结果重复使用同一个模板槽。</p>
     */
    private boolean hasSelectedTemplatesForRecipes() {
        List<ItemStack> templates = this.collectAvailableTemplates();
        for (SmithingRecipeInput input : this.recipeInputs) {
            if (!removeMatchingTemplate(templates, input.template())) return false;
        }
        return true;
    }

    /**
     * 从可用模板列表中移除一个与目标完全一致的模板。
     *
     * <p>连锁锻造同一次输出中不能无限复用同一个相邻模板物品，移除后可正确模拟模板数量。</p>
     */
    private static boolean removeMatchingTemplate(List<ItemStack> templates, ItemStack target) {
        ItemStack expected = target.copyWithCount(1);
        for (int i = 0; i < templates.size(); i++) {
            if (ItemStack.isSameItemSameComponents(templates.get(i), expected)) {
                templates.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canMoveIntoInputSlots(ItemStack stack) {
        return this.isUsableTemplate(stack) || this.getSlot(4).mayPlace(stack) || this.getSlot(5).mayPlace(stack);
    }
}
