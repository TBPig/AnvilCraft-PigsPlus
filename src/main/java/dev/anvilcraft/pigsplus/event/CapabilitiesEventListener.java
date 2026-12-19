package dev.anvilcraft.pigsplus.event;

import dev.anvilcraft.pigsplus.block.BrassSinkBlock;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonBlockEntities;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.List;

public class CapabilitiesEventListener {
    public static void registerCapabilities(final RegisterCapabilitiesEvent event) {
        event.registerBlock(
            Capabilities.Fluid.BLOCK,
            (level, pos, state, blockEntity, side) -> BrassSinkBlock.WATER.get(),
            AddonBlocks.BRASS_SINK.get()
        );

        List.of(
            AddonBlockEntities.ELECTRIC_ENCHANTING_TABLE.get(),
            AddonBlockEntities.AUTO_JEWEL_CRAFTING_TABLE.get(),
            AddonBlockEntities.AUTO_ROYAL_SMITHING_TABLE.get(),
            AddonBlockEntities.AUTO_ROYAL_GRINDSTONE.get(),
            AddonBlockEntities.REVERSE_OVERFLOW_CHUTE.get()
        ).forEach(type -> event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                type,
                (be, side) -> be.getItemHandler()
            )
        );

        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            AddonBlockEntities.ADJUSTABLE_POWER_CONVERTER.get(),
            (be, side) -> be.getEnergyStorage()
        );

        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            AddonBlockEntities.WIRELESS_TRANSMITTER.get(),
            (be, side) -> be.isBaseSide(side) ? be.getItemHandler() : null
        );

        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            AddonBlockEntities.WIRELESS_TRANSMITTER.get(),
            (be, side) -> be.isBaseSide(side) ? be.getFluidHandler() : null
        );
    }
}
