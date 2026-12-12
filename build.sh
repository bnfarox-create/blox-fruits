#!/usr/bin/env bash
set -e
[ -f gradlew ] || gradle wrapper --gradle-version 8.8
chmod +x gradlew
./gradlew build
mkdir -p out
cp "build/libs/Blox Fruits.jar" "out/Blox Fruits.jar"
echo "Hazir: out/Blox Fruits.jar -> mods klasorune at"
