# CornerBell — Timer per Boxe, Muay Thai e MMA protetto da musica

**CornerBell** (`com.northfield.cornerbell`) è una console a intervalli Android di Darkroom Studio realizzata con Kotlin, Jetpack Compose, Material 3, Room, DataStore e Glance.

## Funzionalità principali
- **Audio-safe AudioFocus Ducking (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Annuncia campane da round in ottone, avvisi clapper in legno di 10 secondi, campanelle di tempo e chiamate di combo vocali senza silenziare o fare crashare Spotify/riproduzione musicale.
- **Ring radiale a prova di guanto**: Quadrante di telemetria concentrico con arco campanella tempo sincronizzato al polso, teleprompter ticker combo Markov live e controlli guanto ovunque.
- **Matrix cronologia round**: Costruttore di round personalizzato per preset Boxe, Muay Thai, MMA, Sacco e Shadowboxing.
- **Coach AI Fight Camp (`gemini-2.5-flash`)**: Genera timer round strutturati e mazzi di combo ponderati per guardia da note di sparring (con fallback deterministico offline).
- **Log camp & Esportazioni prontezza**: Cronologia Room offline al 100%, esportazione CSV (sicura per formule), backup/ripristino JSON e report PDF di prontezza per il coach.
- **Superpoteri Android nativi**: Servizio in primo piano con controlli multimediali schermata di blocco, riquadro impostazioni rapide, scorciatoie app e widget Glance Home.

## Compilazione da codice sorgente
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Privacy & Licenza
- Zero pubblicità, zero tracker pubblicitari di terze parti, timer principale al 100% offline.
- Concesso in licenza sotto Apache-2.0 — Northfield Software LTD (`support@northfieldsoftware.co.uk`).
