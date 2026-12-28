# DataLab — Lab 7: Data Acquisition on Android

**Course:** Native Mobile Programming (CSM3123) · **Student:** ATHIRAH SYAZIYAH BINTI ‘AZMAN (S74785), Group K1
**Package:** `com.example.datalab` · **Language:** Kotlin · **minSdk:** 24 · **ViewBinding:** enabled

This folder contains the complete DataLab Android project for Labs 7.1–7.4, the completed lab report, and the evidence collected from the Android Studio emulator (`Pixel_9_API_35`, API 35).

## What is implemented

| Lab | Where | What was done |
| --- | --- | --- |
| 7.1 | `MainActivity` | Lists all sensors from `SensorManager.getSensorList(TYPE_ALL)` with count, type, range, resolution and power. |
| 7.2 | `LightActivity` | Five-step sensor lifecycle, `decideDark()` rewritten with two thresholds (dark < 40 lx, light > 60 lx, unchanged in between) using `when` and `isDark`. |
| 7.3 | `SensorMath`, `LevelActivity`, `SensorMathTest` | `pitchDeg()`, `rollDeg()`, `headingDeg()` formulas, register/unregister in `onResume()`/`onPause()`, bubble translation and needle rotation, and the exponential low-pass filter with **α = 0.8**. |
| 7.4 | `LoggerActivity` | Adds `lat`/`lon`/`acc_m` readings on each location fix, registers the accelerometer at `SENSOR_DELAY_NORMAL`, stops both sensor and location updates in `stopLogging()` (called from `onPause()`), and records the acceleration magnitude at most once per second. Optional **Export CSV** challenge included (`btnExport`, Storage Access Framework). |

Optional Lab 7.2 (grey background) and Lab 7.3 (heading wrap-around filter) challenges are answered and analysed in the report; they are deliberately not applied to the final app, which follows the required lab behaviour.

## Build and test

Requirements: JDK 21, Android SDK (compileSdk 37), connected device or emulator for installation.

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --console=plain
```

- `app/build/outputs/apk/debug/app-debug.apk` — debug APK
- `app/build/test-results/testDebugUnitTest/TEST-com.example.datalab.SensorMathTest.xml` — 4 tests, 0 failures, 0 errors

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.example.datalab/.MainActivity
```

## Project layout

```
app/src/main/java/com/example/datalab/   MainActivity, LightActivity, LevelActivity, LoggerActivity, SensorMath, Reading, Insets
app/src/main/res/layout/                 activity_main, activity_light, activity_level, activity_logger
app/src/main/res/drawable/               level_ring, bubble, needle
app/src/test/java/com/example/datalab/   SensorMathTest (4 unit tests)
data/lab74_datalog.csv                   CSV exported from LoggerActivity after Test A (55 readings)
screenshots/                             31 evidence screenshots from the emulator
screenshots/report/                      cropped copies used inside the report
Lab 7 - S74785.docx / .pdf               completed lab report (24 pages)
```

## Emulator test notes

- Sensor values were supplied with the emulator's virtual sensors and virtual GPS (gRPC): light 10 / 300 / 10 000 lx and the hysteresis sequence; accelerometer vectors for tilt; a rotating magnetic vector for the compass; a fixed GPS position at 37.4220, −122.0840 for the precise-location test and 39.24324, −123.1419 with 2 km accuracy for the approximate test; α = 0.5 and α = 0.95 were tested on temporary builds before restoring α = 0.8.
- No physical phone was available, so the report labels all values as emulator results and distinguishes them from what a real handset would show (sensor noise, calibration error, varying location).
- Coordinates in the report are emulator test coordinates, not a real home location.

## Deliverables

- `Lab 7 - S74785.pdf` — final report
- `Lab 7 - S74785.docx` — editable report source
- `data/lab74_datalog.csv` — exported logger data used for Table 7.4b
- `screenshots/` — evidence screenshots referenced in the report
