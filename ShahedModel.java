package com.silvxer.dronewarfare.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** СГЕНЕРИРОВАНО tools/gen_assets.py — правь скрипт, а не этот файл. */
public class ShahedModel extends EntityModel<ShahedRenderState> {
    private final ModelPart drone;
    private final ModelPart prop;

    public ShahedModel(ModelPart root) {
        super(root);
        this.drone = root.getChild("drone");
        this.prop = this.drone.getChild("prop");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition drone = root.addOrReplaceChild("drone",
                CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0f, -2.0f, -14.0f, 4.0f, 4.0f, 26.0f)
                .texOffs(107, 0).addBox(-1.5f, -1.5f, -17.0f, 3.0f, 3.0f, 3.0f)
                .texOffs(120, 0).addBox(-1.0f, -1.0f, -19.0f, 2.0f, 2.0f, 2.0f)
                .texOffs(92, 0).addBox(-2.0f, -2.0f, 12.0f, 4.0f, 4.0f, 3.0f)
                .texOffs(0, 31).addBox(-2.0f, 0.5f, -8.0f, 4.0f, 1.0f, 3.0f)
                .texOffs(15, 31).addBox(-5.0f, 0.5f, -5.0f, 10.0f, 1.0f, 3.0f)
                .texOffs(42, 31).addBox(-8.0f, 0.5f, -2.0f, 16.0f, 1.0f, 3.0f)
                .texOffs(0, 36).addBox(-11.0f, 0.5f, 1.0f, 22.0f, 1.0f, 3.0f)
                .texOffs(51, 36).addBox(-14.0f, 0.5f, 4.0f, 28.0f, 1.0f, 3.0f)
                .texOffs(0, 41).addBox(-16.0f, 0.5f, 7.0f, 32.0f, 1.0f, 3.0f)
                .texOffs(0, 46).addBox(-18.0f, 0.5f, 10.0f, 36.0f, 1.0f, 3.0f)
                .texOffs(66, 0).addBox(-19.0f, -6.0f, 8.0f, 1.0f, 12.0f, 5.0f)
                .texOffs(79, 0).addBox(18.0f, -6.0f, 8.0f, 1.0f, 12.0f, 5.0f),
                PartPose.offset(0.0f, 20.0f, 0.0f));

        drone.addOrReplaceChild("prop",
                CubeListBuilder.create()
                .texOffs(79, 46).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f)
                .texOffs(88, 46).addBox(-9.0f, -0.5f, -0.5f, 18.0f, 1.0f, 1.0f)
                .texOffs(61, 0).addBox(-0.5f, -9.0f, -0.5f, 1.0f, 18.0f, 1.0f),
                PartPose.offset(0.0f, 0.0f, 16.0f));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(ShahedRenderState state) {
        super.setupAnim(state);
        // нос смотрит в -Z, положительный xRot = нос вниз
        this.drone.xRot = state.xRot * Mth.DEG_TO_RAD;
        // крен убран, пропеллер крутится
        this.prop.zRot = state.ageInTicks * 2.4f;
    }
}
