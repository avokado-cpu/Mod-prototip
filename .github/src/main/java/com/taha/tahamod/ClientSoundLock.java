package com.taha.tahamod;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Oyuncu hasar sesi (vurma zalim) calarken yeni bir hasar sesi baslamaz.
 * Onceki ses gercekten bitince bir sonraki hasarda yeniden calar. Sadece istemci.
 */
@Mod.EventBusSubscriber(modid = TahaMod.MODID, value = Dist.CLIENT)
public final class ClientSoundLock {

    private static final String HURT_NAME = "entity.player.hurt";
    private static final long LOAD_GRACE_MS = 150L;

    private static SoundInstance lastSound;
    private static SoundEngine lastEngine;
    private static long lastStartedAt;

    private ClientSoundLock() {}

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        String name = String.valueOf(event.getName());
        if (!name.endsWith(HURT_NAME)) return;

        SoundInstance incoming = event.getSound();
        if (incoming == null) return;
        SoundEngine engine = event.getEngine();

        if (lastSound != null && lastEngine == engine && isStillPlaying(engine, lastSound)) {
            event.setSound(null); // onceki ses bitmedi: yeni kopya yok
            return;
        }

        lastSound = incoming;
        lastEngine = engine;
        lastStartedAt = System.currentTimeMillis();
    }

    private static boolean isStillPlaying(SoundEngine engine, SoundInstance sound) {
        if (engine.isActive(sound)) return true;
        // Ses yeni basladi, kanal henuz acilmadiysa kisa sure dolu say.
        return System.currentTimeMillis() - lastStartedAt < LOAD_GRACE_MS;
    }
}
