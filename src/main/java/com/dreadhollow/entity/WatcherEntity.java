package com.dreadhollow.entity;

import com.dreadhollow.registry.ModEntities;
import com.dreadhollow.registry.ModSounds;
import com.dreadhollow.sanity.Hallucinations;
import com.dreadhollow.sanity.Sanity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * O Observador. Fica parado ao longe, olhando para voce. Quando voce o encara demais
 * ou se aproxima, ele some... e as vezes algo pior toma o lugar dele.
 */
public class WatcherEntity extends PathfinderMob {
    private int stareTicks = 0;
    private int lifetime = 0;

    public WatcherEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new LookAtPlayerGoal(this, Player.class, 80.0F, 1.0F));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
        // nao empurra ninguem
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (random.nextInt(10) == 0) {
                level().addParticle(ParticleTypes.SMOKE, getRandomX(0.4D), getY() + random.nextDouble() * 2.0D, getRandomZ(0.4D), 0.0D, 0.0D, 0.0D);
            }
            return;
        }

        lifetime++;
        Player p = level().getNearestPlayer(this, 80.0D);
        if (p == null || lifetime > 20 * 150) {
            vanish(null, false);
            return;
        }
        if (p.isCreative() || p.isSpectator()) {
            return;
        }

        if (Sanity.isWatchedBy(this, p)) {
            stareTicks++;
        } else {
            stareTicks = Math.max(0, stareTicks - 1);
        }

        if (distanceToSqr(p) < 9.0D * 9.0D || stareTicks > 70) {
            vanish(p, true);
        }
    }

    private void vanish(Player p, boolean scare) {
        ServerLevel sl = (ServerLevel) level();
        sl.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 1.0D, getZ(), 30, 0.3D, 0.9D, 0.3D, 0.05D);
        if (scare && p instanceof ServerPlayer sp) {
            Hallucinations.playTo(sp, ModSounds.WATCHER_VANISH.get(), getX(), getY(), getZ(), 1.5F, 0.7F);
            Sanity.add(sp, -6.0F);
            if (Sanity.get(sp) < 45.0F && random.nextInt(4) == 0 && StalkerEntity.canSummonFor(sp)) {
                StalkerEntity s = ModEntities.STALKER.get().spawn(sl, blockPosition(), MobSpawnType.EVENT);
                if (s != null) {
                    s.setTarget(sp);
                }
            }
        }
        discard();
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return true;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }
}
