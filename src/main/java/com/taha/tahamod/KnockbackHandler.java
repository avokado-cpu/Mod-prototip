package com.taha.tahamod;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Melee/ok/mob saldirilarinda: hurt aninda gucu kaydet, ayni tick'teki ilk
 * LivingKnockBackEvent'te gucu degistir, sonrakileri (enchant/sprint KB) iptal et.
 * Boylece tek vurusta tek knockback olur.
 * Patlamada: kaynak merkezinden manuel knockback uygulanir.
 */
public class KnockbackHandler {

    private static final class Pending {
        final double strength;
        final long tick;
        boolean applied;

        Pending(double strength, long tick) {
            this.strength = strength;
            this.tick = tick;
        }
    }

    private final Map<UUID, Pending> pending = new HashMap<>();

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!TahaConfig.KNOCKBACK_ENABLED.get()) return;

        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) return;
        if (event.getAmount() <= 0) return;

        DamageSource source = event.getSource();
        long now = target.level().getGameTime();

        if (TahaConfig.KNOCKBACK_RESISTANCE_ZERO.get()) zeroResistance(target);

        if (source.isExplosion()) {
            double strength = TahaConfig.EXPLOSION_LEVEL.get() * 0.5;
            Vec3 center = source.getSourcePosition();
            double dx;
            double dz;
            if (center != null) {
                dx = center.x - target.getX();
                dz = center.z - target.getZ();
            } else {
                double a = Math.random() * Math.PI * 2.0;
                dx = Math.cos(a);
                dz = Math.sin(a);
            }
            if (dx * dx + dz * dz < 1.0E-8) {
                double a = Math.random() * Math.PI * 2.0;
                dx = Math.cos(a);
                dz = Math.sin(a);
            }
            target.knockback(strength, dx, dz);
            return;
        }

        Entity attacker = source.getEntity();
        if (attacker == null || attacker == target) return;

        double level;
        if (attacker instanceof Player) {
            if (!(target instanceof Player)) return; // oyuncu -> oyuncu olmayan: vanilla
            level = TahaConfig.PLAYER_TO_PLAYER_LEVEL.get();
        } else if (attacker instanceof LivingEntity) {
            level = TahaConfig.NON_PLAYER_LEVEL.get();
        } else {
            return; // cansiz kaynak (ok vb. kendi sahibi yukarida)
        }

        pending.values().removeIf(p -> p.tick != now);
        pending.put(target.getUUID(), new Pending(level * 0.5, now));
    }

    @SubscribeEvent
    public void onKnockBack(LivingKnockBackEvent event) {
        LivingEntity target = event.getEntity();
        Pending p = pending.get(target.getUUID());
        if (p == null) return;
        if (p.tick != target.level().getGameTime()) {
            pending.remove(target.getUUID());
            return;
        }
        if (!p.applied) {
            event.setStrength((float) p.strength);
            p.applied = true;
        } else {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (!TahaConfig.KNOCKBACK_RESISTANCE_ZERO.get()) return;
        if (event.getEntity() instanceof LivingEntity living) zeroResistance(living);
    }

    private static void zeroResistance(LivingEntity entity) {
        AttributeInstance attr = entity.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (attr != null && attr.getBaseValue() != 0.0) attr.setBaseValue(0.0);
    }
}
