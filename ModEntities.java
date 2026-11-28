package com.silvxer.dronewarfare;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    private ModEntities() {}

    public static final ResourceKey<EntityType<?>> SHAHED_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, DroneWarfare.id("shahed"));

    public static final EntityType<ShahedEntity> SHAHED = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            SHAHED_KEY,
            EntityType.Builder.<ShahedEntity>of(ShahedEntity::new, MobCategory.MISC)
                    .sized(1.2f, 0.5f)
                    .eyeHeight(0.25f)
                    .clientTrackingRange(32)
                    .updateInterval(1)
                    .noSave()
                    .build(SHAHED_KEY));

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(SHAHED, ShahedEntity.createAttributes());
    }
}
