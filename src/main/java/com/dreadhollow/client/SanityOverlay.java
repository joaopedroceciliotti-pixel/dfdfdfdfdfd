package com.dreadhollow.client;

import com.dreadhollow.DreadClientConfig;
import com.dreadhollow.DreadHollow;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Vinheta de medo, HUD do olho e a tela do susto. */
public class SanityOverlay {
    private static final ResourceLocation VIGNETTE = new ResourceLocation(DreadHollow.MODID, "textures/gui/vignette.png");
    private static final ResourceLocation EYE = new ResourceLocation(DreadHollow.MODID, "textures/gui/eye.png");
    private static final ResourceLocation JUMPSCARE = new ResourceLocation(DreadHollow.MODID, "textures/gui/jumpscare.png");

    /** Vinheta escura/avermelhada que fecha conforme a sanidade cai + o susto. */
    public static final IGuiOverlay VIGNETTE_OVERLAY = (ForgeGui gui, GuiGraphics g, float pt, int w, int h) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        float s = ClientSanity.smooth(pt);
        float intensity = Mth.clamp((70.0F - s) / 70.0F, 0.0F, 1.0F);

        if (intensity > 0.01F) {
            float time = (mc.player.tickCount + pt) * (0.12F + intensity * 0.18F);
            float pulse = 0.82F + 0.18F * Mth.sin(time);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            g.setColor(1.0F, 1.0F, 1.0F, Mth.clamp(intensity * 0.95F * pulse, 0.0F, 1.0F));
            g.blit(VIGNETTE, 0, 0, -90, 0.0F, 0.0F, w, h, w, h);
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
        }

        if (ClientSanity.scareTicks > 0) {
            drawScare(g, w, h, pt);
        }
    };

    private static void drawScare(GuiGraphics g, int w, int h, float pt) {
        boolean calm = DreadClientConfig.REDUCE_FLASHING.get();
        float life = (ClientSanity.scareTicks - pt) / ClientSanity.scareMax; // 1 -> 0
        float alpha = Mth.clamp(life * 2.2F, 0.0F, 1.0F);
        if (calm) {
            alpha *= 0.55F;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.fill(0, 0, w, h, ((int) (alpha * 255.0F) << 24));

        float jitter = calm ? 0.0F : 10.0F * life;
        float ox = (float) (Math.random() - 0.5D) * jitter;
        float oy = (float) (Math.random() - 0.5D) * jitter;
        float scale = 1.0F + (1.0F - life) * 0.25F;

        g.pose().pushPose();
        g.pose().translate(w / 2.0F + ox, h / 2.0F + oy, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.setColor(1.0F, 1.0F, 1.0F, alpha);
        g.blit(JUMPSCARE, -h / 2, -h / 2, 0, 0.0F, 0.0F, h, h, h, h);
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        g.pose().popPose();

        if (!calm && life > 0.85F) {
            g.fill(0, 0, w, h, 0x99FFFFFF);
        }
        RenderSystem.disableBlend();
    }

    /** Olho + barra de sanidade no canto superior esquerdo. */
    public static final IGuiOverlay HUD_OVERLAY = (ForgeGui gui, GuiGraphics g, float pt, int w, int h) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.options.renderDebug
                || !DreadClientConfig.SHOW_HUD.get() || mc.player.isCreative() || mc.player.isSpectator()) {
            return;
        }
        float s = ClientSanity.smooth(pt);
        if (s >= 99.0F) {
            return;
        }
        int x = 8;
        int y = 8;
        if (s < 30.0F) {
            x += (int) Math.round((Math.random() - 0.5D) * 3.0D);
            y += (int) Math.round((Math.random() - 0.5D) * 3.0D);
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(EYE, x, y, 0, 0.0F, 0.0F, 16, 16, 16, 16);

        int barX = x + 20;
        int barY = y + 6;
        int barW = 52;
        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + 5, 0xAA000000);
        int filled = Math.round(barW * (s / 100.0F));
        int rgb = Mth.hsvToRgb(Mth.clamp(s / 100.0F, 0.0F, 1.0F) * 0.33F, 0.75F, 0.90F);
        g.fill(barX, barY, barX + filled, barY + 4, 0xFF000000 | rgb);
        RenderSystem.disableBlend();
    };
}
