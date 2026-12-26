package com.novz1221.crude_chunks;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which client render sections are currently in the temporary coarse LOD state.
 * Keyed by SectionPos packed long (sectionNode).
 */
public final class CrudeChunkState {

    /** Set on the section compiler worker thread while compiling a coarse section. */
    public static final ThreadLocal<Boolean> DOWNSAMPLE = ThreadLocal.withInitial(() -> false);

    private static final Map<Long, Long> CRUDE_UNTIL = new ConcurrentHashMap<>();
    private static Vec3 lastPosition = null;
    private static String lastDimension = null;
    private static int teleportCooldownTicks = 0;
    private static final double TELEPORT_DISTANCE = 64.0;
    private static final int TELEPORT_COOLDOWN = 100;

    private CrudeChunkState() {}

    public static void markCrude(long sectionNode) {
        if (sectionNode == -1L) return;
        long durationMs = CrudeChunksConfig.getInstance().getDurationMs();
        if (durationMs <= 0) return;
        CRUDE_UNTIL.put(sectionNode, System.currentTimeMillis() + durationMs);
    }

    public static boolean isCrude(long sectionNode) {
        Long until = CRUDE_UNTIL.get(sectionNode);
        return until != null && System.currentTimeMillis() < until;
    }

    /** Removes and returns all sections whose coarse period has ended. */
    public static List<Long> consumeExpired() {
        long now = System.currentTimeMillis();
        List<Long> expired = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : CRUDE_UNTIL.entrySet()) {
            Long until = entry.getValue();
            if (until == null || now >= until) {
                if (CRUDE_UNTIL.remove(entry.getKey(), until)) {
                    expired.add(entry.getKey());
                }
            }
        }
        return expired;
    }

    public static void unmarkCrude(long sectionNode) {
        CRUDE_UNTIL.remove(sectionNode);
    }

    public static void clear() {
        CRUDE_UNTIL.clear();
    }

    public static void tickTeleportDetection() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            lastPosition = null;
            lastDimension = null;
            return;
        }
        Vec3 pos = mc.player.position();
        String dim = mc.level.dimension().identifier().toString();

        if (lastPosition != null && lastDimension != null) {
            if (!dim.equals(lastDimension) || lastPosition.distanceTo(pos) > TELEPORT_DISTANCE) {
                teleportCooldownTicks = TELEPORT_COOLDOWN;
                clear();
            }
        }
        lastPosition = pos;
        lastDimension = dim;
        if (teleportCooldownTicks > 0) {
            teleportCooldownTicks--;
        }
    }

    public static boolean isTeleportRecovery() {
        return teleportCooldownTicks > 0;
    }
}
