# MasjidConnect — Kahuta Islamic Companion

**Developer:** Musaib Ahmed (242201022)  
**Class:** CS-5A — Mobile App Development  
**Instructor:** Sir Uzair  
**Target Location:** Kahuta, Pakistan  

## Implemented Architecture & Stack

- **Language & UI:** Kotlin with Jetpack Compose & Material Design 3 (Midnight Emerald & Champagne Gold light/dark theme, custom local Google Fonts: `Playfair Display`, `Plus Jakarta Sans`, and `Amiri` Arabic typography).
- **Local Offline Persistence (Room + DataStore):**
  - Pre-bundled Kahuta mosque records (`Markazi Jamia Masjid Kahuta`, `Masjid-e-Quba`, `Jamia Masjid Farooqia`, `Jamia Masjid Bilal`, `Masjid Al-Noor`, `Jamia Masjid Siddiq-e-Akbar`).
  - 12 categories of authentic Masnoon Duas with Arabic, transliteration, English, Urdu, verified Hadith/Quran references, bookmarks, and sharing.
  - 6 Deen Essentials modules (`Wudu`, `Ghusl`, `Namaz`, `Fasting`, `Zakat`, `Taharah`) with configurable Fiqh school (`Hanafi`, `Shafi'i`, `Compare`), Urdu/English support, and scholarly difference explanations.
  - Digital Zikr (Tasbeeh) counter with 6 defaults, custom Zikr entries, 33/100/custom targets, haptic feedback, and daily history.
- **Cloud Backend (Firebase):**
  - **Cloud Firestore:** Named database (`R.string.firestore_database_id`) storing `/mosques/{mosqueId}`, `/admin_assignments/{email}`, and `/super_admins/{uid}` (`firebase-blueprint.json`).
  - **Firebase Authentication:** Google Sign-In via Jetpack Credential Manager (`GetSignInWithGoogleOption`) exclusively for the discreet Admin Portal (`Navigation Drawer -> Admin Portal`). Normal users do not need to log in.
  - **Firestore Security Rules (`firestore.rules`):** Zero-trust role checks enforcing public read of active Kahuta mosques, assigned-mosque-only timing updates with optimistic concurrency `version == existing().version + 1` conflict detection, and Super Admin controls.
  - **Background Sync (`WorkManager`):** `SyncWorker` uploads `PENDING_SYNC` admin edits when connectivity returns and refreshes Kahuta mosque timings.
  - **AI Islamic Voice Assistant (`Firebase AI Logic` + SpeechRecognizer + TextToSpeech):** Uses `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with automatic failover to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`) and Firebase App Check, grounded in the live/cached Kahuta mosque database and verified local Islamic curriculum.

## Firestore Setup & Rules Deployment

1. Schema blueprint is defined in `firebase-blueprint.json`.
2. Security rules are defined in `firestore.rules` and verified with `@firebase/rules-unit-testing` in `firestore.test.js`.
3. Super Admin bootstrap email is configured in `firestore.rules` (`masabahmed201@gmail.com`) and can assign Mosque Admins by Google email in the **Admin Portal**.
<<<<<<< HEAD


## project status
MasjidConnect is an android application designed to help users find mosque prayer times and access essentials islamic features.
=======
>>>>>>> c5aaf6acd8a98c79c62c66a2884d14416179e2fe
