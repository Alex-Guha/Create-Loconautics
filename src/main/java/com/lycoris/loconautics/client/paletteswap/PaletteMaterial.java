package com.lycoris.loconautics.client.paletteswap;

import com.google.gson.JsonObject;

import net.minecraft.util.GsonHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record PaletteMaterial(double keep, double sat, double gamma, double contrast, double shine,
                              double shineStart, double shineDesat, double shadeHue, double lightHue, int levels,
                              double light, double shadow, double lightCurve, double shadowSat, double lightSat,
                              double topKeep) {
    public static final PaletteMaterial STANDARD = new PaletteMaterial(0.8, 1.0, 1.0, 1.0, 0.0, 0.75, 0.0, 0.0, 0.0,
            0, 0.0, 0.35, 1.0, 1.0, 1.0, 1.0);

    public static PaletteMaterial fromJson(JsonObject obj) {
        PaletteMaterial s = STANDARD;
        return new PaletteMaterial(
                GsonHelper.getAsDouble(obj, "keep", s.keep), GsonHelper.getAsDouble(obj, "sat", s.sat),
                GsonHelper.getAsDouble(obj, "gamma", s.gamma), GsonHelper.getAsDouble(obj, "contrast", s.contrast),
                GsonHelper.getAsDouble(obj, "shine", s.shine), GsonHelper.getAsDouble(obj, "shine_start", s.shineStart),
                GsonHelper.getAsDouble(obj, "shine_desat", s.shineDesat),
                GsonHelper.getAsDouble(obj, "shade_hue", s.shadeHue),
                GsonHelper.getAsDouble(obj, "light_hue", s.lightHue), GsonHelper.getAsInt(obj, "levels", s.levels),
                GsonHelper.getAsDouble(obj, "light", s.light), GsonHelper.getAsDouble(obj, "shadow", s.shadow),
                GsonHelper.getAsDouble(obj, "light_curve", s.lightCurve),
                GsonHelper.getAsDouble(obj, "shadow_sat", s.shadowSat),
                GsonHelper.getAsDouble(obj, "light_sat", s.lightSat),
                GsonHelper.getAsDouble(obj, "top_keep", s.topKeep));
    }

    public PaletteMaterial withKnobs(double keep, double sat, double gamma) {
        return new PaletteMaterial(keep, sat, gamma, contrast, shine, shineStart, shineDesat, shadeHue, lightHue,
                levels, light, shadow, lightCurve, shadowSat, lightSat, topKeep);
    }
}
