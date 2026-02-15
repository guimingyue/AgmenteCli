#!/bin/bash

# Build script for AgenteKMP project

set -e  # Exit on any error

echo "AgenteKMP Build Script"
echo "======================"

# Function to build Android
build_android() {
    echo "Building Android app..."
    ./gradlew :androidApp:assembleDebug
    echo "Android build completed!"
}

# Function to build iOS
build_ios() {
    echo "Building iOS framework..."
    ./gradlew :shared:linkDebugFrameworkIosX64
    echo "iOS framework build completed!"
    
    echo "Setting up iOS project..."
    cd iosApp
    pod install || echo "Warning: Could not run pod install. Make sure CocoaPods is installed."
    cd ..
    echo "iOS project setup completed!"
}

# Function to build both
build_all() {
    build_android
    build_ios
}

# Check if Gradle wrapper exists
if [ ! -f "gradlew" ]; then
    echo "Creating Gradle wrapper..."
    gradle wrapper --gradle-version 8.4
fi

case "$1" in
    android)
        build_android
        ;;
    ios)
        build_ios
        ;;
    all|both)
        build_all
        ;;
    *)
        echo "Usage: $0 {android|ios|all}"
        echo "  android - Build only Android app"
        echo "  ios     - Build only iOS framework and setup project"
        echo "  all     - Build both Android and iOS"
        exit 1
        ;;
esac

echo "Build process completed!"