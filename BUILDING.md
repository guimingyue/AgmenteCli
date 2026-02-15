# Building and Running AgenteKMP

This document provides instructions on how to build and run the AgenteKMP multiplatform application.

## Prerequisites

### For Android Development:
- Android Studio (latest version recommended)
- Android SDK with API level 24 or higher
- Android NDK (if needed for native code compilation)

### For iOS Development:
- Xcode (latest version recommended)
- iOS Simulator or physical device
- CocoaPods (for iOS dependency management)

### For Both Platforms:
- Java Development Kit (JDK) 8 or higher
- Kotlin Multiplatform Mobile plugin for Android Studio

## Setting Up the Project

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd AgenteKMP
   ```

2. Open the project in Android Studio:
   - File → Open → Select the `AgenteKMP` directory
   - Wait for Gradle sync to complete

## Building the Android App

### Using Android Studio:
1. Open the project in Android Studio
2. Select the `androidApp` module in the Build Variants tab
3. Click Build → Make Project (or press Ctrl+F9 / Cmd+F9)
4. To run the app, click Run → Run 'androidApp' (or press Shift+F10 / Ctrl+R)

### Using Command Line:
1. Navigate to the project directory:
   ```bash
   cd AgenteKMP
   ```

2. Build the Android app:
   ```bash
   ./gradlew :androidApp:assembleDebug
   ```

3. The APK will be located at:
   ```
   androidApp/build/outputs/apk/debug/androidApp-debug.apk
   ```

## Building the iOS App

### Prerequisites:
1. Install CocoaPods:
   ```bash
   sudo gem install cocoapods
   ```

### Steps:
1. Navigate to the iosApp directory:
   ```bash
   cd iosApp
   ```

2. Install dependencies using CocoaPods:
   ```bash
   pod install
   ```

3. Open the workspace in Xcode (not the project file):
   ```bash
   open iosApp.xcworkspace
   ```

4. In Xcode:
   - Select your target device (simulator or physical device)
   - Click Product → Build (or press Cmd+B)
   - To run, click Product → Run (or press Cmd+R)

## Project Structure

```
AgenteKMP/
├── shared/                    # Shared Kotlin code
│   ├── src/
│   │   ├── commonMain/        # Common code for all platforms
│   │   ├── androidMain/       # Android-specific code
│   │   └── iosMain/           # iOS-specific code
│   └── build.gradle.kts       # Shared module configuration
├── androidApp/               # Android application
│   ├── src/
│   │   └── main/
│   │       ├── java/          # Java/Kotlin source files
│   │       └── res/           # Resources
│   └── build.gradle.kts       # Android app configuration
├── iosApp/                   # iOS application
│   ├── iosApp/               # iOS source files
│   ├── iosApp.xcodeproj/     # Xcode project (auto-generated)
│   └── iosApp.xcworkspace/   # Xcode workspace (auto-generated)
├── build.gradle.kts          # Root build configuration
├── settings.gradle.kts       # Module inclusion settings
├── gradle.properties         # Gradle properties
├── gradle/                   # Gradle wrapper directory
├── gradlew                   # Gradle wrapper script (Unix)
├── gradlew.bat               # Gradle wrapper script (Windows)
└── README.md                 # Project documentation
```

## Key Features

### Shared Components:
- **Data Models**: Shared data classes for messages, sessions, and agent profiles
- **Networking**: Shared networking layer supporting ACP and Codex protocols
- **Repository**: Shared repository pattern for data management
- **ViewModel**: Shared business logic using Kotlin Coroutines and Flows

### Android-Specific:
- **UI**: Jetpack Compose for modern UI development
- **Permissions**: Android-specific permission handling
- **Platform Integration**: Android-specific platform features

### iOS-Specific:
- **UI**: SwiftUI for native iOS UI
- **Platform Integration**: iOS-specific platform features
- **CocoaPods Integration**: For linking the shared Kotlin framework

## Troubleshooting

### Common Issues:

1. **Gradle sync fails**:
   - Ensure JDK is properly installed and JAVA_HOME is set
   - Check internet connection for dependency downloads
   - Try File → Invalidate Caches and Restart

2. **iOS build fails**:
   - Ensure CocoaPods is installed and dependencies are set up
   - Open the .xcworkspace file, not the .xcodeproj file
   - Check that the iOS deployment target matches the shared module

3. **Shared code not compiling**:
   - Ensure Kotlin Multiplatform Mobile plugin is installed
   - Check that the Kotlin version is compatible with the project

### Building the Shared Framework Manually:
If you need to build the shared framework separately:
```bash
# For Android
./gradlew :shared:compileDebugKotlinAndroid

# For iOS (simulator)
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64

# For iOS (device)
./gradlew :shared:linkDebugFrameworkIosArm64
```

## Running Tests

To run tests for all modules:
```bash
./gradlew test
```

To run Android tests specifically:
```bash
./gradlew :androidApp:testDebugUnitTest
```

## Deployment

### Android:
1. Generate a signed APK or AAB for production:
   ```bash
   ./gradlew :androidApp:assembleRelease
   ```

2. Sign the APK with your keystore

### iOS:
1. Configure code signing in Xcode
2. Archive the project (Product → Archive)
3. Distribute through TestFlight or App Store

## Architecture Overview

The application follows a clean architecture pattern:

- **Presentation Layer**: Platform-specific UI implementations
- **Domain Layer**: Shared business logic and use cases
- **Data Layer**: Shared data models and repository interfaces
- **External Layer**: Platform-specific implementations of external services

This architecture ensures maximum code sharing while allowing platform-specific optimizations where needed.
