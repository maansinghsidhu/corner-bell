# CornerBell (`corner-bell`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #84 of 150 (Wave 3 · Position #24/30)
- **Package ID:** `com.northfield.cornerbell`
- **Google Play Title (`<= 30` chars):** `CornerBell: MMA & Box Timer`
- **Cluster & Pillar:** `C2` — Endurance Sports, Precision Athletics, Climbing, Cycling & Dive Logs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `corner-bell-a3adf`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `corner-bell`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#corner-bell`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Music-safe boxing & MMA combo voice timer, tempo bell & camp log.
- **Competitor Gap Verified:** Boxing and combat combo timers on Google Play are slammed for muting or crashing Spotify/music via broken Android AudioFocus, robotic TTS mispronouncing Muay Thai/MMA combos, rigid round builders locked behind paywalls, and tiny buttons impossible to tap with boxing gloves.
- **Primary ASO Keyword:** `boxing combo timer`
- **Secondary ASO Keywords:** `muay thai round timer`, `mma interval bell app`, `shadowboxing voice timer`, `boxing tempo bell`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Hands-Free Audio Console & Round Timeline Matrix**
- **Design Archetype:** Darkroom Studio
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF8F6` · Dark Surface: `#0D0D0F`
  - Primary Accent: `#DC2626` · Secondary Accent: `#FACC15`
- **Typography Pairing:** Bebas Neue + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Glove-Friendly Radial Round Ring Canvas with pulse-synced tempo-bell arc and live strike-combo teleprompter ticker
- **Native Android Superpower:** Low-Latency SoundPool + AudioFocus Ducking Foreground Service with Lock-Screen Media Notification Controls + Quick Settings Tile
- **Permissions Policy:** `android.permission.FOREGROUND_SERVICE`, `android.permission.POST_NOTIFICATIONS`

## 3. Core Pure-Kotlin Domain Engine
Runs a deterministic microsecond-accurate interval state machine (prep, round, 10s clapper warning, rest, tempo-bell cadence) paired with Android AudioFocus ducking (AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK), offline SoundPool low-latency brass bell/clapper synthesis, weighted Markov-chain combo generator (Jab/Cross/Hook/Uppercut/Teep/Low-Kick/Sprawl with defense tags), and fight-camp drill logger in Room (CampSessionEntity, ComboDeckEntity, RoundPresetEntity).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline boxing, Muay Thai & MMA round timer with 10-second clapper, tempo bell, and zero ads or login wall
- Music-friendly AudioFocus ducking combo callout engine with custom strike vocabulary and adjustable callout cadence
- Glove-mode oversized tap-anywhere round control deck with screen-wake lock and local CSV camp log export
- Static App Shortcut & Quick Settings Tile to start a 3x3-min shadowboxing or heavy-bag timer in one tap

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`cornerbell_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`cornerbell_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`cornerbell_pro_lifetime`): `$49.99`
- **Pro Features:**
- AI Coach Drill & Style-Specific Combo Deck Generator via Firebase AI Logic (gemini-2.5-flash) building tailored fight-camp progressions
- Multi-device fight-camp logs & custom combo-deck sync via Firebase Auth and Cloud Firestore
- Exportable Fight-Camp Conditioning & Sparring Readiness PDF report for corner coaches and gyms
- Unlimited custom combo banks (Orthodox/Southpaw/Muay Thai/MMA), progressive-overload tempo-bell pyramids, and multi-camp analytics
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Fight Camp Coach Plan & Combo Deck Generator (gemini-2.5-flash): turns a sparring video/note summary or coach drill photo into structured JSON round timers, style-weighted combo sequences (e.g., Southpaw Philly Shell or Muay Thai clinch-to-elbow), and tempo-bell drills.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`combo_decks`, `round_presets`, `camp_logs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-custom-round-tempo-timer.yaml`
- `.maestro/02-combo-callout-audio-ducking.yaml`
- `.maestro/03-drill-camp-log-pro-deck.yaml`
