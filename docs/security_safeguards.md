# Security Safeguards & Compliance - AppLock

## Key Security Measures
1. **No Plaintext PIN Storage**: PINs are never saved in plaintext. They are combined with a cryptographically secure 128-bit random salt and hashed using SHA-256 before storage in Room DB.
2. **Android Keystore Integration**: Master cryptographic keys are stored securely inside the hardware-backed Android Keystore system.
3. **Brute-Force Prevention**: Automatic lockout mechanism after 5 consecutive incorrect PIN attempts.
4. **Biometric Integration**: Uses `BiometricPrompt` with strong biometric authenticators and seamless PIN fallback.
5. **No Credential Logging**: Sensitive inputs (PINs, hashes, salts) are strictly excluded from Logcat and debug outputs.
