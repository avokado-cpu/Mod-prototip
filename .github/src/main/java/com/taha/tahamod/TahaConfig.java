package com.taha.tahamod;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TahaConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue KNOCKBACK_ENABLED;
    public static final ForgeConfigSpec.BooleanValue KNOCKBACK_RESISTANCE_ZERO;
    public static final ForgeConfigSpec.DoubleValue PLAYER_TO_PLAYER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue NON_PLAYER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue EXPLOSION_LEVEL;

    public static final ForgeConfigSpec.BooleanValue JUMPSCARE_ENABLED;
    public static final ForgeConfigSpec.DoubleValue JUMPSCARE_RANGE;
    public static final ForgeConfigSpec.DoubleValue JUMPSCARE_CONE_DEG;
    public static final ForgeConfigSpec.IntValue JUMPSCARE_COOLDOWN_MINUTES;
    public static final ForgeConfigSpec.BooleanValue JUMPSCARE_COOLDOWN_PER_PLAYER;

    public static final ForgeConfigSpec.BooleanValue ROPE_ALARM_ENABLED;

    public static final ForgeConfigSpec.DoubleValue SOUND_VOLUME;

    /** cfgKey -> dosya adi (config\taha\sounds\ altinda) */
    public static final Map<String, ForgeConfigSpec.ConfigValue<String>> SOUND_FILES = new LinkedHashMap<>();

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Knockback. Seviyeler buyu seviyesi esdegeridir; ham guc = seviye * 0.5.")
         .push("knockback");
        KNOCKBACK_ENABLED = b.comment("Knockback sistemi acik mi").define("enabled", true);
        KNOCKBACK_RESISTANCE_ZERO = b.comment("Tum canlilarin knockback direncini sifirla")
                .define("resistanceZero", true);
        PLAYER_TO_PLAYER_LEVEL = b.comment("Oyuncu -> oyuncu")
                .defineInRange("playerToPlayerLevel", 255.0, 0.0, 2000.0);
        NON_PLAYER_LEVEL = b.comment("Oyuncu disi canli -> herkes")
                .defineInRange("nonPlayerLevel", 510.0, 0.0, 2000.0);
        EXPLOSION_LEVEL = b.comment("Patlama (kaynak ne olursa olsun) -> herkes")
                .defineInRange("explosionLevel", 1020.0, 0.0, 2000.0);
        b.pop();

        b.comment("Gezgin tuccar jumpscare'i").push("jumpscare");
        JUMPSCARE_ENABLED = b.define("enabled", true);
        JUMPSCARE_RANGE = b.comment("Tetikleme mesafesi (blok)")
                .defineInRange("range", 16.0, 1.0, 64.0);
        JUMPSCARE_CONE_DEG = b.comment("Oyuncunun bakis acisi (toplam derece)")
                .defineInRange("coneDegrees", 60.0, 10.0, 180.0);
        JUMPSCARE_COOLDOWN_MINUTES = b.comment("Bekleme suresi (dakika). En az 10.")
                .defineInRange("cooldownMinutes", 10, 10, 1440);
        JUMPSCARE_COOLDOWN_PER_PLAYER = b.comment("true: her oyuncu icin ayri; false: dunya geneli")
                .define("cooldownPerPlayer", true);
        b.pop();

        b.comment("Halat kopma sesi").push("rope");
        ROPE_ALARM_ENABLED = b.comment("Oyuncunun tuttugu mob halati koparsa ses cal")
                .define("enabled", true);
        b.pop();

        b.comment("Genel").push("sound");
        SOUND_VOLUME = b.comment("Ses seviyesi. 1.0 yaklasik 16 blok, 2.0 yaklasik 32 blok.")
                .defineInRange("volume", 1.0, 0.0, 4.0);
        b.pop();

        b.comment("Ses dosyalari. Dosyalari config\\taha\\sounds\\ klasorune koy, buraya dosya adini yaz.",
                  "Degisiklikten sonra oyunu yeniden baslat. Dosya yoksa vanilla ses calar.")
         .push("sounds");
        for (SoundPack.Spec s : SoundPack.SPECS) {
            SOUND_FILES.put(s.cfgKey, b.define(s.cfgKey, s.defaultFile));
        }
        b.pop();

        SPEC = b.build();
    }

    private TahaConfig() {}
}
