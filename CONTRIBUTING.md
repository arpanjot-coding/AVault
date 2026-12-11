# Contributing to AVault

Thank you for your interest in contributing to **AVault**!

AVault is an open-source, privacy-first call management and encrypted vault application. We welcome contributions that improve security, stability, code quality, and user experience.

---

## Guidelines for Contributing

1. **Clear Scope:** Keep pull requests focused, isolated, and well-tested. Large refactors should be proposed in an issue first.
2. **Code Style & Quality:**
   - Adhere to idiomatic Kotlin and Android architectural standards.
   - Use Jetpack Compose Material 3 patterns and proper state management.
   - Maintain documentation integrity across all components.
3. **Security Standards:**
   - Never weaken encryption, access controls, biometric verification, or screen security flags.
   - All sensitive audio must remain encrypted at rest using AES-256-GCM via the Android KeyStore.
   - Any transient decrypted data must be cleared immediately when no longer in use.
4. **Testing:**
   - Test relevant changes on a phone or emulator running Android 11 (API 30) or later. Include the Android version in your test notes. For notification-based app call detection, use Android 14 (API 34) or later.
   - Build both development APKs with `./gradlew :app:assembleDebug :helper:assembleDebug`. Use a test device or emulator so the development signing keys do not conflict with installed release builds.
   - Run `./gradlew :app:testDebugUnitTest :helper:testDebugUnitTest :core-common:testDebugUnitTest`. For changes to pairing or recording, also test both apps together and confirm the result in Vault.

---

## Reporting Issues

- Include your device model, Android version, AVault and Helper versions if installed, steps to reproduce, the expected result and what happened.
- Share only the relevant, redacted lines from diagnostic logs. Remove names, phone numbers, account and device identifiers, file paths, pairing codes, setup commands and credentials. Never attach private recordings or unredacted screenshots.
- For security-sensitive vulnerability reports, please refer to our [Security Policy](SECURITY.md).

---

## License

By contributing to AVault, you agree that your contributions will be licensed under the project's [MIT License](LICENSE).
