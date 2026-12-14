package com.lycoris.loconautics.common.strand;

import com.lycoris.loconautics.compat.Mods;
import com.lycoris.loconautics.compat.iprevamped.ImmersivePortalsStrands;
import com.lycoris.loconautics.network.packets.attachment.StrandPointsPacket;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3d;

import java.util.List;

public final class StrandPackets {

    private StrandPackets() {
    }

    // to the players in the strand's level, and with immersive portals revamped to those who see it through a portal
    public static void send(ServerLevel level, StrandPointsPacket packet, List<Vector3d> points) {
        PacketDistributor.sendToPlayersInDimension(level, packet);
        if (Mods.IMMERSIVE_PORTALS_REVAMPED.isLoaded() && !points.isEmpty()) {
            ImmersivePortalsStrands.sendToViewers(level, packet, points);
        }
    }

    // a player who saw the strand through a portal would keep it, so with immersive portals revamped everyone is told
    public static void sendRemoval(ServerLevel level, StrandPointsPacket packet) {
        if (Mods.IMMERSIVE_PORTALS_REVAMPED.isLoaded()) {
            PacketDistributor.sendToAllPlayers(packet);
        } else {
            PacketDistributor.sendToPlayersInDimension(level, packet);
        }
    }
}
