package com.dreadhollow.client;

import com.dreadhollow.DreadHollow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderer compartilhado pelo Espreitador e pelo Observador (muda textura e altura). */
public class HorrorRenderer<T extends Mob> extends MobRenderer<T, StalkerModel<T>> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(DreadHollow.MODID, "horror_humanoid"), "main");

    private final ResourceLocation texture;
    private final float heightScale;

    public HorrorRenderer(EntityRendererProvider.Context ctx, String name, float heightScale, float shadow) {
        super(ctx, new StalkerModel<>(ctx.bakeLayer(LAYER)), shadow);
        this.texture = new ResourceLocation(DreadHollow.MODID, "textures/entity/" + name + ".png");
        this.heightScale = heightScale;
        this.addLayer(new HorrorEyes<>(this, new ResourceLocation(DreadHollow.MODID, "textures/entity/" + name + "_eyes.png")));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.0F, heightScale, 1.0F);
    }
}
