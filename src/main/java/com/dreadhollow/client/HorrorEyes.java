package com.dreadhollow.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Olhos que brilham no escuro, mesmo sem luz. */
public class HorrorEyes<T extends Mob> extends EyesLayer<T, StalkerModel<T>> {
    private final RenderType type;

    public HorrorEyes(RenderLayerParent<T, StalkerModel<T>> parent, ResourceLocation texture) {
        super(parent);
        this.type = RenderType.eyes(texture);
    }

    @Override
    public RenderType renderType() {
        return type;
    }
}
