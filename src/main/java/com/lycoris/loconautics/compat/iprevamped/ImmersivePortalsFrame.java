package com.lycoris.loconautics.compat.iprevamped;

import com.lycoris.loconautics.trainphysics.portal.PortalFrame;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import iprevamped.api.PortalMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import qouteall.imm_ptl.core.portal.Portal;

import java.util.UUID;

// a create portal edge through an immersive portals revamped portal, kept up to date: create's step between the two
// track faces stays zero length, as the rails travel it, but the faces are taken where they are now (a face on a ship
// moves with it, its node lies in the ship's plot) and the turn between the two sides is the portal's own, which may
// tilt or move with a ship
public final class ImmersivePortalsFrame implements PortalFrame.Live {

    // how far a portal of the edge may be from the near face, and how far its map may put the near face from the far
    private static final double SEARCH = 4.0;
    private static final double MATCH = 3.0;

    private final ServerLevel nearLevel;
    private final ServerLevel farLevel;
    private final Vec3 nearNode;
    private final Vec3 farNode;
    @Nullable private final UUID nearCarrier;
    @Nullable private final UUID farCarrier;
    private final UUID portalId;
    // when inverted the portal is on the far side of this frame
    private final boolean inverted;
    @Nullable private Portal portal;

    private ImmersivePortalsFrame(ServerLevel nearLevel, ServerLevel farLevel, Vec3 nearNode, Vec3 farNode,
                                  @Nullable UUID nearCarrier, @Nullable UUID farCarrier, UUID portalId,
                                  @Nullable Portal portal, boolean inverted) {
        this.nearLevel = nearLevel;
        this.farLevel = farLevel;
        this.nearNode = nearNode;
        this.farNode = farNode;
        this.nearCarrier = nearCarrier;
        this.farCarrier = farCarrier;
        this.portalId = portalId;
        this.portal = portal;
        this.inverted = inverted;
    }

    @Nullable
    public static PortalFrame.Live of(PortalFrame frame) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || frame.nearDim() == null || frame.farDim() == null) {
            return null;
        }
        ServerLevel near = server.getLevel(frame.nearDim());
        ServerLevel far = server.getLevel(frame.farDim());
        if (near == null || far == null) {
            return null;
        }
        UUID nearCarrier = carrierAt(near, frame.nearPoint());
        UUID farCarrier = carrierAt(far, frame.farPoint());
        Vec3 nearWorld = world(near, nearCarrier, frame.nearPoint());
        Vec3 farWorld = world(far, farCarrier, frame.farPoint());
        if (nearWorld == null || farWorld == null) {
            return null;
        }
        Portal best = null;
        double bestMiss = MATCH;
        for (Entity entity : near.getEntities((Entity) null, new AABB(nearWorld, nearWorld).inflate(SEARCH),
                e -> e instanceof Portal p && frame.farDim().equals(p.getDestDim()))) {
            Portal candidate = (Portal) entity;
            double miss = PortalMap.of(candidate).mapPoint(nearWorld).distanceTo(farWorld);
            if (miss < bestMiss) {
                bestMiss = miss;
                best = candidate;
            }
        }
        return best == null ? null : new ImmersivePortalsFrame(near, far, frame.nearPoint(), frame.farPoint(),
                nearCarrier, farCarrier, best.getUUID(), best, false);
    }

    @Override
    @Nullable
    public Vec3 nearWorld() {
        return world(nearLevel, nearCarrier, nearNode);
    }

    @Override
    @Nullable
    public Vec3 farWorld() {
        return world(farLevel, farCarrier, farNode);
    }

    @Override
    @Nullable
    public Vector3d toFar(Vector3dc near) {
        Vec3 from = nearWorld();
        Vec3 to = farWorld();
        Quaterniond turn = rotation();
        if (from == null || to == null || turn == null) {
            return null;
        }
        return turn.transform(new Vector3d(near).sub(from.x, from.y, from.z)).add(to.x, to.y, to.z);
    }

    @Override
    @Nullable
    public Vector3d toNear(Vector3dc far) {
        Vec3 from = nearWorld();
        Vec3 to = farWorld();
        Quaterniond turn = rotation();
        if (from == null || to == null || turn == null) {
            return null;
        }
        return turn.conjugate().transform(new Vector3d(far).sub(to.x, to.y, to.z)).add(from.x, from.y, from.z);
    }

    @Override
    @Nullable
    public Quaterniond rotation() {
        if (portal == null || portal.isRemoved()) {
            ServerLevel portalLevel = inverted ? farLevel : nearLevel;
            portal = portalLevel.getEntity(portalId) instanceof Portal found ? found : null;
        }
        if (portal == null) {
            return null;
        }
        Quaterniond turn = new Quaterniond(PortalMap.of(portal).rotation());
        return inverted ? turn.conjugate() : turn;
    }

    @Override
    public PortalFrame.Live inverted() {
        return new ImmersivePortalsFrame(farLevel, nearLevel, farNode, nearNode, farCarrier, nearCarrier, portalId,
                portal, !inverted);
    }

    @Nullable
    private static UUID carrierAt(ServerLevel level, Vec3 point) {
        SubLevel ship = Sable.HELPER.getContaining(level, BlockPos.containing(point));
        return ship == null ? null : ship.getUniqueId();
    }

    @Nullable
    private static Vec3 world(ServerLevel level, @Nullable UUID carrier, Vec3 node) {
        if (carrier == null) {
            return node;
        }
        SubLevelContainer container = SubLevelContainer.getContainer(level);
        SubLevel ship = container == null ? null : container.getSubLevel(carrier);
        if (ship == null || ship.isRemoved()) {
            return null;
        }
        Pose3dc pose = ship.logicalPose();
        return pose.transformPosition(node);
    }
}
