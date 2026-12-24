# Quest Tools

A tiny Meta Quest app (about 13 KB) that opens Android **Developer options** at **Wireless debugging**, straight from the headset Library.

Quest's own Settings app has no Wireless debugging page. The stock Android Settings app is still on the headset, but Quest doesn't link to it. This app opens it for you: no PC, no ADB commands, no permissions.

Tested on Quest 3, build `UP1A.231005.007.A1`.

## Why

Wireless ADB pairing needs the Android "Pair device with pairing code" dialog. On Horizon OS:

- `adb shell am start -n com.android.settings/.Settings` fails: the activity isn't exported.
- `android.settings.APPLICATION_DEVELOPMENT_SETTINGS` without a package opens the Quest Settings panel instead.
- From v83, intents that open the pairing screen directly are blocked.

`Settings$DevelopmentSettingsDashboardActivity` is still exported, and two intents reach it.

## How it works

`OpenWirelessDebugging` has no window. On launch it tries these in order, then closes:

1. `android.settings.APPLICATION_DEVELOPMENT_SETTINGS` pinned to `com.android.settings`, with `:settings:show_fragment_args` = `{ :settings:fragment_args_key: "toggle_adb_wireless" }`. This opens Developer options and highlights the Wireless debugging entry.
2. Fallback: `android.service.quicksettings.action.QS_TILE_PREFERENCES` pinned to `com.android.settings`, with `EXTRA_COMPONENT_NAME` = `com.android.settings/.development.qstile.DevelopmentTiles$WirelessDebugging`. This is the long-press action of the Wireless debugging Quick Settings tile.

The app starts an intent only if it resolves to an exported `com.android.settings` activity that isn't `DevelopmentSettingsDisabledActivity`. If neither intent works, you see a short message.

You still tap **Wireless debugging** and **Pair device with pairing code** yourself.

## Requirements

- Developer Mode on for the headset (Meta Horizon phone app > Devices > Headset settings > Developer Mode).
- One-time install of the APK: USB `adb`, SideQuest, or any APK installer.

## Build

No Gradle, no Android Studio. You need:

- JDK 17 or newer
- Android SDK command-line tools with `build-tools;35.0.0` and `platforms;android-34`

On macOS:

```bash
brew install --cask android-commandlinetools
```

```bash
sdkmanager --sdk_root=/opt/homebrew/share/android-commandlinetools --install 'build-tools;35.0.0' 'platforms;android-34'
```

Then:

```bash
./build.sh
```

Set `ANDROID_HOME` if your SDK is somewhere else. Output is `quest-tools.apk`.

The first build creates `debug.keystore`, a local signing key with the Android debug-key password `android`. It's git-ignored. Keep the same file to install updates over an existing copy, because Android rejects updates signed with a different key.

## Install

```bash
adb install -r quest-tools.apk
```

On the headset: **Library** > filter > **Unknown Sources** > **Wireless debugging**.

## Command-line equivalent

Same as fallback intent 2, run from a PC:

```bash
adb shell "am start -a android.service.quicksettings.action.QS_TILE_PREFERENCES -p com.android.settings -f 0x54000000 --ecn android.intent.extra.COMPONENT_NAME 'com.android.settings/com.android.settings.development.qstile.DevelopmentTiles\$WirelessDebugging'"
```

## Adding tools

1. Add an activity under `src/local/questtools/`.
2. Add an `<activity>` entry in `AndroidManifest.xml`.
3. Run `./build.sh`.

Not yet checked: whether the Quest Library shows a second `LAUNCHER` activity as its own entry. If it doesn't, make a small menu activity the launcher.

## Project layout

```
AndroidManifest.xml                          package, activity, <queries> for com.android.settings
src/local/questtools/OpenWirelessDebugging.java   the whole app
build.sh                                     aapt2 -> javac -> d8 -> zipalign -> apksigner
```

## Disclaimer

Unofficial. Not affiliated with Meta. Meta can change or block these intents in a future Horizon OS update.
