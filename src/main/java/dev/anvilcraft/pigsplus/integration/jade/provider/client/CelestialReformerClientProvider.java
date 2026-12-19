package dev.anvilcraft.pigsplus.integration.jade.provider.client;

import dev.anvilcraft.pigsplus.api.modification.ModificationEntry;
import dev.anvilcraft.pigsplus.api.modification.ReformerModification;
import dev.anvilcraft.pigsplus.api.modification.ReformerModifications;
import dev.anvilcraft.pigsplus.api.requirement.RequirementEntry;
import dev.anvilcraft.pigsplus.api.requirement.ReformerRequirement;
import dev.anvilcraft.pigsplus.block.entity.megastructure.CelestialReformerInputChannel;
import dev.anvilcraft.pigsplus.block.entity.megastructure.CelestialReformerInputRequirement;
import dev.anvilcraft.pigsplus.client.jade.TextureElement;
import dev.anvilcraft.pigsplus.integration.jade.provider.CelestialReformerJadeProvider;
import dev.anvilcraft.pigsplus.recipe.CelestialReformerRecipe.LaserType;
import dev.anvilcraft.pigsplus.util.ReformerIcons;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.Element;
import snownee.jade.api.ui.JadeUI;
import snownee.jade.api.view.ProgressView;

import java.util.ArrayList;
import java.util.List;

import static dev.anvilcraft.pigsplus.integration.jade.provider.CelestialReformerJadeProvider.DATA_MODIFICATION;
import static dev.anvilcraft.pigsplus.integration.jade.provider.CelestialReformerJadeProvider.DATA_MODIFICATION_ENTRY;
import static dev.anvilcraft.pigsplus.integration.jade.provider.CelestialReformerJadeProvider.DATA_REQUIREMENTS;
import static dev.anvilcraft.pigsplus.integration.jade.provider.CelestialReformerJadeProvider.DATA_REQUIREMENT_ENTRIES;
import static dev.anvilcraft.pigsplus.integration.jade.provider.CelestialReformerJadeProvider.DATA_REQUIREMENT_PROGRESS;

public enum CelestialReformerClientProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        try {
            CompoundTag serverData = accessor.getServerData();
            if (!serverData.contains(DATA_MODIFICATION)) return;
            Identifier modification = Identifier.tryParse(serverData.getStringOr(DATA_MODIFICATION, ""));
            ModificationEntry modificationEntry = readModificationEntry(serverData, modification);
            List<RequirementEntry> requirementEntries = readRequirementEntries(
                serverData.getListOrEmpty(DATA_REQUIREMENT_ENTRIES)
            );
            List<CelestialReformerInputRequirement> requirements = readRequirements(serverData.getListOrEmpty(DATA_REQUIREMENTS));
            int[] requirementProgresses = serverData.getIntArray(DATA_REQUIREMENT_PROGRESS).orElseGet(() -> new int[0]);
            if (modification == null || requirements.isEmpty()) return;

            ReformerModification effect = modificationEntry == null ? null : modificationEntry.resolved();
            if (effect != null) {
                tooltip.add(List.of(
                    new TextureElement(
                        effect.getIcon(),
                        ReformerIcons.ICON_SIZE,
                        ReformerIcons.ICON_SIZE
                    ),
                    JadeUI.text(effect.getDescription())
                ));
            }
            List<Element> requirementIcons = new ArrayList<>();
            for (RequirementEntry entry : requirementEntries) {
                ReformerRequirement requirement = entry.requirement();
                if (requirement != null) {
                    requirementIcons.add(new TextureElement(
                        requirement.getIcon(),
                        ReformerIcons.ICON_SIZE,
                        ReformerIcons.ICON_SIZE
                    ));
                }
            }
            for (CelestialReformerInputRequirement input : requirements) {
                if (input.channel() == CelestialReformerInputChannel.LASER_INTERFACE) {
                    requirementIcons.add(new TextureElement(
                        ReformerIcons.laserIcon(),
                        ReformerIcons.ICON_SIZE,
                        ReformerIcons.ICON_SIZE
                    ));
                }
            }
            if (!requirementIcons.isEmpty()) {
                tooltip.add(requirementIcons);
            }

