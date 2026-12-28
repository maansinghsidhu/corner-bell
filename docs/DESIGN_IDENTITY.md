# CornerBell — Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Visual Archetype: Darkroom Studio
**CornerBell** embraces a **Darkroom Studio** ringside telemetry aesthetic — OLED-true charcoal surfaces (`#0D0D0F`) contrasted with luminous ringside crimson (`#DC2626` / `#F87171`) and high-visibility corner gold (`#FACC15`), engineered for zero-glare gym legibility and glove-friendly touch precision.

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
Dynamic Material You color is supported as an **optional toggle in Settings** (default `false` so CornerBell's Darkroom Studio identity is unmistakable on launch and across Play Store screenshots).

| Token | Light Mode (Daylight Gym) | Dark Mode (Ringside Darkroom) | Contrast Verification |
| --- | --- | --- | --- |
| `background` / `surface` | `#FAF8F6` | `#0D0D0F` | Primary canvas |
| `surfaceContainerLow` | `#F3EFEA` | `#151519` | Cards & console rails |
| `surfaceContainer` | `#ECE6DF` | `#1B1B21` | Matrix blocks & sheets |
| `surfaceContainerHigh` | `#E4DDD4` | `#24242C` | Active chips & controls |
| `onSurface` | `#141210` | `#F5F2EE` | `> 16:1` on both surfaces |
| `onSurfaceVariant` | `#534E48` | `#B8B4AE` | `> 7.0:1` on both surfaces |
| `primary` | `#C81E1E` | `#F87171` | `5.8:1` (L) / `6.4:1` (D) |
| `onPrimary` | `#FFFFFF` | `#2A0404` | `5.8:1` (L) / `7.1:1` (D) |
| `primaryContainer` | `#FDE8E8` | `#DC2626` | `>= 4.79:1` with `onPrimaryContainer` |
| `onPrimaryContainer` | `#7F1D1D` | `#FFFFFF` | `9.2:1` (L) / `4.79:1` (D) |
| `secondary` | `#926200` | `#FACC15` | `5.1:1` (L) / `12.8:1` (D) |
| `onSecondary` | `#FFFFFF` | `#181300` | `5.1:1` (L) / `12.5:1` (D) |
| `secondaryContainer` | `#FACC15` | `#3B2F04` | `12.5:1` (L) / `9.8:1` (D) |
| `onSecondaryContainer` | `#181300` | `#FDE68A` | High-contrast corner gold |
| `tertiary` | `#15803D` | `#4ADE80` | Rest-phase emerald (`> 5.0:1`) |
| `error` | `#B91C1C` | `#FCA5A5` | Error text & badges (`> 6.0:1`) |

## 3. Typography & Tabular Numerals
- **Display Font (`bebas_neue_regular.ttf`)**: Condensed ringside scoreboard headers (`displayLarge`, `displayMedium`, `headlineLarge`).
- **UI & Telemetry Font (`jetbrains_mono_regular.ttf`, `medium`, `bold`)**: Crisp monospaced legibility with `fontFeatureSettings = "tnum"` enforced on all countdown clocks, round matrices, tempo BPM indicators, and camp metrics so digits never jitter mid-second.
- **150% Font Scale Resilience**: Scrollable containers, `heightIn(min = 48.dp)` touch targets, `maxLines` with graceful wrapping (`TextOverflow.Ellipsis` only on secondary metadata), and adaptive spacing ensure zero clipped labels at `1.5x` system font scaling.

## 4. Bespoke UX Paradigm: Hands-Free Audio Console & Round Timeline Matrix
- **Console**: Full-bleed glove-friendly round timer featuring the custom **`RadialRoundRingCanvas`** (outer round-segment ticks, microsecond-smooth countdown arc, inner pulse-synced tempo-bell arc, and live strike-combo teleprompter ticker) plus oversized `>= 64dp` tap controls and an optional Tap-Anywhere Glove Mode.
- **Matrix**: Visual **Round Timeline Matrix** displaying Prep, Round, 10-Second Clapper, and Rest blocks proportionally with instant preset loading and custom discipline builder.
- **Combos**: Weighted Markov-chain combo callout engine with per-strike weight sliders, stance filters, and **Firebase AI Logic (`gemini-2.5-flash`)** Fight Camp Coach Plan & Combo Deck Generator.
- **Camp**: Fight-camp drill logger, readiness volume metrics, CSV export (formula-injection safe), JSON backup, and Pro Conditioning PDF report.

## 5. Native Android Superpowers
1. **Low-Latency `SoundPool` + `AudioFocus` Ducking Foreground Service (`CornerBellService`)** with synthesized brass bell, wooden 10s clapper, and tempo-bell PCM audio, `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` around callouts so Spotify/music never crashes or stalls, TTS voice callouts, and Lock-Screen Media Notification quick actions.
2. **Quick Settings Tile (`CornerBellTileService`)** + **Static App Shortcuts (`shortcuts.xml`)** for 1-tap 3x3 Shadowboxing / 5x3 Muay Thai launch.
3. **Jetpack Glance Home Screen Widget (`CornerBellWidget`)** showing active discipline, round cadence, and camp streak.
