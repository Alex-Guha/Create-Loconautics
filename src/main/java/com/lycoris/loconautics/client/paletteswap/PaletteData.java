package com.lycoris.loconautics.client.paletteswap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lycoris.loconautics.LoconauticsConstants;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

@OnlyIn(Dist.CLIENT)
public final class PaletteData {
    public static final FileToIdConverter TEMPLATES = FileToIdConverter.json("palette_swap/templates");
    public static final FileToIdConverter SETS = FileToIdConverter.json("palette_swap/sets");
    public static final FileToIdConverter MATERIALS = FileToIdConverter.json("palette_swap/materials");
    public static final FileToIdConverter ASSIGN = FileToIdConverter.json("palette_swap/assign");

    private static final Pattern NAME = Pattern.compile("[a-z0-9_]+");

    private static final Map<ResourceManager, PaletteData> CACHE = new WeakHashMap<>();

    private final PaletteColors colors;
    private final Map<String, int[][]> templates = new LinkedHashMap<>();
    private final Map<String, List<String>> sets = new LinkedHashMap<>();
    private final Map<String, PaletteMaterial> materials = new LinkedHashMap<>();
    private final Map<String, String> assigned = new LinkedHashMap<>();

    private PaletteData(PaletteColors colors) {
        this.colors = colors;
    }

    public PaletteColors colors() {
        return colors;
    }

    public Map<String, int[][]> templates() {
        return templates;
    }

    public Map<String, List<String>> sets() {
        return sets;
    }

    public Map<String, PaletteMaterial> materials() {
        return materials;
    }

    public Map<String, String> assigned() {
        return assigned;
    }

    public static synchronized PaletteData get(ResourceManager manager) {
        return CACHE.computeIfAbsent(manager, PaletteData::load);
    }

    static List<Map.Entry<ResourceLocation, Resource>> inPackOrder(ResourceManager manager, FileToIdConverter files) {
        Map<String, Integer> packIndex = new LinkedHashMap<>();
        int index = 0;
        for (PackResources pack : (Iterable<PackResources>) manager.listPacks()::iterator) {
            packIndex.put(pack.packId(), index++);
        }
        List<Map.Entry<ResourceLocation, Resource>> out = new ArrayList<>();
        for (Map.Entry<ResourceLocation, List<Resource>> file : files.listMatchingResourceStacks(manager).entrySet()) {
            for (Resource resource : file.getValue()) {
                out.add(Map.entry(file.getKey(), resource));
            }
        }
        out.sort((a, b) -> {
            int byPack = Integer.compare(
                    packIndex.getOrDefault(a.getValue().sourcePackId(), Integer.MAX_VALUE),
                    packIndex.getOrDefault(b.getValue().sourcePackId(), Integer.MAX_VALUE));
            return byPack != 0 ? byPack : a.getKey().compareTo(b.getKey());
        });
        return out;
    }

    private static PaletteData load(ResourceManager manager) {
        PaletteData data = new PaletteData(PaletteColors.load(manager));
        data.loadTemplates(manager);
        data.loadSets(manager);
        data.loadMaterials(manager);
        data.loadAssigned(manager);
        return data;
    }

