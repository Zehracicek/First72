# First72

Android (Kotlin + Jetpack Compose) preparedness companion for the **first 72 hours** after an emergency. Calm offline guides and checklists, a local family plan, SOS helpers, and a **real** hybrid AI assistant (Firebase AI Logic) — never fake model replies.

Package: `com.first72` · Min SDK 26 · Target / compile SDK 37

## Screens

English UI on a Pixel emulator, filled with the fictional sample household: Zehra Çiçek, four family members, 12 of 16 checklist items, and 11 of 18 kit items. This device has no Gemini Nano 4 model, so the assistant shows the real fallback: on-device unavailable, cloud when the network is up.

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home.png" width="180" alt="Home"><br><b>Home</b></td>
    <td align="center"><img src="docs/screenshots/guides.png" width="180" alt="Emergency guides"><br><b>Guides</b></td>
    <td align="center"><img src="docs/screenshots/guide-earthquake.png" width="180" alt="Earthquake guide"><br><b>Earthquake</b></td>
    <td align="center"><img src="docs/screenshots/checklist.png" width="180" alt="Preparedness checklist"><br><b>Checklist</b></td>
    <td align="center"><img src="docs/screenshots/emergency-kit.png" width="180" alt="Emergency kit"><br><b>Kit</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/first-72-hours.png" width="180" alt="First 72 hours"><br><b>First 72 hours</b></td>
    <td align="center"><img src="docs/screenshots/family-plan.png" width="180" alt="Family plan"><br><b>Family plan</b></td>
    <td align="center"><img src="docs/screenshots/sos.png" width="180" alt="Emergency SOS"><br><b>SOS</b></td>
    <td align="center"><img src="docs/screenshots/assistant.png" width="180" alt="Hybrid AI assistant"><br><b>AI assistant</b></td>
    <td align="center"><img src="docs/screenshots/settings.png" width="180" alt="Settings"><br><b>Settings</b></td>
  </tr>
</table>

## Features

- **Home** — preparedness progress, hazard shortcuts, SOS entry
- **Emergency Guides** — offline Before / During / After steps (earthquake, flood, fire, power outage, first 72 hours)
- **Preparedness Checklist** and **Emergency Kit** — checkable lists stored on-device (DataStore)
- **First 72 Hours** — water, food, shelter, health, communication priorities
- **Family Plan** — meeting point and contacts stored only on this device
- **Offline Center** — status of bundled offline content
- **SOS Safety** — safety index from checklist/kit, optional on-device location, hold-to-open dialer (`tel:`), check-in (local)
- **AI Assistant** — hybrid on-device / cloud inference with honest `Mode used` badge
- **Settings** — profile, theme, language, offline tools, developer diagnostics
- **Languages (i18n)** — English (default/fallback), Turkish, Spanish, French, German, Arabic (**RTL**). Instant Settings picker (`FlowRow` chips + activity recreate); DataStore + `LocaleManager` SharedPreferences bootstrap; device locale on first install when supported (`en` / `tr` / `es` / `fr` / `de` / `ar`)

## Hybrid AI (#BuildHybridAI)

Implemented with the **official** Firebase AI Logic hybrid Android APIs (not a dual custom client):

| Piece | What the app uses |
| --- | --- |
| SDKs | Firebase BoM `35.2.0` → `firebase-ai` (18.2.0), `firebase-ai-ondevice:16.0.0-beta08` |
| Mode | `OnDeviceConfig` with `InferenceMode.PREFER_ON_DEVICE` (also Prefer cloud / On-device only / Cloud only in UI) |
| On-device model option | `OnDeviceModelOption.PREVIEW` |
| Cloud model | Explicit `gemini-4-hydrogen` (shared with cloud smoke helper) |
| Source badge | `GenerateContentResponse.inferenceSource` → UI **Mode used: On-device** or **Cloud** |
| Fallback | With prefer-on-device, the SDK falls back to cloud when on-device is unavailable |
| Readiness | `OnDeviceExtension.checkStatus` / `download` / `warmUp` — honest labels; chat is **not** gated |
| Reply language | System instruction appends “Always reply in …” from the selected Settings language (on-device and cloud) |

**Honesty:** Gemini Nano 4 / true on-device turns are **not** claimed as verified. Emulators usually report on-device **unavailable** and correctly use **cloud**. Physical-device + AICore Developer Preview enrollment is still required to demonstrate `Mode used: On-device`.

