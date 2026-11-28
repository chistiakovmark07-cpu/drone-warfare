package com.silvxer.dronewarfare;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Связь «игрок → его запущенный шахед». Живёт только пока работает сервер. */
public final class ShahedControl {
    private ShahedControl() {}

    private static final Map<UUID, UUID> DRONES = new HashMap<>();

    public static void bind(UUID player, UUID drone) {
        DRONES.put(player, drone);
    }

    public static ShahedEntity find(ServerLevel level, Player player) {
        UUID droneId = DRONES.get(player.getUUID());
        if (droneId == null) {
            return null;
        }
        Entity entity = level.getEntity(droneId);
        if (entity instanceof ShahedEntity drone && drone.isAlive()) {
            return drone;
        }
        DRONES.remove(player.getUUID());
        return null;
    }
}
