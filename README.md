# Power Chess • Android v1.0

Native Android, offline two-player chess variant. No advertisements, networking, external assets or runtime dependencies. Android 7.0 (API 24) or later. Portrait layout.

## Build on GitHub (no Android Studio required)

1. Create a new GitHub repository. Extract this source ZIP and upload **its contents** to the repository root, preserving folders. The root must contain `settings.gradle`, `build.gradle`, `app/`, `tests/` and `.github/workflows/build-apk.yml`. Do not upload only the ZIP or omit the hidden `.github` folder. GitHub's web upload may skip hidden files; manually create `.github/workflows/build-apk.yml` with the included YAML if necessary. Alternatively, use Git from the extracted directory:

   ```sh
   git init
   git add .
   git commit -m "Initial Power Chess project"
   git branch -M main
   git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPO.git
   git push -u origin main
   ```

2. Open repository → **Actions** → **Build Power Chess APK**. It runs on push; or use **Run workflow** after the workflow is on the default branch.
3. Wait for the run to finish. In the successful run, find **Artifacts → PowerChess-APK**. Download and extract this artifact ZIP, which should contain `PowerChess-debug.apk`. The source ZIP is not the installable APK.
4. The workflow tests the rules engine, compiles the application, checks that the actual APK is nonempty, verifies its ZIP structure and debug signature, then uploads that exact file. Missing files fail the workflow instead of producing a misleading successful run. Node 24-capable actions are used. The workflow installs Gradle 8.9 directly, so a Gradle wrapper is intentionally not included.

## Install with ADB (Windows / macOS / Linux)

Install official Android SDK Platform Tools: https://developer.android.com/tools/releases/platform-tools . Enable Developer options and USB debugging on the phone, connect USB, approve the debugging prompt, and open a terminal in the extracted platform-tools directory (or add it to PATH).

```sh
adb devices
adb install -r "PowerChess-debug.apk"
adb shell am start -n com.powerchess.game/.MainActivity
```

Give the full APK path if it is in another folder. In PowerShell, use `.\adb.exe` if adb is not on PATH. If installation reports `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, an earlier install was signed with a different debug key. Uninstall that earlier app first (this clears its data):

```sh
adb uninstall com.powerchess.game
adb install "PowerChess-debug.apk"
```

The app can also be installed by opening the extracted APK on Android and permitting the relevant file manager to install unknown apps. Debug APK is suitable for testing, not a signed Play Store release.

## Gameplay

- Local hot-seat two-player match, standard initial board, White starts.
- Rooks, bishops and queens: choose a direction, ARM POWERSHOT, then tap SHOOT NOW when the oscillating meter reaches your intended strength. Neither numeric strength, square count, predicted landing nor path is displayed. Only directional indication is shown. Travel limit is customizable to 16/20/24/32.
- Pawns, knights and kings use highlighted legal ordinary moves. Castling, en passant and promotion are included.
- Sliding animation interpolates continuously between square centers. Standard timing starts at 100–300 ms per square according to power, then slows toward 300 ms. A full unobstructed shot may take several seconds. Cinematic/Quick settings scale that timing.
- Unoccupied edges reflect the corresponding direction component(s); bishops keep their square color. Opponent non-king capture stops the shot. Friendly king cannot be pushed. No king capture.
- Hit & stop: stop at the previous square. Hit & push: if at least one movement step would remain after contact, push the friendly piece one square in the travel direction, occupy its old square, then stop. If the push would exit the board, rebound the slider one square if empty. An occupied push destination stops movement. No chain pushes. Low-momentum contact does not push or rebound. These rules apply after earlier wall reflections too.
- Check uses conventional attack lines, not ricochet threats. Legal king-safe moves remain possible for pinned pieces. A shot that would expose your king or make no legal change is rejected, retaining the turn; if already in check, an unsuccessful shot immediately loses. Intermediate animation frames are not board states. Checkmate/stalemate search evaluates all legal power outcomes. Pawns pushed to their promotion rank promote; pushed pawns count as moved, pushed rooks lose the corresponding castling right.
- Traditional draw conditions: stalemate, standard insufficient material, threefold/50-move claim, fivefold/75-move automatic draw, agreement. Resignation in match menu. A match can be resumed from Home during the same app session; only settings persist across process restarts.
- Settings: 4 contrast palettes, power limit, collision mode, 3 meter speeds, 3 animation speeds, optional board rotation, sound, haptic feedback. Rules and power limit are locked for an active match and apply on the next match.

## Local build (optional)

JDK 17, Gradle 8.9, Android SDK platform 35 and build tools 35.0.0 required. Set ANDROID_HOME or create `local.properties` with `sdk.dir=...`. Run `gradle :app:assembleDebug`. APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Validation / scope

`bash tests/run.sh` compiles the independent Java engine and runs deterministic assertions without Android. Tests cover standard pieces, pushes, insufficient momentum, rebounds, pins, failed check defence, en passant, castling, promotion, and randomized king-safe play. Full Android compilation and device/UI testing have not been run in the source-generation environment; GitHub Actions performs the actual APK build. No AI opponent, online matchmaking or saved match across process restarts is included in v1.
