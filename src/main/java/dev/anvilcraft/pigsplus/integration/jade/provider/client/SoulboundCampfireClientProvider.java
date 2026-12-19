package dev.anvilcraft.pigsplus.integration.jade.provider.client;

import dev.anvilcraft.pigsplus.integration.jade.provider.SoulboundCampfireJadeProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import snownee.jade.api.Accessor;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.view.ClientViewGroup;
import snownee.jade.api.view.IClientExtensionProvider;
import snownee.jade.api.view.ItemView;
import snownee.jade.api.view.ViewGroup;

import java.util.List;
import java.util.Optional;

public enum SoulboundCampfireClientProvider implements IClientExtensionProvider<ItemStack, ItemView> {
    INSTANCE;

    @Override
    public Identifier getUid() {
        return SoulboundCampfireJadeProvider.UID;
    }

    @Override
    public List<ClientViewGroup<ItemView>> getClientGroups(Accessor<?> accessor, List<ViewGroup<ItemStack>> groups) {
        return ClientViewGroup.map(groups, stack -> {
            CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
            Optional<Integer> remaining = customData.copyTag().getInt(SoulboundCampfireJadeProvider.COOKING_TIME);
            if (remaining.isEmpty()) return null;
            String text = IThemeHelper.get().seconds(remaining.get(), accessor.tickRate()).getString();
            return new ItemView(stack).amountText(text);
        }, null);
    }
}
