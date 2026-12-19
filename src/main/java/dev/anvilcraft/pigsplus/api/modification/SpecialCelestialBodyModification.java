package dev.anvilcraft.pigsplus.api.modification;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.dubhe.anvilcraft.block.entity.CelestialForgingAnvilBlockEntity;
import dev.dubhe.anvilcraft.block.entity.celestial.SpecialCelestialBodyData;
import dev.dubhe.anvilcraft.recipe.celestial.SpecialCelestialBodyRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;

public class SpecialCelestialBodyModification extends ReformerModification {
    public static final MapCodec<SpecialCelestialBodyModification> CODEC =
        RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("recipe")
                .forGetter(SpecialCelestialBodyModification::getRecipeId)
        ).apply(instance, SpecialCelestialBodyModification::new));

    private final Identifier recipeId;

    public SpecialCelestialBodyModification() {
        this(AnvilCraftPigsPlus.of("special_celestial_body/error_planet"));
    }

    public SpecialCelestialBodyModification(Identifier recipeId) {
        this.recipeId = recipeId;
    }

    public Identifier getRecipeId() {
        return this.recipeId;
    }

    @Override
    public MapCodec<? extends ReformerModification> codec() {
        return CODEC;
    }

    @Override
    public void apply(CelestialForgingAnvilBlockEntity be) {
        if (!(be.getLevel() instanceof ServerLevel level)) return;
        RecipeHolder<?> holder = level.recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, this.recipeId)).orElse(null);
        if (holder == null || !(holder.value() instanceof SpecialCelestialBodyRecipe recipe)) {
            AnvilCraftPigsPlus.LOGGER.warn("Missing special celestial body recipe: {}", this.recipeId);
            return;
        }
        be.setCelestialBodyData(SpecialCelestialBodyData.fromRecipe(recipe, this.recipeId.toString()));
        be.setPlanetaryResourceSet(recipe.generateResources());
    }

    @Override
    public Component getDescription() {
        String path = this.recipeId.getPath();
        String name = path.substring(path.lastIndexOf('/') + 1);
        Component planetName = Component.translatable("screen.anvilcraft.cfa.class.special." + name);
        return this.text("modification.anvilcraft_pigsplus.special_celestial_body", planetName);
    }

    @Override
    public Identifier getIcon() {
        return this.icon("plante_type");
    }
}