## App Check and security

| Build | Behavior |
| --- | --- |
| **Debug** | `DebugAppCheckProviderFactory` in `app/src/debug/.../FirebaseInitialization.kt`. Dependency: `firebase-appcheck-debug` (`debugImplementation` only). |
| **Release** | Firebase is initialized **without** an App Check provider today. **Play Integrity is not integrated** (`firebase-appcheck-playintegrity` is not a dependency). |

- **No App Check debug tokens, API keys, or secrets are hardcoded** in Kotlin/XML source.
- **Never commit App Check debug tokens** (Logcat values, pasted tokens, screenshots of tokens, or token lists). Register them only in Firebase Console → App Check → Manage debug tokens.
- `app/google-services.json` is the Firebase Android **client** config (project id, app id, restricted client API key). It is required to build against this Firebase project. It is **not** an App Check debug token. Teams often commit it for Android apps; if your org treats client configs as private, keep it out of public forks and share via a private channel instead — but still **never** confuse it with App Check tokens.

## Requirements

- Android Studio (current stable) with Android SDK matching the project
- JDK 11+ for Gradle
- A Firebase project with **AI Logic** enabled and App Check configured for the Android app
- For cloud AI on debug builds: a registered App Check **debug token**
- For on-device AI: a supported physical device and AICore preview enrollment when using `PREVIEW`

## Setup

1. Open this project folder in Android Studio (or clone once a git remote exists).
2. Ensure `app/google-services.json` is present for package `com.first72` (already in this tree for the project Firebase app). Sync Gradle.
3. Build and install the **debug** variant (`gradlew.bat :app:installDebug` on Windows).
4. **App Check debug token (Console only — never commit):**
   1. Run the **debug** app on an emulator or device.
   2. In Logcat, filter `DebugAppCheckProvider`.
   3. Copy the debug token from that log line (keep it private).
   4. Firebase Console → project linked in `google-services.json` → **App Check** → Android app for `com.first72` → **Manage debug tokens** → add the token.
5. Retry AI Assistant or Settings → Developer → cloud test after the token is registered.
6. Optional: enroll a physical device for AICore / on-device **PREVIEW** if you want to attempt true on-device inference.

## Building and running

```bash
./gradlew :app:assembleDebug
# Windows
gradlew.bat :app:installDebug
```

Open **First72** on the emulator or device. Use Settings → Language to switch locales (activity recreates).

## Demo notes

A fresh install with empty on-device stores receives one fictional sample household so the screens are not blank: display name **Zehra Çiçek**, a Kadıköy family plan, 12 of 16 checklist items, and 11 of 18 kit items. Phone fields are short placeholders (`1111`, `2222`, `4444`, `5555`), not real numbers. The plan notes say it is not a real family. If any local name, plan, checklist, or kit data already exists, nothing is overwritten.

Suggested honest demo flow:

1. Offline Guides / Checklist / Kit (no network)
2. SOS Safety (confirm dialer; location optional and local)
3. AI with **Auto on-device** on an unsupported phone or emulator → expect **Mode used: Cloud**. The request still asks AICore for `OnDeviceModelOption.PREVIEW` (Gemini Nano 4 Full). The SDK falls back because this device has no model.
4. Settings on-device readiness copy (do not call UNAVAILABLE a Nano 4 success). On a supported, enrolled device the same build shows **Mode used: On-device** plus the AICore model id (expected `nano-v4-full`).
5. Family Plan / Offline Center
6. Language switch (e.g. Turkish or Arabic RTL)

Starter AI questions are built into the assistant (earthquake, flood, first 72 hours, emergency kit).

## Known gaps

- **Nano 4 playback** cannot be filmed here: no enrolled Gemini Nano 4 device is available. The binary still requests the `PREVIEW` category and records `getModelName()` only when `inferenceSource` is on-device. Cloud answers on this hardware are the real fallback, not a stand-in for Nano 4.
- **Release App Check / Play Integrity** not wired — do not claim production App Check for release builds
- Public source: https://github.com/Zehracicek/First72

## License

Licensed under the **Apache License, Version 2.0**. See [`LICENSE`](LICENSE).

Copyright **2026 Zehra Çiçek**.