    private void loadTemplates(ResourceManager manager) {
        for (Map.Entry<ResourceLocation, Resource> file : inPackOrder(manager, TEMPLATES)) {
            try (Reader reader = file.getValue().openAsReader()) {
                JsonObject root = GsonHelper.parse(reader);
                for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(root, "templates").entrySet()) {
                    int[][] ramp = PaletteColors.readRamp(file.getKey(), entry.getKey(), entry.getValue());
                    if (ramp != null) {
                        templates.put(entry.getKey(), ramp);
                    }
                }
            } catch (IOException | RuntimeException e) {
                LoconauticsConstants.LOGGER.error("[PaletteSwap] bad template file {}: {}", file.getKey(), e.getMessage());
            }
        }
    }

    private void loadSets(ResourceManager manager) {
        Map<String, List<String>> raw = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, Resource> file : inPackOrder(manager, SETS)) {
            try (Reader reader = file.getValue().openAsReader()) {
                JsonObject root = GsonHelper.parse(reader);
                for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(root, "sets").entrySet()) {
                    if (!NAME.matcher(entry.getKey()).matches()) {
                        LoconauticsConstants.LOGGER.warn("[PaletteSwap] {} skipped set {}, names are lowercase letters, digits and underscores", file.getKey(), entry.getKey());
                        continue;
                    }
                    List<String> values = new ArrayList<>();
                    for (JsonElement value : GsonHelper.convertToJsonArray(entry.getValue(), entry.getKey())) {
                        values.add(GsonHelper.convertToString(value, entry.getKey()));
                    }
                    raw.put(entry.getKey(), values);
                }
            } catch (IOException | RuntimeException e) {
                LoconauticsConstants.LOGGER.error("[PaletteSwap] bad set file {}: {}", file.getKey(), e.getMessage());
            }
        }
        for (String name : raw.keySet()) {
            sets.put(name, expand(raw, name, new ArrayList<>()));
        }
    }

    private static List<String> expand(Map<String, List<String>> raw, String name, List<String> path) {
        if (path.contains(name)) {
            LoconauticsConstants.LOGGER.warn("[PaletteSwap] set {} refers to itself through {}, stopped", name, path);
            return new ArrayList<>();
        }
        path.add(name);
        List<String> out = new ArrayList<>();
        for (String value : raw.get(name)) {
            if (value.startsWith("#")) {
                String ref = value.substring(1);
                if (!raw.containsKey(ref)) {
                    LoconauticsConstants.LOGGER.warn("[PaletteSwap] set {} refers to unknown set {}, skipped", name, ref);
                    continue;
                }
                for (String inner : expand(raw, ref, path)) {
                    if (!out.contains(inner)) {
                        out.add(inner);
                    }
                }
            } else if (!out.contains(value)) {
                out.add(value);
            }
        }
        path.remove(path.size() - 1);
        return out;
    }

    private void loadMaterials(ResourceManager manager) {
        materials.put("standard", PaletteMaterial.STANDARD);
        for (Map.Entry<ResourceLocation, Resource> file : inPackOrder(manager, MATERIALS)) {
            try (Reader reader = file.getValue().openAsReader()) {
                JsonObject root = GsonHelper.parse(reader);
                for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(root, "materials").entrySet()) {
                    if (!NAME.matcher(entry.getKey()).matches()) {
                        LoconauticsConstants.LOGGER.warn("[PaletteSwap] {} skipped material {}, names are lowercase letters, digits and underscores", file.getKey(), entry.getKey());
                        continue;
                    }
                    JsonObject obj = GsonHelper.convertToJsonObject(entry.getValue(), entry.getKey());
                    materials.put(entry.getKey(), PaletteMaterial.fromJson(obj));
                }
            } catch (IOException | RuntimeException e) {
                LoconauticsConstants.LOGGER.error("[PaletteSwap] bad material file {}: {}", file.getKey(), e.getMessage());
            }
        }
    }

    private void loadAssigned(ResourceManager manager) {
        for (Map.Entry<ResourceLocation, Resource> file : inPackOrder(manager, ASSIGN)) {
            try (Reader reader = file.getValue().openAsReader()) {
                JsonObject root = GsonHelper.parse(reader);
                JsonObject assign = GsonHelper.getAsJsonObject(root, "assign");
                for (Map.Entry<String, JsonElement> entry : assign.entrySet()) {
                    if (!entry.getKey().startsWith("#")) {
                        continue;
                    }
                    String ref = entry.getKey().substring(1);
                    List<String> list = sets.get(ref);
                    if (list == null) {
                        LoconauticsConstants.LOGGER.warn("[PaletteSwap] {} assigns unknown set {}, skipped", file.getKey(), ref);
                        continue;
                    }
                    String material = GsonHelper.convertToString(entry.getValue(), entry.getKey());
                    for (String color : list) {
                        assigned.put(color, material);
                    }
                }
                for (Map.Entry<String, JsonElement> entry : assign.entrySet()) {
                    if (!entry.getKey().startsWith("#")) {
                        assigned.put(entry.getKey(), GsonHelper.convertToString(entry.getValue(), entry.getKey()));
                    }
                }
            } catch (IOException | RuntimeException e) {
                LoconauticsConstants.LOGGER.error("[PaletteSwap] bad assign file {}: {}", file.getKey(), e.getMessage());
            }
        }
    }

    public List<String> expand(List<String> names) {
        List<String> out = new ArrayList<>();
        for (String name : names) {
            if (name.startsWith("#")) {
                List<String> list = sets.get(name.substring(1));
                if (list == null) {
                    LoconauticsConstants.LOGGER.warn("[PaletteSwap] no set named {}, skipped", name.substring(1));
                    continue;
                }
                for (String inner : list) {
                    if (!out.contains(inner)) {
                        out.add(inner);
                    }
                }
            } else if (!out.contains(name)) {
                out.add(name);
            }
        }
        return out;
    }
}
