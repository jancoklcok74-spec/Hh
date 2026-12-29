# rYb — Raw Your Behavior (Android IME + CI/CD)

"Type Your Way. Control Your Flow."

Genuine Android `InputMethodService` project in Kotlin targeting Android 8.0+ (API 26–35).

## Documentation Index
1. **Build Debug APK Locally**: Open in Android Studio Hedgehog+ → `./gradlew assembleDebug`
2. **Build Signed Release APK**: Configure `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` in GitHub Secrets and push a tag `v1.0.0`.
3. **Automatic Website Publishing**: Set `RYB_SITE_URL` and `BUILD_WEBHOOK_TOKEN` in GitHub Secrets. The workflow in `.github/workflows/build-apk.yml` reports every build stage to `/api/builds/status` and publishes verified APKs to `/api/admin/releases/upload`.
4. **Activation on Device**: Open rYb → tap **ENABLE rYb KEYBOARD** → tap **SELECT rYb KEYBOARD** → confirm status reads **Active keyboard**.
5. **Custom AI Setup**: Open rYb Settings → AI Provider → enter OpenAI-compatible endpoint, API key, and model ID → tap Test Connection. Keys are stored in Android Keystore via `EncryptedSharedPreferences`.
6. **Troubleshooting**: If clipboard capture stops in the background, Android 10+ limits silent background clipboard reads to the focused app or active IME.
