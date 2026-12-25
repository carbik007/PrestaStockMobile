# PrestaStockMobile 2.0.21

Android inventory app for GANZO and SRM. Separate inventories, local catalogs, barcode scanning and Excel export.

## Installation and updates

Stable signed builds: https://github.com/carbik007/PrestaStockMobile/releases/latest

The app checks releases at startup and in Settings → About → Check for updates. APK download opens directly; Android requires confirmation to install. Updates preserve data when the application ID and signing certificate are unchanged.

## Build and release

Android Studio: open this directory and sync Gradle (8.9 / JDK 17 / Android SDK 35).

GitHub Actions runs a debug build and unit tests after changes to release-request.json. Publishing a release requires repository Actions secrets:

- PRESTASTOCK_KEYSTORE_BASE64
- PRESTASTOCK_KEYSTORE_PASSWORD
- PRESTASTOCK_KEY_ALIAS
- PRESTASTOCK_KEY_PASSWORD

Keep the same signing key for every release. Never commit signing keys or credentials. After configuring the secrets, run the Build signed release workflow manually. For subsequent releases, increase versionName and versionCode in app/build.gradle.kts and release-request.json, set enabled to true, and commit both files to main. GitHub Actions will build, verify the signature, and publish the versioned APK.

Author: Jan Carbol / OpenAI
