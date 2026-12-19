package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonMenuTypes;
import dev.anvilcraft.pigsplus.inventory.AutoJewelCraftingMenu;
import dev.dubhe.anvilcraft.init.recipe.ModRecipeTypes;
import dev.dubhe.anvilcraft.recipe.JewelCraftingRecipe;
import dev.dubhe.anvilcraft.recipe.sync.RecipesRecord;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Getter
public class AutoJewelCraftingTableBlockEntity extends AutoMachineBlockEntity {
    private ItemStack resultStack = ItemStack.EMPTY;
    private @Nullable JewelCraftingRecipe resultRecipe = null;

    public AutoJewelCraftingTableBlockEntity(BlockEntityType<? extends BlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 5);
    }

    @Override
    protected ItemStacksResourceHandler createItemHandler(int size) {
        return new ItemStacksResourceHandler(size) {

            @Override
            public boolean isValid(int index, ItemResource resource) {
                if (resource.isEmpty()) return false;
                ItemResource source = index == 0 ? resource : this.getResource(0);
                JewelCraftingRecipe recipe = AutoJewelCraftingTableBlockEntity.this.findRecipe(source);
                if (recipe == null) return false;
                if (index == 0) return true;
                var ingredients = recipe.mergedIngredients();
                return index <= ingredients.size() && ingredients.get(index - 1).getKey().test(resource.toStack());
            }

            @Override
            protected void onContentsChanged(int slot, ItemStack stack) {
                AutoJewelCraftingTableBlockEntity.this.calcResult();
                AutoJewelCraftingTableBlockEntity.this.setChanged();
            }
        };
    }

    public void onContentChanged() {
        this.calcResult();
    }

    private @Nullable JewelCraftingRecipe findRecipe(ItemResource source) {
        if (this.level == null || source.isEmpty()) return null;
        return RecipesRecord.getRecipes(this.level).byType(ModRecipeTypes.JEWEL_CRAFTING.get()).stream()
            .map(RecipeHolder::value)
            .filter(recipe -> recipe.result().is(source.getItem()))
            .findFirst()
            .orElse(null);
    }

    private void calcResult() {
        this.resultStack = ItemStack.EMPTY;
        ItemResource source = this.itemHandler.getResource(0);
        this.resultRecipe = this.findRecipe(source);
        if (this.level == null || this.resultRecipe == null) return;
        var ingredients = this.resultRecipe.mergedIngredients();
        List<ItemStack> materialStack = new ArrayList<>(4);
        for (int i = 0; i < ingredients.size(); i++) {
            var entry = ingredients.get(i);
            ItemStack stack = this.itemHandler.getResource(i + 1).toStack(this.itemHandler.getAmountAsInt(i + 1));
            if (!entry.getKey().test(stack) || stack.getCount() < entry.getIntValue()) return;
            materialStack.add(stack);
        }
        var input = new JewelCraftingRecipe.Input(source.toStack(), materialStack);
        if (!this.resultRecipe.matches(input, this.level)) return;
        ItemStack result = this.resultRecipe.assemble(input);
        if (!result.isItemEnabled(this.level.enabledFeatures())) return;
        if (this.resultRecipe.hasVanishingCurse()) {
            ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(result.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
            enchantments.set(this.level.registryAccess().holderOrThrow(Enchantments.VANISHING_CURSE), 1);
            result.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        }
        this.resultStack = result;
    }

    @Override
    protected boolean work(Level level) {
        if (this.getGrid() == null || !this.getGrid().isWorking()) return false;
        this.calcResult();
        if (this.resultStack.isEmpty() || this.resultRecipe == null) return false;
        var ingredients = this.resultRecipe.mergedIngredients();
        if (!this.exportItem(this.resultStack.copy())) return false;
        try (Transaction transaction = Transaction.openRoot()) {
            for (int i = 0; i < ingredients.size(); i++) {
                int slot = i + 1;
                this.itemHandler.extract(slot, this.itemHandler.getResource(slot), ingredients.get(i).getIntValue(), transaction);
            }
            transaction.commit();
        }

        level.updateNeighborsAt(this.getBlockPos(), AddonBlocks.AUTO_JEWEL_CRAFTING_TABLE_BLOCK.get());
        return true;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("HasResultItemStack", !this.resultStack.isEmpty());
        if (!this.resultStack.isEmpty()) {
            output.store("ResultItemStack", ItemStack.OPTIONAL_CODEC, this.resultStack);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        if (input.getBooleanOr("HasResultItemStack", false)) {
            this.resultStack = input.read("ResultItemStack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        }
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        if (player.isSpectator()) return null;
        return new AutoJewelCraftingMenu(AddonMenuTypes.AUTO_JEWEL_CRAFTING.get(), i, inventory, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.anvilcraft_pigsplus.auto_jewel_crafting_table");
    }

    @Override
    public Block getBlock() {
        return AddonBlocks.AUTO_JEWEL_CRAFTING_TABLE_BLOCK.get();
    }
}
