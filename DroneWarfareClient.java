package com.silvxer.dronewarfare.client;

import com.silvxer.dronewarfare.ModEntities;
import com.silvxer.dronewarfare.ModItems;
import com.silvxer.dronewarfare.ShahedEntity;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

public class DroneWarfareClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(ModModelLayers.SHAHED, ShahedModel::createLayer);
        EntityRenderers.register(ModEntities.SHAHED, ShahedRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(DroneWarfareClient::tickFpv);
    }

    /**
     * Если на тебе очки и твой шахед в воздухе — камера переключается на дрон (вид от первого лица).
     * Сняла очки или дрон взорвался — камера возвращается к игроку.
     */
    private static void tickFpv(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null) {
            return;
        }

        ShahedEntity drone = null;
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.FPV_GOGGLES)) {
            List<ShahedEntity> mine = client.level.getEntitiesOfClass(
                    ShahedEntity.class,
                    player.getBoundingBox().inflate(512.0),
                    e -> e.isAlive() && e.getOwnerId() == player.getId());
            if (!mine.isEmpty()) {
                drone = mine.get(0);
            }
        }

        if (drone != null) {
            if (client.getCameraEntity() != drone) {
                client.setCameraEntity(drone);
            }
            // Камера берёт поворот у дрона: подставляем взгляд игрока, чтобы мышь управляла видом.
            drone.yRotO = player.yRotO;
            drone.xRotO = player.xRotO;
            drone.setYRot(player.getYRot());
            drone.setXRot(player.getXRot());

            if (client.level.getGameTime() % 2 == 0) {
                double blocksPerTick = Math.sqrt(drone.distanceToSqr(drone.xo, drone.yo, drone.zo));
                double speedKmh = blocksPerTick * 20.0 * 3.6;
                int altitude = (int) drone.getY();
                player.displayClientMessage(Component.literal(
                        String.format("FPV  |  SPD %d km/h  |  ALT %d  |  RMB remote = BOOM", (int) speedKmh, altitude)), true);
            }
        } else if (client.getCameraEntity() instanceof ShahedEntity) {
            client.setCameraEntity(player);
        }
    }
}
