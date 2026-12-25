# PrestaStockMobile 2.0.21

Android inventory app for GANZO and SRM. Separate inventories, local catalogs, barcode scanning and Excel export.

## Installation and updates

Stable signed builds: https://github.com/carbik007/PrestaStockMobile/releases/latest

The app checks releases at startup and in Settings → About → Check for updates. APK download opens directly; Android requires confirmation to install. Updates preserve data when the application ID and signing certificate are unchanged.

## Build and release

Android Studio: open this directory and sync Gradle (8.9 / JDK 17 / Android SDK 35).

GitHub Actions runs a debug build and unit tests after changes to release-request.json. Publishing requires the original Android signing key as a repository Actions secret:

- PRESTASTOCK_KEYSTORE_BASE64 (required, Base64 of the original keystore)

For the original Android Studio debug keystore the standard alias and passwords are used automatically. For a different existing keystore, also configure PRESTASTOCK_KEYSTORE_PASSWORD, PRESTASTOCK_KEY_ALIAS and PRESTASTOCK_KEY_PASSWORD. A debug certificate is not ideal for production signing, but preserves the signature of existing installations.

Keep the same signing key for every release. Never commit signing keys or credentials. After configuring the secrets, run the Build signed release workflow manually. For subsequent releases, increase versionName and versionCode in app/build.gradle.kts and release-request.json, set enabled to true, and commit both files to main. GitHub Actions will build, verify the signature, and publish the versioned APK.

Author: Jan Carbol / OpenAI
