package dev.anvilcraft.pigsplus.recipe;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.AbstractProcessRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;

public abstract class AddonProcessRecipeBuilder<
    T extends AbstractProcessRecipe<T>,
    B extends AddonProcessRecipeBuilder<T, B>
    > extends AbstractProcessRecipe.SimpleAbstractBuilder<T, B> {
    // Keep recipe and advancement IDs in the addon's namespace even for vanilla or AnvilCraft outputs.
    @Override
    public Identifier getDefaultResultId() {
        return AnvilCraftPigsPlus.of(super.getDefaultResultId().getPath());
    }

    @Override
    public void save(RecipeOutput output, String id) {
        this.save(output, AnvilCraftPigsPlus.of(id).withPrefix(this.getType() + "/"));
    }
}
