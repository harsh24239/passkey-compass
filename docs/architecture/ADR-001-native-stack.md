# ADR-001: Keep Kotlin + Jetpack Compose for the Android application

## Status

Accepted for the current implementation.

## Context

Passkey Compass needs direct access to Android authentication, Keystore, lifecycle, document
providers and backup-exclusion controls. The web/Figma project remains a visual reference and
does not provide those production boundaries.

## Decision

Keep the native application on:

- Kotlin
- Jetpack Compose
- AndroidX Navigation/ViewModel/lifecycle components
- Android Keystore
- Android BiometricPrompt
- Android Storage Access Framework

Do not replace the Android application wholesale with Rust, Flutter, React Native, a WebView, or another cross-platform framework.

Use a reviewed cryptographic/native library behind a narrow Kotlin interface when the selected backup/database design requires one. A Rust component is allowed later only when it provides a concrete, reviewed primitive or parser implementation that is difficult to obtain safely from an established Android library. It is not being added merely because the product handles secrets.

## Rationale

Kotlin + AndroidX is the most direct path to the platform security controls this product needs:

- Authentication-bound Android Keystore keys
- `BiometricPrompt.CryptoObject`
- Device credential fallback
- Android lifecycle and process-death behavior
- Storage Access Framework document providers
- Android backup/device-transfer exclusion rules
- Compose accessibility and state tooling
- Play Store and Android security review expectations

A language switch would not automatically improve security. It would add:

- JNI/FFI boundaries
- Native memory and build complexity
- More supply-chain and release-signing surface
- Additional platform integration code
- Harder testing of lifecycle and authentication behavior

The security boundary should come from reviewed primitives, correct key separation, authenticated encryption, strict parsing, lifecycle/session handling, and tests—not from using a more exotic language.

## Security implementation consequences

The app must not implement cryptography by hand in Kotlin or Rust. The next security-sensitive work should use:

1. Android Keystore for non-exportable device-bound wrapping/authentication keys.
2. A reviewed, established AEAD/KDF/database encryption library selected explicitly before implementation.
3. Kotlin interfaces that keep cryptographic implementation details out of Compose UI.
4. Tests for key separation, tamper detection, malformed input, process death, and failed restore.

`DeviceUnlockManager` now wraps a random local vault key in an authentication-bound
encrypted envelope and authorizes fresh keys for staged restore generations.
The original marker-only foundation is legacy fail-closed state. The staged
selection protocol is recorded in ADR-002; implementation/build verification
still requires device and independent security review before production claims.

## Rejected alternatives

### Rust as the entire application

Rejected for now. It would not replace the need for Kotlin Android platform code and would increase integration complexity without proving a security benefit.

### Flutter or React Native

Rejected for the production vault. They can be useful for ordinary cross-platform UI, but this product needs close integration with Android Keystore, BiometricPrompt, lifecycle locking, and SAF. The existing Figma prototype is already a reference-only web implementation.

### A WebView or browser storage implementation

Rejected. Browser storage, JavaScript memory, and simulated authentication are not an acceptable production vault boundary.

### Java

Rejected as a migration target. Kotlin is the current Android-supported language and is already integrated into the project; switching to Java would not improve the cryptographic model.