            for (int i = 0; i < requirements.size(); i++) {
                CelestialReformerInputRequirement requirement = requirements.get(i);
                if (requirement.channel() == CelestialReformerInputChannel.LASER_INTERFACE) {
                    tooltip.add(Component.translatable(
                        "tooltip.anvilcraft_pigsplus.celestial_reformer.current.laser",
                        requirement.amount(),
                        laserType(requirement.laserType())
                    ));
                    continue;
                }
                int total = requirement.amount();
                if (total <= 0) continue;
                int current = i < requirementProgresses.length ? requirementProgresses[i] : 0;
                float percentage = (float) Math.min(current, total) / total;
                tooltip.add(JadeUI.progress(new ProgressView(
                    ProgressView.Part.of(percentage, 0xFF4C6FDB),
                    requirementText(requirement, current, total),
                    JadeUI.progressStyle(),
                    BoxStyle.nestedBox()
                )));
            }
        } catch (RuntimeException | LinkageError ignored) {
        }
    }

    @Override
    public Identifier getUid() {
        return CelestialReformerJadeProvider.UID;
    }

    private static Component requirementText(
        CelestialReformerInputRequirement requirement,
        int current,
        int total
    ) {
        return switch (requirement.channel()) {
            case LOGISTICS_ITEM -> {
                var item = BuiltInRegistries.ITEM.getValue(requirement.resource());
                yield Component.translatable(
                    "tooltip.anvilcraft_pigsplus.celestial_reformer.current.item",
                    new ItemStack(item).getHoverName(),
                    current,
                    total
                );
            }
            case FLUID_INTERFACE -> {
                var fluid = BuiltInRegistries.FLUID.getValue(requirement.resource());
                yield Component.translatable(
                    "tooltip.anvilcraft_pigsplus.celestial_reformer.current.fluid",
                    fluid.getFluidType().getDescription(),
                    current,
                    total
                );
            }
            case LASER_INTERFACE -> Component.translatable(
                "tooltip.anvilcraft_pigsplus.celestial_reformer.current.laser",
                requirement.amount(),
                laserType(requirement.laserType())
            );
        };
    }

    private static Component laserType(@Nullable LaserType type) {
        String key;
        if (type == null || type == LaserType.ANY) {
            key = "gui.anvilcraft_pigsplus.laser.type.any";
        } else if (type == LaserType.GAMMA) {
            key = "gui.anvilcraft_pigsplus.laser.type.gamma";
        } else {
            key = "gui.anvilcraft_pigsplus.laser.type.normal";
        }
        return Component.translatable(key);
    }

    private static List<CelestialReformerInputRequirement> readRequirements(ListTag list) {
        // 这些是物品/流体/激光输入，用于展示所有收集进度条。
        List<CelestialReformerInputRequirement> requirements = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompoundOrEmpty(i);
            CelestialReformerInputChannel channel =
                CelestialReformerInputChannel.valueOf(entry.getStringOr("channel", ""));
            Identifier resource = Identifier.tryParse(entry.getStringOr("resource", ""));
            if (resource == null) continue;
            requirements.add(new CelestialReformerInputRequirement(
                channel,
                resource,
                entry.getIntOr("amount", 0),
                readLaserType(entry)
            ));
        }
        return requirements;
    }

    /**
     * 从服务端 NBT 中恢复完整需求条目。
     *
     * <p>这里的 CODEC 与配方数据包使用同一套逻辑，因此能还原带参数的
     * {@link dev.anvilcraft.pigsplus.api.requirement.RotationSpeedRequirement} 等需求对象。</p>
     */
    private static List<RequirementEntry> readRequirementEntries(ListTag list) {
        List<RequirementEntry> entries = new ArrayList<>();
        for (Tag tag : list) {
            RequirementEntry.CODEC.parse(NbtOps.INSTANCE, tag)
                .result()
                .ifPresent(entries::add);
        }
        return entries;
    }

    private static @Nullable ModificationEntry readModificationEntry(
        CompoundTag data,
        @Nullable Identifier fallbackId
    ) {
        if (data.contains(DATA_MODIFICATION_ENTRY)) {
            ModificationEntry entry = ModificationEntry.CODEC.parse(
                NbtOps.INSTANCE,
                data.getCompoundOrEmpty(DATA_MODIFICATION_ENTRY)
            ).result().orElse(null);
            if (entry != null) return entry;
        }
        return fallbackId == null ? null : new ModificationEntry(
            fallbackId,
            ReformerModifications.REGISTRY.getValue(fallbackId)
        );
    }

    private static @Nullable LaserType readLaserType(CompoundTag entry) {
        String type = entry.getStringOr("laserType", "");
        if (type.isEmpty() || "none".equals(type)) return null;
        return LaserType.fromName(type);
    }
}
