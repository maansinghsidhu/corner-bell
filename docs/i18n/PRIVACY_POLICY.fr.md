# Politique de Confidentialité — CornerBell

**Date d'entrée en vigueur :** 28 décembre 2026  
**Éditeur :** Northfield Software LTD (Maani Singh)  
**Contact :** `support@northfieldsoftware.co.uk`  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni

## 1. Architecture Hors Ligne (Offline-First)
CornerBell exécute son chronomètre de rounds, sa synthèse de cloche en bronze, son atténuation AudioFocus, ses annonces de combos Markov et son journal de camp **100% localement sur votre appareil**, sans création de compte obligatoire ni traqueur publicitaire tiers.

## 2. Synchronisation Cloud et Coach IA Optionnels
- **Google Sign-In et Cloud Firestore (Optionnel) :** Si vous choisissez de vous connecter dans les Paramètres, vos préréglages de rounds, decks de combos et journaux de camp sont stockés dans votre espace utilisateur isolé (`/users/{uid}/...`) sur Firebase Firestore (`fleet-04-maani`, base de données `corner-bell`) exclusivement pour synchroniser vos données entre vos propres appareils.
- **Firebase AI Logic (Optionnel) :** Lorsque vous appuyez sur "Générer le Plan Coach", votre consigne d'entraînement est envoyée à Gemini 2.5 Flash pour générer un plan structuré. Vos consignes ne sont ni vendues ni utilisées à des fins publicitaires.

## 3. Autorisations Utilisées
- `FOREGROUND_SERVICE` et `FOREGROUND_SERVICE_MEDIA_PLAYBACK` : Garantissent la fiabilité de la cloche et des annonces vocales lorsque l'écran est éteint.
- `POST_NOTIFICATIONS` : Affiche les commandes de round sur l'écran de verrouillage (Pause, Passer, Arrêter).

## 4. Suppression des Données
Vous pouvez supprimer n'importe quel journal local, préréglage ou deck directement dans l'application à tout moment, ou vous déconnecter et demander la suppression complète de vos données en écrivant à `support@northfieldsoftware.co.uk`.