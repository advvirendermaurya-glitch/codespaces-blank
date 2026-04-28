# Auto Dialer Android App

An Android application that automatically dials phone numbers from a text file and plays an MP3 message when the call connects.

## Features

- **Automated Dialing**: Reads phone numbers from a text file and dials them sequentially
- **Message Playback**: Plays an MP3 recording when a call is connected
- **Auto Disconnect**: Automatically ends the call after the message finishes playing
- **Batch Processing**: Processes all phone numbers in the file automatically
- **Visual Feedback**: Shows current dialing status and progress

## Requirements

- Android 6.0 (API level 24) or higher
- Phone numbers in a text file (one per line)
- MP3 message file to play

## Setup Instructions

### 1. Prepare Your Files

**Phone Numbers File** (`phone_numbers.txt`):
```
+1-234-567-8900
+1-234-567-8901
+1 (234) 567-8902
1234567890
```

Supported formats:
- `1234567890`
- `+1-234-567-8900`
- `+1 (234) 567-8900`
- Any combination with +, -, (, ), and spaces

**Message File** (`message.mp3`):
- A standard MP3 file with your pre-recorded message
- Must be in MP3 format

### 2. Place Files on Device

```bash
# Using ADB
adb push phone_numbers.txt /sdcard/Documents/
adb push message.mp3 /sdcard/Documents/
```

Or manually:
1. Open your device's file manager
2. Navigate to Documents folder
3. Upload the files

### 3. Build and Run

```bash
# Build the APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

Or in Android Studio:
1. Open the project
2. Click "Run" (Shift + F10)

### 4. Run the App

1. Open the Auto Dialer app
2. Set the phone numbers file path: `/storage/emulated/0/Documents/phone_numbers.txt`
3. Set the message file path: `/storage/emulated/0/Documents/message.mp3`
4. Click "Start Dialing"

## Permissions Required

The app requires the following permissions:
- `CALL_PHONE`: To make phone calls
- `READ_EXTERNAL_STORAGE`: To read phone numbers and message files
- `READ_PHONE_STATE`: To detect call state changes
- `INTERNET`: General network access
- `MODIFY_AUDIO_SETTINGS`: To control audio output
- `RECORD_AUDIO`: For audio processing

These permissions are requested at runtime (Android 6.0+).

## How It Works

1. **Load File**: Reads phone numbers from the specified text file
2. **Validate**: Filters and validates phone number formats
3. **Dial**: Initiates a call to the first number
4. **Monitor**: Listens for call state changes
5. **Play Message**: When call is connected (OFFHOOK state), plays the MP3 file
6. **Disconnect**: After message completes, ends the call
7. **Next**: Waits 2 seconds and moves to the next number
8. **Repeat**: Continues until all numbers are dialed

## Troubleshooting

### App crashes when starting
- Ensure both file paths are correct and files exist
- Check that permissions have been granted

### Files not found
- Verify files are in the correct location
- Use ADB to check: `adb shell ls /storage/emulated/0/Documents/`

### No sound during playback
- Check device volume is not muted
- Verify MP3 file is valid and not corrupted
- Ensure audio file is in proper MP3 format

### Calls not connecting
- Verify phone has network/SIM card
- Check that the phone number format is correct
- Some devices may require specific permission handling

## Architecture

### Components

- **MainActivity**: UI for file path input and start/stop controls
- **DialerService**: Background service handling call logic and message playback
- **PhoneStateListener**: Monitors phone call states

### Key Classes

- `MainActivity.kt`: Entry point and UI management
- `DialerService.kt`: Core dialing and message playback logic

## Customization

### Change file locations
Modify the default paths in MainActivity:
```kotlin
filePathEditText.setText("your/path/to/numbers.txt")
messageFileEditText.setText("your/path/to/message.mp3")
```

### Adjust timing
In DialerService, modify the delay between calls:
```kotlin
Thread.sleep(2000) // Currently 2 seconds
```

## Note

This app should only be used for legitimate purposes such as:
- Personal notifications
- Business announcements
- Emergency alerts
- Customer service

Do not use for spam, harassment, or any illegal activities.

## License

This project is provided as-is for educational and authorized use only.

## Support

For issues or questions, please review the troubleshooting section above.
