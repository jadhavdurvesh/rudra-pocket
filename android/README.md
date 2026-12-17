# RUDRA Pocket for Android

The phone app for RUDRA DRISHTI: scan the QR code on the laptop, watch the robot (camera, fire belief, battery, water, thoughts), press E-STOP and, if you switch it on at the laptop, drive with game-style sticks. Or open the ESP32 camera straight from the robot's own WiFi. The laptop decides what the phone may do: look and stop always, drive only when you allow it and Rudra is in Manual. It can never arm the robot.

## Get the APK (no Android Studio needed)
1. Put this folder at the root of a GitHub repository (the `.github/workflows/build.yml` file must end up at the repository root).
2. Push. On GitHub open **Actions > Build RUDRA Pocket APK**, wait about 4 minutes, and download the **RUDRA-Pocket-apk** artifact (unzip it to get `app-debug.apk`).
3. Copy the APK to the phone, open it, allow "install unknown apps" for your file manager or browser when Android asks.

## Or build it yourself
Open this folder in Android Studio and press Run, or run `gradle assembleDebug` with JDK 17 and the Android SDK installed.

## Changing the screen
The whole interface is `app/src/main/assets/index.html`, a copy of `web/pocket/index.html` from RUDRA DRISHTI. Edit the original and run `python sync-assets.py`.

Not tested on a real phone yet: this project was written and checked without an Android build environment.
