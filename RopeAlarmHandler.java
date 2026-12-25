package com.taha.tahamod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Oyuncunun halatiyla tuttugu mob halati kopup bagli olmaktan cikarsa
 * ben_gelemem calar. Oyuncu elle cozerse (sag tik) calmaz.
 */
public class RopeAlarmHandler {

    private static final int SCAN_EVERY_TICKS = 10;
    private static final int MANUAL_WINDOW_TICKS = 40;

    private final Map<UUID, Mob> tracked = new HashMap<>();
    private final Map<UUID, UUID> holderOf = new HashMap<>();
    private final Map<UUID, Long> manualRelease = new HashMap<>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!TahaConfig.ROPE_ALARM_ENABLED.get()) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % SCAN_EVERY_TICKS != 0) return;

        if (!(player.level() instanceof ServerLevel level)) return;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(12.0))) {
            if (mob.getLeashHolder() == player) {
                if (tracked.putIfAbsent(mob.getUUID(), mob) == null) holderOf.put(mob.getUUID(), player.getUUID());
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!TahaConfig.ROPE_ALARM_ENABLED.get()) return;

        Iterator<Map.Entry<UUID, Mob>> it = tracked.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Mob> entry = it.next();
            Mob mob = entry.getValue();

            if (mob.isRemoved() || !mob.isAlive()) {
                holderOf.remove(mob.getUUID());
                it.remove();
                continue;
            }
            Entity holder = mob.getLeashHolder();
            if (holder != null) continue; // hala bagli

            it.remove();
            UUID holderId = holderOf.remove(mob.getUUID());
            boolean holderOnline = holderId != null
                    && event.getServer().getPlayerList().getPlayer(holderId) != null;
            Long manualAt = manualRelease.remove(mob.getUUID());
            long now = mob.level().getGameTime();
            boolean manual = manualAt != null && now - manualAt <= MANUAL_WINDOW_TICKS;
            if (!manual && holderOnline && mob.level() instanceof ServerLevel level) {
                SoundRegistry.playAt(level, mob.position(), SoundRegistry.BEN_GELEMEM);
            }
        }

        long now = event.getServer().overworld().getGameTime();
        manualRelease.values().removeIf(t -> now - t > MANUAL_WINDOW_TICKS);
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;
        Player player = event.getEntity();
        Entity target = event.getTarget();
        if (target instanceof Mob mob && mob.getLeashHolder() == player) {
            manualRelease.put(mob.getUUID(), mob.level().getGameTime());
        }
    }
}
