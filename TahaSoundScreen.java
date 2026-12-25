package com.taha.tahamod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.ForgeRegistries;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/**
 * Taha Sesleri ekrani. Beyaz: vanilla. Sari: config\taha\sounds\ icinde dosyasi olan (degistirilmis).
 * Kirmizi: dosya var ama calmaz (OGG Vorbis degil).
 */
public class TahaSoundScreen extends Screen {

    private static final int ROWS_PER_PAGE = 9;
    private static final int ROW_HEIGHT = 30;
    private static final int TOP = 62;
    private static final int COLOR_VANILLA = 0xFFFFFF;
    private static final int COLOR_CHANGED = 0xFFFF55;
    private static final int COLOR_ERROR = 0xFF5555;
    private static final int COLOR_HINT = 0xAAAAAA;

    private final Screen parent;
    private int page = 0;
    private volatile String statusMessage = "";
    private volatile boolean busy = false;

    public TahaSoundScreen(Screen parent) {
        super(Component.literal("Taha Sesleri"));
        this.parent = parent;
    }

    private int pageCount() {
        return Math.max(1, (SoundPack.SPECS.size() + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE);
    }

    @Override
    protected void init() {
        clearWidgets();
        int start = page * ROWS_PER_PAGE;
        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int idx = start + i;
            if (idx >= SoundPack.SPECS.size()) break;
            SoundPack.Spec spec = SoundPack.SPECS.get(idx);
            int y = TOP + i * ROW_HEIGHT;
            addRenderableWidget(Button.builder(Component.literal("Cal"), b -> playSpec(spec))
                    .bounds(this.width - 240, y, 70, 22).build());
            addRenderableWidget(Button.builder(Component.literal("Dosya Sec"), b -> chooseFor(spec))
                    .bounds(this.width - 160, y, 110, 22).build());
        }

        int bottom = this.height - 28;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> changePage(-1))
                .bounds(this.width / 2 - 120, bottom, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> changePage(1))
                .bounds(this.width / 2 + 80, bottom, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Bitti"), b -> onClose())
                .bounds(this.width / 2 - 60, bottom, 120, 20).build());
    }

    private void changePage(int delta) {
        page = Math.floorMod(page + delta, pageCount());
        init();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        // Opak koyu arka plan (Verity ekranina benzer). Oyun dunyasi gorunmez.
        g.fill(0, 0, this.width, this.height, 0xF0101010);

        super.render(g, mouseX, mouseY, partial);

        g.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
        g.drawCenteredString(this.font,
                "Sayfa " + (page + 1) + "/" + pageCount() + "   ", this.width / 2, 26, COLOR_HINT);
        g.drawString(this.font, "Beyaz = vanilla", 16, 42, COLOR_VANILLA);
        g.drawString(this.font, "Sari = degistirilmis", 130, 42, COLOR_CHANGED);
        g.drawString(this.font, "Kirmizi = calmaz (OGG degil)", 280, 42, COLOR_ERROR);

        int start = page * ROWS_PER_PAGE;
        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int idx = start + i;
            if (idx >= SoundPack.SPECS.size()) break;
            SoundPack.Spec spec = SoundPack.SPECS.get(idx);
            int y = TOP + i * ROW_HEIGHT;
            Path found = foundFile(spec);
            int nameColor = found == null ? COLOR_VANILLA : COLOR_CHANGED;
            g.drawString(this.font, spec.ns + ":" + spec.key, 16, y + 2, nameColor);
            String sub = found == null ? "dosya yok: vanilla calar" : found.getFileName().toString();
            g.drawString(this.font, sub, 16, y + 12, COLOR_HINT);
            if (found != null && !SoundFiles.isVorbisOgg(found)) {
                g.drawString(this.font, "OGG (Vorbis) degil, calmaz", 230, y + 12, COLOR_ERROR);
            }
        }

        g.drawCenteredString(this.font,
                "Knockback / jumpscare / halat ayarlari: config\\taha-common.toml (Not Defteri ile acilir)",
                this.width / 2, this.height - 52, COLOR_HINT);
        if (!statusMessage.isEmpty()) {
            g.drawCenteredString(this.font, statusMessage, this.width / 2, this.height - 64,
                    busy ? COLOR_CHANGED : COLOR_VANILLA);
        }
    }

    private static String fileNameOf(SoundPack.Spec spec) {
        String f = TahaConfig.SOUND_FILES.get(spec.cfgKey).get().trim();
        return f.isEmpty() ? spec.defaultFile : f;
    }

    private static Path foundFile(SoundPack.Spec spec) {
        return SoundFiles.resolve(SoundPack.soundsDir(), fileNameOf(spec));
    }

    /** Ayarda ne yaziyorsa o sesi cal. Dosya degistirildiyse ses paketi yenilenince onu calar. */
    private void playSpec(SoundPack.Spec spec) {
        SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(spec.ns, spec.key));
        if (event == null) {
            statusMessage = "Bu ses olayi bulunamadi: " + spec.key;
            return;
        }
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, 1.0F));
    }

    /**
     * Dosya penceresi Swing ile acilir. Swing pencereleri Olay Gonderme Iş Parçacığı (EDT) uzerinde
     * acilmak zorundadir; onceki surum bunu yanlis thread'de yapiyordu ve hata sessizce yutuluyordu.
     */
    private void chooseFor(SoundPack.Spec spec) {
        if (busy) return;
        busy = true;
        statusMessage = "Dosya penceresi aciliyor...";
        final File[] picked = new File[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Ses dosyasi sec: " + spec.key);
                chooser.setFileFilter(new FileNameExtensionFilter("Ses dosyalari (ogg, mp3, wav)", "ogg", "mp3", "wav"));
                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    picked[0] = chooser.getSelectedFile();
                }
            });
        } catch (Exception e) {
            busy = false;
            statusMessage = "Dosya penceresi acilamadi: " + e.getClass().getSimpleName();
            return;
        }
        if (picked[0] == null) {
            busy = false;
            statusMessage = "Dosya secilmedi.";
            return;
        }

        // Kopyalama ve cevirme arka planda; oyun donmasin.
        final File source = picked[0];
        Thread worker = new Thread(() -> {
            String message;
            try {
                Files.createDirectories(SoundPack.soundsDir());
                String targetName = SoundFiles.sanitize(fileNameOf(spec));
                Path target = SoundPack.soundsDir().resolve(targetName);
                String lower = source.getName().toLowerCase(Locale.ROOT);
                if (lower.endsWith(".ogg")) {
                    Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
                    message = SoundFiles.isVorbisOgg(target) ? "Kaydedildi." : "Kaydedildi ama OGG Vorbis degil, calmaz.";
                } else {
                    if (!SoundFiles.ffmpegAvailable()) {
                        message = "ffmpeg bulunamadi. MP3/WAV cevrilemedi; OGG dosya sec.";
                    } else {
                        Path tmp = SoundPack.soundsDir().resolve("_cevrilen_" + targetName);
                        Path out = SoundFiles.convertToOgg(source.toPath(), tmp);
                        if (out == null) {
                            message = "Cevirme basarisiz; OGG dosya sec.";
                        } else {
                            Files.move(out, target, StandardCopyOption.REPLACE_EXISTING);
                            message = "Cevrildi ve kaydedildi.";
                        }
                    }
                }
                SoundPack.rebuild();
            } catch (Exception e) {
                message = "Kopyalama hatasi: " + e.getClass().getSimpleName();
            }
            final String shown = message;
            Minecraft.getInstance().execute(() -> {
                statusMessage = shown;
                busy = false;
                Minecraft.getInstance().reloadResourcePacks();
                init();
            });
        }, "taha-sound-copy");
        worker.setDaemon(true);
        worker.start();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
