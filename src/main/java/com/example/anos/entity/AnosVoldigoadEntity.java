package com.example.anos.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Demon King Anos Voldigoad as a boss mob.
 * Attacks: Ruin Sweep (melee), Dark Eruption (ranged area), Demon Domain (weakens nearby players).
 * Below half health he is "awakened": faster, stronger, and attacks more often.
 * The attack names and numbers are placeholders until they are checked against the novel.
 */
public class AnosVoldigoadEntity extends Monster {
    private static final int SWEEP_COOLDOWN = 60;
    private static final int ERUPTION_COOLDOWN = 160;
    private static final int DOMAIN_COOLDOWN = 400;

    private int sweepCd = 0;
    private int eruptionCd = 0;
    private int domainCd = 200;

    public AnosVoldigoadEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean isAwakened() {
        return this.getHealth() <= this.getMaxHealth() * 0.5F;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Level lvl = this.getCommandSenderWorld();
        if (lvl.isClientSide || !this.isAlive()) {
            return;
        }

        if (sweepCd > 0) sweepCd--;
        if (eruptionCd > 0) eruptionCd--;
        if (domainCd > 0) domainCd--;

        if (this.isAwakened()) {
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 1, false, false));
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, false, false));
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            double dist = this.distanceTo(target);
            if (dist < 4.0D && sweepCd == 0) {
                ruinSweep(lvl);
                sweepCd = this.isAwakened() ? 35 : SWEEP_COOLDOWN;
            } else if (dist >= 4.0D && dist < 16.0D && eruptionCd == 0) {
                darkEruption(lvl, target);
                eruptionCd = this.isAwakened() ? 100 : ERUPTION_COOLDOWN;
            }
        }

        if (domainCd == 0) {
            demonDomain(lvl);
            domainCd = DOMAIN_COOLDOWN;
        }
    }

    /** Melee: hits everything right around him and pushes it back. */
    private void ruinSweep(Level lvl) {
        AABB box = this.getBoundingBox().inflate(3.5D);
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F;
        for (LivingEntity l : lvl.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
            l.hurt(this.damageSources().mobAttack(this), dmg);
            l.knockback(1.2D, this.getX() - l.getX(), this.getZ() - l.getZ());
        }
        this.swing(InteractionHand.MAIN_HAND);
        lvl.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    /** Ranged: an area burst at the target's position that inflicts Wither. */
    private void darkEruption(Level lvl, LivingEntity target) {
        Vec3 c = target.position();
        AABB box = new AABB(c.x - 4.0D, c.y - 1.0D, c.z - 4.0D, c.x + 4.0D, c.y + 3.0D, c.z + 4.0D);
        for (LivingEntity l : lvl.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
            l.hurt(this.damageSources().mobAttack(this), 10.0F);
            l.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
        }
        if (lvl instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, c.x, c.y + 1.0D, c.z, 60, 2.0D, 1.0D, 2.0D, 0.05D);
        }
        lvl.playSound(null, c.x, c.y, c.z, SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1.5F, 0.5F);
    }

    /** Domain: players within 24 blocks get slowed and weakened; Anos regenerates. */
    private void demonDomain(Level lvl) {
        AABB box = this.getBoundingBox().inflate(24.0D);
        for (Player p : lvl.getEntitiesOfClass(Player.class, box, Player::isAlive)) {
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
        }
        this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        lvl.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0F, 0.5F);
    }
}
