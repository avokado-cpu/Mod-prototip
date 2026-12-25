package com.taha.tahamod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Gezgin tuccar oyuncunun bakis konisine yeni girdiginde (kapi/kose) bir kez
 * compramos calar. Cooldown: oyuncu basina ya da dunya geneli, en az 10 dk.
 * Cooldown bitince kendiliginden calmaz; sadece yeni karsilasmada calar.
 */
public class JumpscareHandler {

    private static final UUID GLOBAL_KEY = new UUID(0L, 0L);
    private static final int CHECK_EVERY_TICKS = 5;

    private final Map<UUID, Set<UUID>> inView = new HashMap<>();
    private static final Map<UUID, Long> LAST_PLAYED = new HashMap<>();

    /** Tum jumpscare cooldown'larini sifirlar (komut icin). */
    public static void resetAllCooldowns() {
        LAST_PLAYED.clear();
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!TahaConfig.JUMPSCARE_ENABLED.get()) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % CHECK_EVERY_TICKS != 0) return;

        if (!(player.level() instanceof ServerLevel level)) return;
        double range = TahaConfig.JUMPSCARE_RANGE.get();
        double cos = Math.cos(Math.toRadians(TahaConfig.JUMPSCARE_CONE_DEG.get() / 2.0));
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F).normalize();

        List<WanderingTrader> traders = level.getEntitiesOfClass(
                WanderingTrader.class, player.getBoundingBox().inflate(range));

        Set<UUID> seen = inView.computeIfAbsent(player.getUUID(), k -> new HashSet<>());
        Set<UUID> nowVisible = new HashSet<>();

        for (WanderingTrader trader : traders) {
            if (!trader.isAlive()) continue;
            Vec3 to = trader.getEyePosition().subtract(eye);
            double dist = to.length();
            if (dist > range || dist < 0.01) continue;
            if (look.dot(to.normalize()) < cos) continue;
            nowVisible.add(trader.getUUID());

            if (!seen.contains(trader.getUUID())) {
                tryPlay(level, trader, player);
            }
        }

        seen.clear();
        seen.addAll(nowVisible);
    }

    private void tryPlay(ServerLevel level, WanderingTrader trader, ServerPlayer player) {
        long now = level.getGameTime();
        long cooldownTicks = Math.max(10, TahaConfig.JUMPSCARE_COOLDOWN_MINUTES.get()) * 60L * 20L;
        UUID key = TahaConfig.JUMPSCARE_COOLDOWN_PER_PLAYER.get() ? player.getUUID() : GLOBAL_KEY;

        Long last = LAST_PLAYED.get(key);
        if (last != null && now - last < cooldownTicks) return;

        LAST_PLAYED.put(key, now);
        SoundRegistry.playAt(level, trader.position(), SoundRegistry.COMPRAMOS);
    }
}
