package com.example.blacksymbiotes.world;

import com.example.blacksymbiotes.BlackSymbiotes;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class SymbioteWorldgen {
    private static final DeferredRegister<Feature<?>> FEATURES =
        DeferredRegister.create(ForgeRegistries.FEATURES, BlackSymbiotes.MODID);
    private static final DeferredRegister<ConfiguredFeature<?, ?>> CONFIGURED_FEATURES =
        DeferredRegister.create(Registry.CONFIGURED_FEATURE_REGISTRY, BlackSymbiotes.MODID);
    private static final DeferredRegister<PlacedFeature> PLACED_FEATURES =
        DeferredRegister.create(Registry.PLACED_FEATURE_REGISTRY, BlackSymbiotes.MODID);

    private static final RegistryObject<Feature<NoneFeatureConfiguration>> SYMBIOTE_NEST =
        FEATURES.register("symbiote_nest", SymbioteNestFeature::new);

    private static final RegistryObject<ConfiguredFeature<?, ?>> SYMBIOTE_NEST_CONFIGURED =
        CONFIGURED_FEATURES.register("symbiote_nest",
            () -> new ConfiguredFeature<>(SYMBIOTE_NEST.get(), NoneFeatureConfiguration.INSTANCE));

    private static final RegistryObject<PlacedFeature> SYMBIOTE_NEST_PLACED =
        PLACED_FEATURES.register("symbiote_nest",
            () -> new PlacedFeature(SYMBIOTE_NEST_CONFIGURED.getHolder().get(), List.of(
                CountPlacement.of(16),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(48)),
                BiomeFilter.biome()
            )));

    private SymbioteWorldgen() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
        CONFIGURED_FEATURES.register(modEventBus);
        PLACED_FEATURES.register(modEventBus);
    }

    public static void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.BiomeCategory category = event.getCategory();
        if (category == Biome.BiomeCategory.NETHER || category == Biome.BiomeCategory.THEEND) {
            return;
        }

        event.getGeneration().addFeature(
            GenerationStep.Decoration.UNDERGROUND_DECORATION,
            SYMBIOTE_NEST_PLACED.getHolder().get()
        );
    }
}
