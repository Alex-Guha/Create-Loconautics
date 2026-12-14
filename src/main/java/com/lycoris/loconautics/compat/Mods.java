package com.lycoris.loconautics.compat;

import net.neoforged.fml.loading.LoadingModList;

public enum Mods {
    BURNT("burnt"),
    COMPUTERCRAFT("computercraft"),
    CREATE_BIG_CANNONS("createbigcannons"),
    CREATE_PROPULSION("createpropulsion"),
    CREATE_RAILWAYS_NAVIGATOR("createrailwaysnavigator"),
    CURIOS("curios"),
    HULLSTEEL("hullsteel"),
    IMMERSIVE_PORTALS_REVAMPED("immersive_portals_revamped"),
    IRIS("iris"),
    OFFROAD("offroad"),
    RAILWAYS("railways");

    private final String id;
    private final boolean loaded;

    Mods(String id) {
        this.id = id;
        loaded = LoadingModList.get().getModFileById(id) != null;
    }

    public String id() {
        return id;
    }

    public boolean isLoaded() {
        return loaded;
    }
}
