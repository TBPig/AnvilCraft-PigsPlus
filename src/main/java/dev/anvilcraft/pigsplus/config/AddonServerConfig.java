package dev.anvilcraft.pigsplus.config;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.CollapsibleObject;
import dev.anvilcraft.lib.v2.config.Comment;
import dev.anvilcraft.lib.v2.config.Config;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import net.neoforged.fml.config.ModConfig;

@Config(name = AnvilCraftPigsPlus.MOD_ID, type = ModConfig.Type.SERVER)
public class AddonServerConfig {
    // 自动机器
    @Comment("Maximum cooldown time of auto machine (in ticks)")
    @BoundedDiscrete(min = 1, max = 80)
    public int autoMachineCooldown = 4;

    // 自动落砧器
    @Comment("Default interval between anvil drops (in ticks)")
    @BoundedDiscrete(min = 1, max = 24000)
    public int anvilDropperInterval = 8;

    // 便携无线充电器
    @Comment("Maximum energy conversion quantity of portable wireless charger (kW)")
    public int portableWirelessChargerMaxPowerConversion = 1000000000;

    // 电网接入器
    @Comment("Maximum energy conversion quantity of grid adapter (kW)")
    public int gridAdapterMaxPowerConversion = 1000000000;

    // 可调式能量转换器
    @Comment("Maximum energy conversion quantity of adjustable power converter (kW)")
    @BoundedDiscrete(min = 1, max = 1024000)
    public int adjustablePowerConverterMaxPowerConversion = 32000;

    // 无线传输器
    @CollapsibleObject
    public WirelessTransmitter wirelessTransmitter = new WirelessTransmitter();

    public static class WirelessTransmitter {
        @Comment("Power consumed by the wireless transmitter")
        @BoundedDiscrete(min = 1, max = 1024000)
        public int power = 128;

        @Comment("Maximum transmission distance of the wireless transmitter")
        @BoundedDiscrete(min = 1, max = 2147483647)
        public int maxDistance = 64;

        @Comment("Maximum item transfer amount of the wireless transmitter")
        @BoundedDiscrete(min = 1, max = 2147483647)
        public int itemTransferAmount = 64;

        @Comment("Maximum fluid transfer amount of the wireless transmitter (in mB)")
        @BoundedDiscrete(min = 1, max = 2147483647)
        public int fluidTransferAmount = 8000;
    }

    // 经验接口
    @Comment("Maximum experience transferred by an experience interface in one operation")
    @BoundedDiscrete(min = 1, max = 2147483647)
    public int experienceInterfaceMaxTransfer = 10000;

    // 虚空酸
    @Comment("Allow the Void Acid to destroy blocks")
    public boolean voidAcidDestroy = true;

    // 行星/恒星改造器
    @Comment("Absorption interval of planetary/star reformer (in ticks)")
    @BoundedDiscrete(min = 1, max = 1000)
    public int reformerAbsorptionCooldown = 8;

    // 精密磁枢
    @Comment("Power generation of precision magnetic pivot")
    @BoundedDiscrete(min = 1, max = 1024000)
    public int precisionMagneticPivotPower = 32;

    @Comment("Maximum charge time of precision magnetic pivot (in ticks)")
    @BoundedDiscrete(min = 1, max = 1000)
    public int precisionMagneticPivotMaxTime = 40;

    // 缠魂营火
    @Comment("Chance for a lit soul campfire to turn into a soulbound campfire per weeping vine nearby")
    @BoundedDiscrete(min = 0, max = 1)
    public double soulboundCampfireConvertChancePerVine = 0.02;

    // 电力附魔台
    @CollapsibleObject
    public ElectricEnchantingTable electricEnchantingTable = new ElectricEnchantingTable();

    public static class ElectricEnchantingTable {
        @Comment("XP saving rate")
        @BoundedDiscrete(min = 0, max = 10)
        public double decreaseRate = 0.1;

        @Comment("The speed of absorbing liquid experience")
        @BoundedDiscrete(min = 1, max = 1000000)
        public int fluidComsumeSpeed = 1000;

        @BoundedDiscrete(min = 1, max = 1024000)
        public int power = 128;
    }

    // 附魔发电机
    @CollapsibleObject
    public EnchantedGenerator enchantedGenerator = new EnchantedGenerator();

    public static class EnchantedGenerator {
        @Comment("Maximum power for Overclocking Enchanted Generator")
        @BoundedDiscrete(min = 0, max = 128000000)
        public int maxOverclockingPower = 32768;

        @Comment("Maximum power for Common Enchanted Generator")
        @BoundedDiscrete(min = 0, max = 128000000)
        public int maxCommonPower = 1024;

        @Comment("Power per enchantment's level")
        @BoundedDiscrete(min = 1, max = 1000000)
        public int powerPerLevel = 2;

        @Comment("Overclocking amplification")
        @BoundedDiscrete(min = 1, max = 100)
        public int overclockingAmplification = 8;

        @Comment("Minimum consume enchanted book cooldown")
        @BoundedDiscrete(min = 1, max = 1000)
        public int minConsumeCooldown = 10;
    }
}
