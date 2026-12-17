# Testing and Verification Guide - AppLock

## Functional Testing
- **PIN Creation & Confirmation**: Verify setting a 4 or 6-digit PIN and confirming it.
- **Biometric Authentication**: Verify fingerprint prompt appears and unlocks on supported devices.
- **App Selection**: Verify installed apps load correctly and can be added/removed from protection.

## Security Testing
- **Brute-Force Protection**: Verify 5 consecutive incorrect PIN attempts trigger temporary lockout.
- **Plaintext Storage Check**: Verify Room database stores only SHA-256 salted hashes, never plaintext PINs.
