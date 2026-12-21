package dev.anvilcraft.pigsplus.client;

import dev.anvilcraft.pigsplus.AnvilCraftPigsPlus;
import dev.anvilcraft.pigsplus.client.markdown.recipe.MDBeamCastingRecipeComponent;
import dev.anvilcraft.pigsplus.client.markdown.recipe.MDPrecisionElectromagneticProcessingRecipeComponent;
import dev.anvilcraft.pigsplus.client.markdown.recipe.MDCelestialReformerRecipeComponent;
import dev.anvilcraft.pigsplus.client.markdown.recipe.MDSoulVineGrowthRecipeComponent;
import dev.anvilcraft.pigsplus.client.particle.ExpParticle;
import dev.anvilcraft.pigsplus.init.AddonBlocks;
import dev.anvilcraft.pigsplus.init.AddonFluids;
import dev.anvilcraft.pigsplus.init.AddonParticleTypes;
import dev.anvilcraft.pigsplus.init.AddonRecipeTypes;
import dev.dubhe.anvilcraft.util.ModClientFluidTypeExtensionImpl;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.extend.MDRecipeComponent;
import dev.anvilcraft.resource.ageratum.client.registries.AgeratumRegistries;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

@SuppressWarnings("unused")
@Mod(value = AnvilCraftPigsPlus.MOD_ID, dist = Dist.CLIENT)
public class AnvilCraftPigsPlusClient {
    public static final DeferredRegister<MDRecipeComponent.RecipeComponentFactory<?>>
        RECIPE_COMPONENT_FACTORIES = DeferredRegister.create(
            AgeratumRegistries.RECIPE_COMPONENT_FACTORY_REGISTRY_KEY, AnvilCraftPigsPlus.MOD_ID);

    public static final DeferredHolder<MDRecipeComponent.RecipeComponentFactory<?>, MDRecipeComponent.RecipeComponentFactory<?>>
        PRECISION_ELECTROMAGNETIC_PROCESSING = RECIPE_COMPONENT_FACTORIES.register(
            "precision_electromagnetic_processing", () -> MDRecipeComponent.RecipeComponentFactory.create(
                AddonRecipeTypes.PRECISION_ELECTROMAGNETIC_PROCESSING_TYPE.get(),
                MDPrecisionElectromagneticProcessingRecipeComponent::new
            )
        );

    public static final DeferredHolder<MDRecipeComponent.RecipeComponentFactory<?>, MDRecipeComponent.RecipeComponentFactory<?>>
        CELESTIAL_REFORMER = RECIPE_COMPONENT_FACTORIES.register(
            "celestial_reformer", () -> MDRecipeComponent.RecipeComponentFactory.create(
                AddonRecipeTypes.CELESTIAL_REFORMER_TYPE.get(),
                MDCelestialReformerRecipeComponent::new
            )
        );

    public static final DeferredHolder<MDRecipeComponent.RecipeComponentFactory<?>, MDRecipeComponent.RecipeComponentFactory<?>>
        SOUL_VINE_GROWTH = RECIPE_COMPONENT_FACTORIES.register(
            "soul_vine_growth", () -> MDRecipeComponent.RecipeComponentFactory.create(
                AddonRecipeTypes.SOUL_VINE_GROWTH_TYPE.get(),
                MDSoulVineGrowthRecipeComponent::new
            )
        );

    public static final DeferredHolder<MDRecipeComponent.RecipeComponentFactory<?>, MDRecipeComponent.RecipeComponentFactory<?>>
        BEAM_CASTING = RECIPE_COMPONENT_FACTORIES.register(
            "beam_casting", () -> MDRecipeComponent.RecipeComponentFactory.create(
                AddonRecipeTypes.BEAM_CASTING_TYPE.get(),
                MDBeamCastingRecipeComponent::new
            )
        );

    public AnvilCraftPigsPlusClient(IEventBus modBus, ModContainer container) {
        var particles = DependentDeferredRegister.createParticleProviders(AnvilCraftPigsPlus.MOD_ID);
        particles.registerSpriteRegistration(AddonParticleTypes.EXP, ExpParticle.Provider::new);
        particles.register(modBus);
        modBus.addListener(AnvilCraftPigsPlusClient::onRegisterFluid);
        modBus.addListener(AnvilCraftPigsPlusClient::onRegisterFluidModels);
        modBus.addListener(AnvilCraftPigsPlusClient::onRegisterBlockColors);
        RECIPE_COMPONENT_FACTORIES.register(modBus);
    }

    public static void onRegisterBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(BlockTintSources.water()), AddonBlocks.BRASS_SINK.get());
    }

    public static void onRegisterFluid(RegisterClientExtensionsEvent event) {
        event.registerFluid(new ModClientFluidTypeExtensionImpl(0x1A0033, 0.8f), AddonFluids.VOID_ACID);
    }

    private static void onRegisterFluidModels(RegisterFluidModelsEvent event) {
        event.register(AddonFluids.VOID_ACID, new FluidModel.Unbaked(
            new Material(AnvilCraftPigsPlus.of("block/void_acid")),
            new Material(AnvilCraftPigsPlus.of("block/void_acid_flow")),
            null, state -> 0xFFFFFFFF
        ));
    }
}
