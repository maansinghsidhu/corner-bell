# CornerBell — Chronomètre de Boxe, Muay Thai et MMA avec Atténuation Musicale

**CornerBell** (`com.northfield.cornerbell`) est une console d'intervalles Android de Darkroom Studio développée avec Kotlin, Jetpack Compose, Material 3, Room, DataStore et Glance.

## Fonctionnalités Clés
- **Atténuation Audio Sécurisée (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Annonce les cloches en bronze, les avertissements de clapper de 10 secondes, les cloches de tempo et les annonces vocales sans couper ni faire planter Spotify ou la musique.
- **Anneau Radial pour Gants**: Cadran de télémétrie concentrique avec arc de tempo synchronisé, téléscripteur de combos de Markov et commandes tactiles.
- **Matrice de Chronogramme des Rounds**: Créateur de rounds personnalisé pour les préréglages de Boxe, Muay Thai, MMA, Sac de Frappe et Shadowboxing.
- **Coach IA de Camp (`gemini-2.5-flash`)**: Génère des chronos structurés et des decks de combos pondérés à partir de notes de sparring (avec solution de secours hors ligne).
- **Journal de Camp et Exports**: Historique local Room, export CSV sécurisé, sauvegarde JSON et rapports PDF de préparation pour les entraîneurs.
- **Superpouvoirs Android Natifs**: Service au Premier Plan avec commandes multimédia sur l'Écran de Verrouillage, Quick Settings Tile, Raccourcis d'App et Widget Glance.

## Compilation depuis le Code Source
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Confidentialité et Licence
- Zéro publicité, zéro traqueur publicitaire tiers, chronomètre 100% hors ligne.
- Sous licence Apache-2.0 — Northfield Software LTD (`support@northfieldsoftware.co.uk`).