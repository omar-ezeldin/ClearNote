# ClearNote

**ClearNote** is a dead-simple, completely ad-free Android note-taking app built with comfort, readability, and calm focus in mind.

## Highlights

- **100% Ad-Free & Private**: All notes live locally on your device in SQLite. No ads, no accounts, no tracking.
- **Warm Paper Theme**: Easy-on-the-eyes **Warm Paper** default theme, plus **Light**, **Dark**, and **System** modes.
- **Adjustable Text Size**: Small, Normal, Large, and Extra Large presets with a live preview.
- **English & Arabic (RTL)**: Automatically follows the phone language, or switch inside **Settings** anytime.
- **Essential Tools, Zero Clutter**:
  - Instant search across titles and note bodies
  - Pin important notes & tag them with 6 soft pastel colors
  - List or Grid view, plus sort by Last Edited, Date Created, or Title
  - Auto-save with grouped **Undo / Redo**
  - **30-day Trash Bin** to recover accidentally deleted notes
  - **Backup & Restore** all notes to a single `.json` file, plus Share or Export individual notes as `.txt`
- **Built-in Self-Updater**: Checks [GitHub Releases](https://github.com/omar-ezeldin/ClearNote/releases) quietly and lets you download and install new versions directly from inside **Settings**.

---

## Install on Android

1. Open [Releases](https://github.com/omar-ezeldin/ClearNote/releases/latest) on your Android phone.
2. Download `ClearNote-vX.Y.Z.apk` and tap it to install.
3. If Android asks for permission to install apps from your browser (or from ClearNote on future self-updates), allow **Install unknown apps**.

---

## Releasing a Future Update (Self-Update Workflow)

To ship an update that users can install right from inside the app:

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts` (for example `versionCode = 2`, `versionName = "1.0.1"`).
2. Commit and push to `main`.
3. Create and push a matching release tag:
   ```bash
   git tag v1.0.1
   git push origin v1.0.1
   ```
4. GitHub Actions (`.github/workflows/release.yml`) automatically runs unit tests, builds and signs `ClearNote-v1.0.1.apk` with the project's release signing key, and publishes it to GitHub Releases.

---

## Building Locally

Requires JDK 17 and Android SDK (API 36):

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

For a signed release build, place your keystore at `keystore/clearnote-release.jks` and create `keystore/keystore.properties`:

```properties
storeFile=keystore/clearnote-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=clearnote
keyPassword=YOUR_KEY_PASSWORD
```

Then run:

```bash
./gradlew assembleRelease
```
