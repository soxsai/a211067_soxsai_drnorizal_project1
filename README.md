# VerdentEye — Project 1 (`a211067_soxsai_drnorizal_project1`)

An Android mobile application built with **Kotlin**, **Jetpack Compose**, and **Material 3** for **UN SDG 15: Life on Land**. VerdentEye lets users browse a local species catalog, log biodiversity sightings, review recorded entries, and calculate an educational ecosystem urgency score across five connected screens.

## Course Information
- **Student:** SOXSAI A/L SANG (`A211067`)
- **Program:** Computer Science (NT)
- **Course:** TM2213 Mobile Programming
- **Instructor:** Mohamad Norizal bin Abdullah
- **Alignment:** UN SDG 15 — Life on Land
- **Version:** `1.0` (`versionCode = 1`)

---

## Features & Screens

The app uses Navigation Compose (`Project1Screen`) with 5 destinations coordinated by a shared `VerdentEyeViewModel` (`StateFlow<VerdentEyeUiState>`):

| Screen | Route | Description |
| :--- | :--- | :--- |
| **Home Menu & Catalog** | `Home` | Displays the `Malaysia` location badge and `A211067_Soxsai_DrNorizal_Project1` header, keyword search with clear filter, hero banner (*Snap & Report Land Species*), quick navigation cards (*Sightings Log* count & latest *Risk Calculator* score), category filters (`Trees`, `Flora`, `Fungi`, `Pests`), 5 expandable species cards, and a 4-tab bottom navigation bar (`Home`, `Report`, `Sightings`, `Risk Calc`). |
| **Add Sighting Form** | `AddSighting` | Form for recording a species sighting with Species Name (required), Forest Reserve / Location (required), Estimated Count Observed (digits only, defaults to `1`), Threat / Vulnerability Level chips (`Low`, `Moderate`, `High`), and Field Observations & Habitat Notes. Submit stays disabled until both species name and location are non-blank. |
| **Ecosystem Risk Calculator** | `RiskCalculator` | Computes an urgency score (`0–100`) from a Habitat Disturbance slider (`0–55%`, default `40%`), Invasive Foliage Pests toggle (`+25`, default off), and Protected / Endemic Species toggle (`+20`, default on). Saves the score and status label to `VerdentEyeViewModel` for display on the Home dashboard. |
| **Species Sighting Profile** | `Detail` | Shows the full record for the selected sighting or catalog species: Species Name, Observed Location, Threat Status, Population Count, and Field Notes (defaults to *"No additional notes recorded."* when blank). |
| **Recorded Sightings Summary** | `SummaryList` | Lists all sightings stored in `VerdentEyeViewModel` with total count, location, population count, and threat level. Tapping any card opens `Detail`. Pre-seeded with 1 sample entry (*Meranti Tree* at Endau-Rompin National Park). |

### Built-In Home Catalog
- **Monstera Deliciosa** (*Flora*) — Native to tropical forests
- **Boston Fern** (*Flora*) — Thrives in moist ecosystems
- **Meranti Tree** (*Trees*) — Indigenous hardwood tree
- **Reishi Mushroom** (*Fungi*) — Medicinal forest fungus
- **Aphid Infestation** (*Pests*) — Common foliage pest

### Ecosystem Risk Score Logic
```text
totalScore = (habitatDisturbance + invasivePestBonus + endemicBonus).coerceIn(0, 100)
```
- **Invasive Foliage Pests Present:** `+25`
- **Protected / Endemic Species:** `+20`
- **Status thresholds:**
  - `75–100`: *Critical Conservation Priority*
  - `45–74`: *Moderate Monitoring Required*
  - `0–44`: *Stable Ecosystem*

---

## Architecture & Project Structure

- **Pattern:** MVVM (single shared `VerdentEyeViewModel` exposing immutable `StateFlow<VerdentEyeUiState>`)
- **Theme:** Custom Material 3 *Highland Pine & Mist* palette (`Primary #26675B`, `Background #F4FAF8`, `SurfaceVariant #DAE5E1`, `Tertiary #4B607B`) with dynamic color disabled so the palette renders consistently.

```text
a211067_soxsai_drnorizal_project1/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/a211067_soxsai_drnorizal_project1/
│       │   │   ├── MainActivity.kt            # NavHost + all 5 Compose screens & UI components
│       │   │   ├── VerdentEyeViewModel.kt     # SightingData, VerdentEyeUiState, StateFlow logic
│       │   │   └── ui/theme/
│       │   │       ├── Color.kt
│       │   │       ├── Theme.kt
│       │   │       └── Type.kt
│       │   └── res/
│       │       ├── drawable/                  # Species images and vector icons
│       │       └── values/                    # strings.xml, themes.xml, colors.xml
│       ├── test/                              # Local unit test template (ExampleUnitTest.kt)
│       └── androidTest/                       # Instrumented test template (ExampleInstrumentedTest.kt)
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Tech Stack & Configuration

| Component | Version / Value |
| :--- | :--- |
| **Application ID / Namespace** | `com.example.a211067_soxsai_drnorizal_project1` |
| **SDK Levels** | `minSdk 33`, `targetSdk 37`, `compileSdk 37` |
| **Java Compatibility** | Java 11 |
| **Gradle Wrapper** | `9.6.0` |
| **Android Gradle Plugin (AGP)** | `9.4.1` |
| **Kotlin Compose Compiler Plugin** | `2.2.10` |
| **Compose BOM** | `2026.02.01` |
| **Navigation Compose** | `2.8.8` |
| **Lifecycle Runtime KTX / ViewModel Compose** | `2.11.0` |
| **Activity Compose** | `1.13.0` |
| **Core KTX** | `1.19.1` |
| **Testing** | JUnit `4.13.2`, AndroidX JUnit `1.3.0`, Espresso Core `3.7.0` |

---

## How to Run in Android Studio

1. Clone or download this repository and open the `a211067_soxsai_drnorizal_project1` folder in Android Studio.
2. Wait for Gradle sync to finish (requires an Android SDK supporting API `37` and a device or emulator running Android 13 / API `33` or higher).
3. Select an emulator or connected Android device, then click **Run (`▶`)**.
4. No API keys, Firebase setup, or runtime permissions are required—the app runs completely offline.

---

## Notes & Scope (Project 1)
- **In-memory state only:** Newly added sightings and saved risk scores live inside `VerdentEyeViewModel` and reset when the app process is closed (persistent storage and cloud sync are not part of Project 1).
- **Educational calculation:** The Ecosystem Risk Calculator uses a simplified coursework formula and is not an
