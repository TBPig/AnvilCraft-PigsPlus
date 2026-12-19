package dev.anvilcraft.pigsplus.integration.jade.provider;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.api.modification.ModificationEntry;
import dev.anvilcraft.pigsplus.api.requirement.RequirementEntry;
import dev.anvilcraft.pigsplus.block.entity.megastructure.CelestialReformerInputRequirement;
import dev.anvilcraft.pigsplus.block.entity.megastructure.ReformerHandler;
import dev.anvilcraft.pigsplus.util.CelestialReformerHooks;
import dev.dubhe.anvilcraft.block.cfa.CelestialForgingAnvilBlock;
import dev.dubhe.anvilcraft.block.entity.CelestialForgingAnvilBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum CelestialReformerJadeProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final Identifier UID = AnvilCraftPigsPlus.of("celestial_reformer");
    public static final String DATA_MODIFICATION = "pigsplusModification";
    public static final String DATA_MODIFICATION_ENTRY = "pigsplusModificationEntry";
    public static final String DATA_REQUIREMENT_ENTRIES = "pigsplusRequirementEntries";
    public static final String DATA_REQUIREMENTS = "pigsplusRequirements";
    public static final String DATA_REQUIREMENT_PROGRESS = "pigsplusRequirementProgress";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockState().getBlock() instanceof CelestialForgingAnvilBlock block)) return;
        BlockPos mainPos = block.getMainPartPos(accessor.getPosition(), accessor.getBlockState());
        if (!(accessor.getLevel().getBlockEntity(mainPos) instanceof CelestialForgingAnvilBlockEntity be)) return;
        if (!(be.getMegastructureManager().getActiveHandler(be) instanceof ReformerHandler handler)) return;
        if (!CelestialReformerHooks.isActive(be)) return;
        ModificationEntry modification = handler.getActiveModificationEntry(be);
        if (modification == null) return;

        data.putString(DATA_MODIFICATION, modification.id().toString());
        ModificationEntry.CODEC.encodeStart(NbtOps.INSTANCE, modification)
            .result().ifPresent(entry -> data.put(DATA_MODIFICATION_ENTRY, entry));
        data.putIntArray(DATA_REQUIREMENT_PROGRESS, handler.getRequirementProgresses());

        // The codec preserves custom requirement parameters such as rotation speed limits.
        ListTag requirementEntries = new ListTag();
        for (RequirementEntry entry : handler.getRequirementEntries(be)) {
            RequirementEntry.CODEC.encodeStart(NbtOps.INSTANCE, entry).result().ifPresent(requirementEntries::add);
        }
        data.put(DATA_REQUIREMENT_ENTRIES, requirementEntries);

        ListTag requirements = new ListTag();
        for (CelestialReformerInputRequirement requirement : handler.getInputRequirements(be)) {
            CompoundTag entry = new CompoundTag();
            entry.putString("channel", requirement.channel().name());
            entry.putString("resource", requirement.resource().toString());
            entry.putInt("amount", requirement.amount());
            entry.putString("laserType", requirement.laserType() == null ? "none" : requirement.laserType().getSerializedName());
            requirements.add(entry);
        }
        data.put(DATA_REQUIREMENTS, requirements);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
