package dev.anvilcraft.pigsplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntityEntry;
import dev.anvilcraft.pigsplus.block.entity.AdjustablePowerConverterBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.AutoAnvilDropperBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.AutoJewelCraftingTableBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.AutoRoyalGrindstoneBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.AutoRoyalSmithingTableBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.BeamHeatConverterBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.ElectricEnchantingTableBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.EnchantedGeneratorBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.ExperienceInterfaceBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.MemoryBlockComparatorBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.PecisionMagneticPivotBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.ReverseOverflowChuteBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.SensingAnvilDropperBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.SoulboundCampfireBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.WirelessTransmitterBlockEntity;
import dev.anvilcraft.pigsplus.client.renderer.blockentity.AdjustablePowerConverterRenderer;
import dev.anvilcraft.pigsplus.client.renderer.blockentity.ElectricEnchantingTableRenderer;
import dev.anvilcraft.pigsplus.client.renderer.blockentity.EnchantedGeneratorRenderer;
import dev.anvilcraft.pigsplus.client.renderer.blockentity.SoulboundCampfireRenderer;
import dev.dubhe.anvilcraft.client.renderer.blockentity.LaserBlockRenderer;

import static dev.anvilcraft.pigsplus.AnvilCraftPigsPlus.REGISTRATE;

public class AddonBlockEntities {
    public static final BlockEntityEntry<AutoAnvilDropperBlockEntity> AUTO_ANVIL_DROPPER =
        REGISTRATE.blockEntity("auto_anvil_dropper", AutoAnvilDropperBlockEntity::new)
            .validBlock(AddonBlocks.AUTO_ANVIL_DROPPER)
            .register();

    public static final BlockEntityEntry<SensingAnvilDropperBlockEntity> SENSING_ANVIL_DROPPER =
        REGISTRATE.blockEntity("sensing_anvil_dropper", SensingAnvilDropperBlockEntity::new)
            .validBlock(AddonBlocks.SENSING_ANVIL_DROPPER)
            .register();

    public static final BlockEntityEntry<AutoRoyalSmithingTableBlockEntity> AUTO_ROYAL_SMITHING_TABLE =
        REGISTRATE.blockEntity("auto_royal_smithing_table", AutoRoyalSmithingTableBlockEntity::new)
            .validBlock(AddonBlocks.AUTO_ROYAL_SMITHING_TABLE_BLOCK)
            .register();

    public static final BlockEntityEntry<AutoRoyalGrindstoneBlockEntity> AUTO_ROYAL_GRINDSTONE =
        REGISTRATE.blockEntity("auto_royal_grindstone", AutoRoyalGrindstoneBlockEntity::new)
            .validBlock(AddonBlocks.AUTO_ROYAL_GRINDSTONE_BLOCK)
            .register();

    public static final BlockEntityEntry<AutoJewelCraftingTableBlockEntity> AUTO_JEWEL_CRAFTING_TABLE =
        REGISTRATE.blockEntity("auto_jewel_crafting_table", AutoJewelCraftingTableBlockEntity::new)
            .validBlock(AddonBlocks.AUTO_JEWEL_CRAFTING_TABLE_BLOCK)
            .register();

    public static final BlockEntityEntry<EnchantedGeneratorBlockEntity> ENCHANTMENT_GENERATOR =
        REGISTRATE.blockEntity("enchanted_generator", EnchantedGeneratorBlockEntity::createBlockEntity)
            .validBlock(AddonBlocks.ENCHANTMENT_GENERATOR_BLOCK)
            .renderer(() -> EnchantedGeneratorRenderer::new)
            .register();

    public static final BlockEntityEntry<ElectricEnchantingTableBlockEntity> ELECTRIC_ENCHANTING_TABLE =
        REGISTRATE.blockEntity("electric_enchanting_table", ElectricEnchantingTableBlockEntity::new)
            .validBlock(AddonBlocks.ELECTRIC_ENCHANTING_TABLE_BLOCK)
            .renderer(() -> ElectricEnchantingTableRenderer::new)
            .register();


    public static final BlockEntityEntry<AdjustablePowerConverterBlockEntity> ADJUSTABLE_POWER_CONVERTER =
        REGISTRATE.blockEntity("adjustable_power_converter", AdjustablePowerConverterBlockEntity::new)
            .validBlock(AddonBlocks.ADJUSTABLE_POWER_CONVERTER)
            .renderer(() -> AdjustablePowerConverterRenderer::new)
            .register();

    public static final BlockEntityEntry<ExperienceInterfaceBlockEntity> EXPERIENCE_INTERFACE =
        REGISTRATE.blockEntity("experience_interface", ExperienceInterfaceBlockEntity::new)
            .validBlock(AddonBlocks.EXPERIENCE_INTERFACE)
            .register();

    public static final BlockEntityEntry<WirelessTransmitterBlockEntity> WIRELESS_TRANSMITTER =
        REGISTRATE.blockEntity("wireless_transmitter", WirelessTransmitterBlockEntity::new)
            .validBlock(AddonBlocks.WIRELESS_TRANSMITTER)
            .register();

    public static final BlockEntityEntry<PecisionMagneticPivotBlockEntity> PRECISION_MAGNETIC_PIVOT =
        REGISTRATE.blockEntity("precision_magnetic_pivot", PecisionMagneticPivotBlockEntity::new)
            .validBlock(AddonBlocks.PRECISION_MAGNETIC_PIVOT)
            .register();

    public static final BlockEntityEntry<ReverseOverflowChuteBlockEntity> REVERSE_OVERFLOW_CHUTE =
        REGISTRATE.blockEntity("reverse_overflow_chute", ReverseOverflowChuteBlockEntity::new)
            .validBlock(AddonBlocks.REVERSE_OVERFLOW_CHUTE)
            .register();

    public static final BlockEntityEntry<MemoryBlockComparatorBlockEntity> MEMORY_BLOCK_COMPARATOR =
        REGISTRATE.blockEntity("memory_block_comparator", MemoryBlockComparatorBlockEntity::new)
            .validBlock(AddonBlocks.MEMORY_BLOCK_COMPARATOR)
            .register();

    public static final BlockEntityEntry<SoulboundCampfireBlockEntity> SOULBOUND_CAMPFIRE =
        REGISTRATE.blockEntity("soulbound_campfire", SoulboundCampfireBlockEntity::new)
            .validBlock(AddonBlocks.SOULBOUND_CAMPFIRE)
            .renderer(() -> SoulboundCampfireRenderer::new)
            .register();

    public static final BlockEntityEntry<BeamHeatConverterBlockEntity> BEAM_HEAT_CONVERTER =
        REGISTRATE.blockEntity("beam_heat_converter", BeamHeatConverterBlockEntity::new)
            .validBlock(AddonBlocks.BEAM_HEAT_CONVERTER)
            .renderer(() -> LaserBlockRenderer::new)
            .register();

    public static void register() {
    }
}
