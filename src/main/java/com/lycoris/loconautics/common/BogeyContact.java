package com.lycoris.loconautics.common;

import com.lycoris.loconautics.LoconauticsConstants;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class BogeyContact {
    // from the bogey block center down to where the ghost wheel plate under it ends
    public static final double WHEEL_DEPTH = 1.5 - LoconauticsConstants.RAIL_HEAD_HEIGHT;

    private static final double GAP = 0.15;
    private static final double SINK = 0.25;
    private static final double HALF_WIDTH = 0.4;

    private BogeyContact() {
    }

    // side is 1 for a bogey standing on its wheels, -1 for a hanging one
    public static boolean touches(Level level, double x, double y, double z, double side) {
        double low = y - side * (WHEEL_DEPTH + GAP);
        double high = y - side * (WHEEL_DEPTH - SINK);
        AABB sole = new AABB(x - HALF_WIDTH, low, z - HALF_WIDTH, x + HALF_WIDTH, high, z + HALF_WIDTH);
        return level.getBlockCollisions(null, sole).iterator().hasNext();
    }
}
