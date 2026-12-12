package net.mordgren.gtca.common.data;

import com.gregtechceu.gtceu.api.data.worldgen.GTOreDefinition;
import com.gregtechceu.gtceu.api.data.worldgen.WorldGenLayers;
import com.gregtechceu.gtceu.api.data.worldgen.generator.indicators.SurfaceIndicatorGenerator;
import com.gregtechceu.gtceu.api.data.worldgen.generator.veins.DikeVeinGenerator;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.valueproviders.UniformInt;

import java.util.function.Consumer;

//? if forge {
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTOres;
//? }

/* GTCA_NEO_ONLY_START
import com.gregtechceu.gtceu.common.data.GTOreVeins;
import net.mordgren.gtca.GTCA;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
GTCA_NEO_ONLY_END */

public class GTCAOres {
    public static void init() {}

    //? if forge {
    public static final GTOreDefinition ZIRCONIUM_VEIN = create("zirconium_vein", vein -> vein
            .clusterSize(UniformInt.of(30, 40)).density(0.75f).weight(15)
            .layer(WorldGenLayers.ENDSTONE)
            .heightRangeUniform(20, 60)
            .biomes(BiomeTags.IS_END)
            .dikeVeinGenerator(generator -> generator
                    .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.RedFuchsite, 2, 25, 60))
                    .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.RedZircon, 2, 20, 45))
                    .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.Fayalite, 1, 30, 60))
                    .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.GreenFuchsite, 2, 25, 55)))
            .surfaceIndicatorGenerator(indicator -> indicator
                    .surfaceRock(GTCAMaterials.RedZircon)
                    .placement(SurfaceIndicatorGenerator.IndicatorPlacement.ABOVE)));

    public static final GTOreDefinition GERMANITE_VEIN = create("germanite_vein", vein -> vein
            .clusterSize(UniformInt.of(30, 40)).density(0.75f).weight(12)
            .layer(WorldGenLayers.NETHERRACK)
            .heightRangeUniform(10, 40)
            .biomes(BiomeTags.IS_NETHER)
            .dikeVeinGenerator(generator -> generator
                    .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.Germanite, 3, 25, 55))
                    .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTMaterials.Sphalerite, 1, 20, 45))
                    .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTMaterials.YellowLimonite, 1, 15, 35)))
            .surfaceIndicatorGenerator(indicator -> indicator
                    .surfaceRock(GTCAMaterials.Germanite)
                    .placement(SurfaceIndicatorGenerator.IndicatorPlacement.ABOVE)));

    private static GTOreDefinition create(String name, Consumer<GTOreDefinition> config) {
        return GTOres.create(GTCEu.id(name), config);
    }
    //? }

    /* GTCA_NEO_ONLY_START
    public static final ResourceKey<GTOreDefinition> ZIRCONIUM_VEIN = create("zirconium_vein");
    public static final ResourceKey<GTOreDefinition> GERMANITE_VEIN = create("germanite_vein");

    public static void bootstrap(BootstrapContext<GTOreDefinition> context) {
        register(context, ZIRCONIUM_VEIN, vein -> vein
                .clusterSize(UniformInt.of(30, 40)).density(0.75f).weight(15)
                .layer(WorldGenLayers.ENDSTONE)
                .heightRangeUniform(20, 60)
                .biomes(BiomeTags.IS_END)
                .dikeVeinGenerator(generator -> generator
                        .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.RedFuchsite, 2, 25, 60))
                        .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.RedZircon, 2, 20, 45))
                        .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.Fayalite, 1, 30, 60))
                        .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.GreenFuchsite, 2, 25, 55)))
                .surfaceIndicatorGenerator(indicator -> indicator
                        .surfaceRock(GTCAMaterials.RedZircon)
                        .placement(SurfaceIndicatorGenerator.IndicatorPlacement.ABOVE)));

        register(context, GERMANITE_VEIN, vein -> vein
                .clusterSize(UniformInt.of(30, 40)).density(0.75f).weight(12)
                .layer(WorldGenLayers.NETHERRACK)
                .heightRangeUniform(10, 40)
                .biomes(BiomeTags.IS_NETHER)
                .dikeVeinGenerator(generator -> generator
                        .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTCAMaterials.Germanite, 3, 25, 55))
                        .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTMaterials.Sphalerite, 1, 20, 45))
                        .withBlock(new DikeVeinGenerator.DikeBlockDefinition(GTMaterials.YellowLimonite, 1, 15, 35)))
                .surfaceIndicatorGenerator(indicator -> indicator
                        .surfaceRock(GTCAMaterials.Germanite)
                        .placement(SurfaceIndicatorGenerator.IndicatorPlacement.ABOVE)));
    }

    private static ResourceKey<GTOreDefinition> create(String name) {
        return GTOreVeins.create(GTCA.id(name));
    }

    private static void register(BootstrapContext<GTOreDefinition> context,
                                 ResourceKey<GTOreDefinition> key,
                                 Consumer<GTOreDefinition> config) {
        GTOreDefinition definition = GTOreVeins.blankOreDefinition(context.lookup(Registries.BIOME));
        config.accept(definition);
        context.register(key, definition);
    }
    GTCA_NEO_ONLY_END */
}
