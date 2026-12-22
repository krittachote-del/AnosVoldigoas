package com.example.anos.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Ruin Sword: a netherite-tier blade.
 * Every hit inflicts Wither. Right-click: a dash forward that cuts everything along the path.
 * Placeholder name and numbers until they are checked against the novel.
 */
public class RuinSwordItem extends SwordItem {
    private static final int SLASH_COOLDOWN = 100;
    private static final double DASH_SPEED = 1.8D;
    private static final double SLASH_REACH = 6.0D;
    private static final float SLASH_DAMAGE = 14.0F;

    public RuinSwordItem(Item.Properties props) {
        super(Tiers.NETHERITE, 9, -2.4F, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        Vec3 look = player.getLookAngle();
        Vec3 dir = new Vec3(look.x, 0.0D, look.z);
        if (dir.lengthSqr() < 1.0E-4D) {
            return InteractionResultHolder.fail(stack);
        }
        dir = dir.normalize();

        if (!level.isClientSide) {
            AABB path = player.getBoundingBox().expandTowards(dir.scale(SLASH_REACH)).inflate(1.5D);
            for (LivingEntity l : level.getEntitiesOfClass(LivingEntity.class, path,
                    e -> e != player && e.isAlive())) {
                l.hurt(player.damageSources().playerAttack(player), SLASH_DAMAGE);
                l.knockback(1.0D, player.getX() - l.getX(), player.getZ() - l.getZ());
            }
            player.setDeltaMovement(dir.x * DASH_SPEED, 0.1D, dir.z * DASH_SPEED);
            player.hurtMarked = true;
            player.getCooldowns().addCooldown(this, SLASH_COOLDOWN);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.6F);
        }
        player.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
