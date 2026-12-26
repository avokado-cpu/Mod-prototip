# Önceki mod: durum raporu ve Resonance sorularının cevapları
26 Aralık 2026

Güven etiketleri: **[KAYNAK]** Forge 1.20.1 deposundan kontrol edildi · **[KOD]** mod kodu okunarak ·
**[BİLGİ]** vanilla bilgisi, doğrulanmadı · **[TEST]** kullanıcıda görüldü.

## A. Kimlik ve ortam
- Ad "Taha Mod", modid `taha`, paket `com.taha.tahamod`, sürüm 1.0.0.
- MC 1.20.1, Forge 47.4.28, Java 17, official (Mojang) mappings, ForgeGradle 6, Actions'ta Gradle 8.8.
- Forge dışında bağımlılık yok. Kullanılanlar oyunla gelenler ve JDK Swing; ffmpeg isteğe bağlı dış program.
- **Gradle Wrapper ve gradle.properties yok.** Actions Gradle'ı kendisi kuruyor.
- `sounds.json` yalnız `assets/taha/` altında (2 ses).
- Depo: özel GitHub `avokado-cpu/Mod-prototip`. Claude depoyu göremiyor; depodaki sürüm ZIP'ten farklı olabilir.

## B. Dosya yapısı
ZIP'teki `kaynak/` klasörü eksiksiz projedir; liste için `DOSYA_LISTESI.txt`.

## C. JAR
`eski_jar/` içindeki JAR kullanıcının yüklediği derlemedir. Ara sürümden üretildi; hangi commit olduğu bilinmiyor.
ZIP'teki kaynak ondan **yeni**: komut, yeni ekran, yeni dosya seçici, yeni ses kilidi ve pack.mcmeta JAR'da yok.

## D. Özellik durumu
| Özellik | Kod | Derleme | Oyun testi |
|---|---|---|---|
| Mod yüklenmesi | var | eski sürüm derlendi | yüklendi [TEST] |
| Ses ekranı | yeniden yazıldı | son hali derlenmedi | eski hali açıldı, yazılar üst üste bindi [TEST] |
| Dosya Seç | yeniden yazıldı | derlenmedi | eski hali çalışmadı [TEST] |
| Knockback | var | eski hali derlendi | test yok |
| Jumpscare | var, görüş hattı yok | eski hali derlendi | test yok |
| Halat alarmı | basit sürüm | eski hali derlendi | test yok |
| Özel ses uygulama | var (84 ses) | eski hali derlendi | test yok |
| Ses kilidi (ses adına göre) | var | son hali derlenmedi | test yok |
| Cooldown komutu | var | derlenmedi | test yok |
| Çok oyunculu ayar/ses eşitleme | **yok** | - | - |
| Aç/kapa anahtarı, arama, sürükle-bırak | **yok** | - | - |

