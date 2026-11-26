#!/bin/sh
# Bus Crowd Predictor launcher for macOS / Linux.
set -eu
cd "$(dirname "$0")"

echo "=========================================="
echo "         BUS CROWD PREDICTOR"
echo "=========================================="
echo "Project folder: $(pwd)"
echo

if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: Java runtime not found. Install a Java JDK 8 or newer."
  echo "https://adoptium.net/"
  exit 1
fi
if ! command -v javac >/dev/null 2>&1; then
  echo "ERROR: javac not found. Install a Java JDK (not only a JRE)."
  echo "https://adoptium.net/"
  exit 1
fi
if [ ! -f "src/com/buspredict/Main.java" ] || [ ! -d "web/templates" ] || [ ! -d "web/static" ]; then
  echo "ERROR: Project files are incomplete. Extract the complete ZIP first."
  exit 1
fi

mkdir -p out
SOURCES_FILE="$(mktemp)"
trap 'rm -f "$SOURCES_FILE"' EXIT HUP INT TERM
find src -name '*.java' -print > "$SOURCES_FILE"

echo "Compiling Java source files..."
javac -encoding UTF-8 -d out @"$SOURCES_FILE"
echo
echo "Compilation successful. Starting application..."
echo "If the browser does not open automatically, use the URL printed by the app."
exec java -cp out com.buspredict.Main
