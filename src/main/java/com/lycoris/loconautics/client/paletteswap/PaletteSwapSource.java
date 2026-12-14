package com.lycoris.loconautics.client.paletteswap;

import com.lycoris.loconautics.LoconauticsConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public record PaletteSwapSource(ResourceLocation source, String from, String target, List<String> colors,
                                Optional<Double> keep, Optional<Double> sat, Optional<Double> gamma,
                                Optional<String> material, Map<String, String> materials,
                                List<List<Integer>> ignore, Map<String, List<List<Integer>>> ramps,
                                boolean steps) implements SpriteSource {

    public static final String COLOR_TOKEN = "{color}";
    public static final ResourceLocation ID = LoconauticsConstants.id("palette_swap");

    public static final MapCodec<PaletteSwapSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("source").forGetter(PaletteSwapSource::source),
            Codec.STRING.fieldOf("from").forGetter(PaletteSwapSource::from),
            Codec.STRING.flatXmap(PaletteSwapSource::checkTarget, PaletteSwapSource::checkTarget)
                    .fieldOf("target").forGetter(PaletteSwapSource::target),
            Codec.STRING.listOf().optionalFieldOf("colors", List.of()).forGetter(PaletteSwapSource::colors),
            Codec.DOUBLE.optionalFieldOf("keep").forGetter(PaletteSwapSource::keep),
            Codec.DOUBLE.optionalFieldOf("sat").forGetter(PaletteSwapSource::sat),
            Codec.DOUBLE.optionalFieldOf("gamma").forGetter(PaletteSwapSource::gamma),
            Codec.STRING.optionalFieldOf("material").forGetter(PaletteSwapSource::material),
            Codec.unboundedMap(Codec.STRING, Codec.STRING)
                    .optionalFieldOf("materials", Map.of()).forGetter(PaletteSwapSource::materials),
            Codec.INT.listOf().listOf().optionalFieldOf("ignore", List.of()).forGetter(PaletteSwapSource::ignore),
            Codec.unboundedMap(Codec.STRING, Codec.INT.listOf().listOf())
                    .optionalFieldOf("ramps", Map.of()).forGetter(PaletteSwapSource::ramps),
            Codec.BOOL.optionalFieldOf("steps", false).forGetter(PaletteSwapSource::steps)
    ).apply(instance, PaletteSwapSource::new));

    public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);

    private static final FileToIdConverter TEXTURES = new FileToIdConverter("textures", ".png");

    private static DataResult<String> checkTarget(String target) {
        if (!target.contains(COLOR_TOKEN)) {
            return DataResult.error(() -> "target needs " + COLOR_TOKEN + " in it, got " + target);
        }
        if (ResourceLocation.tryParse(target.replace(COLOR_TOKEN, "color")) == null) {
            return DataResult.error(() -> "target is not a valid texture id: " + target);
        }
        return DataResult.success(target);
    }

    @Override
    public void run(ResourceManager manager, Output output) {
        Optional<Resource> resource = manager.getResource(TEXTURES.idToFile(source));
        if (resource.isEmpty()) {
            LoconauticsConstants.LOGGER.warn("[PaletteSwap] source texture {} not found, nothing swapped", source);
            return;
        }
        if (isAnimated(resource.get())) {
            LoconauticsConstants.LOGGER.warn("[PaletteSwap] source texture {} is animated, nothing swapped", source);
            return;
        }
        PaletteData data = PaletteData.get(manager);
        int[][] fromRamp = ownRamp(from, data.templates().get(from), data.colors().get(from));
        if (fromRamp == null) {
            LoconauticsConstants.LOGGER.warn("[PaletteSwap] no color named {} to swap from, {} skipped", from, source);
            return;
        }
        for (String color : data.expand(colors.isEmpty() ? List.of("#dyes") : colors)) {
            int[][] toRamp = ownRamp(color, null, data.colors().get(color));
            if (toRamp == null) {
                LoconauticsConstants.LOGGER.warn("[PaletteSwap] no color named {}, skipped", color);
                continue;
            }
            String name = materialName(data, color);
            PaletteMaterial base = name == null ? PaletteMaterial.STANDARD : materialFor(data, name);
            ResourceLocation id = ResourceLocation.parse(target.replace(COLOR_TOKEN, color));
            if (color.equals(from)) {
                if (Arrays.deepEquals(toRamp, fromRamp) && base.equals(PaletteMaterial.STANDARD)) {
                    continue;
                }
            } else if (manager.getResource(TEXTURES.idToFile(id)).isPresent()) {
                continue;
            }
            PaletteMaterial look = base.withKnobs(keep.orElse(base.keep()), sat.orElse(base.sat()),
                    gamma.orElse(base.gamma()));
            output.add(id, loader -> swapped(resource.get(), fromRamp, toRamp, look, ignore, steps, id));
        }
    }

    private String materialName(PaletteData data, String color) {
        String name = null;
        for (Map.Entry<String, String> own : materials.entrySet()) {
            if (own.getKey().startsWith("#") && data.expand(List.of(own.getKey())).contains(color)) {
                name = own.getValue();
            }
        }
        if (materials.containsKey(color)) {
            name = materials.get(color);
        }
        return name != null ? name : material.orElse(data.assigned().get(color));
    }

    private static PaletteMaterial materialFor(PaletteData data, String name) {
        PaletteMaterial found = data.materials().get(name);
        if (found == null) {
            LoconauticsConstants.LOGGER.warn("[PaletteSwap] no material named {}, using standard", name);
            return PaletteMaterial.STANDARD;
        }
        return found;
    }

    private int[][] ownRamp(String name, int[][] template, PaletteColors.Color color) {
        List<List<Integer>> own = ramps.get(name);
        if (own != null) {
            return own.stream().map(shade -> shade.stream().mapToInt(Integer::intValue).toArray())
                    .toArray(int[][]::new);
        }
        if (template != null) {
            return template;
        }
        return color == null ? null : color.ramp();
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }

    private static boolean isAnimated(Resource resource) {
        try {
            return resource.metadata().getSection(AnimationMetadataSection.SERIALIZER).isPresent();
        } catch (IOException e) {
            return false;
        }
    }

    private static SpriteContents swapped(Resource resource, int[][] origin, int[][] color,
                                          PaletteMaterial material, List<List<Integer>> ignore, boolean steps,
                                          ResourceLocation id) {
        try (InputStream stream = resource.open(); NativeImage image = NativeImage.read(stream)) {
            NativeImage out = PaletteSwap.recolor(image, origin, color, material, ignore, steps);
            return new SpriteContents(id, new FrameSize(out.getWidth(), out.getHeight()), out, ResourceMetadata.EMPTY);
        } catch (IOException e) {
            throw new IllegalStateException("could not read palette swap source for " + id, e);
        }
    }
}
