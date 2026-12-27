# Privacy Policy for Emergency Help - India

**Effective Date:** October 31, 2026  
**Last Updated:** December 27, 2026

**Emergency Help - India** ("the App", "we", "our", or "us") is dedicated to protecting your privacy. This Privacy Policy explains how our application handles user data, device permissions, and emergency operations.

---

### 1. Zero Personal Data Collection & Local-First Architecture
The App operates on a **privacy-first, offline-first** principle:
- We **do not collect, sell, rent, or transfer** your personal information, phone number, name, or identity to any proprietary server or third party.
- All helpline directories, offline first-aid manuals, state directories, and personal emergency contacts (ICE) are stored **exclusively on your local device**.

---

### 2. Permissions & How They Are Used

The App requests only necessary permissions strictly required to provide emergency assistance:

- **Location (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`):**
  - **Purpose:** To acquire accurate GPS coordinates so you can read your exact location during an emergency, automatically resolve your local Indian district portal and STD dialing code, and send your coordinates to your trusted family contacts during an SOS beacon.
  - **Data Handling:** Location data is processed entirely on-device (using Android's Geocoder and our offline India STD directory) and is **never logged, uploaded, or tracked** on external servers.

- **Phone Contacts Picker (No `READ_CONTACTS` Permission Required):**
  - **Purpose:** When adding an ICE contact, you may optionally tap **Pick from Phone Contacts** to launch Android's system Contacts Picker (`ACTION_PICK`).
  - **Data Handling:** The App only receives the single contact name and phone number you explicitly select and stores it locally on your device. It never scans or uploads your address book.

- **Phone Calls (`CALL_PHONE`):**
  - **Purpose:** To allow instant 1-tap calling to public emergency lifelines (such as 112, 100, 101, 108, 1091) and your designated ICE contacts directly from the dialer.

- **SMS Messaging (`SEND_SMS`):**
  - **Purpose:** Used strictly when you trigger the Emergency SOS broadcast to send a distress message with your GPS coordinates to your chosen In Case of Emergency (ICE) family contacts.

- **Flashlight & Camera (`FLASHLIGHT`, `CAMERA`):**
  - **Purpose:** Strictly to power the emergency strobe light / SOS distress beacon in dark conditions. The camera sensor is never used to capture photos, record video, or process visual imagery.

- **Internet & Network State (`INTERNET`, `ACCESS_NETWORK_STATE`):**
  - **Purpose:** Used to load advertisements via the Google Mobile Ads SDK (AdMob) to keep the app free for all citizens.

---

### 3. Third-Party Services & Advertising (Google AdMob)
The App uses Google Mobile Ads (AdMob) to display non-intrusive banner advertisements. Google AdMob may use device identifiers (such as Android Advertising ID) and non-personal diagnostic metrics to serve personalized or non-personalized ads in compliance with Google Play Developer Policies.

You can learn more about Google's advertising privacy practices here:  
[Google Privacy & Terms](https://policies.google.com/privacy)

---

### 4. Children’s Privacy
The App does not specifically target children under 13 years of age, nor do we knowingly collect any personal identifiable information from children.

---

### 5. Security & Data Retention
Because personal contacts and location fixes reside solely inside your device's sandboxed local storage, you maintain 100% control over your data. Uninstalling the App permanently removes all locally stored personal contacts and saved preferences.

---

### 6. Contact Us
If you have any questions or concerns regarding this Privacy Policy, please contact us at:  
**Developer:** CreatorsEngineLabs (Made in Bhimavaram)  
**Email:** creators.engine@gmail.com
