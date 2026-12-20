package com.dreadhollow.sanity;

import com.dreadhollow.entity.StalkerEntity;
import com.dreadhollow.entity.WatcherEntity;
import com.dreadhollow.registry.ModEntities;
import com.dreadhollow.registry.ModSounds;
import com.dreadhollow.util.Scheduler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Sustos "falsos" mandados so para o jogador: nada disso existe de verdade no mundo
 * (exceto o Observador e o Espreitador, que sao reais e perigosos).
 */
public final class Hallucinations {
    private static final String COOLDOWN_KEY = "dreadhollow_hallu_cd";
    private static final int MESSAGE_COUNT = 8;

    private Hallucinations() {}

    /** Chamado 1x por segundo por jogador. */
    public static void tick(ServerPlayer p, float sanity) {
        if (sanity >= 65.0F) {
            return;
        }
        long now = p.serverLevel().getGameTime();
        if (now < p.getPersistentData().getLong(COOLDOWN_KEY)) {
            return;
        }
        float t = (65.0F - sanity) / 65.0F;
        float chance = (float) Math.pow(t, 1.5D) * 0.25F;
        if (p.getRandom().nextFloat() > chance) {
            return;
        }
        trigger(p, sanity, false);
        int cd = 20 * (6 + p.getRandom().nextInt(10));
        p.getPersistentData().putLong(COOLDOWN_KEY, now + cd);
    }

    /** Dispara um evento. {@code force} ignora limites (usado pelo comando /dread event). */
    public static void trigger(ServerPlayer p, float sanity, boolean force) {
        RandomSource rng = p.getRandom();
        int roll = rng.nextInt(100);

        if (sanity < 22.0F && roll < 14 && StalkerEntity.canSummonFor(p)) {
            spawnStalker(p);
        } else if (sanity < 50.0F && roll < 34) {
            spawnWatcher(p);
        } else if (roll < 48) {
            footsteps(p);
        } else if (roll < 58) {
            creeperHiss(p);
        } else if (roll < 68) {
            door(p);
        } else if (roll < 78) {
            knocks(p);
        } else if (roll < 88) {
            whisper(p);
        } else if (sanity < 35.0F) {
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false, false));
            whisper(p);
        } else {
            glitchMessage(p);
        }
    }

    // ----- eventos -----

    public static void footsteps(ServerPlayer p) {
        Vec3 back = backward(p);
        SoundEvent step = p.serverLevel().getBlockState(p.blockPosition().below()).getSoundType().getStepSound();
        for (int i = 0; i < 6; i++) {
            final double dist = 11.0D - i * 1.7D;
            Scheduler.later(i * 8, () -> {
                Vec3 pos = p.position().add(back.scale(dist));
                playTo(p, step, pos.x, pos.y, pos.z, 0.8F, 0.85F + p.getRandom().nextFloat() * 0.2F);
            });
        }
    }

    public static void creeperHiss(ServerPlayer p) {
        Vec3 pos = p.position().add(backward(p).scale(3.0D));
        playTo(p, SoundEvents.CREEPER_PRIMED, pos.x, pos.y, pos.z, 1.0F, 1.0F);
    }

    public static void door(ServerPlayer p) {
        Vec3 pos = randomAround(p, 6.0D, 10.0D);
        playTo(p, SoundEvents.WOODEN_DOOR_OPEN, pos.x, pos.y, pos.z, 1.0F, 0.8F);
        Scheduler.later(35, () -> playTo(p, SoundEvents.WOODEN_DOOR_CLOSE, pos.x, pos.y, pos.z, 1.0F, 0.8F));
    }

    public static void knocks(ServerPlayer p) {
        Vec3 pos = p.position().add(backward(p).scale(2.5D)).add(0.0D, 1.0D, 0.0D);
        for (int i = 0; i < 3; i++) {
            Scheduler.later(i * 12, () -> playTo(p, SoundEvents.WOOD_HIT, pos.x, pos.y, pos.z, 1.2F, 0.7F));
        }
    }

    public static void whisper(ServerPlayer p) {
        Vec3 pos = p.position().add(backward(p).scale(1.2D)).add(0.0D, 1.5D, 0.0D);
        playTo(p, ModSounds.WHISPER.get(), pos.x, pos.y, pos.z, 1.0F, 0.8F + p.getRandom().nextFloat() * 0.3F);
        if (p.getRandom().nextInt(3) == 0) {
            glitchMessage(p);
        }
    }

    public static void glitchMessage(ServerPlayer p) {
        int n = 1 + p.getRandom().nextInt(MESSAGE_COUNT);
        p.displayClientMessage(Component.translatable("message.dreadhollow.whisper." + n)
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
    }

    public static void spawnWatcher(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (!level.getEntitiesOfClass(WatcherEntity.class, p.getBoundingBox().inflate(64.0D)).isEmpty()) {
            return;
        }
        BlockPos pos = findSpot(p, 16.0D, 26.0D, true);
        if (pos != null) {
            ModEntities.WATCHER.get().spawn(level, pos, MobSpawnType.EVENT);
        }
    }

    public static void spawnStalker(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos pos = findSpot(p, 22.0D, 30.0D, false);
        if (pos != null) {
            StalkerEntity s = ModEntities.STALKER.get().spawn(level, pos, MobSpawnType.EVENT);
            if (s != null) {
                s.setTarget(p);
            }
        }
    }

    // ----- utilitarios -----

    /** Acha um chao valido a [min,max] blocos do jogador. {@code inFront}: dentro do campo de visao. */
    private static BlockPos findSpot(ServerPlayer p, double min, double max, boolean inFront) {
        RandomSource rng = p.getRandom();
        ServerLevel level = p.serverLevel();
        Vec3 look = p.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D).normalize();
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = inFront
                    ? (rng.nextDouble() - 0.5D) * Math.toRadians(100.0D)
                    : rng.nextDouble() * Math.PI * 2.0D;
            double dist = Mth.lerp(rng.nextDouble(), min, max);
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            Vec3 dir = new Vec3(look.x * cos - look.z * sin, 0.0D, look.x * sin + look.z * cos);
            BlockPos base = BlockPos.containing(p.getX() + dir.x * dist, p.getY(), p.getZ() + dir.z * dist);
            if (!level.hasChunkAt(base)) {
                continue;
            }
            BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
            if (Math.abs(ground.getY() - p.getY()) > 8 || !level.getFluidState(ground.below()).isEmpty()) {
                continue;
            }
            return ground;
        }
        return null;
    }

    private static Vec3 backward(ServerPlayer p) {
        Vec3 look = p.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
        if (look.lengthSqr() < 1.0E-4D) {
            return new Vec3(0.0D, 0.0D, 1.0D);
        }
        return look.normalize().scale(-1.0D);
    }

    private static Vec3 randomAround(ServerPlayer p, double min, double max) {
        RandomSource rng = p.getRandom();
        double a = rng.nextDouble() * Math.PI * 2.0D;
        double d = Mth.lerp(rng.nextDouble(), min, max);
        return p.position().add(Math.cos(a) * d, 0.0D, Math.sin(a) * d);
    }

    /** Toca um som so para esse jogador. */
    public static void playTo(ServerPlayer p, SoundEvent sound, double x, double y, double z, float vol, float pitch) {
        p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                SoundSource.AMBIENT, x, y, z, vol, pitch, p.getRandom().nextLong()));
    }
}
