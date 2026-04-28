#!/bin/bash

# Setup Verification Script for Auto Dialer Android App

echo "╔════════════════════════════════════════════════════════════╗"
echo "║  Auto Dialer Android App - Setup Verification Script      ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

ERRORS=0

# Check Java
echo "Checking Java..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -1)
    echo -e "${GREEN}✓${NC} Java found: $JAVA_VERSION"
else
    echo -e "${RED}✗${NC} Java not found. Please install Java 11 or higher."
    ERRORS=$((ERRORS + 1))
fi

# Check Android SDK
echo ""
echo "Checking Android SDK..."
if [ -n "$ANDROID_SDK_ROOT" ]; then
    echo -e "${GREEN}✓${NC} ANDROID_SDK_ROOT: $ANDROID_SDK_ROOT"
else
    if [ -d "$HOME/Android/Sdk" ]; then
        echo -e "${YELLOW}⚠${NC} ANDROID_SDK_ROOT not set, but SDK found at $HOME/Android/Sdk"
        echo "   Set ANDROID_SDK_ROOT=$HOME/Android/Sdk"
    else
        echo -e "${RED}✗${NC} Android SDK not found. Please install Android SDK."
        ERRORS=$((ERRORS + 1))
    fi
fi

# Check gradle wrapper
echo ""
echo "Checking Gradle Wrapper..."
if [ -x "./gradlew" ]; then
    echo -e "${GREEN}✓${NC} Gradle wrapper found and executable"
else
    echo -e "${YELLOW}⚠${NC} Gradle wrapper not executable. Running: chmod +x gradlew"
    chmod +x gradlew
fi

# Check project structure
echo ""
echo "Checking Project Structure..."
REQUIRED_FILES=(
    "app/src/main/java/com/example/autodialer/MainActivity.kt"
    "app/src/main/java/com/example/autodialer/DialerService.kt"
    "app/src/main/AndroidManifest.xml"
    "app/src/main/res/layout/activity_main.xml"
    "app/src/main/res/values/strings.xml"
    "app/src/main/res/values/themes.xml"
    "app/build.gradle"
    "build.gradle"
    "settings.gradle"
    "README.md"
)

for file in "${REQUIRED_FILES[@]}"; do
    if [ -f "$file" ]; then
        echo -e "${GREEN}✓${NC} $file"
    else
        echo -e "${RED}✗${NC} $file (MISSING)"
        ERRORS=$((ERRORS + 1))
    fi
done

# Summary
echo ""
echo "╔════════════════════════════════════════════════════════════╗"
if [ $ERRORS -eq 0 ]; then
    echo -e "║ ${GREEN}✓ All checks passed! Ready to build.${NC}"
    echo "║                                                            ║"
    echo "║ Next steps:                                                ║"
    echo "║ 1. Open project in Android Studio                          ║"
    echo "║ 2. Connect device with USB debugging enabled              ║"
    echo "║ 3. Click Run (or ./gradlew installDebug)                 ║"
else
    echo -e "║ ${RED}✗ Setup incomplete! $ERRORS issues found.${NC}"
    echo "║                                                            ║"
    echo "║ Please fix the errors above before proceeding.             ║"
fi
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

exit $ERRORS
