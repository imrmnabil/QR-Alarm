# QR Alarm

An alarm clock that won't stop ringing until you get up and **scan a QR code or barcode** — put
the code somewhere across the room (bathroom, kitchen, wherever) and you can't dismiss the alarm
from bed.

Built with Jetpack Compose and Material 3. Fully offline — **no internet permission, no ads, no
trackers, no accounts.**

<!-- Add the F-Droid badge here once the app is accepted:
[![Get it on F-Droid](https://fdroid.gitlab.io/artwork/badge/get-it-on.png)](https://f-droid.org/packages/com.bil.qralarm/)
-->

## Screenshots

<!-- Screenshots live in fastlane/metadata/android/en-US/images/phoneScreenshots/ -->
<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="200" alt="Alarm list">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="200" alt="Edit alarm">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" alt="Ringing screen">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="200" alt="Scan to stop">
</p>

## Features

- **Scan to stop** — dismiss an alarm only by scanning a saved QR code or barcode.
- Save multiple scan codes; pin an alarm to one specific code or accept any saved code.
- Standard alarm features: multiple alarms, per-day repeat, labels, snooze.
- In-app sound picker with a **Default** option that follows your global alarm tone, plus a
  custom per-alarm tone, gradual volume, adjustable snooze length, and per-alarm vibration.
- Full-screen alarm that shows over the lock screen and turns the screen on.
- Survives reboot — enabled alarms are automatically rescheduled.

## Privacy

QR Alarm requests **no internet permission** — it cannot send your data anywhere. The camera is
used only for on-device barcode decoding (via [ZXing](https://github.com/zxing/zxing)); nothing
leaves your phone.

## Building

```sh
git clone <your-repo-url>
cd QRAlarm
./gradlew :app:assembleDebug        # or assembleRelease
```

Requirements: JDK 17+, Android SDK (compileSdk 37, minSdk 33).

## Tech stack

Kotlin · Jetpack Compose · Material 3 · Hilt · Room · DataStore · CameraX · ZXing

## License

[GNU General Public License v3.0](LICENSE) © QR Alarm contributors.
