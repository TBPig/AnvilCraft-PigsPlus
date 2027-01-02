package dev.anvilcraft.pigsplus.item;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.init.AddonDataComponents;
import dev.anvilcraft.pigsplus.init.AddonMenuTypes;
import dev.anvilcraft.pigsplus.inventory.GridAdapterMenu;
import dev.anvilcraft.pigsplus.network.GridAdapterInitPacket;
import dev.anvilcraft.pigsplus.wireless.GridAdapterManager;
import dev.dubhe.anvilcraft.api.tooltip.providers.IItemTooltipProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.function.Consumer;

public class GridAdapterItem extends Item implements IItemTooltipProvider {
    public static final int INPUT_MODE = 1; // kW -> FE
    public static final int OUTPUT_MODE = 2; // FE -> kW
    public static final int DEFAULT_POWER = 16; // 16kW

    public GridAdapterItem(Properties properties) {
        super(properties);
    }

    public static int getMode(ItemStack stack) {
        Float mode = stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).getFloat(0);
        return mode != null && mode >= OUTPUT_MODE ? OUTPUT_MODE : INPUT_MODE;
    }

    public static void setMode(Player player, int mode) {
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!(stack.getItem() instanceof GridAdapterItem)) return;
        setMode(stack, mode);
    }

    public static void setMode(ItemStack stack, int mode) {
        CustomModelData data = stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(
            List.of((float) Math.clamp(mode, INPUT_MODE, OUTPUT_MODE)), data.flags(), data.strings(), data.colors()
        ));
    }

    public static int getMaxPower() {
        return Math.max(1, AnvilCraftPigsPlus.CONFIG.gridAdapterMaxPowerConversion);
    }

    public static int getPower(ItemStack stack) {
        return Math.clamp(
            stack.getOrDefault(AddonDataComponents.GRID_ADAPTER_POWER, DEFAULT_POWER),
            1,
            getMaxPower()
        );
    }

    public static void setPower(ItemStack stack, int power) {
        stack.set(
            AddonDataComponents.GRID_ADAPTER_POWER,
            Math.clamp(power, 1, getMaxPower())
        );
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getHand() != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.SUCCESS;
        Level level = context.getLevel();

        if (!player.isShiftKeyDown()) {
            openConfigScreen(level, player);
            return InteractionResult.SUCCESS;
        } else {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;

            GridAdapterManager.toggle(
                serverLevel,
                context.getClickedPos(),
                context.getClickedFace(),
                getMode(context.getItemInHand()),
                getPower(context.getItemInHand()),
                player
            );
            return InteractionResult.SUCCESS;
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        openConfigScreen(level, player);
        return InteractionResult.SUCCESS;
    }

    private static void openConfigScreen(Level level, Player player) {
        if (level.isClientSide()) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!(stack.getItem() instanceof GridAdapterItem)) return;

        AddonMenuTypes.open(
            serverPlayer,
            new SimpleMenuProvider(
                (id, inventory, ignored) -> new GridAdapterMenu(id),
                Component.translatable("screen.anvilcraft_pigsplus.grid_adapter.title")
            )
        );
        PacketDistributor.sendToPlayer(
            serverPlayer,
            new GridAdapterInitPacket(getPower(stack), getMaxPower())
        );
    }

    @Override
    public void appendItemTooltip(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        int mode = getMode(stack);
        String modeKey = mode == OUTPUT_MODE
                         ? "screen.anvilcraft_pigsplus.grid_adapter.output"
                         : "screen.anvilcraft_pigsplus.grid_adapter.input";
        tooltipComponents.accept(Component.translatable(
            "tooltip.anvilcraft_pigsplus.grid_adapter.mode",
            Component.translatable(modeKey)
        ).withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.translatable(
            "tooltip.anvilcraft_pigsplus.grid_adapter.use",
            Component.keybind("key.anvilcraft.switch_tool_mode")
        ).withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.translatable(
            "tooltip.anvilcraft_pigsplus.grid_adapter.power",
            getPower(stack),
            getMaxPower()
        ).withStyle(ChatFormatting.GRAY));
    }
}