## E. Bilinen hatalar ve teknik borç
1. [KOD] Dedicated server çökme riski: giriş sınıfı istemci ekranını kaydediyor, komut istemci sınıfını çağırıyor.
2. [KOD] Jumpscare duvar kontrolü yapmıyor.
3. [KOD] Cooldown statik bellekte, dünya zamanına bağlı: dünya değişince takılabilir, kapanınca silinir.
4. [KOD] Bütün ayarlar COMMON config'te; sunucu-istemci eşitlemesi yok.
5. [KOD] Aynı tick'te ilk vuruştan sonraki tüm knockback iptal ediliyor (ikinci saldırgan da).
6. [BİLGİ] Patlamanın kendi itmesi `knockback()` yolundan geçmiyor; bizim değer üstüne ekleniyor olmalı ("tek knockback" bozulur).
7. [BİLGİ] Oyuncuya giden hız paketi eksen başına yaklaşık 3,9 ile sınırlanıyor. Bu yüzden oyuncuda 255/510/1020 farkı görülmeyebilir.
8. [KOD/BİLGİ] Direnç sıfırlama `setBaseValue(0)` yapıyor; değer varlıkla kaydedilir, seçenek kapatılsa da geri gelmez. Kodda varsayılan AÇIK.
9. [KOD] Halat: kopma nedeni bilinmiyor; sağ tık dışındaki her ayrılma "koptu" sayılabilir.
10. [KOD] Ses paketi çalışırken silinip yeniden kuruluyor (Windows'ta dosya kilidi riski); config'in açılışta bu kadar erken okunabildiği doğrulanmadı.
11. [KOD] Swing penceresi oyun iş parçacığını bekletiyor; donma/kilitlenme riski.
12. [KOD] Lisans alanı "Kisisel kullanim"; iki ses JAR'ın içinde, hakları doğrulanmadı.

## F. Cevaplar
**1. Genel durum:** Prototip. Derlenebildi ve yüklendi; hiçbir oyun özelliği doğrulanmadı. Yayınlanamaz.

**2. Mimari:** İyi: KubeJS'ten Forge'a geçiş, özellik başına ayrı handler, config ile değerler, Actions ile derleme.
Yanlış: istemci/sunucu ayrımı yok, tek COMMON config, elle yazılmış ses listesi, diske paket kurup kaynak yenileme,
isme göre ses kilidi, hızlı ve doğrulamasız kod üretimi.

**3. Çözülmemiş hatalar:** E bölümü.

**4. Riskli özellikler:** çok yüksek knockback (ağ sınırı, chunk dışına fırlama, sunucu yükü), halat kopma nedeni,
çalışırken ses değiştirme, sunucudan ses aktarımı, zorunlu jumpscare, kaynak bazlı ses kilidi.

**5. Resmî API mi, Mixin mi:**
- Resmî API: `LivingHurtEvent`, `LivingKnockBackEvent`, `LivingAttackEvent`, config türleri, komut kaydı,
  `PlaySoundEvent`, `SoundInstance.getStream` uzantısı [KAYNAK], SimpleChannel [BİLGİ].
- Büyük olasılıkla Mixin: halatın mesafeden kopma noktası, oyuncu hız paketi sınırı, patlama itmesini değiştirmek.

**6. Knockback:**
- [KAYNAK] Forge'da `LivingKnockBackEvent`, direnç çarpımından **önce** çalışır: `strength * (1 - direnç)` olaydan sonra uygulanır.
- [KAYNAK] `LivingHurtEvent` `actuallyHurt` içinde, `LivingAttackEvent` `hurt` başında çalışır.
- [BİLGİ] Yakın dövüşte önce `hurt` içindeki temel itme, sonra büyü/koşma itmesi ayrı `knockback()` çağrısıdır.
- Öneri: saldırıya özel kimlikle (hedef + saldırgan + tick) eşle; aynı saldırının ikinci çağrısını iptal et, başka saldırganınkini değil.
- Patlama için `ExplosionEvent.Detonate` ya da Mixin ile vanilla itmesini de yönet [BİLGİ].
- Oyuncu hedefinde 3,9 sınırı için önce ölç; gerekirse paket yaklaşımını değiştir.

**7. Ses keşfi [BİLGİ]:** İstemcide `SoundManager.getAvailableSounds()` kaynak paketlerindeki tüm ses olaylarını
(mod sesleri dahil) verir; `ForgeRegistries.SOUND_EVENTS` kayıtlı olayları verir. İkisinin birleşimi kullanılmalı.
Kaydedilmeden dinamik üretilen sesler için "son duyulanlar" (PlaySoundEvent) eklenmeli.

**8. Yeniden başlatmadan değişim:** Mümkün görünüyor. [KAYNAK] Forge `SoundInstance`'a
`getStream(SoundBufferLibrary, Sound, boolean)` uzantısı ekliyor. `PlaySoundEvent`te ses örneğini sarıp bu metotta
kullanıcının OGG dosyasından akış döndürülebilir; kaynak yenileme gerekmez. Prototiple doğrulanmalı
(konum, ses seviyesi, döngü, plak çalar, bellek kapatma).

**9. Halat:** [KAYNAK] Forge 1.20.1'de halat için event bulunamadı. Dışarıdan "bağlıydı, artık değil" izlemek nedeni
söylemez. [BİLGİ] Mesafe kopması `PathfinderMob.tickLeash` içinde 10 blok üstünde `dropLeash` ile olur; o çağrı
noktasına Mixin güvenilir yoldur. PathfinderMob olmayan moblar ayrıca incelenmeli.

**10. Jumpscare:** Karar sunucuda: mesafe + bakış konisi + `hasLineOfSight` + "önceden görünmüyordu" + oyuncu UUID'sine
bağlı, dünyaya kaydedilen (SavedData) cooldown. Sunucu yalnız tetik paketi yollar, istemci çalar.
İstemci ses ayarı veya değiştirilmiş mod bunu yine susturabilir; "zorunlu" tam garanti edilemez.

**11. Actions için:** `.github/workflows/build.yml`, `build.gradle`, `settings.gradle`, `src/`. İyileştirme: wrapper ve
`gradle.properties` ekle, derlemeye dedicated server açılış testi ve `gameTestServer` koy.

**12. Belgelendirme:** README (kurulum, mimari), CHANGELOG, TEST.md (tarihli sonuçlar), her özellik için
"kod / derlendi / test edildi" tablosu, Mixin'lerin gerekçesi.

## G. Sunucu sesleri: iki seçenek
| | Zorunlu | Varsayılan + kişisel |
|---|---|---|
| Deneyim | herkes aynı | esnek |
| Güvenlik | istemci dosya almak zorunda; doğrulama şart | dosya alımı reddedilebilir |
| Performans | ilk girişte indirme bekletir | isteğe bağlı, arka planda olabilir |
| Uygulama | tek durum, kilitli arayüz | öncelik kuralları gerekir |

## H. Dikkat: çelişki ve sorunlar (karar kullanıcıda, hiçbir şey değiştirilmedi)
1. **Zorunlu jumpscare ile CurseForge kuralı çelişiyor.** Kural, korku etkilerini oyuncunun kapatabilmesini istiyor.
   Yayın reddedilebilir. Seçenekler: (a) oyuncuya kapatma hakkı; (b) oyuncu kapatamaz ama girişte uyarı alır ve
   onaylamazsa özellik ona uygulanmaz; (c) yayın sürümünde jumpscare varsayılan kapalı, yine de oyuncu çıkışı var.
   (b) ve (c)'nin kabul edileceği garanti değil; CurseForge'a sorulmalı.
   https://support.curseforge.com/support/solutions/articles/9000305672-code-and-file-safety-policy
2. **"Resonance" adı boş değil.** CurseForge'da "Resonance - Amethyst Overhaul" var; "resonances" gibi benzer adlar da var.
   https://www.curseforge.com/minecraft/mc-mods/resonance-amethyst-overhaul
   Ayırt edici bir ad ve modid seçilmeli.
3. **"Knockback direnci varsayılan kapalı"** ifadesi "direnç sıfırlama kapalı (vanilla direnç geçerli)" olarak anlaşıldı; teyit et.
4. **Sunucu sesleri:** kullanıcı daha önce "sahip zorlamayı açıp kapatabilsin" dedi; yani iki seçenek de desteklenmeli.
