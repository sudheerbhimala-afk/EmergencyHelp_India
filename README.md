# Emergency Help - India (V3)

An offline-ready Android emergency assistance application tailored for citizens and travelers across India. Built with a high-contrast dark-only UI (pure black background with warm amber-gold, crimson, and emerald accents) for clarity in high-stress situations.

## Features

- **Emergency SOS Beacon**
  - Instant `112` emergency dialing with a 3-second countdown modal (`SosCountdownDialog`)
  - Offline Siren Alarm with visual screen strobe and SOS Torch/Flashlight strobe (`EmergencyBeaconHelper`)
  - Automatic SOS SMS broadcast with live GPS coordinates to saved ICE contacts
- **Comprehensive Helpline Directories (100% Offline)**
  - **All-India (47)**: National helplines across categories (*Police & Safety*, *Medical & Ambulance*, *Women & Child*, *Cyber Crime & Fraud*, *Highway & Rail*, *Disaster & Relief*)
  - **States & UTs (36)**: Multi-department directory covering 9 departments per State/UT, plus the Universal District Formula (`<STD Code> + 1077` / `100`)
  - **Metros & Expressways (23)**: 18 Metro rail control rooms and 5 major Expressways
  - Instant search, 1-tap Call, Copy, and Share actions
- **Offline First Aid Manual**
  - Step-by-step action plans, Critical DOs, and Critical DON'Ts
  - Direct emergency number dialing and optional video demonstration links
- **Personal ICE (In Case of Emergency) Contacts**
  - Add and manage trusted contacts (*Family*, *Friend*, *Doctor*, *Guardian*)
  - 1-tap direct calling and bulk SOS SMS with live GPS location
- **Nearby Emergency Help**
  - Quick-access navigation to nearby **Hospitals**, **Police Stations**, **24/7 Pharmacies**, and **Fire Stations**

## Tech Stack

- **Language**: Kotlin
- **UI**: Android Views + ViewBinding, Material Components, CoordinatorLayout, RecyclerView
- **Architecture**: Activity + BottomSheetDialogFragment + Local Repositories & SharedPreferences (`Gson`)
- **Min SDK**: 24 (Android 7.0) | **Target / Compile SDK**: 36
- **Current Version**: `3.0` (`versionCode = 3`)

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

## Privacy

All critical helplines and First Aid protocols are bundled offline. Personal ICE contacts are stored locally on the device. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for details.
