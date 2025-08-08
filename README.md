# Alarm App

A feature-rich Android alarm application that can wake you up with YouTube videos or radio streams.

## Features

- Set alarms with a time picker
- Choose between YouTube video or radio stream as alarm sound
- Foreground service ensures alarm works even when app is closed
- Overlay UI appears when alarm triggers
- Material Design interface

## Permissions Required

- `FOREGROUND_SERVICE` - For running alarm service in background
- `WAKE_LOCK` - To wake device when alarm triggers
- `INTERNET` - For YouTube and radio streaming
- `SYSTEM_ALERT_WINDOW` - For overlay UI when alarm rings
- `POST_NOTIFICATIONS` - For alarm notifications (Android 13+)

## Building the App

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24 or higher
- Gradle 7.0 or higher

### Build Steps

1. Open the project in Android Studio
2. Sync Gradle files
3. Build the project (Build > Make Project)
4. Run on device or emulator

### Command Line Build

```bash
# Navigate to project directory
cd "Alarm App"

# Build the project
./gradlew build

# Install on connected device
./gradlew installDebug
```

## Usage

1. Open the app
2. Set the desired alarm time using the time picker
3. Choose between "YouTube" or "Radio Stream"
4. Tap "Set Alarm"
5. The alarm will trigger at the specified time
6. When alarm rings, an overlay will appear with a stop button
7. Tap "Stop Alarm" to dismiss the alarm

## Technical Details

- **MainActivity**: Handles UI and alarm scheduling
- **AlarmReceiver**: Broadcast receiver for alarm triggers
- **AlarmService**: Foreground service for alarm playback
- **AlarmOverlayView**: Custom overlay UI for alarm interface

## Notes

- The app uses a sample YouTube video (Rick Roll) and French radio stream
- You can modify the URLs in `AlarmService.kt` and `AlarmOverlayView.kt` to use different content
- The app requires overlay permission to be manually granted in device settings
- For Android 13+, notification permission will be requested at runtime

## Troubleshooting

- If alarm doesn't trigger, check that overlay permission is granted
- Ensure device is not in battery optimization mode for this app
- For radio streaming issues, verify internet connection
- YouTube embedding may not work on all devices due to browser restrictions
