# CineSlate — Offline Shot List, Teleprompter, Digital Clapperboard & Lens FoV HUD

**CineSlate** (`com.northfield.cineslate`) is an offline-first cinematography production suite for indie film crews, directors, 1st ACs, DPs, and solo creators.

## Features

### Free (100% Offline, Zero Forced Login, Zero Watermarks)
- **Split-Pane Field Clipboard**: Organize scenes, shot sizes, focal lengths, camera movements, and estimated setup durations for your active shoot. Reorder shots, track completion, and export clean CSV or text shot lists.
- **Digital Clapperboard & SMPTE Slate**: Hinged animated sticks with haptic snap, 1-frame optical sync flash, optional camera torch flash pulse, Roll/Scene/Take counters, MOS/Sync & INT/EXT toggles, and live `23.976 / 24 / 25 / 29.97 / 30 / 60 fps` SMPTE timecode.
- **Optical Lens FoV & Depth-of-Field HUD**: Interactive Compose `Canvas` framing comparator across Full-Frame, Super 35, ARRI Alexa 35, RED V-Raptor VV, Micro Four Thirds, APS-C, BMPCC 6K, and smartphone sensors with hyperfocal distance and near/far DoF calculation.
- **Offline Script Teleprompter & PiP Mode**: WPM-calibrated smooth scroller with horizontal/vertical beam-splitter mirror flip, adjustable font size, lead-in countdown, and Android Picture-in-Picture floating HUD mode.
- **Quick Settings Tile & Glance Widget**: Launch the Digital Clapperboard in one tap from Android Quick Settings or check your active slate from the home screen.

### CineSlate Pro (Google Play Billing v8)
- **Gemini 2.5 Flash Script-to-Shotlist Breakdown**: Parse Fountain or plain-text screenplay scenes into structured shot lists with lens, movement, and setup time estimates (with deterministic offline fallback when disconnected).
- **Multi-Shoot Sync**: Optional Google Sign-In (Credential Manager + Firebase Identity Platform Tenant) and Cloud Firestore sync across productions, shots, slate takes, scripts, and custom camera presets.
- **Client/DP Exports**: PDF Call-Sheet & Storyboard Contact-Sheet plus ALE/CSV take-log export and multi-day schedule variance analytics.
- **Custom Camera Sensors & Anamorphic Desqueeze**: Add custom sensor gates and `1.33x / 1.8x / 2.0x` anamorphic desqueeze guides.

## Building & CI
- `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- Static checks & tests: `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest`
- Release AAB: `./gradlew bundleRelease`

## Privacy
Core tools operate 100% offline with zero mandatory sign-up. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).
