# CineSlate (`com.northfield.cineslate`) — Design Identity

## 1. Visual Archetype: Cinema Camera Monitor & High-Contrast Timecode Slate
CineSlate is modeled after calibrated on-set SDI camera monitors (SmallHD / ARRI) and daylight-readable production clipboards. Every surface rejects generic purple Material boilerplate in favor of stark monitor framing, hairline slate dividers, REC-red tally cues, and SMPTE amber timecode readouts.

## 2. UX Navigation Paradigm: Split-Pane Field Clipboard
- **Compact Phones (`< 600dp`)**: Persistent Field Clipboard Status Strip (active production, Roll/Scene/Take badge, shot completion progress, 1-tap Pro/Sync Studio drawer) paired with a 4-mode bottom Field Switcher (`Shots`, `Slate`, `Optics`, `Prompter`).
- **Expanded / Landscape / Tablets (`>= 600dp`)**: True two-pane **Split-Pane Field Clipboard** — left pane holds the active production's live Shot List & Scene Deck; right pane hosts the Digital Clapperboard, Optical FoV Comparator, or Script Teleprompter simultaneously for 1st AC / Director dual-view operation.

## 3. Verified Light & Dark Brand Palette (`>= 4.5:1` WCAG AA Contrast)
- **Light Surface (Daylight Production Binder)**:
  - `background` / `surface`: `#F3F4F6` · `surfaceContainerLowest`: `#FFFFFF` · `surfaceContainer`: `#E5E7EB`
  - `onSurface` / `onBackground`: `#111318` (16.4:1 contrast)
  - `onSurfaceVariant`: `#4B5563` (6.8:1 on `#F3F4F6`)
  - `primary`: `#C62828` (REC Tally Red — 5.09:1 on `#F3F4F6`, 5.62:1 with `#FFFFFF` `onPrimary`)
  - `primaryContainer`: `#FADBD8` with `onPrimaryContainer`: `#7F1D1D` (8.8:1)
  - `secondary`: `#8A5A00` (5.4:1 on `#F3F4F6`) · `secondaryContainer`: `#FFB300` with `onSecondaryContainer`: `#1C1400` (10.2:1)
  - `tertiary`: `#1D4ED8` (Monitor Blue — 6.1:1 on `#F3F4F6`)
- **Dark Surface (OLED Director's Monitor)**:
  - `background` / `surface`: `#0E1013` · `surfaceContainerLowest`: `#090A0C` · `surfaceContainer`: `#171A1F`
  - `onSurface` / `onBackground`: `#F3F4F6` (16.8:1 contrast)
  - `onSurfaceVariant`: `#9CA3AF` (6.5:1 on `#171A1F`)
  - `primary`: `#FF6B66` (6.85:1 on `#0E1013`, `onPrimary`: `#2B0404` 8.5:1)
  - `primaryContainer`: `#991B1B` (`onPrimaryContainer`: `#FEE2E2` 9.4:1)
  - `secondary`: `#FFB300` (SMPTE Amber — 10.7:1 on `#0E1013`, `onSecondary`: `#1E1400` 10.1:1)
  - `tertiary`: `#60A5FA` (7.1:1 on `#0E1013`)
- **Material You Dynamic Color**: Optional toggle in Studio Settings, defaulting to `false` so CineSlate's cinema monitor identity is unmistakable on first launch.

## 4. Typography Pairing & Tabular Numerals
- **Display**: `Space Grotesk` (`res/font/space_grotesk_bold.ttf`) for production headers, scene numbers, and clapperboard slate titles.
- **UI Body**: `Inter` (`res/font/inter_regular.ttf`) for shot notes, script lines, and controls.
- **Technical / Timecode**: `JetBrains Mono` (`res/font/jetbrains_mono_medium.ttf`) with `fontFeatureSettings = "tnum"` on every SMPTE timecode, focal length, aperture, FoV angle, hyperfocal distance, and WPM timer.
- **Font Scale Resilience**: Tested up to `150%` (`1.5f` `fontScale`) using fluid `FlowRow` action bars, `minHeight` rather than fixed height, and `weight(1f)` text columns.

## 5. Signature Custom Compose `Canvas` Controls & Haptics
1. **Full-Bleed Hinged Digital Clapperboard (`SlateCanvas`)**: Diagonal chevron sticks animated with spring-physics clap (`Spring.DampingRatioMediumBouncy`), 1-frame optical sync flash, optional rear camera torch pulse, haptic `LongPress` snap, and live `tnum` SMPTE timecode (`23.976 / 24 / 25 / 29.97 / 30 / 60 fps`).
2. **Interactive Optical-Framing FoV Comparator (`OpticsFovCanvas`)**: Real-time proportional sensor gate & nested focal-length framing comparator (`2.39:1`, `1.85:1`, `16:9`, `9:16`, anamorphic desqueeze) with live hyperfocal & DoF overlay.

## 6. Native Android Superpowers
1. **Picture-in-Picture / Floating Teleprompter HUD** (`supportsPictureInPicture`, `enterPictureInPictureMode`) for floating script scrolling over external camera apps on set.
2. **Quick Settings Tile (`ClapperboardTileService`)** to launch the Digital Clapperboard in 1 tap from Android Quick Settings.
3. **Jetpack Glance Home Screen Widget (`CineSlateGlanceWidget`)** & **App Shortcuts (`shortcuts.xml`)** for instant set resumption.
