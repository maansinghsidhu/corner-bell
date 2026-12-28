# Privacy Policy — CornerBell

**Effective Date:** December 28, 2026  
**Publisher:** Northfield Software LTD (Maani Singh)  
**Contact:** `support@northfieldsoftware.co.uk`  
**Address:** 89 Queens Head Road, Birmingham, United Kingdom

## 1. Offline-First Architecture
CornerBell runs its round timer, brass bell synthesis, AudioFocus ducking, Markov combo callouts, and Room camp log **100% locally on your device** with zero forced account registration and zero third-party advertising trackers.

## 2. Optional Cloud Sync & AI Coach
- **Google Sign-In & Cloud Firestore (Optional):** If you choose to sign in via Settings, your custom round presets, combo decks, and camp logs are stored under your tenant-isolated user record (`/users/{uid}/...`) in Firebase Firestore (`fleet-04-maani`, database `corner-bell`) solely to sync your data across your own devices.
- **Firebase AI Logic (Optional):** When you tap "Generate Coach Plan", your training prompt is sent to Gemini 2.5 Flash to generate a structured workout plan. Prompts are not sold or used for advertising.

## 3. Permissions Used
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Keep the round bell and voice callouts reliable while the screen is off.
- `POST_NOTIFICATIONS`: Display lock-screen round controls (Pause, Skip, Stop).

## 4. Data Deletion
You may delete any local camp log, custom preset, or combo deck in-app at any time, or sign out and request full account data deletion by emailing `support@northfieldsoftware.co.uk`.
