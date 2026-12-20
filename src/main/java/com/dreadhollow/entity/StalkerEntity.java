package com.dreadhollow.entity;

import com.dreadhollow.DreadConfig;
import com.dreadhollow.block.RitualCandleBlock;
import com.dreadhollow.network.ModNetwork;
import com.dreadhollow.registry.ModSounds;
import com.dreadhollow.sanity.Sanity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * O Espreitador. Alto, palido, sem rosto. So se move quando ninguem olha para ele
 * (como um anjo chorao). Teleporta para tras de quem esta distraido. Velas rituais o repelem.
 */
public class StalkerEntity extends Monster {
    private boolean watched = false;
    private int watchCheckTimer = 0;
    private int teleportCooldown = 100;
    private int candleCheckTimer = 0;
    private boolean repelled = false;

    public StalkerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    public static boolean checkSpawnRules(EntityType<StalkerEntity> type, net.minecraft.world.level.ServerLevelAccessor level,
                                          MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (reason == MobSpawnType.NATURAL && !DreadConfig.STALKER_NATURAL_SPAWN.get()) {
            return false;
        }
        if (reason == MobSpawnType.NATURAL && random.nextInt(3) != 0) {
            return false; // raro de proposito
        }
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    /** Limita a um Espreitador por regiao para nao virar enxame. */
    public static boolean canSummonFor(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(StalkerEntity.class, p.getBoundingBox().inflate(96.0D)).isEmpty();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Congelado enquanto alguem olha (ou enquanto a vela o repele a fugir de ficar parado). */
    @Override
    protected boolean isImmobile() {
        return this.watched || super.isImmobile();
    }

    public boolean isWatched() {
        return watched;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (this.watched) {
            return false;
        }
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof ServerPlayer sp) {
            Sanity.add(sp, -12.0F);
            long now = level().getGameTime();
            long next = sp.getPersistentData().getLong("dreadhollow_scare_cd");
            if (DreadConfig.JUMPSCARES.get() && now >= next) {
                ModNetwork.sendScare(sp, 28);
                sp.getPersistentData().putLong("dreadhollow_scare_cd", now + 20 * 12);
            }
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (random.nextInt(6) == 0) {
                level().addParticle(ParticleTypes.ASH, getRandomX(0.5D), getRandomY(), getRandomZ(0.5D), 0.0D, -0.02D, 0.0D);
            }
            return;
        }
        ServerLevel sl = (ServerLevel) level();

        // 1) alguem esta me olhando?
        if (--watchCheckTimer <= 0) {
            watchCheckTimer = 2;
            boolean w = false;
            for (Player p : sl.players()) {
                if (p.distanceToSqr(this) < 64.0D * 64.0D && !p.isCreative() && Sanity.isWatchedBy(this, p)) {
                    w = true;
                    break;
                }
            }
            this.watched = w;
            if (w) {
                getNavigation().stop();
            }
        }

        // 2) vela ritual acesa por perto? foge dela
        if (--candleCheckTimer <= 0) {
            candleCheckTimer = 20;
            repelled = RitualCandleBlock.hasLitCandleNear(sl, blockPosition(), 7);
            if (repelled) {
                setTarget(null);
                sl.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.0D, getZ(), 6, 0.3D, 0.6D, 0.3D, 0.01D);
            }
        }
        if (repelled && !watched) {
            Player near = sl.getNearestPlayer(this, 12.0D);
            if (near != null) {
                Vec3 away = position().subtract(near.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(0.18D);
                setDeltaMovement(getDeltaMovement().add(away.x, 0.0D, away.z));
            }
        }

        // 3) teleporta para tras de um alvo distraido
        if (--teleportCooldown <= 0) {
            teleportCooldown = 120 + random.nextInt(160);
            if (!watched && !repelled && getTarget() instanceof Player t && distanceToSqr(t) > 14.0D * 14.0D) {
                teleportBehind(t);
            }
        }

        // 4) de dia, sem alvo, some
        if (tickCount > 600 && getTarget() == null && sl.isDay() && sl.canSeeSky(blockPosition())) {
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0D, getZ(), 12, 0.3D, 0.9D, 0.3D, 0.02D);
            discard();
        }
    }

    private void teleportBehind(Player p) {
        Vec3 look = p.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
        if (look.lengthSqr() < 1.0E-4D) {
            return;
        }
        Vec3 back = look.normalize().scale(-(8.0D + random.nextInt(5)));
        BlockPos base = BlockPos.containing(p.getX() + back.x, p.getY(), p.getZ() + back.z);
        for (int dy = 4; dy >= -4; dy--) {
            BlockPos t = base.above(dy);
            if (level().getBlockState(t.below()).blocksMotion()
                    && level().noCollision(this, getBoundingBox().move(t.getX() + 0.5D - getX(), t.getY() - getY(), t.getZ() + 0.5D - getZ()))) {
                teleportTo(t.getX() + 0.5D, t.getY(), t.getZ() + 0.5D);
                return;
            }
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.STALKER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.STALKER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.STALKER_DEATH.get();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return distanceToClosestPlayer > 128.0D;
    }
}
