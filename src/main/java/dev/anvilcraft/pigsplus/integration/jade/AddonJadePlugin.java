package dev.anvilcraft.pigsplus.integration.jade;

import dev.anvilcraft.pigsplus.block.AutoAnvilDropperBlock;
import dev.anvilcraft.pigsplus.block.BeamHeatConverterBlock;
import dev.anvilcraft.pigsplus.block.ElectricEnchantingTableBlock;
import dev.anvilcraft.pigsplus.block.PecisionMagneticPivotBlock;
import dev.anvilcraft.pigsplus.block.SoulboundCampfireBlock;
import dev.anvilcraft.pigsplus.block.WirelessTransmitterBlock;
import dev.anvilcraft.pigsplus.block.entity.AutoAnvilDropperBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.BeamHeatConverterBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.ElectricEnchantingTableBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.PecisionMagneticPivotBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.SoulboundCampfireBlockEntity;
import dev.anvilcraft.pigsplus.block.entity.WirelessTransmitterBlockEntity;
import dev.anvilcraft.pigsplus.integration.jade.provider.AutoAnvilDropperProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.BeamHeatConverterProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.CelestialReformerJadeProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.ElectricEnchantingTableProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.PecisionMagneticPivotProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.SoulboundCampfireJadeProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.SoulboundCampfireStatusProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.WirelessTransmitterJadeProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.client.AutoAnvilDropperClientProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.client.BeamHeatConverterClientProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.client.CelestialReformerClientProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.client.ElectricEnchantingTableClientProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.client.PecisionMagneticPivotClientProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.client.SoulboundCampfireClientProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.client.SoulboundCampfireStatusClientProvider;
import dev.anvilcraft.pigsplus.integration.jade.provider.client.WirelessTransmitterClientProvider;
import dev.dubhe.anvilcraft.block.cfa.CelestialForgingAnvilBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@SuppressWarnings("unused")
@WailaPlugin
public class AddonJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(AutoAnvilDropperProvider.INSTANCE, AutoAnvilDropperBlockEntity.class);
        registration.registerBlockDataProvider(ElectricEnchantingTableProvider.INSTANCE, ElectricEnchantingTableBlockEntity.class);
        registration.registerBlockDataProvider(PecisionMagneticPivotProvider.INSTANCE, PecisionMagneticPivotBlockEntity.class);
        registration.registerBlockDataProvider(BeamHeatConverterProvider.INSTANCE, BeamHeatConverterBlockEntity.class);
        registration.registerBlockDataProvider(WirelessTransmitterJadeProvider.INSTANCE, WirelessTransmitterBlockEntity.class);
        registration.registerBlockDataProvider(CelestialReformerJadeProvider.INSTANCE, CelestialForgingAnvilBlock.class);
        registration.registerBlockDataProvider(SoulboundCampfireStatusProvider.INSTANCE, SoulboundCampfireBlockEntity.class);
        registration.registerItemStorage(SoulboundCampfireJadeProvider.INSTANCE, SoulboundCampfireBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(AutoAnvilDropperClientProvider.INSTANCE, AutoAnvilDropperBlock.class);
        registration.registerBlockComponent(ElectricEnchantingTableClientProvider.INSTANCE, ElectricEnchantingTableBlock.class);
        registration.registerBlockComponent(PecisionMagneticPivotClientProvider.INSTANCE, PecisionMagneticPivotBlock.class);
        registration.registerBlockComponent(BeamHeatConverterClientProvider.INSTANCE, BeamHeatConverterBlock.class);
        registration.registerBlockComponent(WirelessTransmitterClientProvider.INSTANCE, WirelessTransmitterBlock.class);
        registration.registerBlockComponent(CelestialReformerClientProvider.INSTANCE, CelestialForgingAnvilBlock.class);
        registration.registerBlockComponent(SoulboundCampfireStatusClientProvider.INSTANCE, SoulboundCampfireBlock.class);
        registration.registerItemStorageClient(SoulboundCampfireClientProvider.INSTANCE);
    }
}
