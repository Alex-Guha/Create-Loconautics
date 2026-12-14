package com.lycoris.loconautics.compat.iprevamped;

import com.lycoris.loconautics.trainphysics.teleport.TrainTeleporter;
import com.lycoris.loconautics.trainphysics.wheels.GhostWheelBodies;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import iprevamped.api.IPShipCrossingAPI;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

// immersive portals revamped moves ships through its portals itself: a ship part way through a portal is carried by
// it, and once wholly through it is removed and loaded again in the destination, often on another plot. this does
// around that move what our own teleport does around its own, so trains, couplings, drivers and strands come along
public final class ImmersivePortalsCrossing implements IPShipCrossingAPI.Listener {

    private static final Map<UUID, TrainTeleporter.ExternalMove> MOVES = new HashMap<>();

    // ghost wheel bodies that went before their car: their copies are dropped on arrival, the car builds new ones
    private static final Set<UUID> STRAY_WHEELS = new HashSet<>();

    private ImmersivePortalsCrossing() {
    }

    public static void register() {
        IPShipCrossingAPI.addListener(new ImmersivePortalsCrossing());
    }

    @Override
    public void beforeMove(IPShipCrossingAPI.ShipMove move) {
        UUID id = move.ship().getUniqueId();
        TrainTeleporter.ExternalMove external = MOVES.get(id);
        if (external == null) {
            external = TrainTeleporter.beginExternalMove(move.source(), move.destination(), move.travelling());
            for (UUID member : external.moving()) {
                MOVES.put(member, external);
            }
        }
        if (GhostWheelBodies.isWheelBody(id)) {
            // never released here: it is the body being moved
            STRAY_WHEELS.add(id);
            return;
        }
        TrainTeleporter.beforeExternalMove(external, move.ship(), move::mapPoint);
    }

    @Override
    public void moveFailed(IPShipCrossingAPI.ShipMove move, @Nullable ServerSubLevel restored, BlockPos shift) {
        TrainTeleporter.ExternalMove external = MOVES.get(move.ship().getUniqueId());
        if (external != null && restored != null) {
            TrainTeleporter.externalMoveFailed(external, move.ship().getUniqueId(), shift);
        }
    }

    @Override
    public void afterMoved(IPShipCrossingAPI.GroupMoved moved) {
        TrainTeleporter.ExternalMove external = null;
        for (UUID id : moved.shifts().keySet()) {
            external = external != null ? external : MOVES.get(id);
        }
        for (UUID id : moved.stayed()) {
            external = external != null ? external : MOVES.get(id);
        }
        if (external == null) {
            return;
        }
        for (UUID member : external.moving()) {
            MOVES.remove(member);
            if (STRAY_WHEELS.remove(member) && moved.shifts().containsKey(member)) {
                discard(moved.destination(), member);
            }
        }
        TrainTeleporter.finishExternalMove(external, moved.destination(), moved.shifts());
    }

    private static void discard(ServerLevel level, UUID id) {
        ServerSubLevelContainer container = SubLevelContainer.getContainer(level);
        if (container != null && container.getSubLevel(id) instanceof ServerSubLevel sub && !sub.isRemoved()) {
            sub.getPlot().destroyAllBlocks();
            container.removeSubLevel(sub, SubLevelRemovalReason.REMOVED);
        }
    }
}
