package com.silvxer.dronewarfare.item;

import com.silvxer.dronewarfare.ModEntities;
import com.silvxer.dronewarfare.ShahedControl;
import com.silvxer.dronewarfare.ShahedEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** ПКМ — запустить шахед в сторону взгляда (с небольшим подъёмом). */
public class ShahedItem extends Item {
    public ShahedItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (ShahedControl.find(serverLevel, player) != null) {
            player.displayClientMessage(Component.translatable("message.drone_warfare.already_flying"), true);
            return InteractionResult.FAIL;
        }

        Vec3 look = player.getLookAngle();
        Vec3 direction = new Vec3(look.x, Math.max(look.y, 0.35), look.z).normalize();

        ShahedEntity drone = new ShahedEntity(ModEntities.SHAHED, serverLevel);
        Vec3 spawn = player.getEyePosition().add(direction.scale(1.8));
        drone.setPos(spawn.x, spawn.y - 0.25, spawn.z);
        drone.launch(player, direction);
        serverLevel.addFreshEntity(drone);

        ItemStack stack = player.getItemInHand(hand);
        stack.consume(1, player);
        player.displayClientMessage(Component.translatable("message.drone_warfare.launched"), true);
        return InteractionResult.SUCCESS;
    }
}
