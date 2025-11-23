# UTC Clock App for Android

A simple Android app that displays UTC time in your status bar via a persistent notification.

## Features

- Shows current UTC time in HH:MM:SS format
- Persistent notification in status bar
- Simple toggle on/off interface
- No root required
- Works on Android 7.0+ (API 24+)

## How to Build

1. Install Android Studio
2. Open this project in Android Studio
3. Connect your Redmi Note 14 via USB (enable USB debugging)
4. Build and run the app

## How to Use

1. Install the app on your phone
2. Grant notification permissions when prompted
3. Open the app
4. Tap "Start UTC Clock" to show UTC time in status bar
5. Tap "Stop UTC Clock" to remove it

## Permissions Required

- **Foreground Service**: Required to keep the UTC clock running in background
- **Notifications**: Required to display UTC time in status bar (Android 13+)

## Notes

- The app displays UTC time as a persistent notification, not as a replacement for the system clock
- This approach works without root access
- Battery optimization may affect the service - consider adding the app to battery optimization whitelist in settings
- The notification will show "UTC: HH:MM:SS" format

## Limitations

- Cannot replace the system clock in status bar (requires root/system modifications)
- Shows as notification rather than integrated system clock
- May be affected by aggressive battery optimization settings

## Project Structure

```
UTCClock/
├── app/
│   ├── src/main/
│   │   ├── java/com/utcclock/
│   │   │   └── MainActivity.kt
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── README.md
```