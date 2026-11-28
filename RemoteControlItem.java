package com.silvxer.dronewarfare.item;

import com.silvxer.dronewarfare.ShahedControl;
import com.silvxer.dronewarfare.ShahedEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Пульт. Пока он в руке, шахед летит туда, куда ты смотришь.
 * ПКМ — подрыв шахеда.
 */
public class RemoteControlItem extends Item {
    public RemoteControlItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        ShahedEntity drone = ShahedControl.find(serverLevel, player);
        if (drone == null) {
            player.displayClientMessage(Component.translatable("message.drone_warfare.no_drone"), true);
            return InteractionResult.FAIL;
        }
        drone.detonate();
        return InteractionResult.SUCCESS;
    }
}
