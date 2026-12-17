# Project Setup & Environment - AppLock

## Overview
AppLock is a secure, offline-first Android application designed to protect selected installed apps with PIN or biometric (fingerprint) authentication.

## Environment Specifications
- **IDE**: Android Studio
- **Language**: Kotlin 1.9+ / 2.0+
- **Build System**: Gradle with Kotlin DSL (`build.gradle.kts`)
- **Min SDK**: 26 (Android 8.0 Oreo)
- **Target SDK**: 35 (Android 15)
- **UI Toolkit**: Jetpack Compose & Material 3

## Architecture & Conventions
- Offline-first local database (Room)
- Encrypted storage for sensitive preferences (EncryptedSharedPreferences)
- Background App Monitoring Service (Foreground Service + UsageStatsManager)
- Biometric authentication via BiometricPrompt
