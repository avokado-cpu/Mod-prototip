package com.taha.tahamod;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.io.IOException;

@Mod(TahaMod.MODID)
public class TahaMod {
    public static final String MODID = "taha";
    private static final Logger LOGGER = LogUtils.getLogger();

    public TahaMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        SoundRegistry.register(modBus);
        modBus.addListener(this::onAddPacks);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TahaConfig.SPEC, "taha-common.toml");

        // Mods ekranindaki Config dugmesi bu ekrani acar (Forge'un resmi yontemi).
        MinecraftForge.registerConfigScreen((mc, parent) -> new TahaSoundScreen(parent));

        MinecraftForge.EVENT_BUS.addListener(TahaCommands::register);

        MinecraftForge.EVENT_BUS.register(new KnockbackHandler());
        MinecraftForge.EVENT_BUS.register(new JumpscareHandler());
        MinecraftForge.EVENT_BUS.register(new RopeAlarmHandler());
    }

    private void onAddPacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        try {
            SoundPack.rebuild();
        } catch (IOException e) {
            LOGGER.error("Taha ses paketi kurulamadi", e);
            return;
        }
        Pack pack = Pack.readMetaAndCreate(
                "taha_ses_ayarlari",
                Component.literal("Taha Ses Ayarlari"),
                true,
                (name) -> new PathPackResources(name, SoundPack.packDir(), false),
                PackType.CLIENT_RESOURCES,
                Pack.Position.TOP,
                PackSource.DEFAULT);
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }
}
