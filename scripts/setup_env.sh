#!/bin/bash

# RozGaadi Environment Setup Script (macOS/Linux)
# This script helps satisfy dependencies for building and testing.

echo "🔍 Checking Java Runtime..."

if [[ "$OSTYPE" == "darwin"* ]]; then
    # macOS
    if /usr/libexec/java_home -v 17 &> /dev/null; then
        export JAVA_HOME=$(/usr/libexec/java_home -v 17)
        echo "✅ Found JDK 17 at: $JAVA_HOME"
    elif [[ -d "/Applications/Android Studio.app/Contents/jbr/Contents/Home" ]]; then
        export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
        echo "✅ Found Android Studio JDK at: $JAVA_HOME"
    else
        echo "❌ JDK 17 not found. Please install it or point to Android Studio's JBR."
    fi
else
    # Linux
    if command -v java >/dev/null 2>&1; then
        echo "✅ Java is already in your PATH."
    else
        echo "⚠️ Java not found in PATH. Checking common locations..."
        # Add logic for common linux paths if needed
    fi
fi

echo "🔍 Checking Android SDK..."
if [ -z "$ANDROID_HOME" ]; then
    if [[ "$OSTYPE" == "darwin"* ]]; then
        if [[ -d "$HOME/Library/Android/sdk" ]]; then
            export ANDROID_HOME="$HOME/Library/Android/sdk"
            echo "✅ Found Android SDK at: $ANDROID_HOME"
        else
            echo "⚠️ ANDROID_HOME is not set. Please ensure it points to your SDK location."
        fi
    else
        if [[ -d "$HOME/Android/Sdk" ]]; then
            export ANDROID_HOME="$HOME/Android/Sdk"
            echo "✅ Found Android SDK at: $ANDROID_HOME"
        elif [[ -d "$HOME/Android/sdk" ]]; then
            export ANDROID_HOME="$HOME/Android/sdk"
            echo "✅ Found Android SDK at: $ANDROID_HOME"
        else
            echo "⚠️ ANDROID_HOME is not set. Please ensure it points to your SDK location."
        fi
    fi
fi

echo "🚀 Environment configured for the current session."
echo "💡 To make this permanent, add 'export JAVA_HOME=...' to your ~/.zshrc or ~/.bashrc"
