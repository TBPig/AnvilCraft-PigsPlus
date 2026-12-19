package dev.anvilcraft.pigsplus.data;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import top.theillusivec4.curios.api.CuriosDataProvider;

import java.util.concurrent.CompletableFuture;

public class ModCuriosProvider extends CuriosDataProvider {
    public ModCuriosProvider(
        PackOutput output,
        CompletableFuture<HolderLookup.Provider> registries
    ) {
        super(AnvilCraftPigsPlus.MOD_ID, output, registries);
    }

    @Override
    public void generate(HolderLookup.Provider registries) {
        this.createEntities("charm")
            .addPlayer()
            .addSlots("charm");
        this.createEntities("bracelet")
            .addPlayer()
            .addSlots("bracelet");
        this.createEntities("hands")
            .addPlayer()
            .addSlots("hands");
        this.createEntities("ring")
            .addPlayer()
            .addSlots("ring");
    }
}
