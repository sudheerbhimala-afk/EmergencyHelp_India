# Emergency Help - India (v4.1)

An offline-ready Android emergency assistance application tailored for citizens and travelers across India. Built with a high-contrast dark-only UI (pure black background with warm amber-gold, crimson, and emerald accents) for clarity in high-stress situations.

## Features

- **Emergency SOS Beacon**
  - Instant `112` emergency dialing with a 3-second countdown modal (`SosCountdownDialog`)
  - Offline Siren Alarm with visual screen strobe and SOS Torch/Flashlight strobe (`EmergencyBeaconHelper`)
  - Automatic SOS SMS broadcast with live GPS coordinates to saved ICE contacts
- **Comprehensive Helpline Directories (100% Offline)**
  - **All-India (47)**: National helplines with free-to-use domain icons across categories (*Police & Safety*, *Medical & Health*, *Women & Child*, *Cyber Crime & Fraud*, *Highway & Rail*, *Disaster & Relief*, *Utilities & Civic*, *Forest & Wildlife*)
  - **States & UTs (36)**: Multi-department directory covering 9 departments per State/UT, with **dynamic district portal resolution** based on your GPS location
  - **Metros & Expressways (23)**: 18 Metro rail control rooms, 5 major Expressways, and the **Universal District Formula** with **dynamic India-wide STD code detection**
  - Instant search, 1-tap Call, Copy, Share (auto-tagged with app version), and clickable URLs/emails across all screens
- **17 Indian Rupee Note Languages**
  - Full-screen Settings & About view (accessible via the gear icon) with a frosted-glass language selector supporting all 17 languages on an Indian Rupee banknote: English, Hindi, Assamese, Bengali, Gujarati, Kannada, Kashmiri, Konkani, Malayalam, Marathi, Nepali, Odia, Punjabi, Sanskrit, Tamil, Telugu, and Urdu
- **Offline First Aid Manual**
  - Step-by-step action plans, Critical DOs, and Critical DON'Ts
  - Direct emergency number dialing and verified live YouTube video demonstrations
- **Personal ICE (In Case of Emergency) Contacts**
  - Add contacts manually or **Pick from Phone Contacts** via Android's system picker (no `READ_CONTACTS` permission required)
  - 1-tap direct calling and bulk SOS SMS with live GPS location
- **Nearby Emergency Help**
  - Quick-access navigation to nearby **Hospitals**, **Police Stations**, **24/7 Pharmacies**, and **Fire Stations**

## Tech Stack

- **Language**: Kotlin
- **UI**: Android Views + ViewBinding, Material Components, CoordinatorLayout, RecyclerView
- **Architecture**: Activity + DialogFragment / BottomSheetDialogFragment + Local Repositories & SharedPreferences (`Gson`), AppCompat Per-App Language (`AppCompatDelegate.setApplicationLocales`)
- **Min SDK**: 24 (Android 7.0) | **Target / Compile SDK**: 36
- **Current Version**: `4.1` (`versionCode = 5`)

## Building the Project

1. Clone the repository:
   ```bash
   git clone https://github.com/sudheerbhimala-afk/EmergencyHelp_India.git
   ```
2. Open the project in **Android Studio** or build via Gradle:
   ```bash
   ./gradlew assembleDebug
   ```
   On Windows PowerShell:
   ```powershell
   .\gradlew.bat assembleDebug
   ```

## Privacy & Credits

All critical helplines and First Aid protocols are bundled offline. Personal ICE contacts and language preferences are stored locally on the device. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for details.

- **Made in Bhimavaram**
- **Developed by:** CreatorsEngineLabs
- **Contact:** creators.engine@gmail.com
