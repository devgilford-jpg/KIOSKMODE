# HelloBrother Universal Kiosk Demo

A GitHub-buildable Android project for an explicitly authorized, dedicated Android device. It shows a welcome and setup explanation, verifies Device Owner status, and automatically starts Android Lock Task Mode only after official Device Owner enrollment.

## What is included
- Cybersecurity welcome screen and generated cyber-themed artwork.
- Automatic Device Owner status check.
- Automatic kiosk activation after successful verification.
- Android Lock Task Mode with status/navigation UI restrictions supported by the device.
- Administrator PIN exit.
- Boot receiver and HOME-role preference to help restore the kiosk after restart.
- Android 6.0+ baseline (API 23); manufacturer and OS policy differences still apply.

## Important Android limitation
Device Owner is **not** an ordinary runtime permission and cannot be granted by an APK permission popup. Android requires managed-device provisioning, normally on a factory-reset dedicated phone. The app does not attempt to bypass that requirement. If the app is not Device Owner, it displays the official setup instructions instead of claiming that kiosk mode is active.

A normal APK cannot guarantee identical lockdown on every phone, prevent the owner from factory-resetting/recovering their own device, or prevent firmware flashing. Emergency recovery must remain available to the device owner.

## Before installation
1. Use a spare phone you own or are authorized to manage.
2. Back up its data. Device Owner provisioning normally requires factory reset and can affect device setup.
3. Change the sample administrator PIN `2468` in `app/src/main/res/values/strings.xml` before building. Do not distribute the sample PIN.

## Build the APK with GitHub Actions
1. Create a GitHub repository.
2. Upload the contents of this project folder (including `.github` and `app`).
3. Open **Actions** and run **Build HelloBrother APK** (or push to `main`).
4. Download the `HelloBrother-APK` artifact. It contains `HelloBrother.apk`.

## Enroll a dedicated test phone
The following is for a phone you own or are authorized to manage. It normally needs to be factory-reset first. Complete only the setup needed to enable Developer options and USB debugging, without adding personal accounts. Install Android Platform Tools on a computer, connect the phone, accept the USB debugging prompt, then run:

```bash
adb devices
adb install -r HelloBrother.apk
adb shell dpm set-device-owner com.hellobrother.demo/.KioskDeviceAdminReceiver
```

Open HelloBrother. It verifies Device Owner and activates kiosk mode automatically. The app is also configured as a HOME handler for managed-device kiosk use. Some manufacturers require their own QR/zero-touch/enterprise provisioning route instead of ADB.

## Exit
Tap **ADMINISTRATOR UNLOCK** and enter the PIN configured in `strings.xml`. The app removes its kiosk HOME preference and clears its lock-task allowlist before exiting. Keep the PIN and recovery process secure.

## Compatibility notes
- `minSdk 23` targets Android 6.0 and newer.
- Device Owner provisioning and Lock Task behavior vary by Android release and manufacturer.
- Android may restrict background activity launches after boot. The HOME preference helps the enrolled app resume as the dedicated launcher, but test on each target device before deployment.
- Immersive fullscreen alone is not kiosk mode. Full restrictions require successful Device Owner enrollment.
- This is a demo app. It does not access personal files, wipe data, or collect user activity.
