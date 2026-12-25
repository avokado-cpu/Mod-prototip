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
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Taha Sesleri ekrani. Beyaz: vanilla. Sari: config\taha\sounds\ icinde dosyasi olan (degistirilmis).
 */
public class TahaSoundScreen extends Screen {

    private static final int ROWS_PER_PAGE = 10;
    private static final int ROW_HEIGHT = 22;
    private static final int TOP = 40;

    private final Screen parent;
    private int page = 0;
    private String lastMessage = "";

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
        int startIndex = page * ROWS_PER_PAGE;
        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int idx = startIndex + i;
            if (idx >= SoundPack.SPECS.size()) break;
            SoundPack.Spec spec = SoundPack.SPECS.get(idx);
            int y = TOP + i * ROW_HEIGHT;

            addRenderableWidget(Button.builder(Component.literal("Cal"), b -> playSpec(spec))
                    .bounds(this.width - 230, y, 60, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Dosya Sec"), b -> chooseFor(spec))
                    .bounds(this.width - 160, y, 90, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("<"), b -> changePage(-1))
                .bounds(this.width / 2 - 110, this.height - 30, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> changePage(1))
                .bounds(this.width / 2 + 70, this.height - 30, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Bitti"), b -> onClose())
                .bounds(this.width / 2 - 50, this.height - 30, 100, 20).build());

    }

    private void changePage(int delta) {
        page = Math.floorMod(page + delta, pageCount());
        init();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        g.drawCenteredString(this.font,
                "Beyaz = vanilla   Sari = degistirilmis   (sayfa " + (page + 1) + "/" + pageCount() + ")",
                this.width / 2, 27, 0xAAAAAA);

        int startIndex = page * ROWS_PER_PAGE;
        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int idx = startIndex + i;
            if (idx >= SoundPack.SPECS.size()) break;
            SoundPack.Spec spec = SoundPack.SPECS.get(idx);
            int y = TOP + i * ROW_HEIGHT + 6;
            int color = isReplaced(spec) ? 0xFFFF55 : 0xFFFFFF;
            g.drawString(this.font, spec.ns + ":" + spec.key, 20, y, color);
            String warn = warningFor(spec);
            if (!warn.isEmpty()) {
                g.drawString(this.font, warn, 20 + 190, y, 0xFF5555);
            }
        }
        g.drawCenteredString(this.font,
                "Knockback / jumpscare / halat ayarlari: config\\taha-common.toml (Not Defteri ile acilir)",
                this.width / 2, this.height - 64, 0xAAAAAA);
        if (!lastMessage.isEmpty()) {
            g.drawCenteredString(this.font, lastMessage, this.width / 2, this.height - 50, 0xFF5555);
        }
    }

    private static String fileOf(SoundPack.Spec spec) {
        String f = TahaConfig.SOUND_FILES.get(spec.cfgKey).get().trim();
        return f.isEmpty() ? spec.defaultFile : f;
    }

    private static Path foundFile(SoundPack.Spec spec) {
        return SoundFiles.resolve(SoundPack.soundsDir(), fileOf(spec));
    }

    private static boolean isReplaced(SoundPack.Spec spec) {
        return foundFile(spec) != null;
    }

    /** Satirin yanindaki uyari: format hatasi ya da dosya yok. */
    private static String warningFor(SoundPack.Spec spec) {
        Path f = foundFile(spec);
        if (f == null) return "";
        if (!SoundFiles.isVorbisOgg(f)) return "OGG (Vorbis) degil, calmaz";
        return "";
    }

    /** Ayarda ne yaziyorsa o sesi cal. Dosya degistirildiyse ses paketi yenilenince onu calar. */
    private void playSpec(SoundPack.Spec spec) {
        SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(spec.ns, spec.key));
        if (event == null) return;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, 1.0F));
    }

    /** Dosya penceresi arka planda acilir, secilen dosya ayardaki ada kopyalanir. */
    private void chooseFor(SoundPack.Spec spec) {
        Thread t = new Thread(() -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Ses dosyasi sec: " + spec.key);
            chooser.setFileFilter(new FileNameExtensionFilter("Ses dosyalari (ogg, mp3, wav)", "ogg", "mp3", "wav"));
            if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;
            File picked = chooser.getSelectedFile();
            String message;
            try {
                Files.createDirectories(SoundPack.soundsDir());
                String targetName = SoundFiles.sanitize(fileOf(spec));
                Path target = SoundPack.soundsDir().resolve(targetName);
                String ext = picked.getName().toLowerCase(java.util.Locale.ROOT);
                if (ext.endsWith(".ogg")) {
                    Files.copy(picked.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
                    message = SoundFiles.isVorbisOgg(target) ? "Kaydedildi." : "Dosya OGG ama Vorbis degil, calmaz.";
                } else {
                    if (!SoundFiles.ffmpegAvailable()) {
                        message = "ffmpeg bulunamadi. MP3/WAV cevrilemedi, OGG dosya sec.";
                    } else {
                        Path tmp = SoundPack.soundsDir().resolve("_cevrilen_" + targetName);
                        Path out = SoundFiles.convertToOgg(picked.toPath(), tmp);
                        if (out == null) {
                            message = "Cevirme basarisiz, OGG dosya sec.";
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
                lastMessage = shown;
                Minecraft.getInstance().reloadResourcePacks();
                init();
            });
        }, "taha-file-chooser");
        t.setDaemon(true);
        t.start();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
