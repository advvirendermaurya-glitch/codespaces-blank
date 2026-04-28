# Auto Dialer - Quick Start Guide

## Project Overview

This is a complete Android application that:
- ✅ Reads phone numbers from a text file
- ✅ Automatically dials each number in sequence
- ✅ Detects when a call connects
- ✅ Plays an MP3 recording message
- ✅ Hangs up after message finishes
- ✅ Moves to next number automatically

## What's Included

```
project/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/autodialer/
│   │   │   ├── MainActivity.kt          (Main UI)
│   │   │   └── DialerService.kt         (Core logic)
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml    (UI layout)
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   └── themes.xml
│   │   │   ├── xml/
│   │   │   │   ├── data_extraction_rules.xml
│   │   │   │   └── backup_rules.xml
│   │   │   └── AndroidManifest.xml      (Permissions & config)
│   ├── build.gradle                      (App dependencies)
│   └── proguard-rules.pro
├── build.gradle                          (Root config)
├── settings.gradle
├── README.md                             (Full documentation)
└── phone_numbers_example.txt             (Sample file)
```

## Prerequisites

- **Android Studio** (latest version recommended)
- **Android SDK** 34 or higher
- **Java 11+**
- A physical device with API 24+ OR Android emulator

## Getting Started

### Step 1: Open in Android Studio
```bash
# Navigate to project
cd /workspaces/codespaces-blank

# Open in Android Studio (or open the folder through Android Studio GUI)
```

### Step 2: Sync Gradle
- Android Studio will prompt to sync automatically
- Or: File → Sync Now
- Wait for Gradle to finish indexing

### Step 3: Create Sample Files

**Create phone_numbers.txt:**
```
+1-234-567-8900
+1-234-567-8901
+1-345-678-9012
```

**Create message.mp3:**
- Record or generate an MP3 file with your message
- Keep it under 1 minute for testing

### Step 4: Transfer Files to Device

Using ADB:
```bash
# Enable USB debugging on device, connect it, then:
adb devices                                    # Verify device is connected
adb push phone_numbers.txt /sdcard/Documents/
adb push message.mp3 /sdcard/Documents/
```

Or manually via file manager:
1. Open device file manager
2. Navigate to Documents folder
3. Copy/paste both files

### Step 5: Build and Run

In Android Studio:
1. Click the green **Run** button (or Shift+F10)
2. Select your device/emulator
3. Click OK

Or in terminal:
```bash
./gradlew installDebug
```

### Step 6: Use the App

1. **Open Auto Dialer app on device**
2. **Phone Numbers File**: `/storage/emulated/0/Documents/phone_numbers.txt`
3. **Message File**: `/storage/emulated/0/Documents/message.mp3`
4. **Click "Start Dialing"**
5. App will automatically call each number and play the message

## How It Works

```
┌─────────────────────────────────────────┐
│  Load phone_numbers.txt file            │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Parse and validate phone numbers       │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Make call to first number              │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Listen for call state change           │
│  (RINGING → OFFHOOK)                   │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  When call connects (OFFHOOK):          │
│  Start playing message.mp3              │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Message plays, then ends call          │
│  (OFFHOOK → IDLE)                       │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Move to next number, repeat cycle      │
│  After 2 second delay                   │
└──────────────────┬──────────────────────┘
                   │
             All numbers done
```

## Important Notes

### Permissions
The app will ask for these permissions when first run:
- ✅ Call Phone - to make calls
- ✅ Read External Storage - to read your files
- ✅ Read Phone State - to detect call status
- ✅ Post Notifications - for status updates

**Grant all permissions for proper operation.**

### Phone Number Formats
All these formats work:
- `1234567890`
- `+1234567890`
- `+1-234-567-8900`
- `+1 (234) 567-8900`

### Safety & Legal
- ✅ Use only with consent from recipients
- ✅ Do not use for spam or harassment
- ✅ Respect local telecom regulations

## Troubleshooting

| Problem | Solution |
|---------|----------|
| "File not found" | Verify file paths are correct, use `adb shell ls` to check |
| No sound during playback | Check device volume, verify MP3 is valid |
| Build error in Gradle | Run `./gradlew clean` then rebuild |
| APK won't install | Enable Developer Mode, USB Debugging on device |
| Calls not connecting | Verify phone has network/SIM, check number format |

## File Path Reference

Default locations:
```
Phone Numbers: /storage/emulated/0/Documents/phone_numbers.txt
Message MP3:   /storage/emulated/0/Documents/message.mp3
```

To verify paths on device:
```bash
adb shell ls /storage/emulated/0/Documents/
```

## Customization

### Change Delay Between Calls
In [DialerService.kt](app/src/main/java/com/example/autodialer/DialerService.kt), line ~110:
```kotlin
Thread.sleep(2000)  // Change 2000 to milliseconds desired
```

### Change UI Text
Edit [strings.xml](app/src/main/res/values/strings.xml)

### Change Theme Colors
Edit [themes.xml](app/src/main/res/values/themes.xml)

## Performance Tips

- Keep MP3 file under 10 MB
- Test with 5-10 numbers first
- Use emulator for initial testing
- Check battery level before large runs

## Testing Checklist

- [ ] Project builds without errors
- [ ] Can install on test device
- [ ] App starts and UI displays
- [ ] Can input file paths
- [ ] Can tap "Start Dialing"
- [ ] First number dials successfully
- [ ] Call connects to recipient
- [ ] MP3 message plays
- [ ] Call disconnects after message
- [ ] App moves to next number

## Next Steps

1. **Customize the UI** - Modify colors, fonts in themes.xml
2. **Add logging** - Implement detailed logging for debugging
3. **Add call recording** - Record calls for compliance
4. **Schedule campaigns** - Add time-based scheduling
5. **Add call history** - Track calls made and responses
6. **Add analytics** - Track success rates

## Getting Help

1. Check [README.md](README.md) for detailed documentation
2. Review error messages in Android Studio Logcat
3. Use `adb logcat` for device logs
4. Test with emulator first for simpler debugging

## Important Reminders

- 🔔 Grant all requested permissions
- 📁 Ensure files are in correct locations
- 🔊 Check device volume is not muted
- 📶 Verify network/SIM connectivity
- ⚖️ Use only for authorized purposes

---

**You're all set! Happy dialing!** 📞
