package dev.anvilcraft.pigsplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonItems;
import dev.anvilcraft.pigsplus.recipe.BeamCastingRecipe;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModItemTags;
import dev.dubhe.anvilcraft.init.item.ModItems;

public class BeamCastingRecipeLoader {
    public static void init(RegistrumRecipeProvider provider) {
        BeamCastingRecipe.builder()
            .requires(ModBlocks.MAGNETO_ELECTRIC_CORE_BLOCK)
            .requires(provider.getItems(), ModItemTags.GEMS_SAPPHIRE, 2)
            .requires(ModItems.ROYAL_STEEL_INGOT)
            .requires(AddonItems.KARAKURI_COMPONENT)
            .result(ModBlocks.HEAT_COLLECTOR)
            .save(provider);

        BeamCastingRecipe.builder()
            .requires(provider.getItems(), ModItemTags.TUNGSTEN_INGOTS, 3)
            .requires(provider.getItems(), ModItemTags.GEMS_RUBY, 3)
            .requires(AddonItems.KARAKURI_COMPONENT)
            .result(AddonBlocks.BEAM_HEAT_CONVERTER)
            .save(provider);
    }
}
