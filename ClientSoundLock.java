package com.taha.tahamod;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Ayni ses calarken ayni sesin yeni kopyasi baslamaz; onceki bitince tekrar calabilir.
 * Sadece Taha ayarlarindaki sesler icin calisir. Sadece istemci.
 */
@Mod.EventBusSubscriber(modid = TahaMod.MODID, value = Dist.CLIENT)
public final class ClientSoundLock {

    private static final long LOAD_GRACE_MS = 150L;
    private static final Set<String> LOCKED = new HashSet<>();
    private static final Map<String, SoundInstance> ACTIVE = new HashMap<>();
    private static final Map<String, Long> STARTED = new HashMap<>();

    static {
        for (SoundPack.Spec s : SoundPack.SPECS) LOCKED.add(s.key);
    }

    private ClientSoundLock() {}

    /** Ayar ekranindan sesleri test ederken kilidi sifirlamak icin. */
    public static void reset() {
        ACTIVE.clear();
        STARTED.clear();
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        String name = event.getName();
        if (!LOCKED.contains(name)) return;

        SoundInstance incoming = event.getSound();
        if (incoming == null) return;
        SoundEngine engine = event.getEngine();

        SoundInstance last = ACTIVE.get(name);
        if (last != null && isStillPlaying(engine, last, name)) {
            event.setSound(null); // ayni ses hala caliyor: yeni kopya yok
            return;
        }

        ACTIVE.put(name, incoming);
        STARTED.put(name, System.currentTimeMillis());
    }

    private static boolean isStillPlaying(SoundEngine engine, SoundInstance sound, String name) {
        if (engine.isActive(sound)) return true;
        Long started = STARTED.get(name);
        return started != null && System.currentTimeMillis() - started < LOAD_GRACE_MS;
    }
}
