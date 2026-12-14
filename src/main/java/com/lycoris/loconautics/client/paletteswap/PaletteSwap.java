package com.lycoris.loconautics.client.paletteswap;

import com.mojang.blaze3d.platform.NativeImage;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class PaletteSwap {

    public static final double HUE_TOLERANCE = PaletteMath.HUE_TOLERANCE;
    public static final double MIN_SATURATION = PaletteMath.MIN_SATURATION;

    public record Knobs(double keep, double sat, double gamma) {
        public static final Knobs DEFAULT = new Knobs(0.8, 1.0, 1.0);

        PaletteMaterial material() {
            return PaletteMaterial.STANDARD.withKnobs(keep, sat, gamma);
        }
    }

    private PaletteSwap() {
    }

    public static boolean validRamp(int[][] ramp) {
        return PaletteMath.validRamp(ramp);
    }

    public static NativeImage recolor(NativeImage source, int[][] fromRamp, int[][] toRamp, Knobs knobs,
                                      List<List<Integer>> ignore) {
        return recolor(source, fromRamp, toRamp, knobs, ignore, false);
    }

    public static NativeImage recolor(NativeImage source, int[][] fromRamp, int[][] toRamp, Knobs knobs,
                                      List<List<Integer>> ignore, boolean steps) {
        return recolor(source, fromRamp, toRamp, knobs.material(), ignore, steps);
    }

    public static NativeImage recolor(NativeImage source, int[][] fromRamp, int[][] toRamp, PaletteMaterial material,
                                      List<List<Integer>> ignore, boolean steps) {
        int width = source.getWidth();
        int height = source.getHeight();
        int[] argb = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                argb[y * width + x] = swapRedBlue(source.getPixelRGBA(x, y));
            }
        }
        int[] result = PaletteMath.recolor(argb, width, height, fromRamp, toRamp, material, ignore, steps);
        NativeImage out = new NativeImage(NativeImage.Format.RGBA, width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                out.setPixelRGBA(x, y, swapRedBlue(result[y * width + x]));
            }
        }
        return out;
    }

    // ABGR and ARGB differ only in the red and blue bytes, so the same swap converts both ways
    private static int swapRedBlue(int pixel) {
        return (pixel & 0xFF00FF00) | ((pixel & 0xFF) << 16) | ((pixel >>> 16) & 0xFF);
    }
}
