# Privacy Policy — CineSlate

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (`Maani Singh`)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Contact:** `maanindersinghsidhu@gmail.com`  
**Package ID:** `com.northfield.cineslate`

## 1. Offline-First Architecture
CineSlate stores your productions, shot lists, teleprompter scripts, slate take logs, and lens presets locally on your device using Android Room and DataStore. You can use all core Free features without creating an account or connecting to the internet.

## 2. Permissions Used
- **Camera (`android.permission.CAMERA`)**: Used strictly when you optionally enable the rear camera LED torch sync flash pulse on the Digital Clapperboard. CineSlate does not record, store, or transmit camera video or photos.

## 3. Optional Cloud Sync & AI Features (CineSlate Pro)
- **Optional Google Sign-In**: Managed via Android Credential Manager and Firebase Authentication (`fleet-02-maani`, tenant `cine-slate-a6jnl`). Only your authenticated UID, email, and display name are used to scope your cloud workspace.
- **Cloud Firestore Sync**: When you explicitly enable cloud sync, your shoot records are stored in Cloud Firestore (`cine-slate` database) scoped to `/users/{uid}/...` under strict owner-only security rules.
- **Gemini 2.5 Flash Script Breakdown**: When you submit a script excerpt for AI breakdown, only the text you provide is sent via Firebase AI Logic to generate structured shot suggestions. If offline, CineSlate uses an on-device deterministic Fountain parser.

## 4. Payments
In-app subscriptions and lifetime unlocks are processed securely by Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). Northfield Software LTD never receives or stores your payment card details.

## 5. Data Deletion & Support
You may delete local productions at any time inside the app, clear cloud-synced records from Studio Settings, or email `maanindersinghsidhu@gmail.com` for data deletion assistance.
