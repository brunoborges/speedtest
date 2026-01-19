#!/bin/bash
set -e

cd "$(dirname "$0")"

echo "=== Building SpeedTest FX Installer ==="
echo ""

# Clean and compile
echo "Step 1: Cleaning and compiling..."
mvn clean compile -q

# Package with dependencies
echo "Step 2: Packaging JAR and dependencies..."
mvn package -DskipTests -q

# Run jlink to create custom runtime
echo "Step 3: Creating custom runtime with jlink..."
rm -rf target/runtime

JAVA_HOME_BIN="${JAVA_HOME:-$HOME/.sdkman/candidates/java/current}/bin"

$JAVA_HOME_BIN/jlink \
    --module-path "target/libs:target/classes" \
    --add-modules speedtest.fx \
    --output target/runtime \
    --strip-debug \
    --no-header-files \
    --no-man-pages \
    --compress zip-6

echo "Step 4: Creating macOS installer with jpackage..."
rm -rf target/installer

$JAVA_HOME_BIN/jpackage \
    --type dmg \
    --name "SpeedTestFX" \
    --app-version "1.0.0" \
    --vendor "SpeedTest FX" \
    --module "speedtest.fx/com.speedtest.fx.SpeedTestApp" \
    --runtime-image target/runtime \
    --dest target/installer \
    --mac-package-name "SpeedTestFX" \
    --java-options "--enable-native-access=javafx.graphics"

echo ""
echo "=== Build Complete ==="
echo "Installer location: target/installer/"
ls -la target/installer/
