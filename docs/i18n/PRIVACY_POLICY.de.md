# Datenschutzrichtlinie — CornerBell

**Datum des Inkrafttretens:** 28. Dezember 2026  
**Herausgeber:** Northfield Software LTD (Maani Singh)  
**Kontakt:** `support@northfieldsoftware.co.uk`  
**Adresse:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich

## 1. Offline-First-Architektur
CornerBell führt seinen Rundentimer, die Messingglocken-Synthese, das AudioFocus Ducking, Markov-Komboansagen und das Room-Camp-Protokoll **zu 100 % lokal auf Ihrem Gerät** aus, ohne erzwungene Kontoregistrierung und ohne Werbe-Tracker von Drittanbietern.

## 2. Optionaler Cloud-Sync & KI-Coach
- **Google-Anmeldung & Cloud Firestore (Optional):** Wenn Sie sich über die Einstellungen anmelden, werden Ihre benutzerdefinierten Rundenvorlagen, Kombodecks und Campprotokolle unter Ihrem mandantenisolierten Benutzerdatensatz (`/users/{uid}/...`) in Firebase Firestore (`fleet-04-maani`, Datenbank `corner-bell`) gespeichert, ausschließlich um Ihre Daten geräteübergreifend zu synchronisieren.
- **Firebase AI Logic (Optional):** Wenn Sie auf „Coach-Plan generieren“ tippen, wird Ihre Trainingsanfrage an Gemini 2.5 Flash gesendet, um einen strukturierten Trainingsplan zu erstellen. Prompts werden nicht verkauft oder für Werbung verwendet.

## 3. Verwendete Berechtigungen
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Gewährleisten die Zuverlässigkeit von Rundenglocke und Sprachansagen bei ausgeschaltetem Bildschirm.
- `POST_NOTIFICATIONS`: Zeigt Sperrbildschirm-Rundensteuerungen an (Pause, Überspringen, Stopp).

## 4. Datenlöschung
Sie können jedes lokale Campprotokoll, jede Vorlage oder jedes Kombodeck jederzeit in der App löschen oder sich abmelden und die vollständige Löschung der Kontodaten per E-Mail an `support@northfieldsoftware.co.uk` anfordern.
