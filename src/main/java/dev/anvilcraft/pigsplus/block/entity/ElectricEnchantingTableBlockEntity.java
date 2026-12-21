package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.block.ElectricEnchantingTableBlock;
import dev.anvilcraft.pigsplus.util.ChiseledBookShelfUtil;
import dev.anvilcraft.pigsplus.util.ExpUtil;
import dev.anvilcraft.pigsplus.util.FluidUtil;
import dev.anvilcraft.pigsplus.util.ParticleUtil;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.api.itemhandler.FilteredItemStackHandler;
import dev.dubhe.anvilcraft.api.itemhandler.IItemResourceHandlerHolder;
import dev.dubhe.anvilcraft.api.power.IPowerConsumer;
import dev.dubhe.anvilcraft.api.power.PowerGrid;
import dev.dubhe.anvilcraft.block.entity.IFilterBlockEntity;
import dev.dubhe.anvilcraft.init.block.ModFluidTags;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Redstone;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static dev.anvilcraft.pigsplus.AnvilCraftPigsPlus.CONFIG;

public class ElectricEnchantingTableBlockEntity extends BlockEntity
    implements IPowerConsumer, IFilterBlockEntity, IItemResourceHandlerHolder {
    public Map<Holder<Enchantment>, Integer> enchantments = new HashMap<>();
    @Getter
    private int needXpLiquid = 0;
    @Getter
    private int absorbedXpLiquid = 0;
    @Getter
    private double decreaseRate = 1.0;
    private int signalCache = 0;
    @Getter
    private final FilteredItemStackHandler itemHandler = new FilteredItemStackHandler(3) {

        @Override
        public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
            if (slot != 0 || !this.getResource(0).isEmpty()) return 0;
            return super.insert(slot, resource, Math.min(amount, 1), transaction);
        }

        @Override
        public boolean isValid(int slot, ItemResource resource) {
            return slot == 0 && EnchantmentHelper.canStoreEnchantments(resource.toStack());
        }

        @Override
        public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction) {
            return slot == 2 ? super.extract(slot, resource, amount, transaction) : 0;
        }

        @Override
        protected void onContentsChanged(int slot, ItemStack previousContents) {
            super.onContentsChanged(slot, previousContents);
            ElectricEnchantingTableBlockEntity.this.syncContents();
        }
    };

    @Getter
    @Setter
    private @Nullable PowerGrid grid;

    public ElectricEnchantingTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.itemHandler.serialize(output.child("Depository"));
        output.putDouble("decreaseRate", this.decreaseRate);
        output.putInt("needXpLiquid", this.needXpLiquid);
        output.putInt("absorbedXpLiquid", this.absorbedXpLiquid);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.itemHandler.deserialize(input.childOrEmpty("Depository"));
        this.decreaseRate = input.getDoubleOr("decreaseRate", 1);
        this.needXpLiquid = input.getIntOr("needXpLiquid", 0);
        this.absorbedXpLiquid = input.getIntOr("absorbedXpLiquid", 0);
    }

    private void syncContents() {
        if (!(this.level instanceof ServerLevel server)) return;
        this.setChanged();
        server.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level instanceof ServerLevel server) {
            Containers.dropContents(server, pos, this.itemHandler.getStacks());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider provider) {
        return this.saveWithoutMetadata(provider);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void gridTick() {
        if (this.level == null || this.level.isClientSide()) return;
        this.decreaseRate = this.calcDecreaseRate();
    }

    /**
     * 电力附魔台逻辑
     */
    public void tick(Level level1, BlockPos blockPos) {
        this.flushState(level1, blockPos);
        if (!(level1 instanceof ServerLevel serverLevel)) return;
        if (this.grid == null || !this.grid.isWorking()) return;
        if (level1.getBlockState(blockPos).getValue(ElectricEnchantingTableBlock.POWERED)) return;

        if (!this.itemHandler.getResource(0).isEmpty() && this.itemHandler.getResource(1).isEmpty()) {
            this.input();
        }

        if (this.isEnchanting() && !this.itemHandler.getResource(1).isEmpty()) {
            this.absorbXP(serverLevel);
            this.tryEnchant(serverLevel);
        }

        if (!this.isEnchanting() && !this.itemHandler.getResource(1).isEmpty() && this.itemHandler.getResource(2).isEmpty()) {
            this.output();
        }

        int signal = this.getAnalogRedstoneSignal();
        if (this.signalCache != signal) {
            this.signalCache = signal;
            level1.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
        }
    }

    protected void input() {
        this.itemHandler.set(1, this.itemHandler.getResource(0), 1);
        this.itemHandler.set(0, ItemResource.EMPTY, 0);
        this.refresh();
    }

    protected void refresh() {
        this.enchantments = this.getEnchantment();
        this.decreaseRate = this.calcDecreaseRate();
        this.needXpLiquid = (int) Math.ceil(calcCostXpLiqiud(this.enchantments) * this.decreaseRate);
    }

    protected void absorbXP(ServerLevel level) {
        for (BlockPos blockPos : ElectricEnchantingTableBlock.BOOKSHELF_OFFSETS) {
            if (this.absorbedXpLiquid >= this.needXpLiquid) break;
            BlockPos blockPos1 = this.getBlockPos().offset(blockPos);
            if (!(level.getBlockEntity(blockPos1) instanceof ExperienceInterfaceBlockEntity xpInterface)) continue;
            ResourceHandler<FluidResource> handler = xpInterface.getHandler();
            if (handler == null) continue;

            int onceNeedXpLiquid = this.needXpLiquid - this.absorbedXpLiquid;
            onceNeedXpLiquid = Math.clamp(onceNeedXpLiquid, 0, CONFIG.electricEnchantingTable.fluidComsumeSpeed);

            int accepted;
            try (Transaction transaction = Transaction.openRoot()) {
                accepted = FluidUtil.drain(handler, ModFluidTags.EXPERIENCE, onceNeedXpLiquid, transaction);
                if (accepted == 0) continue;
                transaction.commit();
            }
            ParticleUtil.sendParticle(level, blockPos1, this.getBlockPos());
            this.absorbedXpLiquid += accepted;
            this.setChanged();
        }
    }

    protected void tryEnchant(ServerLevel level) {
        if (this.absorbedXpLiquid < this.needXpLiquid) return;
        this.refresh();

        if (this.absorbedXpLiquid < this.needXpLiquid) return;
        this.absorbedXpLiquid -= this.needXpLiquid;
        this.needXpLiquid = 0;
        level.playSound(
            null,
            this.getBlockPos(),
            SoundEvents.ENCHANTMENT_TABLE_USE,
            SoundSource.BLOCKS,
            1.0F,
            level.getRandom().nextFloat() * 0.1F + 0.9F
        );


        ItemStack stack = this.itemHandler.getResource(1).toStack();
        if (stack.isEmpty()) return;

        ItemStack transformed = this.enchant(stack);
        this.itemHandler.set(1, ItemResource.of(transformed), 1);
    }

    protected double calcDecreaseRate() {
        if (this.level == null) return 0;
        float enchantPower = 0;
        for (BlockPos blockPos : ElectricEnchantingTableBlock.BOOKSHELF_OFFSETS) {
            BlockPos bookshelfPos = this.getBlockPos().offset(blockPos);
            enchantPower += this.level.getBlockState(bookshelfPos).getEnchantPowerBonus(this.level, bookshelfPos);
        }
        return 1 / (1 + CONFIG.electricEnchantingTable.decreaseRate * enchantPower);
    }

    protected Map<Holder<Enchantment>, Integer> getEnchantment() {
        Map<Holder<Enchantment>, Integer> enchantments = new HashMap<>();
        if (this.level == null) return enchantments;
        List<Object2IntMap.Entry<Holder<Enchantment>>> enchants = ChiseledBookShelfUtil.countEnchantmentsInArea(
            this.level,
            this.getBlockPos(),
            ElectricEnchantingTableBlock.BOOKSHELF_OFFSETS
        );

        // 遍历所有附魔并保留最高等级
        for (Object2IntMap.Entry<Holder<Enchantment>> enchantment : enchants) {
            int currentLevel = enchantment.getIntValue();
            Holder<Enchantment> enchantmentType = enchantment.getKey();
            enchantments.merge(enchantmentType, currentLevel, Math::max);
        }
        return enchantments;
    }

    public static int calcCostXpLiqiud(Map<Holder<Enchantment>, Integer> enchantments) {
        return ExpUtil.getFLuidFromXp(calcCostXp(enchantments));

    }

    public static int calcCostXp(Map<Holder<Enchantment>, Integer> enchantments) {
        int xpLevelCost = 0;
        for (Map.Entry<Holder<Enchantment>, Integer> entry : enchantments.entrySet()) {
            Holder<Enchantment> enchantmentType = entry.getKey();
            int anvilCost = enchantmentType.value().getAnvilCost();
            int level = entry.getValue();
            xpLevelCost += anvilCost * level;

            // 负值可能是数据溢出，设为最大值
            if (xpLevelCost < 0) {
                xpLevelCost = Integer.MAX_VALUE;
                break;
            }
        }
        return ExpUtil.getXpfromAllLevel(xpLevelCost);
    }

    protected ItemStack enchant(ItemStack stack) {
        ItemStack result = stack.copy();
        if (this.enchantments.isEmpty()) return result;

        if (result.is(Items.BOOK)) {
            result = stack.transmuteCopy(Items.ENCHANTED_BOOK);
        }

        ItemEnchantments.Mutable resultEnchantments =
            new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(result));
        for (Map.Entry<Holder<Enchantment>, Integer> entry : this.enchantments.entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            int newLevel = entry.getValue();
            int oldLevel = resultEnchantments.getLevel(enchantment);
            int combinedLevel = (oldLevel == newLevel) ? newLevel + 1 : Math.max(oldLevel, newLevel);
            if (!AnvilCraft.CONFIG.equipment.transcendenceAnvilBeyondMaxLevel && combinedLevel > enchantment.value().getMaxLevel()) {
                combinedLevel = enchantment.value().getMaxLevel();
            }

            resultEnchantments.set(enchantment, combinedLevel);
        }

        EnchantmentHelper.setEnchantments(result, resultEnchantments.toImmutable());
        return result;
    }

    protected void output() {
        this.itemHandler.set(2, this.itemHandler.getResource(1), 1);
        this.itemHandler.set(1, ItemResource.EMPTY, 0);
    }

    public ItemStack getDisplayItemStack() {
        for (int i = 2; i >= 0; i--) {
            if (!this.itemHandler.getResource(i).isEmpty()) {
                return this.itemHandler.getResource(i).toStack();
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public BlockPos getPos() {
        return this.getBlockPos();
    }

    @Override
    public @Nullable Level getCurrentLevel() {
        return this.getLevel();
    }

    @Override
    public int getInputPower() {
        return this.getBlockState().getValue(ElectricEnchantingTableBlock.POWERED) ? 0 : CONFIG.electricEnchantingTable.power;
    }

    public double getProgress() {
        if (this.needXpLiquid > 0) return (double) this.absorbedXpLiquid / this.needXpLiquid;
        return 0;
    }

    public int getAnalogRedstoneSignal() {
        if (this.itemHandler.getResource(0).isEmpty() && this.itemHandler.getResource(1).isEmpty()) return 0;
        return (int) Math.round(this.getProgress() * Redstone.SIGNAL_MAX);
    }

    @Override
    public FilteredItemStackHandler getFilteredItemStackHandler() {
        return this.itemHandler;
    }

    @Override
    public boolean isFilterEnabled() {
        return true;
    }

    @Override
    public boolean isSlotDisabled(int slot) {
        return this.isEnchanting();
    }

    public boolean isEnchanting() {
        return this.needXpLiquid > 0;
    }
}
