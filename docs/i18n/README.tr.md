# CornerBell — Müzik Korumalı Boks, Muay Thai & MMA Kombo Zamanlayıcısı

**CornerBell** (`com.northfield.cornerbell`), Kotlin, Jetpack Compose, Material 3, Room, DataStore ve Glance ile oluşturulmuş bir Darkroom Studio Android aralık konsoludur.

## Temel Özellikler
- **Müzik Korumalı AudioFocus Ducking (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Pirinç raund zillerini, ahşap 10 saniyelik tokmak uyarılarını, tempo zillerini ve sesli komutları Spotify/müzik oynatımını sessize almadan veya çökertmeden duyurur.
- **Eldiven Dostu Radyal Ring Ekranı**: Nabız senkronizasyonlu tempo zili yayı, canlı Markov zinciri vuruş teleprompter bandı ve her yere dokunma eldiven kontrolleri ile konsantrik telemetri kadranı.
- **Raund Zaman Çizelgesi Matrisi**: Boks, Muay Thai, MMA, Ağır Torba ve Gölge Boksu şablonları için özel raund oluşturucu.
- **Yapay Zeka Fight Camp Koçu (`gemini-2.5-flash`)**: Sparring notlarından yapılandırılmış raund zamanlayıcıları ve duruş ağırlıklı kombo desteleri üretir (çevrimdışı yedekleme ile).
- **Kamp Günlüğü & Hazırlık Dışa Aktarımları**: %100 çevrimdışı Room geçmişi, CSV dışa aktarımı (formül güvenli), JSON yedekleme/geri yükleme ve koç onaylı Hazırlık PDF raporları.
- **Yerel Android Süper Güçleri**: Kilit Ekranı Medya Bildirim Kontrolleri, Hızlı Ayarlar Kutucuğu, Uygulama Kısayolları ve Jetpack Glance Ana Ekran Widget'ı ile Ön Plan Servisi.

## Kaynaktan Derleme
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Gizlilik & Lisans
- Reklam yok, üçüncü taraf reklam izleyicisi yok, %100 çevrimdışı ana zamanlayıcı.
- Apache-2.0 altında lisanslanmıştır — Northfield Software LTD (`support@northfieldsoftware.co.uk`).
