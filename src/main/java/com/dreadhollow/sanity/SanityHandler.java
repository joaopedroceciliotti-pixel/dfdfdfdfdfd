package com.dreadhollow.sanity;

import com.dreadhollow.DreadConfig;
import com.dreadhollow.DreadHollow;
import com.dreadhollow.block.RitualCandleBlock;
import com.dreadhollow.entity.StalkerEntity;
import com.dreadhollow.entity.WatcherEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Logica de servidor: ganho/perda de sanidade, efeitos e alucinacoes. */
@Mod.EventBusSubscriber(modid = DreadHollow.MODID)
public class SanityHandler {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) {
            return;
        }
        if (!DreadConfig.SANITY_ENABLED.get() || p.isCreative() || p.isSpectator()) {
            return;
        }
        if (p.tickCount % 20 != 0) {
            return;
        }

        ServerLevel level = p.serverLevel();
        BlockPos pos = p.blockPosition();
        float delta = 0.0F;

        if (p.isSleeping()) {
            delta += 3.0F;
        } else {
            int light = level.getMaxLocalRawBrightness(pos);
            if (light <= 3) {
                delta -= 0.55F;
            } else if (light <= 7) {
                delta -= 0.15F;
            } else if (light >= 11) {
                delta += 0.25F;
            }

            if (!level.canSeeSky(pos) && pos.getY() < 40) {
                delta -= 0.12F;
            }
            if (level.isNight() && level.canSeeSky(pos)) {
                delta -= 0.10F;
            }

            for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24.0D),
                    m -> m instanceof StalkerEntity || m instanceof WatcherEntity)) {
                delta -= (m instanceof StalkerEntity) ? 0.9F : 0.4F;
            }
        }

        // so a perda e multiplicada pela dificuldade configurada
        if (delta < 0.0F) {
            delta *= DreadConfig.DRAIN_MULTIPLIER.get().floatValue();
        }
        if (!p.isSleeping() && RitualCandleBlock.hasLitCandleNear(level, pos, 6)) {
            delta += 1.2F;
        }

        if (delta != 0.0F) {
            Sanity.add(p, delta);
        } else {
            Sanity.set(p, Sanity.get(p)); // re-sincroniza de vez em quando
        }

        float s = Sanity.get(p);
        applyEffects(p, s);
        if (DreadConfig.HALLUCINATIONS.get()) {
            Hallucinations.tick(p, s);
        }
    }

    private static void applyEffects(ServerPlayer p, float s) {
        if (s <= 25.0F && p.getRandom().nextInt(5) == 0) {
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false, false));
        }
        if (s <= 10.0F) {
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false, false));
            if (p.getRandom().nextInt(6) == 0) {
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, false));
            }
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            Sanity.set(p, Sanity.get(p));
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            Sanity.set(p, Sanity.get(p));
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            Sanity.set(p, 70.0F);
        }
    }
}
