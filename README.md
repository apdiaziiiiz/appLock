# AppLock — Secure, Offline-First Android App Locker

AppLock is a modern, secure, offline-first Android application built with native Kotlin, Jetpack Compose, Material 3, Room, DataStore, AccessibilityService, and BiometricPrompt.

## Architecture
- **Presentation Layer**: Jetpack Compose UIs & ViewModels.
- **Domain Layer**: Business logic and models.
- **Data Layer**: Room database & DataStore preferences.
- **Platform Layer**: AccessibilityService & BiometricPrompt.

## Security Features
- SHA-256 with cryptographic salting (No plaintext PINs).
- Android Keystore integration.
- Brute-force lockout prevention.
