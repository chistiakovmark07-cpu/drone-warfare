package com.silvxer.dronewarfare.client;

import com.silvxer.dronewarfare.DroneWarfare;
import com.silvxer.dronewarfare.ShahedEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ShahedRenderer extends MobRenderer<ShahedEntity, ShahedRenderState, ShahedModel> {
    private static final Identifier TEXTURE = DroneWarfare.id("textures/entity/shahed.png");

    public ShahedRenderer(EntityRendererProvider.Context context) {
        super(context, new ShahedModel(context.bakeLayer(ModModelLayers.SHAHED)), 0.3f);
    }

    @Override
    public ShahedRenderState createRenderState() {
        return new ShahedRenderState();
    }

    @Override
    public Identifier getTextureLocation(ShahedRenderState state) {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(ShahedEntity entity, ShahedRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        // Дрон вращается целиком по курсу/тангажу самой сущности, а не по "телу и голове" моба.
        state.bodyRot = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        state.yRot = 0.0f;
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
    }
}
