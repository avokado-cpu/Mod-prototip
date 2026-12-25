package com.taha.tahamod;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/** Dosya adi temizleme, klasorde eslesen dosyayi bulma, OGG kontrolu ve MP3->OGG cevirme. */
public final class SoundFiles {

    private SoundFiles() {}

    /** Bosluk, buyuk harf, Turkce harf ve ozel karakterleri temizler. Sonu .ogg olur. */
    public static String sanitize(String name) {
        String s = name.trim().toLowerCase(Locale.ROOT);
        s = s.replace('ç', 'c').replace('ğ', 'g').replace('ı', 'i')
             .replace('ö', 'o').replace('ş', 's').replace('ü', 'u');
        String base = s.endsWith(".ogg") ? s.substring(0, s.length() - 4) : s;
        base = base.replaceAll("[^a-z0-9_-]", "_").replaceAll("_+", "_");
        base = base.replaceAll("^_+|_+$", "");
        if (base.isEmpty()) base = "ses";
        return base + ".ogg";
    }

    /** Klasorde adi temizlenmis haliyle eslesen dosyayi dondurur; yoksa null. */
    public static Path resolve(Path dir, String configuredName) {
        if (configuredName == null || configuredName.isBlank()) return null;
        String wanted = sanitize(configuredName);
        if (!Files.isDirectory(dir)) return null;
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(Files::isRegularFile)
                    .filter(p -> sanitize(p.getFileName().toString()).equals(wanted))
                    .findFirst().orElse(null);
        } catch (IOException e) {
            return null;
        }
    }

    /** OGG Vorbis mi? Minecraft yalnizca Vorbis calar (Opus calmaz). */
    public static boolean isVorbisOgg(Path p) {
        try (InputStream in = Files.newInputStream(p)) {
            byte[] head = in.readNBytes(96);
            String s = new String(head, java.nio.charset.StandardCharsets.ISO_8859_1);
            return s.startsWith("OggS") && s.contains("vorbis");
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean ffmpegAvailable() {
        try {
            Process pr = new ProcessBuilder("ffmpeg", "-version").redirectErrorStream(true).start();
            return pr.waitFor(10, TimeUnit.SECONDS) && pr.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Ses dosyasini OGG'ye cevirir. Basariliysa yeni dosyanin yolunu, degilse null dondurur. */
    public static Path convertToOgg(Path input, Path outputOgg) {
        try {
            Files.createDirectories(outputOgg.getParent());
            Process pr = new ProcessBuilder("ffmpeg", "-y", "-i", input.toAbsolutePath().toString(),
                    "-vn", "-c:a", "libvorbis", "-q:a", "6", outputOgg.toAbsolutePath().toString())
                    .redirectErrorStream(true).start();
            pr.getInputStream().readAllBytes();
            if (pr.waitFor(120, TimeUnit.SECONDS) && pr.exitValue() == 0 && Files.exists(outputOgg)) {
                return outputOgg;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
