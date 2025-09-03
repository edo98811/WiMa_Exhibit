#!/bin/bash
set -e # The script will stop right away when a command fails, instead of continuing.

SRC_DIR=src
BIN_DIR=bin
PACKAGE=wima2025_exhibit
MAIN_CLASS=$PACKAGE.Main
JAR_FILE=WimaApp.jar

JAVA_VERSION=8  

# Clean
rm -rf "$BIN_DIR" "$JAR_FILE"
mkdir -p "$BIN_DIR"

# Compile with version compatibility
javac -d "$BIN_DIR" \
  --release $JAVA_VERSION \
  "$SRC_DIR"/$PACKAGE/*.java

# Copy non-Java resources into BIN_DIR
find "$SRC_DIR" -type f ! -name '*.java' -exec cp --parents {} "$BIN_DIR"/ \;

# Create manifest on the fly
echo "Main-Class: $MAIN_CLASS" > manifest.txt
echo "" >> manifest.txt

# Build jar
jar cfm "$JAR_FILE" manifest.txt -C "$BIN_DIR" .