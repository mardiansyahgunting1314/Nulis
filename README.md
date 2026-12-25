<p align="center"><img src="docs/icon.png" width="112" alt="Nulis icon"></p>

<h1 align="center">Nulis</h1>

<p align="center">A simple, tidy and friendly notes app for Android.</p>

<p align="center">
  <img src="docs/list.png" width="230" alt="Note list">
  <img src="docs/editor.png" width="230" alt="Writing a note">
  <img src="docs/dark.png" width="230" alt="Dark mode">
</p>

<p align="center"><img src="docs/tablet.png" width="560" alt="Nulis on a tablet"></p>

## Features

- **Autosave**: write and go back, with no save button
- **Search** in note titles and text
- **Pin** important notes to the top
- **Six colors** to tell notes apart
- **Safe delete** with an *Undo* button
- **Share** notes to other apps
- **Dark mode** that follows the phone's setting
- **Phone and tablet**: one app whose layout adapts to the screen width
- **Indonesian and English**: follows the phone, or choose in the intro and on the About page
- **Offline**: no account, no login and no internet permission. If Android backup is on, Android may save a copy of your notes to your Google account

## Install

Download the APK from the [Releases page](https://github.com/mardiansyahgunting1314/Nulis/releases/latest) and open it on a device with Android 5.0 or later. Allow installs from unknown sources if asked. Notes from v1.0.0 are kept after the update.

## Development

Kotlin 1.9, Material 3, View Binding and SQLite. Requires JDK 17 and Android SDK 34.

```bash
./gradlew assembleDebug              # development build
./gradlew testDebugUnitTest          # unit tests
./gradlew connectedDebugAndroidTest  # database tests, needs a device or emulator
./gradlew assembleRelease            # app/build/outputs/apk/release/app-release.apk
```

```
app/src/main/java/com/arboy/nulis/
├── MainActivity.kt   # Note list and search
├── data/             # Model, database and repository
└── ui/               # Intro, editor, About page, language picker and list adapter
```

### Release signing

Without extra configuration, release builds are signed with the local debug key. That is enough for personal use, but the Play Store does not accept it. To use your own key, create `keystore.properties` in the root folder (git ignores this file):

```properties
storeFile=nulis-release.jks
storePassword=...
keyAlias=nulis
keyPassword=...
```

## Author and license

Created by Mardiansyah Gunting, [github.com/mardiansyahgunting1314](https://github.com/mardiansyahgunting1314).

Open source under the [MIT License](LICENSE).
