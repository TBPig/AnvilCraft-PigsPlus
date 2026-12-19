package dev.anvilcraft.pigsplus.integration.jade.provider;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.block.entity.SoulboundCampfireBlockEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.Accessor;
import snownee.jade.api.view.IServerExtensionProvider;
import snownee.jade.api.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

public enum SoulboundCampfireJadeProvider implements IServerExtensionProvider<ItemStack> {
    INSTANCE;

    public static final String COOKING_TIME = "anvilcraft_pigsplus:cooking";
    public static final Identifier UID = AnvilCraftPigsPlus.of("soulbound_campfire");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public @Nullable List<ViewGroup<ItemStack>> getGroups(Accessor<?> accessor) {
        if (!(accessor.getTarget() instanceof SoulboundCampfireBlockEntity campfire)) {
            return null;
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < campfire.getItems().size(); i++) {
            ItemStack stack = campfire.getItems().get(i);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack displayed = stack.copy();
            int remaining = campfire.getRemainingCookTicks(i);
            CustomData.update(DataComponents.CUSTOM_DATA, displayed, tag -> tag.putInt(COOKING_TIME, remaining));
            stacks.add(displayed);
        }
        return List.of(new ViewGroup<>(stacks));
    }
}
