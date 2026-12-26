TAHA MOD - Minecraft 1.20.1 / Forge 47.4.28

ICERIK
- Knockback kurallari (ayar ekraninda)
- Gezgin tuccar jumpscare'i
- Halat kopma sesi
- Ses ayarlari: 16 muzik diski, hasar sesi, creeper sesi, halat ve jumpscare sesleri.
  Her biri icin ayar ekraninda dosya adi yazilir.

DURUM: Kod yazildi, derlenmedi, oyunda test edilmedi.

=== 1) SES DOSYALARI ===
Ses dosyalarini (OGG formatinda) su klasore koy:
  config\taha\sounds\
Oyun ilk acilista bu klasoru olusturur.

Dosya adlari ayarlarda yazili. Ornek: muzik diski 13 icin anlamazdin.ogg.
Yeni eklenen sesler icin varsayilan ad: nokta yerine alt cizgi.
Ornek: entity.zombie.ambient icin entity_zombie_ambient.ogg.
Dosya ismi farkliysa ayarda o ismi yaz. Bos birakirsan vanilla calar.

=== 2) TAHA SESLERI EKRANI ===
Mods > Taha > Config (Ayarlar) ac. Acilan ekranda:
- Beyaz satir: vanilla (degistirilmemis).
- Sari satir: senin dosyan kullaniliyor.
- Cal: o sesi calar (dosyani degistirdikten sonra senin dosyani calar).
- Dosya Sec: bilgisayarindan OGG sec, ayardaki ada kopyalanir.
Dosya adinda bosluk, buyuk harf ya da Turkce karakter olsa da sorun cikmaz; otomatik duzeltilir.
MP3/WAV secersen ve bilgisayarinda ffmpeg kuruluysa otomatik OGG'ye cevrilir.
ffmpeg yoksa ekranda uyari cikar ve OGG secmen gerekir.
Ekranda kirmizi yazi = dosya calmaz (OGG degil ya da hata var).
Dosya secince ses paketi yenilenir. Her seyin tam uygulanmasi icin oyunu yeniden baslat.

(Eski bolum:)
Oyunda: Mods (Modlar) > Taha > Config (Ayarlar).
Dosya adlarini ve diger ayarlari buradan degistir. Degistirdikten sonra oyunu yeniden baslat.

=== 3) JAR DERLEME ===
GitHub'da Actions > Build mod calistirilir. Sonucu Artifacts > taha-mod kismindan indirirsin.
Icindeki taha-1.0.0.jar dosyasini modpack'in mods klasorune koy.

=== 4) SIFIRDAN MODPACK ===
CurseForge'ta Minecraft 1.20.1 ve Forge 47.4.28 ile yeni profil olustur, bir kere oynatip kapat.
Profilin klasorunde mods klasorune jar'i koy. config\taha\sounds\ klasorunu bir kere oynattiktan sonra
olusur; ses dosyalarini oraya koy.

KUBEJS: Bu mod KubeJS gerektirmez. Eski KubeJS ses/knockback scriptlerini kubejs\startup_scripts\
klasorunden sil.

=== TEST PLANI ===
- Knockback: oyuncu->oyuncu 255; oyuncu->hayvan vanilla; hayvan->oyuncu 510; patlama 1020.
- Jumpscare: tuccar bakis konisine girince bir kez calar; 10 dk icinde tekrar calmaz.
- Halat: mob halati koparsa bir kez calar; sag tikla cozersen calmaz.
- Ses: config\taha\sounds\ icindeki dosyalar oyunda dogru eslesmis mi.

Hata cikarsa logu veya Actions hata metnini gonder.
DOGRULAMA DURUMU (bu surumde kaynak kodla kontrol edildi):
- Forge tarafi (resmi Forge 1.20.1 kaynagindan): PlaySoundEvent, LivingKnockBackEvent,
  AddPackFindersEvent, MinecraftForge.registerConfigScreen, PlayerInteractEvent, LivingHurtEvent.
- Minecraft tarafi (kaynakta bulunamadi, derlemede kontrol edilmeli): DamageSource.isExplosion(),
  DamageSource.getSourcePosition(), Mob.getLeashHolder(), SimpleSoundInstance.forUI(),
  Minecraft.reloadResourcePacks(), SoundEngine.isActive(), SoundEvent.createVariableRangeEvent(),
  LivingEntity.level(), FMLPaths, ModLoadingContext.registerConfig.

Derlemede kontrol edilmesi gerekenler (bellekten yazildi): LivingEntity.level(), Mob.getLeashHolder(),
DamageSource.isExplosion()/getSourcePosition(), PlaySoundEvent.getEngine()/getName(),
Pack.readMetaAndCreate(...), FolderPackResources(File), AddPackFindersEvent.addRepositorySource(...).

=== KOMUT (TEST ICIN) ===
/taha cooldown reset
Jumpscare bekleme suresini sifirlar. Oyuncunun op yetkisi (seviye 2) olmali.
Tek oyunculu dunyada "Komutlara izin ver" acik olmali (dunya ayarlari).

=== SES KILIDI ===
Ayni ses (ornegin entity.player.hurt) calarken ayni ses tekrar baslamaz; biter bitmez tekrar calabilir.
Yalnizca ses ayarlari listesindeki sesler icin gecerli.

=== DOSYA SEC ===
Dosya penceresi Swing ile acilir. Secim yapilmazsa ekranda "Dosya secilmedi." yazar.
Hata olursa ekranin altinda hata turu yazar (orn. "Dosya penceresi acilamadi: HeadlessException").
