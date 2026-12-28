# CornerBell — Musik-Sicherer Box-, Muay-Thai- & MMA-Kombo-Timer

**CornerBell** (`com.northfield.cornerbell`) ist eine Android-Intervallkonsole aus dem Darkroom Studio, gebaut mit Kotlin, Jetpack Compose, Material 3, Room, DataStore und Glance.

## Hauptfunktionen
- **Musik-sicheres AudioFocus Ducking (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Kündigt Messing-Rundenglocken, hölzerne 10-Sekunden-Klopperwarnungen, Tempoglocken und gesprochene Komboansagen an, ohne die Spotify-/Musikwiedergabe stummzuschalten oder abstürzen zu lassen.
- **Handschuhfreundliche radiale Ring-Leinwand**: Konzentrisches Telemetrie-Zifferblatt mit pulssynchronem Tempoglockenbogen, Live-Markov-Ketten-Schlagteleprompter und Tipp-Überall-Handschuhsteuerung.
- **Runden-Zeitlinien-Matrix**: Benutzerdefinierter Runden-Builder für Box-, Muay-Thai-, MMA-, Sandsack- und Schattenbox-Vorlagen.
- **KI-Fight-Camp-Coach (`gemini-2.5-flash`)**: Generiert strukturierte Rundentimer und auslagegewichtete Kombobanken aus Sparring-Notizen (mit Offline-Fallback).
- **Camp-Protokoll & Bereitschafts-Exporte**: Offline-Room-Verlauf, CSV-Export (formelsicher), JSON-Backup/-Wiederherstellung und trainerfertige Bereitschafts-PDF-Berichte.
- **Native Android-Superkräfte**: Vordergrunddienst mit Sperrbildschirm-Mediensteuerung, Schnelleinstellungs-Kachel, App-Verknüpfungen und Jetpack Glance Home Widget.

## Aus dem Quellcode bauen
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Datenschutz & Lizenz
- Null Werbung, null Werbe-Tracker von Drittanbietern, 100 % Offline-Kern-Timer.
- Lizenziert unter Apache-2.0 — Northfield Software LTD (`support@northfieldsoftware.co.uk`).
