package dev.anvilcraft.pigsplus.block.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ElectricEnchantingTableBlockItem extends BlockItem {
    public ElectricEnchantingTableBlockItem(Block block, Properties properties) {
        super(block, properties.equippable(EquipmentSlot.HEAD));
    }

    @Override
    public boolean canEquip(ItemStack stack, EquipmentSlot armorType, LivingEntity entity) {
        return armorType == EquipmentSlot.HEAD;
    }
}

