# MindLock (Android 10 MVP)

MindLock is an offline Android focus timer with a selected-app interruption screen and a five-riddle early-exit flow.

## Target device
Samsung Galaxy S9+ / Android 10 (API 29). The project uses minSdk 23 and targetSdk 29 for the initial compatibility build.

## Build
Open this repository in Android Studio (JDK 17; Android SDK 35), sync Gradle, then Build > Build APK(s). A GitHub Actions workflow also builds a debug APK and uploads it as an artifact.

## Setup
1. Install the APK.
2. Open MindLock and enable its Accessibility service in Android Settings > Accessibility > Installed services.
3. Return to MindLock, select apps and start a focus session.
4. To end early, solve all five riddles.

## Limitations
This is a conventional app blocker, not kiosk/device-owner enforcement. A user can bypass it by disabling Accessibility, force-stopping or uninstalling the app. Android/OEM background restrictions can affect timer reliability. Never block emergency calling or essential system settings. Test on the target device before relying on it.

The Accessibility service observes window changes only to detect selected foreground apps. It does not retrieve window content.
