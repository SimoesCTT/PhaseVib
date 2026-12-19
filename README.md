# PhaseVib — Phase: Is it in sync?


<!-- payhip-funnel -->
> **▶ Get PhaseVib ready to use:** [Buy on Payhip — instant download](https://payhip.com/b/LoKg2?utm_source=github&utm_medium=readme&utm_campaign=PhaseVib) · Support: amexsimoes@gmail.com
> Prefer building from source? This repo has you covered — see the install/build docs below.
<!-- /payhip-funnel -->

**A phone vibration and bearing-health check, first. A phase-analysis
instrument, second.**

Put the phone firmly on a machine housing, tap Start, and PhaseVib turns the
accelerometer stream into a plain 0–100 health score with a green / yellow /
red band — plus the underlying phase metrics (Kuramoto order parameter r and
mean pairwise phase coherence) for people who want the numbers behind it.

Part of the **Phase** family: PhaseVib (vibration), PhaseScope (EEG file
analysis) and PhaseFlow (live EEG biofeedback). One question across all
three: *is it in sync?*

## How to use

1. Place the phone flat and firm on the machine housing — never on rotating
   parts, and keep clear of belts, blades and hot surfaces.
2. Tap **Start** and wait a few seconds for the buffer to fill.
3. Read the score: **green = smooth, yellow = check/monitor,
   red = rough, inspect.**
4. The score is most useful as a comparison: same machine, same spot, same
   orientation, over time — or against a known-good machine.

## What the score means (and does not)

The score combines vibration amplitude (RMS of the detrended accelerometer
magnitude) and crest factor (peak/RMS, which penalises spiky, impact-like
vibration). Phase coherence is shown as a descriptor — periodic vs
irregular — not folded into the score.

It is a relative phone reading, **not a certified machinery diagnosis and
not an ISO severity rating**. Phone sensors, cases, mounting and placement
all change the result. Do not use it as the sole basis for safety decisions;
if a machine sounds or feels wrong, inspect it properly.

## Features

- Green/yellow/red vibration health score (0–100) with RMS and crest factor
- Live Kuramoto order parameter r and mean pairwise phase coherence
  (gyro X/Y/Z, Hilbert-transform instantaneous phase)
- Live gyro plot; FFT-vs-phase pipeline CPU-time comparison
- Sensor sampling requested at a 5 ms period (200 Hz); Android and the
  device may deliver less, so the app shows the measured gyro rate
- Rolling 512-sample buffer, analysis every 128 gyro samples
- CSV export of the buffered gyro/accelerometer samples (sample index,
  not per-sample timestamps — the app does not store sensor timestamps)
- **No permissions at all** — no INTERNET, no location, no account, no ads.
  Everything is computed on the phone.

## Install

- **APK from Releases:** download the APK attached to a release on the
  [Releases page](../../releases) and open it on your Android device
  (allow installation from your browser/file manager when prompted).
  CI-built APKs are unsigned (release build) or debug-signed (fallback) —
  no signing key is stored in CI.
- **Build from source:** JDK 17+ and Android SDK 34, then
  `./gradlew assembleDebug`; APK lands at
  `app/build/outputs/apk/debug/app-debug.apk`. Unit tests:
  `./gradlew testDebugUnitTest`.

## Licence

GPL-3.0-or-later. See [LICENSE](LICENSE).
