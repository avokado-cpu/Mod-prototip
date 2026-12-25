package com.taha.tahamod;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Ses ayarlari: config\taha\sounds\ klasorundeki dosyalari, ayar ekranindaki
 * dosya adlarina gore bir resource pack'e kopyalar. Oyun her acilista bu paketi
 * yeniden kurar. Ayar degisince oyunu yeniden baslat.
 */
public final class SoundPack {

    public static final class Spec {
        public final String ns;      // "minecraft" veya "taha"
        public final String key;     // sound event adi, or. "music_disc.13"
        public final String cfgKey;  // config anahtari, or. "music_disc_13"
        public final String defaultFile;
        public final boolean stream;

        Spec(String ns, String key, String defaultFile, boolean stream) {
            this.ns = ns;
            this.key = key;
            this.cfgKey = key.replace('.', '_');
            this.defaultFile = defaultFile;
            this.stream = stream;
        }
    }

    /** Varsayilan dosya adi: nokta yerine alt cizgi, .ogg. Or. entity.zombie.ambient -> entity_zombie_ambient.ogg */
    private static Spec mc(String key) {
        return new Spec("minecraft", key, key.replace('.', '_') + ".ogg", false);
    }

    private static Spec mcStream(String key, String defaultFile) {
        return new Spec("minecraft", key, defaultFile, true);
    }

    public static final List<Spec> SPECS = List.of(
            // Oyuncu
            new Spec("minecraft", "entity.player.hurt", "vurma_zalim.ogg", false),
            mc("entity.player.death"),
            mc("entity.player.burp"),
            mc("entity.player.levelup"),
            mc("entity.player.attack.crit"),
            mc("entity.player.attack.knockback"),
            mc("entity.player.attack.strong"),
            mc("entity.player.attack.sweep"),
            mc("entity.player.attack.weak"),
            // Patlama ve TNT
            mc("entity.generic.explode"),
            mc("entity.tnt.primed"),
            // Creeper
            new Spec("minecraft", "entity.creeper.primed", "allahuakbar.ogg", false),
            mc("entity.creeper.hurt"),
            mc("entity.creeper.death"),
            // Genel canli sesleri
            mc("entity.generic.hurt"),
            mc("entity.generic.death"),
            mc("entity.generic.eat"),
            mc("entity.generic.drink"),
            // Mob sesleri
            mc("entity.zombie.ambient"),
            mc("entity.zombie.hurt"),
            mc("entity.zombie.death"),
            mc("entity.skeleton.ambient"),
            mc("entity.skeleton.hurt"),
            mc("entity.skeleton.death"),
            mc("entity.spider.ambient"),
            mc("entity.spider.hurt"),
            mc("entity.spider.death"),
            mc("entity.enderman.ambient"),
            mc("entity.enderman.hurt"),
            mc("entity.enderman.death"),
            mc("entity.cow.ambient"),
            mc("entity.cow.hurt"),
            mc("entity.pig.ambient"),
            mc("entity.pig.hurt"),
            mc("entity.sheep.ambient"),
            mc("entity.sheep.hurt"),
            mc("entity.chicken.ambient"),
            mc("entity.chicken.hurt"),
            mc("entity.villager.ambient"),
            mc("entity.villager.hurt"),
            mc("entity.villager.death"),
            mc("entity.wandering_trader.ambient"),
            mc("entity.wandering_trader.hurt"),
            mc("entity.wandering_trader.death"),
            mc("entity.iron_golem.hurt"),
            mc("entity.iron_golem.death"),
            // Eşya ve deneyim
            mc("entity.item.break"),
            mc("entity.item.pickup"),
            mc("entity.experience_orb.pickup"),
            mc("entity.arrow.shoot"),
            mc("entity.arrow.hit_player"),
            mc("entity.generic.splash"),
            // Blok kirma ve koyma
            mc("block.stone.break"),
            mc("block.wood.break"),
            mc("block.glass.break"),
            mc("block.gravel.break"),
            mc("block.grass.break"),
            mc("block.sand.break"),
            mc("block.stone.place"),
            mc("block.wood.place"),
            // Yuruyus
            mc("block.stone.step"),
            mc("block.grass.step"),
            mc("block.wood.step"),
            mc("block.sand.step"),
            mc("block.gravel.step"),
            mc("block.snow.step"),
            // Muzik diskleri (16)
            mcStream("music_disc.13", "anlamazdin.ogg"),
            mcStream("music_disc.cat", "intizar.ogg"),
            mcStream("music_disc.blocks", "gunes_topla.ogg"),
            mcStream("music_disc.chirp", "yigit_muhtac_olmus_kuru_sogana.ogg"),
            mcStream("music_disc.far", "cerrahpasa.ogg"),
            mcStream("music_disc.mall", "baga_gel_bostana_gel.ogg"),
            mcStream("music_disc.mellohi", "sen_gelmez_oldun.ogg"),
            mcStream("music_disc.stal", "caresizim.ogg"),
            mcStream("music_disc.strad", "canakkale_icinde.ogg"),
            mcStream("music_disc.ward", "endamin_yeter.ogg"),
            mcStream("music_disc.11", "koyverdun_gittun_beni.ogg"),
            mcStream("music_disc.wait", "acem_kizi.ogg"),
            mcStream("music_disc.otherside", "yoksulluk_kader_olamaz.ogg"),
            mcStream("music_disc.5", "manolyam.ogg"),
            mcStream("music_disc.pigstep", "aksami_suzme_deniz.ogg"),
            mcStream("music_disc.relic", "bir_kulunu_cok_sevdim.ogg"),
            // Mod sesleri
            new Spec("taha", "ben_gelemem", "ben_gelemem.ogg", false),
            new Spec("taha", "compramos", "compramos.ogg", false)
    );

