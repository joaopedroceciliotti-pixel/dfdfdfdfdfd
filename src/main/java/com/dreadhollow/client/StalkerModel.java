package com.dreadhollow.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** Humanoide com postura errada: cabeca torta, bracos longos e frouxos, tremor sutil. */
public class StalkerModel<T extends Mob> extends HumanoidModel<T> {
    public StalkerModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        this.head.zRot = 0.30F + Mth.sin(ageInTicks * 0.05F) * 0.03F;
        this.head.xRot += 0.08F;

        if (entity.isAggressive()) {
            // bracos esticados para frente, garras abertas
            this.rightArm.xRot = -1.45F + Mth.sin(ageInTicks * 0.9F) * 0.04F;
            this.leftArm.xRot = -1.45F - Mth.sin(ageInTicks * 0.9F) * 0.04F;
            this.rightArm.zRot = -0.08F;
            this.leftArm.zRot = 0.08F;
        } else {
            // bracos pendurados, quase sem balanco
            this.rightArm.xRot *= 0.25F;
            this.leftArm.xRot *= 0.25F;
            this.rightArm.zRot = 0.06F + Mth.sin(ageInTicks * 0.07F) * 0.02F;
            this.leftArm.zRot = -0.06F - Mth.sin(ageInTicks * 0.07F) * 0.02F;
        }
    }
}
