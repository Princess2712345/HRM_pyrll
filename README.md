# HRM Payroll (Android)

Human Resource Management app with **Admin** and **Employee** portals — attendance, leave, late deductions, overtime, and payroll.

## Requirements

- [Android Studio](https://developer.android.com/studio) (latest stable recommended)
- **JDK 11** or newer (Android Studio usually includes this)
- Android SDK **API 36** (Android Studio will prompt to install if missing)
- An Android device or emulator (minimum API 23)

## Get the project on your laptop

### Option 1: Clone with Git (recommended)

```bash
git clone https://github.com/Princess2712345/HRM_pyrll.git
```

### Option 2: Download ZIP

1. Open https://github.com/Princess2712345/HRM_pyrll
2. Click **Code** → **Download ZIP**
3. Extract the ZIP to a folder (for example `AndroidStudioProjects/HRM_pyrll`)

## Open and run in Android Studio

1. Open **Android Studio**
2. Choose **Open** and select the `HRM_pyrll` folder
3. Wait for **Gradle Sync** to finish (first time may take several minutes)
4. If asked, install the Android SDK / build tools shown in the prompt
5. Connect a phone with USB debugging enabled, or start an **Android Emulator**
6. Click the green **Run** button (or press `Shift + F10`)

Android Studio will create `local.properties` automatically with your SDK path. You do not need to copy that file from another computer.

## Default admin accounts

Use **Admin** on the login screen:

| Email | Password |
|-------|----------|
| `admin@hrm.com` | `admin123` |
| `shahidulislam231@gmail.com` | `admin123` |

## Employee accounts

Employees are **not** pre-loaded. Each person must:

1. Open the app
2. Tap **Sign Up**
3. Choose **Employee**, enter name, email, and password
4. Log in with **Employee** selected

New employees start with a default monthly salary of **₱20,000**.

## Main features

- **Admin:** dashboard, employee list, attendance, leave/late approvals, run payroll, reports, settings
- **Employee:** time in/out, payslip, profile, home summary
- **Payroll:** late deductions (after 8:00 AM), overtime (after 5:00 PM), leave handling
- **Settings → Reset All Data:** clears test data for a fresh start

## Project structure

```
HRM_pyrll/
├── app/src/main/java/     # Java source code
├── app/src/main/res/      # layouts, drawables, strings
├── gradle/wrapper/        # Gradle wrapper (included for easy setup)
├── gradlew / gradlew.bat  # Build scripts (Windows / Mac / Linux)
├── build.gradle.kts
└── settings.gradle.kts
```

## Build from command line (optional)

**Windows:**

```bat
gradlew.bat assembleDebug
```

**Mac / Linux:**

```bash
./gradlew assembleDebug
```

The debug APK is generated at:

`app/build/outputs/apk/debug/app-debug.apk`

## Files not in GitHub (on purpose)

These are machine-specific or generated and are **not** uploaded:

- `local.properties` — your Android SDK path
- `.gradle/` — Gradle cache
- `build/` and `app/build/` — compiled output
- `.idea/workspace.xml` — personal IDE workspace state

This is normal for Android projects. After opening the project, Android Studio recreates what it needs.

## Troubleshooting

- **Gradle sync failed:** Check internet connection, then use **File → Sync Project with Gradle Files**
- **SDK not found:** **Tools → SDK Manager** → install Android SDK Platform 36 and Build-Tools
- **App installs but crashes:** Use an emulator or device with API 23 or higher

## License

Educational / project use. Update this section if you add a license later.
