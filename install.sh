#!/bin/bash

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
INSTALL_DIR="$HOME/.flowpulse"
JAR_NAME="flowpulse.jar"

echo "🚀 Installing FlowPulse..."

if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 21 or higher."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 21 ]; then
    echo "❌ Java 21 or higher is required. Found: Java $JAVA_VERSION"
    exit 1
fi

echo "✅ Java $JAVA_VERSION detected"

echo "📦 Building FlowPulse..."
cd "$SCRIPT_DIR"
./gradlew build -q

mkdir -p "$INSTALL_DIR"

cp "$SCRIPT_DIR/app/build/libs/app.jar" "$INSTALL_DIR/$JAR_NAME"
echo "✅ JAR installed to $INSTALL_DIR/$JAR_NAME"

if [ -n "$ZSH_VERSION" ] || [ -f "$HOME/.zshrc" ]; then
    SHELL_RC="$HOME/.zshrc"
elif [ -n "$BASH_VERSION" ] || [ -f "$HOME/.bashrc" ]; then
    SHELL_RC="$HOME/.bashrc"
else
    SHELL_RC="$HOME/.profile"
fi

ALIAS_CMD="alias flowpulse='java -jar $INSTALL_DIR/$JAR_NAME'"

if grep -q "alias flowpulse=" "$SHELL_RC" 2>/dev/null; then
    sed -i.bak "s|alias flowpulse=.*|$ALIAS_CMD|" "$SHELL_RC"
    echo "✅ Updated existing alias in $SHELL_RC"
else
    echo "" >> "$SHELL_RC"
    echo "# FlowPulse - GitHub Actions Monitor" >> "$SHELL_RC"
    echo "$ALIAS_CMD" >> "$SHELL_RC"
    echo "✅ Added alias to $SHELL_RC"
fi

echo ""
echo "✨ Installation complete!"
echo ""
echo "To start using FlowPulse, either:"
echo "  1. Restart your terminal, or"
echo "  2. Run: source $SHELL_RC"
echo ""
echo "Then use:"
echo "  flowpulse --repo owner/repo --token <your-github-token>"
echo ""