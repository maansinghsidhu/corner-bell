# CornerBell — Music-Safe Boxing, Muay Thai & MMA Combo Timer

**CornerBell** (`com.northfield.cornerbell`) is a Darkroom Studio Android interval console built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and Glance.

## Key Capabilities
- **Music-Safe AudioFocus Ducking (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Announces brass round bells, 10-second wooden clapper warnings, tempo bells, and spoken combo callouts without muting or crashing Spotify/music playback.
- **Glove-Friendly Radial Round Ring Canvas**: Concentric telemetry dial with pulse-synced tempo-bell arc, live Markov-chain strike teleprompter ticker, and tap-anywhere glove controls.
- **Round Timeline Matrix**: Custom round builder for Boxing, Muay Thai, MMA, Heavy Bag, and Shadowboxing presets.
- **AI Fight Camp Coach (`gemini-2.5-flash`)**: Generates structured round timers and stance-weighted combo decks from sparring notes (with offline deterministic fallback).
- **Camp Log & Readiness Exports**: Offline Room history, CSV export (formula-safe), JSON backup/restore, and coach-ready Readiness PDF reports.
- **Native Android Superpowers**: Foreground Service with Lock-Screen Media Notification Controls, Quick Settings Tile, App Shortcuts, and Jetpack Glance Home Widget.

## Build From Source
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Privacy & License
- Zero ads, zero third-party ad trackers, 100% offline core timer.
- Licensed under Apache-2.0 — Northfield Software LTD (`support@northfieldsoftware.co.uk`).
