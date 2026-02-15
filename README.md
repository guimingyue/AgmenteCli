# AgenteKMP - Multiplatform Coding Agent Client

AgenteKMP is a Kotlin Multiplatform Mobile (KMM) application that provides a cross-platform client for coding agents, supporting both ACP (Agent Client Protocol) and Codex app-server protocols. This project replicates the functionality of the original iOS Agente app while extending it to Android.

## Features

- Connect to ACP agents (Copilot CLI, Gemini CLI, Claude Code, Qwen, Mistral Vibe, etc.)
- Connect to Codex app-server endpoints
- Real-time chat interface with tool call visualization
- Session management (create, load, resume)
- Secure connections with optional Cloudflare Access
- Cross-platform compatibility (Android and iOS)
- Modern UI with Jetpack Compose (Android) and SwiftUI (iOS)

## Project Structure

- `shared/` - Contains shared Kotlin code (business logic, data models, networking)
- `androidApp/` - Android-specific UI implementation using Jetpack Compose
- `iosApp/` - iOS-specific UI implementation using SwiftUI

## Prerequisites

- Android Studio for Android development
- Xcode for iOS development
- Kotlin Multiplatform Mobile plugin for Android Studio
- Java Development Kit (JDK) 8 or higher

## Building the Project

Detailed build instructions are available in the [BUILDING.md](BUILDING.md) file.

### Android

1. Open the project in Android Studio
2. Sync the Gradle project
3. Build and run the `androidApp` module

### iOS

1. Install CocoaPods: `sudo gem install cocoapods`
2. Navigate to the iosApp directory: `cd iosApp`
3. Install pods: `pod install`
4. Open `iosApp.xcworkspace` in Xcode (not the .xcodeproj file)
5. Build and run the project

## Configuration

The app supports connecting to various coding agents via:

- Local agents running on your machine
- Remote agents via secure WebSocket connections
- Agents protected by Cloudflare Access

## Architecture

The project follows a clean architecture pattern:

- **Presentation Layer**: Platform-specific UI (Compose for Android, SwiftUI for iOS)
- **Business Logic Layer**: Shared Kotlin code with ViewModels and repositories
- **Data Layer**: Shared networking and data models

## Dependencies

- Kotlin Coroutines
- Ktor for networking
- Kotlin Serialization
- Jetpack Compose (Android)
- SwiftUI (iOS)

## Contributing

Pull requests are welcome. For major changes, please open an issue first to discuss what you would like to change.

## License

MIT

## Acknowledgments

This project is inspired by the original [Agente iOS app](https://github.com/rebornix/Agente) by Microsoft.
