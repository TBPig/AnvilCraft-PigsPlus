package dev.anvilcraft.pigsplus.integration.jei.ingredient;

import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class ReformerConceptHelper implements IIngredientHelper<ReformerConcept> {
    @Override
    public IIngredientType<ReformerConcept> getIngredientType() {
        return ReformerConcept.TYPE;
    }

    @Override
    public String getDisplayName(ReformerConcept ingredient) {
        return Component.translatable(ingredient.translationKey()).getString();
    }

    @Override
    public String getUid(ReformerConcept ingredient, UidContext context) {
        return ingredient.icon().toString();
    }

    @Override
    public Identifier getIdentifier(ReformerConcept ingredient) {
        return ingredient.icon();
    }

    @Override
    public ReformerConcept copyIngredient(ReformerConcept ingredient) {
        return ingredient;
    }

    @Override
    public String getErrorInfo(@Nullable ReformerConcept ingredient) {
        return ingredient == null ? "null" : ingredient.icon().toString();
    }
}
