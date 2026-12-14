package com.lycoris.loconautics.compat.iprevamped;

import iprevamped.api.IPPortalViewersAPI;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.joml.Vector3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ImmersivePortalsStrands {

    private ImmersivePortalsStrands() {
    }

    // players in other levels who see the strand's ends or middle through a portal get it tagged with its level, so
    // their client files it there and draws it in that world
    public static void sendToViewers(ServerLevel level, CustomPacketPayload payload, List<Vector3d> points) {
        Set<ServerPlayer> viewers = new HashSet<>();
        for (Vector3d point : List.of(points.get(0), points.get(points.size() / 2), points.get(points.size() - 1))) {
            for (ServerPlayer player : IPPortalViewersAPI.playersSeeing(level, BlockPos.containing(point.x, point.y, point.z))) {
                if (player.level() != level) {
                    viewers.add(player);
                }
            }
        }
        for (ServerPlayer player : viewers) {
            IPPortalViewersAPI.sendTo(player, level, payload);
        }
    }
}
