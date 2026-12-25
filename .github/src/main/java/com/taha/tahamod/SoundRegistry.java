package com.taha.tahamod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class SoundRegistry {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, TahaMod.MODID);

    public static final RegistryObject<SoundEvent> BEN_GELEMEM = SOUNDS.register("ben_gelemem",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(TahaMod.MODID, "ben_gelemem")));

    public static final RegistryObject<SoundEvent> COMPRAMOS = SOUNDS.register("compramos",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(TahaMod.MODID, "compramos")));

    private SoundRegistry() {}

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }

    /** Konumdan ses cal; Minecraft mesafeye gore herkese azalarak ulastirir. */
    public static void playAt(ServerLevel level, Vec3 pos, RegistryObject<SoundEvent> sound) {
        level.playSound(null, pos.x, pos.y, pos.z, sound.get(), SoundSource.PLAYERS,
                TahaConfig.SOUND_VOLUME.get().floatValue(), 1.0F);
    }
}
