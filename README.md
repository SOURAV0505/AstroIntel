# AstroIntel — Android (v0.4)

Free, dharmic, multi-system **Vedic Jyotish desk** for Android.  
Implements the master blueprint in `readme.txt` with offline-first production architecture.

## What this build does

| Layer | Status |
|--------|--------|
| **Architecture** | Hilt DI · clean domain/data/ui · use cases · typed `AppError` · guest-first |
| **Storage** | **SQLCipher-encrypted** Room library · DataStore · favorites · no cloud backup of charts |
| **Ganita core** | **Swiss Ephemeris (Moshier)** + IANA/DST zones · SE Lahiri/KP · D1–D60 |
| **Parashari / KP / Jaimini / Nadi** | Full multi-system desk |
| **Decision engine** | Topics · ethical 4 sections · timing windows (Vim ∩ Chara) |
| **UI** | Cosmic **or Calm** mode · date/time pickers · rectification · EN/HI shell |
| **Analytics** | Opt-in; **never** logs birth PII |
| **Release** | `LEGAL.md` SE gate · privacy HTML asset · CI · signing template |

**Ephemeris:** Thomas Mack Swiss Ephemeris Java port (v2.01) in **Moshier** mode — offline, no `.se1` files required. Official SE Lahiri + Krishnamurti ayanamsa. Golden-chart unit tests gate J2000, India 1947, and the Delhi 1990 sample. Optional SWIEPH file path via `SwissEphemeris.configureEphePath()` when you later bundle `sepl`/`semo` data.

## Requirements

- Android Studio Ladybug+ (or equivalent)
- JDK 17+ (Android Studio JBR is fine)
- Android SDK 35, minSdk 26
- Emulator or device

## Open & run

1. Open this folder in **Android Studio** (`File → Open` → `AstroIntel`).
2. Let Gradle sync.
3. Run configuration **app** on an emulator/device.

### CLI build

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
.\gradlew.bat test
```

APK (when Desktop/OneDrive locks interfere, builds write under `%LOCALAPPDATA%\AstroIntelBuild\app\`):

`%LOCALAPPDATA%\AstroIntelBuild\app\outputs\apk\debug\app-debug.apk`

> **Note:** `app/build` is redirected off OneDrive to avoid Windows file locks.

## App flow

1. **Home** → Serious Reading or Learning  
2. **Birth data** → search city (auto lat/lon/tz), date/time, precision, chart style, topics  
3. **Results** tabs for full multi-system desk  

## Project layout

```
app/src/main/java/com/astrointel/jyotish/
  core/           # Result, AppError, logging
  analytics/      # privacy-first Analytics interface
  di/             # Hilt modules
  domain/
    model/ ganita/ parashari/ kp/ jaimini/ nadi/ decision/ geo/
    repository/   # interfaces
    usecase/      # ComputeReading, SaveChart, Share, …
  data/
    local/db/     # Room
    local/prefs/  # DataStore
    repository/   # implementations
    session/      # in-memory ChartSession
  ui/
    screens/ components/ theme/ navigation/
```

## Ethics (hard-coded)

- Sidereal disclosure banner on readings  
- Precision checkbox gates minute-level claims  
- Output always: **Promise · Obstacles · Timing · Remedies**  
- Dharma note: *Jyotish shows tendencies. Right action, faith, and effort can greatly improve outcomes.*

## Still later (see `readme.txt` LEFT WORK)

- Bundle SE `.se1` files for SWIEPH (sub-arcsecond vs Moshier)  
- Persist recent charts, share reading  
- Birth-time rectification, Hindi i18n, richer learning articles  
- Optional FastAPI + web client  

## License

AstroIntel is free software under the **GNU Affero General Public License v3.0**.  
See [`LICENSE`](LICENSE) and third-party credits in [`NOTICE`](NOTICE).

The Swiss Ephemeris is © Astrodienst AG. The Java port is by Thomas Mack.  
Distributing this app (including Play Store builds) is allowed under AGPL because the corresponding source is offered with the program. Review [astro.com/swisseph](https://www.astro.com/swisseph/) and `LEGAL.md`.
