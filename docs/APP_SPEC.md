# CineSlate (`cine-slate`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #30 of 150 (Wave 1 · Position #30/30)
- **Package ID:** `com.northfield.cineslate`
- **Google Play Title (`<= 30` chars):** `CineSlate: Shot List & Slate`
- **Cluster & Pillar:** `C5` — Filmmaking, Writing, Miniature Painting, Tabletop & Visual Art Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `cine-slate-a6jnl`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `cine-slate`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#cine-slate`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline shot-list storyboard, floating teleprompter, digital clapperboard & lens FoV HUD for indie sets.
- **Competitor Gap Verified:** Production suites like StudioBinder, Shot Lister, Celtx, and Boords charge $15-$99/mo per seat and fail on remote sets without cell signal, while teleprompter incumbents (BIGVU, Teleprompter.com, PromptSmart) draw 1-star Play reviews for $15-$25/mo subscription traps, watermarked exports, and mid-take scroll crashes.
- **Primary ASO Keyword:** `filmmaker shot list clapperboard`
- **Secondary ASO Keywords:** `indie film teleprompter offline`, `lens fov calculator cinematography`, `digital slate timecode android`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Split-Pane Field Clipboard**
- **Design Archetype:** Cinema Camera Monitor & High-Contrast Timecode Slate
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F3F4F6` · Dark Surface: `#0E1013`
  - Primary Accent: `#E53935` · Secondary Accent: `#FFB300`
- **Typography Pairing:** Space Grotesk (Display) + Inter (UI) + JetBrains Mono (SMPTE Timecode & Lens Specs) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive optical-framing FoV rectangle comparator & full-bleed hinged digital clapperboard with haptic/flash sync clap
- **Native Android Superpower:** Picture-in-Picture / Floating Teleprompter HUD overlay plus Quick Settings Tile to launch the Digital Clapperboard in 1 tap on set
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline cinematography math & production engine: exact horizontal/vertical/diagonal FoV calculator across Super35/Full-Frame/MFT/ARRI sensors, hyperfocal distance & DoF solver, SMPTE 24/25/30/60fps timecode slate generator with optical clap flash, and WPM-calibrated teleprompter scroll engine.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline shot-list & storyboard card deck for 1 active shoot with zero login wall and zero watermarks
- Full-screen high-contrast Digital Clapperboard (roll/scene/take, SMPTE timecode, audio/flash sync)
- Smooth offline Script Teleprompter with mirror flip, font sizing, and WPM pace control
- Cinema Lens FoV, Crop Factor & Depth-of-Field calculator plus CSV/text shot-list share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`cineslate_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`cineslate_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`cineslate_pro_lifetime`): `$69.99`
- **Pro Features:**
- Gemini 2.5 Flash Script-to-Shotlist & Storyboard Sketch auto-breakdown
- Multi-shoot crew sync across devices via Google Sign-In & Cloud Firestore
- Client/DP-ready PDF Call-Sheet & Storyboard Contact-Sheet + ALE/CSV take-log ZIP export
- Custom camera sensor database, anamorphic desqueeze overlay, and multi-day schedule variance analytics
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Script-to-Shotlist Breakdown: parses pasted Fountain/PDF scenes or storyboard sketches into structured shot-list rows (shot size, lens mm, camera movement, estimated setup minutes) with zero manual retyping.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`productions`, `shots`, `scripts`, `slate_takes`, `camera_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-cineslate-shotlist-reorder.yaml`
- `.maestro/02-cineslate-clapperboard-take.yaml`
- `.maestro/03-cineslate-lens-fov-calc.yaml`
