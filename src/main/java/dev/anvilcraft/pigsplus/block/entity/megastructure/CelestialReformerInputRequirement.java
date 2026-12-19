package dev.anvilcraft.pigsplus.block.entity.megastructure;

import dev.anvilcraft.pigsplus.recipe.CelestialReformerRecipe.LaserType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public record CelestialReformerInputRequirement(
    CelestialReformerInputChannel channel,
    Identifier resource,
    int amount,
    @Nullable LaserType laserType
) {
    public static CelestialReformerInputRequirement logisticsItem(Identifier item, int amount) {
        return new CelestialReformerInputRequirement(
            CelestialReformerInputChannel.LOGISTICS_ITEM, item, amount, null
        );
    }

    public static CelestialReformerInputRequirement fluid(Identifier fluid, int amount) {
        return new CelestialReformerInputRequirement(
            CelestialReformerInputChannel.FLUID_INTERFACE, fluid, amount, null
        );
    }

    public static CelestialReformerInputRequirement laser(int level) {
        return new CelestialReformerInputRequirement(
            CelestialReformerInputChannel.LASER_INTERFACE,
            Identifier.withDefaultNamespace("laser"),
            level,
            LaserType.ANY
        );
    }

    public static CelestialReformerInputRequirement laser(int level, boolean gamma) {
        return laser(level, gamma ? LaserType.GAMMA : LaserType.NORMAL);
    }

    public static CelestialReformerInputRequirement laser(int level, LaserType type) {
        return new CelestialReformerInputRequirement(
            CelestialReformerInputChannel.LASER_INTERFACE,
            Identifier.withDefaultNamespace("laser"),
            level,
            type
        );
    }
}
