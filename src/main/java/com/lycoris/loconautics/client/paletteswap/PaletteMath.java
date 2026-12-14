package com.lycoris.loconautics.client.paletteswap;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
public final class PaletteMath {
    static final double HUE_TOLERANCE = 20.0;
    static final double MIN_SATURATION = 0.15;

    private PaletteMath() {
    }

    public static boolean validRamp(int[][] ramp) {
        if (ramp.length < 2) {
            return false;
        }
        for (int i = 1; i < ramp.length; i++) {
            if (brightness(ramp[i]) < brightness(ramp[i - 1])) {
                return false;
            }
        }
        return true;
    }

    public static int[] recolor(int[] argb, int width, int height, int[][] fromRamp, int[][] toRamp,
                                PaletteMaterial material, List<List<Integer>> ignore, boolean steps) {
        List<Integer> shades = findShades(argb, width, height, fromRamp, ignore);
        Map<Integer, Integer> mapping = steps && shades.size() == toRamp.length
                ? stepMap(shades, toRamp) : shadeMap(shades, toRamp, material, countPixels(argb));
        int[] out = new int[argb.length];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = argb[y * width + x];
                Integer swapped = ignored(ignore, x, y) ? null : mapping.get(pixel & 0xFFFFFF);
                out[y * width + x] = swapped == null ? pixel : (pixel & 0xFF000000) | swapped;
            }
        }
        return out;
    }

    static List<Integer> findShades(int[] argb, int width, int height, int[][] fromRamp, List<List<Integer>> ignore) {
        List<Double> hues = rampHues(fromRamp);
        Set<Integer> found = new HashSet<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = argb[y * width + x];
                if (!ignored(ignore, x, y) && (pixel >>> 24) != 0 && belongsToRamp(channels(pixel & 0xFFFFFF), hues)) {
                    found.add(pixel & 0xFFFFFF);
                }
            }
        }
        List<Integer> sorted = new ArrayList<>(found);
        sorted.sort((a, b) -> Double.compare(brightness(channels(a)), brightness(channels(b))));
        return sorted;
    }

    private static boolean ignored(List<List<Integer>> ignore, int x, int y) {
        for (List<Integer> rect : ignore) {
            if (x >= rect.get(0) && y >= rect.get(1) && x < rect.get(0) + rect.get(2) && y < rect.get(1) + rect.get(3)) {
                return true;
            }
        }
        return false;
    }

    private static Map<Integer, Integer> countPixels(int[] argb) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (int pixel : argb) {
            if ((pixel >>> 24) != 0) {
                counts.merge(pixel & 0xFFFFFF, 1, Integer::sum);
            }
        }
        return counts;
    }

    static Map<Integer, Integer> shadeMap(List<Integer> shades, int[][] ramp, PaletteMaterial m,
                                          Map<Integer, Integer> counts) {
        Map<Integer, Integer> mapping = m.light() > 0.0 ? bodyMap(shades, ramp, m, counts) : rampMap(shades, ramp, m);
        pullBackTop(shades, mapping, m.topKeep());
        return mapping;
    }

    // the brightest shade (rivets, lit edges) keeps only topKeep of its distance above the shade below it
    private static void pullBackTop(List<Integer> shades, Map<Integer, Integer> mapping, double keep) {
        if (keep >= 1.0 || shades.size() < 2) {
            return;
        }
        int[] mid = channels(mapping.get(shades.get(shades.size() - 2)));
        int[] top = channels(mapping.get(shades.get(shades.size() - 1)));
        int[] out = new int[3];
        for (int c = 0; c < 3; c++) {
            out[c] = (int) Math.rint(mid[c] + (top[c] - mid[c]) * keep);
        }
        mapping.put(shades.get(shades.size() - 1), pack(out[0], out[1], out[2]));
    }

    private static Map<Integer, Integer> bodyMap(List<Integer> shades, int[][] ramp, PaletteMaterial m,
                                                 Map<Integer, Integer> counts) {
        Map<Integer, Integer> mapping = new HashMap<>();
        if (shades.isEmpty()) {
            return mapping;
        }
        double[] positions = rampPositions(shades);
        double body = bodyPosition(shades, counts, positions);
        double[] base = hsv(sample(ramp, 0.5));
        for (int i = 0; i < shades.size(); i++) {
            double x = positions[i];
            double value;
            double saturation;
            double turn;
            if (x <= body) {
                double t = 1.0 - x / body;
                value = base[2] * (1.0 + (m.shadow() - 1.0) * t);
                saturation = base[1] * (1.0 + (m.shadowSat() - 1.0) * t);
                turn = -m.shadeHue() * t;
            } else {
                double t = Math.pow((x - body) / (1.0 - body), m.lightCurve());
                value = base[2] * (1.0 + (m.light() - 1.0) * t);
                saturation = base[1] * (1.0 + (m.lightSat() - 1.0) * t);
                turn = m.lightHue() * t;
            }
            double hue = base[1] >= MIN_SATURATION && turn != 0.0 ? towardYellow(base[0], turn) : base[0];
            mapping.put(shades.get(i), place(hue, Math.min(1.0, saturation * m.sat()), value, m.levels()));
        }
        return mapping;
    }

    private static double bodyPosition(List<Integer> shades, Map<Integer, Integer> counts, double[] positions) {
        long total = 0;
        for (int shade : shades) {
            total += counts.getOrDefault(shade, 0);
        }
        long seen = 0;
        for (int i = 0; i < shades.size(); i++) {
            seen += counts.getOrDefault(shades.get(i), 0);
            if (seen * 2 >= total) {
                return Math.min(0.95, Math.max(0.05, positions[i]));
            }
        }
        return 0.5;
    }

    // turns hue h (0..1) toward 60 degrees by deg, never past it, a negative turn goes away
    private static double towardYellow(double h, double deg) {
        double gap = ((h * 360.0 - 60.0 + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
        if (deg >= 0.0) {
            deg = Math.min(deg, Math.abs(gap));
        }
        double turn = gap > 0.0 ? -deg : deg;
        return ((h * 360.0 + turn) % 360.0 + 360.0) % 360.0 / 360.0;
    }

    private static int place(double hue, double saturation, double value, int levels) {
        double v = value;
        if (levels > 1) {
            v = Math.rint(v * (levels - 1)) / (levels - 1);
        }
        v = Math.min(1.0, Math.max(0.0, v));
        double[] rgb = hsvToRgb(hue, saturation, v);
        return pack((int) Math.rint(rgb[0] * 255), (int) Math.rint(rgb[1] * 255), (int) Math.rint(rgb[2] * 255));
    }

    private static Map<Integer, Integer> rampMap(List<Integer> shades, int[][] ramp, PaletteMaterial m) {
        Map<Integer, Integer> mapping = new HashMap<>();
        if (shades.isEmpty()) {
            return mapping;
        }
        double[] positions = rampPositions(shades);
        double[] ownValues = new double[shades.size()];
        double lowest = Double.MAX_VALUE;
        double highest = -Double.MAX_VALUE;
        for (int i = 0; i < ownValues.length; i++) {
            ownValues[i] = hsv(channels(shades.get(i)))[2];
            lowest = Math.min(lowest, ownValues[i]);
            highest = Math.max(highest, ownValues[i]);
        }
        double rampCenter = (hsv(ramp[0])[2] + hsv(ramp[ramp.length - 1])[2]) / 2.0;
        double ownCenter = (lowest + highest) / 2.0;
        double scale = contrastFit(highest - lowest, rampCenter);

        for (int i = 0; i < ownValues.length; i++) {
            double q = Math.pow(positions[i], m.gamma());
            double[] target = hsv(sample(ramp, q));
            double kept = rampCenter + (ownValues[i] - ownCenter) * scale;
            double value = Math.min(1.0, Math.max(0.0, target[2] + (kept - target[2]) * m.keep()));
            double hue = target[0];
            double saturation = target[1];
            if (m.contrast() != 1.0) {
                value = rampCenter + (value - rampCenter) * m.contrast();
            }
            if (m.shine() > 0.0 && m.shineStart() < 1.0 && q > m.shineStart()) {
                double t = (q - m.shineStart()) / (1.0 - m.shineStart());
                t = t * t * (3.0 - 2.0 * t);
                value = value + (1.0 - value) * m.shine() * t;
                saturation = saturation * (1.0 - m.shineDesat() * t);
            }
            if (m.shadeHue() != 0.0 || m.lightHue() != 0.0) {
                hue = towardYellow(hue, m.lightHue() * q - m.shadeHue() * (1.0 - q));
            }
            mapping.put(shades.get(i), place(hue, Math.min(1.0, saturation * m.sat()), value, m.levels()));
        }
        return mapping;
    }

    // the darkest shade takes the first step of the ramp, the next shade the next step, and so on
    static Map<Integer, Integer> stepMap(List<Integer> shades, int[][] ramp) {
        Map<Integer, Integer> mapping = new HashMap<>();
        for (int i = 0; i < shades.size(); i++) {
            mapping.put(shades.get(i), pack(ramp[i][0], ramp[i][1], ramp[i][2]));
        }
        return mapping;
    }

    private static double contrastFit(double span, double center) {
        if (span <= 0.0) {
            return 1.0;
        }
        return Math.min(1.0, Math.min(center, 1.0 - center) * 2.0 / span);
    }

    private static double[] rampPositions(List<Integer> shades) {
        double[] positions = new double[shades.size()];
        if (shades.size() == 1) {
            positions[0] = 0.5;
            return positions;
        }
        double low = brightness(channels(shades.get(0)));
        double high = brightness(channels(shades.get(shades.size() - 1)));
        for (int i = 0; i < positions.length; i++) {
            positions[i] = high - low < 1.0
                    ? (double) i / (positions.length - 1)
                    : (brightness(channels(shades.get(i))) - low) / (high - low);
        }
        return positions;
    }

    private static int[] sample(int[][] ramp, double position) {
        double spot = position * (ramp.length - 1);
        int low = (int) spot;
        int high = Math.min(low + 1, ramp.length - 1);
        double blend = spot - low;
        int[] out = new int[3];
        for (int c = 0; c < 3; c++) {
            out[c] = (int) Math.rint(ramp[low][c] + (ramp[high][c] - ramp[low][c]) * blend);
        }
        return out;
    }

    private static List<Double> rampHues(int[][] ramp) {
        List<Double> hues = new ArrayList<>();
        for (int[] shade : ramp) {
            double[] hsv = hsv(shade);
            if (hsv[1] >= MIN_SATURATION) {
                hues.add(hsv[0] * 360.0);
            }
        }
        return hues;
    }

    private static boolean belongsToRamp(int[] rgb, List<Double> hues) {
        double[] hsv = hsv(rgb);
        if (hues.isEmpty()) {
            return hsv[1] < MIN_SATURATION;
        }
        if (hsv[1] < MIN_SATURATION) {
            return false;
        }
        for (double reference : hues) {
            double gap = Math.abs(hsv[0] * 360.0 - reference) % 360.0;
            if (Math.min(gap, 360.0 - gap) <= HUE_TOLERANCE) {
                return true;
            }
        }
        return false;
    }

    private static double brightness(int[] rgb) {
        return rgb[0] * 0.299 + rgb[1] * 0.587 + rgb[2] * 0.114;
    }

    private static double[] hsv(int[] rgb) {
        double r = rgb[0] / 255.0;
        double g = rgb[1] / 255.0;
        double b = rgb[2] / 255.0;
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        if (min == max) {
            return new double[]{0.0, 0.0, max};
        }
        double span = max - min;
        double rc = (max - r) / span;
        double gc = (max - g) / span;
        double bc = (max - b) / span;
        double hue;
        if (r == max) {
            hue = bc - gc;
        } else if (g == max) {
            hue = 2.0 + rc - bc;
        } else {
            hue = 4.0 + gc - rc;
        }
        hue = hue / 6.0 % 1.0;
        if (hue < 0.0) {
            hue += 1.0;
        }
        return new double[]{hue, span / max, max};
    }

    private static double[] hsvToRgb(double h, double s, double v) {
        if (s == 0.0) {
            return new double[]{v, v, v};
        }
        int i = (int) (h * 6.0);
        double f = h * 6.0 - i;
        double p = v * (1.0 - s);
        double q = v * (1.0 - s * f);
        double t = v * (1.0 - s * (1.0 - f));
        return switch (i % 6) {
            case 0 -> new double[]{v, t, p};
            case 1 -> new double[]{q, v, p};
            case 2 -> new double[]{p, v, t};
            case 3 -> new double[]{p, q, v};
            case 4 -> new double[]{t, p, v};
            default -> new double[]{v, p, q};
        };
    }

    private static int pack(int r, int g, int b) {
        return (r << 16) | (g << 8) | b;
    }

    private static int[] channels(int rgb) {
        return new int[]{(rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF};
    }
}
