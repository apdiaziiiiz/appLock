 <p align="center">
  <img src="UI/applock_application_icon.jpeg" alt="AppLock Icon" width="120" style="border-radius: 24px;" />
</p>

# AppLock 🔒

A privacy-focused, offline-first Android app that puts a lock screen in front of the apps you choose.

[![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/about/versions/oreo)
[![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Version](https://img.shields.io/badge/version-1.1.0-174D38)](https://github.com/apdiaziiiiz/appLock/releases)
[![Status](https://img.shields.io/badge/status-testing%20v1.1.0-orange)](https://github.com/apdiaziiiiz/appLock)
[![License](https://img.shields.io/badge/license-TBD-lightgrey)](#license)

> **Status: Testing (v1.1.0)** — Core features are implemented and a testable APK is available in [`release/v1.1.0/appLock-v1.1.0.apk`](release/v1.1.0/appLock-v1.1.0.apk). Behavior and polish may continue to evolve based on device testing.

## Table of Contents

- [About](#about)
- [Features](#features)
- [Requirements](#requirements)
- [Installation & Permissions](#installation--permissions)
- [Installation](#installation)
- [UI & Design](#ui--design)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Known Limitations](#known-limitations)
- [Contributing](#contributing)
- [Disclaimer](#disclaimer)
- [License](#license)

---

## About

**AppLock** adds an extra layer of privacy to your phone. You pick the apps you want to protect (messaging, gallery, banking, and so on), and AppLock asks for your PIN or fingerprint before they can be opened.

It is built natively with Kotlin and Jetpack Compose, with a focus on three things:

- **Simplicity:** Choose apps, set a PIN, done.
- **Reliability:** Detects foreground app switches through Android Accessibility.
- **Privacy:** Completely offline — your PIN hash, salt, and protected app list never leave your device.

---

## Features

| Feature | Status |
| :--- | :--- |
| Select apps to protect (search, filter & real icons) | ✅ Done |
| Foreground app detection & lock screen (`LockActivity`) | ✅ Done |
| Biometric authentication (`BiometricPrompt` fingerprint) | ✅ Done |
| 4-digit and 6-digit PIN support | ✅ Done |
| Salted SHA-256 PIN storage & 5-attempt lockout | ✅ Done |
| Lock Session settings (Immediate / This Session) | ✅ Done |
| Improved Dark Mode switch contrast | ✅ Done |
| Material 3 interface (Light & Deep Forest Dark theme) | ✅ Done |
| Redesigned PIN creation and authentication screens | ✅ Done |
| Local storage of settings and locked-app list (Room + DataStore) | ✅ Done |

---

## Requirements

### For Users

- **Android 8.0 (Oreo, API 26)** or later.
- An Android device with support for the required app permissions.

### For Developers

- **JDK 17**
- **Android Studio** (recent stable version).
- Android SDK 35.

---

## Installation & Permissions

AppLock requires special Android access to protect other applications. Some permissions must be enabled manually.

### Required Permissions

| Permission | Purpose |
|---|---|
| **Accessibility Service** | Detects when protected apps are opened. |
| **Display over other apps** | Displays the lock screen over protected apps. |
| **Biometric** | Supports fingerprint authentication. |
| **Query all packages** | Lists installed applications and their icons. |

<details>
<summary><strong>Installation Notice – Google Play Protect</strong> (Click to expand)</summary>

If Google Play Protect displays a warning during installation:

1. Review the warning carefully.
2. Make sure the APK was downloaded from the official GitHub Releases page.
3. If available, select **More details → Install anyway** only if you trust the APK.

**Note:** AppLock is not currently distributed through Google Play. Some devices may display security warnings.

Do not disable Play Protect permanently just to install AppLock.

</details>

<details>
<summary><strong>Enable Accessibility Service</strong> (Click to expand)</summary>

1. Open Android **Settings**.
2. Go to **Accessibility → Installed apps**.
3. Select **AppLock**.
4. Enable the Accessibility Service.
5. Confirm if prompted.

</details>

<details>
<summary><strong>Allow Display Over Other Apps</strong> (Click to expand)</summary>

1. Open Android **Settings**.
2. Go to **Apps → Special app access**.
3. Select **Display over other apps**.
4. Choose **AppLock**.
5. Enable **Allow display over other apps**.

</details>

<details>
<summary><strong>Set Up Biometric Authentication</strong> (Click to expand)</summary>

1. Make sure fingerprint or another supported biometric method is configured on your device.
2. Open AppLock.
3. Enable biometric authentication in the app settings.

</details>

**Note:** Settings names may vary depending on your Android device manufacturer and version. AppLock uses these permissions locally for its functionality.

---

## Installation

### Install the APK

1. Download [`appLock-v1.1.0.apk`](release/v1.1.0/appLock-v1.1.0.apk) or visit the [GitHub Releases](https://github.com/apdiaziiiiz/appLock/releases) page.
2. Open the downloaded APK on your Android device.
3. Follow the installation instructions.
4. Open **AppLock**.
5. Create your 4-digit or 6-digit PIN.
6. Enable the required permissions described above.
7. Select the applications you want to protect.

### Build from Source

1. Clone the repository:

   ```bash
   git clone https://github.com/apdiaziiiiz/appLock.git
   ```

2. Open the project in **Android Studio**.
3. Let Gradle sync the dependencies using **JDK 17**.
4. Connect a real Android device (recommended) or start an emulator.
5. Click **Run** or execute:

   ```bash
   ./gradlew assembleRelease
   ```

> **Tip:** Test on a real device — overlay and biometric behavior can differ significantly on emulators.

---

## UI & Design

The interface follows a custom Material 3 design system using:

- **Forest Green:** `#174D38`
- **Sand Beige:** `#E9DFC8`
- **Warm White:** `#F7F5EF`
- **Electric Purple:** `#9747FF`

Design files are available in the [`UI/`](UI/) folder:

- [`UI/home_dashboard.html`](UI/home_dashboard.html) — Home dashboard, security hero card, stats, and quick actions.
- [`UI/application_selection.html`](UI/application_selection.html) — Installed apps selector and search.
- [`UI/pin_setup_sheet_redesign.html`](UI/pin_setup_sheet_redesign.html) — Redesigned PIN creation and confirmation screens.
- [`UI/lock_screen_overlay_deep_shield.html`](UI/lock_screen_overlay_deep_shield.html) — Redesigned lock screen with PIN keypad and fingerprint trigger.
- [`UI/applock_application_icon.jpeg`](UI/applock_application_icon.jpeg) — AppLock launcher icon.

---

## Tech Stack

| Technology | Purpose |
| :--- | :--- |
| **Kotlin** (`2.0.0`) | Main programming language |
| **Jetpack Compose & Material 3** | Declarative UI and theming |
| **Room** (`2.6.1`) | Local database (protected apps & salted PIN hash) |
| **DataStore Preferences** (`1.1.1`) | User preferences (theme, protection toggle, lock behavior) |
| **AndroidX Biometric** (`1.1.0`) | Fingerprint authentication (`BiometricPrompt`) |
| **Gradle** (`8.13`, Kotlin DSL) | Build system (AGP `8.13.2`) |

---

## Project Structure

```text
appLock/
├── app/
│   ├── src/main/
│   │   ├── java/com/applock/app/
│   │   │   ├── data/          # Room entities, DAOs, DataStore, repositories, SHA-256 utils
│   │   │   ├── domain/        # AppModel
│   │   │   ├── platform/      # AppLockAccessibilityService, BiometricHelper, PackageManagerHelper
│   │   │   ├── presentation/  # Compose screens & ViewModels
│   │   │   ├── ui/theme/      # Color, Type, Theme tokens
│   │   │   ├── LockActivity.kt
│   │   │   └── MainActivity.kt
│   │   ├── res/               # Launcher icons, strings, themes, accessibility config
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── UI/                        # Design mockups (HTML) and app icon
├── release/
│   ├── v1.0/
│   │   └── appLock-v1.0.apk
│   └── v1.1.0/
│       └── appLock-v1.1.0.apk
├── docs/                      # Project documentation
├── gradle/                    # Version catalog & Gradle wrapper
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Known Limitations

- AppLock runs as a user-space Android app and cannot offer the same low-level enforcement as a built-in OS lock.
- Aggressive battery optimization on some OEMs (Xiaomi, Huawei, Samsung, etc.) may stop background accessibility services unless AppLock is excluded from battery restrictions.
- Apps using `BIND_ACCESSIBILITY_SERVICE` are subject to Google Play policy review if published on the Play Store.

---

## Contributing

Contributions, suggestions, and bug reports are welcome:

1. Open an [issue](https://github.com/apdiaziiiiz/appLock/issues) to discuss your idea or report a bug.
2. Fork the repository and create a feature branch.
3. Submit a pull request with a clear description.

---

## Disclaimer

AppLock is an independent project built for privacy and app protection. It is provided as-is, without warranty, while under active development and testing.

Always keep your device updated and protected with a strong system lock screen.

---

## License

License to be decided. Until a license file is added, all rights are reserved by the author.

Made with ❤️ using Kotlin and Jetpack Compose.