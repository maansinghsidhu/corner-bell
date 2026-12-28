# Gizlilik Politikası — CornerBell

**Yürürlük Tarihi:** 28 Aralık 2026  
**Yayıncı:** Northfield Software LTD (Maani Singh)  
**İletişim:** `support@northfieldsoftware.co.uk`  
**Adres:** 89 Queens Head Road, Birmingham, Birleşik Krallık

## 1. Çevrimdışı Öncelikli Mimari
CornerBell, raund zamanlayıcısını, pirinç zil sentezini, AudioFocus kısmasını, Markov kombo çağrılarını ve Room kamp günlüğünü **cihazınızda %100 yerel olarak** çalıştırır; zorunlu hesap kaydı yoktur ve üçüncü taraf reklam izleyicisi bulunmaz.

## 2. İsteğe Bağlı Bulut Senkronizasyonu & AI Koç
- **Google Oturumu & Cloud Firestore (İsteğe Bağlı):** Ayarlar üzerinden oturum açmayı seçerseniz, özel raund şablonlarınız, kombo desteleriniz ve kamp günlükleriniz, verilerinizi kendi cihazlarınız arasında senkronize etmek amacıyla kiracı izoleli kullanıcı kaydınız altında (`/users/{uid}/...`) Firebase Firestore'da (`fleet-04-maani`, veritabanı `corner-bell`) saklanır.
- **Firebase AI Logic (İsteğe Bağlı):** "Koç Planı Oluştur" seçeneğine dokunduğunuzda, yapılandırılmış bir antrenman planı oluşturulması için eğitim komut isteminiz Gemini 2.5 Flash'a gönderilir. Komut istemleri satılmaz veya reklam amaçlı kullanılmaz.

## 3. Kullanılan İzinler
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Ekran kapalıyken raund zilinin ve sesli komutların güvenilir çalışmasını sağlar.
- `POST_NOTIFICATIONS`: Kilit ekranı raund kontrollerini görüntüler (Duraklat, Atla, Durdur).

## 4. Veri Silme
Uygulama içinde herhangi bir yerel kamp günlüğünü, özel şablonu veya kombo destesini istendiğinde silebilir ya da oturumu kapatarak `support@northfieldsoftware.co.uk` adresine e-posta göndererek tam hesap verisi silme talebinde bulunabilirsiniz.
