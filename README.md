# FitTrack — Exercise & Nutrition Logbook

An **offline-first Android wellness application** built in Kotlin and Jetpack Compose for logging workouts, browsing exercises, tracking meals (manually or photo-assisted), viewing nutrition estimates, and monitoring personal progress trends.

> **Wellness & Accuracy Notice:** FitTrack is a personal logbook, not a medical diagnostic or diet-prescription tool. Food-photo analysis provides approximate suggestions only; calories and macronutrients are always labeled as **estimates** based on user-confirmed foods, portion sizes, and bundled local reference values.

---

## Technology Stack (All Mandatory + Extended Layers Embedded)

| Layer | Implementation in FitTrack |
|---|---|
| **Programming language** | Kotlin `2.1.0` |
| **UI development** | Jetpack Compose + Material 3 (`BOM 2024.12.01`) |
| **Database** | SQLite via **Room `2.6.1`** (KSP) — 7 entities, foreign keys, pre-seeded starter exercises & sourced local food table |
| **IDE** | Android Studio (Gradle Kotlin DSL + `libs.versions.toml` version catalog) |
| **Architecture** | **MVVM** (`Repository` → `ViewModel` + `StateFlow` → Compose UI) |
| **Local preferences** | **Jetpack DataStore `1.1.1`** (`UserPreferencesRepository`) |
| **Application output** | Android APK (`com.example.fittrack`) |
| **Backend / server / internet** | **None required** — no `INTERNET` permission in `AndroidManifest.xml` |
| **Authentication** | **Optional local 4-digit PIN (salted SHA-256)** + **Biometrics** (`androidx.biometric:biometric:1.1.0`) |
| **Camera** | **CameraX `1.4.1`** + system Photo Picker fallback |
| **On-device ML** | **LiteRT `1.4.0`** (`org.tensorflow.lite.Interpreter`) in `ml/FoodClassifier.kt` with graceful fallback when no `.tflite` file is bundled |
| **Background work** | **WorkManager `2.10.0`** for optional daily workout & meal reminders |
| **Charts** | Custom Jetpack Compose `Canvas` charts (bar, line, and macro donut charts) |

---

## Features & Screens

1. **App Lock Screen** — Optional local 4-digit PIN + Biometric prompt (enabled in Settings).
2. **Onboarding** — 3 offline-first slides explaining local privacy and approximate meal estimates.
3. **Dashboard** — Workouts today/week, duration, meals today, estimated daily calories (kept separate from exercise), macro donut chart, optional goal progress, gentle meal-balance note, recent logs, quick actions.
4. **Log / Edit Workout** — Adaptive fields (Strength → sets/reps/weight, Cardio → duration/distance, Flexibility → duration), date/time picker, built-in **Rest Timer**, strict non-negative validation.
5. **Exercise Library** — 30+ pre-seeded starter exercises across Strength, Cardio, Flexibility, and Sports, plus search, filter, and custom exercise CRUD.
6. **Workout Details** — Full session breakdown, Edit, and Delete (with confirmation).
7. **Add Meal** — **CameraX** capture, system **Photo Picker**, or **Manual lookup** from 50+ sourced local foods (USDA / IFCT approx. references) + custom food creator.
8. **Food Confirmation** — Photo preview, LiteRT suggestions, explicit `"Confidence ≠ accuracy"` label, user confirmation & manual search correction.
9. **Portion & Nutrition** — Small/Medium/Large/2× presets or exact grams, live proportional calculation, optional packaging/recipe override, missing-data indicators, provenance source, multi-item meal support.
10. **Food Diary** — Day switcher, grouped by Breakfast / Lunch / Dinner / Snack, local photo thumbnails, delete confirmation (also deletes photo file).
11. **Nutrition Summary** — Daily estimated calories (never auto-subtracted from exercise), meal-by-meal breakdown, 7-day trend chart, and non-medical food-group observations.
12. **History** — Unified Workouts & Meals browser with search, date filter (`All`, `7d`, `30d`), and category filter chips.
13. **Progress** — Weekly/monthly workout counts, total duration, weekly duration bar chart, 7-day intake line chart, per-exercise progression chart, and user-entered personal records.
14. **Settings & Privacy** — Units (`kg/km` vs `lb/mi`), Theme (`System`/`Light`/`Dark`), optional user-defined goals, WorkManager reminders, PIN & biometric lock, CSV export (SAF), delete all meal photos, provenance & LiteRT model status.

---

## Building the APK Without Android Studio (GitHub Actions — Recommended)

This project includes a ready-to-run workflow at `.github/workflows/build-apk.yml` that compiles FitTrack, runs unit tests, and produces a downloadable `app-debug.apk` in the cloud with zero local SDK setup.

1. Create a new empty repository on [GitHub](https://github.com/new) (e.g., `FitTrack`).
2. Push this folder to GitHub:
   ```powershell
   cd "c:\Users\anura\Downloads\FitTrack"
   git init -b main
   git add .
   git commit -m "Initial FitTrack Android app"
   git remote add origin https://github.com/<your-username>/FitTrack.git
   git push -u origin main
   ```
3. Open your GitHub repository → **Actions** tab → click the latest **Build FitTrack Android APK** run → download **`FitTrack-debug-apk`** under **Artifacts**.
4. Unzip it and transfer `app-debug.apk` to your Android phone to install.

---

## Opening & Building the APK in Android Studio

1. Open **Android Studio**.
2. Click **Open** and select this folder: `c:\Users\anura\Downloads\FitTrack`.
3. Let Android Studio sync Gradle and download dependencies (it will use Gradle `8.11.1` / AGP `8.7.3` / JDK 17 bundled in Android Studio).
4. Optional: To enable neural food classification, drop a compatible `.tflite` model into `app/src/main/assets/models/food_classifier.tflite` (see `app/src/main/assets/models/README.md`). Even without a `.tflite` file, the app runs safely offline with a labeled fallback heuristic and manual search.
5. Build APK via **Build → Build Bundle(s) / APK(s) → Build APK(s)**, or run on a physical device / emulator using the green **Run** button.

---

## Project Structure

```text
FitTrack/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── assets/models/ (labels.txt, README.md)
        └── java/com/example/fittrack/
            ├── FitTrackApplication.kt
            ├── MainActivity.kt
            ├── di/AppContainer.kt
            ├── data/{local,preferences,repository}/
            ├── domain/{model,util}/
            ├── ml/FoodClassifier.kt
            ├── worker/{ReminderWorker,ReminderScheduler}.kt
            ├── navigation/FitTrackNav.kt
            ├── ui/{theme,components}/
            └── feature/{auth,onboarding,dashboard,workout,exercise,meal,foodrecognition,nutrition,history,progress,settings}/
```