    private SoundPack() {}

    public static Path baseDir() {
        return FMLPaths.CONFIGDIR.get().resolve("taha");
    }

    public static Path soundsDir() {
        return baseDir().resolve("sounds");
    }

    public static Path packDir() {
        return baseDir().resolve("ses_paketi_otomatik");
    }

    /** Ses dosyalarini ayarlara gore pakete kopyalar ve sounds.json'lari yazar. */
    public static void rebuild() throws IOException {
        Path pack = packDir();
        deleteTree(pack);
        Files.createDirectories(pack);
        Files.createDirectories(soundsDir());
        writeString(soundsDir().resolve("BURAYA_SES_KOY.txt"),
                "Buraya ses dosyalarini (OGG Vorbis) koy. Dosya adlarini Ayarlar > Taha ekraninda yaz.\n");
        writeString(pack.resolve("pack.mcmeta"),
                "{\"pack\":{\"pack_format\":15,\"description\":\"Taha ses ayarlari\"}}");

        Map<String, List<String>> entriesByNs = new LinkedHashMap<>();

        for (Spec s : SPECS) {
            String file = TahaConfig.SOUND_FILES.get(s.cfgKey).get().trim();
            if (file.isEmpty()) file = s.defaultFile;
            Path src = SoundFiles.resolve(soundsDir(), file);
            if (src == null || !SoundFiles.isVorbisOgg(src)) continue; // yok ya da Vorbis degil: varsayilan calsin

            Path dst = pack.resolve("assets").resolve(s.ns).resolve("sounds")
                    .resolve("taha_user").resolve(s.key + ".ogg");
            Files.createDirectories(dst.getParent());
            Files.copy(src, dst, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            String entry = "\"" + s.key + "\":{\"replace\":true,\"sounds\":[{\"name\":\""
                    + s.ns + ":taha_user/" + s.key + "\",\"stream\":" + s.stream + "}]}";
            entriesByNs.computeIfAbsent(s.ns, k -> new ArrayList<>()).add(entry);
        }

        for (Map.Entry<String, List<String>> e : entriesByNs.entrySet()) {
            Path json = pack.resolve("assets").resolve(e.getKey()).resolve("sounds.json");
            Files.createDirectories(json.getParent());
            writeString(json, "{" + String.join(",", e.getValue()) + "}");
        }
    }

    private static void writeString(Path p, String s) throws IOException {
        Files.createDirectories(p.getParent());
        Files.writeString(p, s, StandardCharsets.UTF_8);
    }

    private static void deleteTree(Path p) throws IOException {
        if (!Files.exists(p)) return;
        try (Stream<Path> walk = Files.walk(p)) {
            List<Path> all = walk.sorted((a, b) -> b.compareTo(a)).toList();
            for (Path x : all) Files.deleteIfExists(x);
        }
    }
}
