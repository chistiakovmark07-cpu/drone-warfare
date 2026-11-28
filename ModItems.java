package com.silvxer.dronewarfare;

import com.silvxer.dronewarfare.item.RemoteControlItem;
import com.silvxer.dronewarfare.item.ShahedItem;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.component.Equippable;

public final class ModItems {
    private ModItems() {}

    public static final ResourceKey<EquipmentAsset> GOGGLES_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, DroneWarfare.id("fpv_goggles"));

    public static final Item SHAHED = register("shahed", ShahedItem::new,
            new Item.Properties().stacksTo(1));

    public static final Item REMOTE_CONTROL = register("remote_control", RemoteControlItem::new,
            new Item.Properties().stacksTo(1));

    public static final Item FPV_GOGGLES = register("fpv_goggles", Item::new,
            new Item.Properties().stacksTo(1).component(
                    DataComponents.EQUIPPABLE,
                    Equippable.builder(EquipmentSlot.HEAD).setAsset(GOGGLES_ASSET).build()));

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DroneWarfare.id(name));
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> {
            tab.accept(SHAHED);
            tab.accept(REMOTE_CONTROL);
            tab.accept(FPV_GOGGLES);
        });
    }
}
