package dev.anvilcraft.pigsplus.block.entity;

import dev.anvilcraft.pigsplus.block.ExperienceInterfaceBlock;
import dev.anvilcraft.pigsplus.inventory.ExperienceInterfaceMenu;
import dev.anvilcraft.pigsplus.util.ExpUtil;
import dev.anvilcraft.pigsplus.util.FluidUtil;
import dev.anvilcraft.pigsplus.util.ParticleUtil;
import dev.dubhe.anvilcraft.init.block.ModFluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import static dev.anvilcraft.pigsplus.AnvilCraftPigsPlus.CONFIG;

public class ExperienceInterfaceBlockEntity extends BlockEntity implements MenuProvider {
    private static final int SEARCH_RADIUS = 2;
    private static final int SCAN_COOLDOWN = 40;

    private int xpTarget = 30;
    private int cooldown = 0;

    public ExperienceInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.cooldown = input.getIntOr("Cooldown", 0);
        this.xpTarget = Math.max(0, input.getIntOr("XpTarget", 30));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Cooldown", this.cooldown);
        output.putInt("XpTarget", this.xpTarget);
    }

    public int getXpTarget() {
        return this.xpTarget;
    }

    public void setXpTarget(int xpTarget) {
        this.xpTarget = Math.max(0, xpTarget);
        this.setChanged();
    }

    public void tick(Level level) {
        if (!(level instanceof ServerLevel serverLevel) || --this.cooldown > 0) return;
        this.cooldown = SCAN_COOLDOWN;
        ResourceHandler<FluidResource> handler = this.getHandler();
        if (handler == null) return;

        AABB searchBox = new AABB(this.getBlockPos()).inflate(SEARCH_RADIUS);
        int target = ExpUtil.getXpfromAllLevel(this.xpTarget);
        for (Player player : level.getEntitiesOfClass(Player.class, searchBox)) {
            if (player.isRemoved() || player.isSpectator()) continue;
            this.transferExperience(serverLevel, player, handler, ExpUtil.getPlayerXp(player) - target);
        }
    }

    private void transferExperience(ServerLevel level, Player player, ResourceHandler<FluidResource> handler, int difference) {
        if (difference == 0) return;
        boolean absorb = difference > 0;
        int xp = Math.min(Math.abs(difference), Math.max(1, CONFIG.experienceInterfaceMaxTransfer));
        int requested = ExpUtil.getFLuidFromXp(xp);
        int amount;
        try (Transaction simulation = Transaction.openRoot()) {
            amount = ExpUtil.XpRound(absorb
                ? FluidUtil.fill(handler, ModFluidTags.EXPERIENCE, requested, simulation)
                : FluidUtil.drain(handler, ModFluidTags.EXPERIENCE, requested, simulation));
        }
        if (amount == 0) return;

        try (Transaction transaction = Transaction.openRoot()) {
            int transferred = absorb
                ? FluidUtil.fill(handler, ModFluidTags.EXPERIENCE, amount, transaction)
                : FluidUtil.drain(handler, ModFluidTags.EXPERIENCE, amount, transaction);
            if (transferred != amount) return;
            transaction.commit();
        }
        player.giveExperiencePoints(ExpUtil.getXpFromFluid(amount) * (absorb ? -1 : 1));
        Vec3 center = Vec3.atCenterOf(this.getBlockPos());
        Vec3 position = player.position();
        int particles = Math.min(10, amount / Math.max(1, CONFIG.electricEnchantingTable.fluidComsumeSpeed));
        for (int i = 0; i < particles; i++) {
            ParticleUtil.sendParticle(level, absorb ? position : center, absorb ? center : position);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.anvilcraft_pigsplus.experience_interface");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        if (player.isSpectator()) return null;
        return new ExperienceInterfaceMenu(i, this::setXpTarget);
    }

    public @Nullable ResourceHandler<FluidResource> getHandler() {
        if (this.level == null) return null;
        Direction direction = this.getBlockState().getValue(ExperienceInterfaceBlock.FACING);
        BlockPos targetPos = this.getBlockPos().relative(direction.getOpposite());
        return this.level.getCapability(
            Capabilities.Fluid.BLOCK,
            targetPos,
            this.level.getBlockState(targetPos),
            this.level.getBlockEntity(targetPos),
            direction
        );
    }
}

