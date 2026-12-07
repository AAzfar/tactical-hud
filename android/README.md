# Tactical HUD for Android

Wraps the web HUD (`../index.html` and its game data `../hud-data.js`) in an Android app that reads the MLBB draft screen and
fills enemy picks, your team's picks and bans automatically.

## How it works

- **Capture:** a foreground service mirrors the screen at half resolution through MediaProjection.
  Every 0.7 s it crops the calibrated slot strips. Each slot is shrunk to a 24×24 colour fingerprint
  and compared with learned templates using normalised cross-correlation.
- **Learning:** there is no built-in hero art. Filling a slot by hand in the floating HUD saves that
  slot's fingerprint for the hero. Pick portraits and ban icons are learned separately.
  Learned data can be backed up, restored, or seeded from hero icon images
  (main screen → **Learned**).
- **Draft marker (optional):** a calibrated spot that only the draft screen shows.
  - With a marker set, the app only reads and learns during a draft, so in-game HUD can't
    trigger false fills.
  - It clears the HUD itself when a new draft starts.
  - To remove the marker, long-press its tab in calibration.
- **Overlay:** the floating panel is a WebView running the same page in compact mode.
  - Native code pushes detections to the page with `hudSetDraft({enemy, ally, bans})`.
  - The page calls back through `AndroidHud.teach(group, slot, heroId)` and `AndroidHud.clearSlot(group, slot)`.

| File | Role |
| --- | --- |
| `HudService.kt` | Capture, scan loop, overlay panel, edge dock, calibration UI wiring |
| `PortraitMatcher.kt` | `Fingerprint` and the on-disk `TemplateStore` |
| `CalibrationView.kt` | Draggable region boxes with a live per-slot readout |
| `HudPrefs.kt` | Regions (enemy/ally picks, bans, draft marker), calibration and threshold storage |
| `LearnedData.kt` | Backup / restore zip and hero icon import (hero names come from `hud-data.js`) |
| `MainActivity.kt` | Launcher screen, permissions, Learned menu |

## Build

Run from WSL:

```bash
cd android
./gradlew assembleRelease          # → app/build/outputs/apk/release/app-release.apk
./gradlew testReleaseUnitTest      # JVM unit tests
```

- `gradle.properties` pins the build JVM to `/usr/lib/jvm/java-17-openjdk-amd64`, because Gradle 8.2
  can't run on Java 25. Change that line on other machines.
- `local.properties` (git-ignored) points at the Android SDK.

### Offline styles

The APK doesn't load the Tailwind CDN. At build time `index.html` and `hud-data.js` are copied into the assets, and
the CDN script is swapped for the pre-built `web/hud.css`.

After changing classes in `index.html`, regenerate the stylesheet with Windows Node:

```bash
node android/web/build-css.mjs
```

The build warns when `hud.css` is older than the page.

### Signing

The release APK is signed with your own key when `keystore.properties` exists; otherwise the debug
key is used. To create a key:

```bash
tools/make-release-key.sh
```

Both generated files are git-ignored. Back them up.

Switching keys means uninstalling the old APK, which deletes learned data. Back it up from the app
first, then restore it after installing.
