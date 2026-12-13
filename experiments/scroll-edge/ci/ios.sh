#!/usr/bin/env bash
set -euo pipefail
app_id=dev.lucasouza.maquinavirtual.scrolledge
udid="${LAB_IOS_UDID:?}"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
app="$work/Lab.app"
mkdir -p "$app"
cp ios-Info.plist "$app/Info.plist"
sdk="$(xcrun --sdk iphonesimulator --show-sdk-path)"
xcrun --sdk iphonesimulator swiftc -parse-as-library -sdk "$sdk" \
  -target "$(uname -m)-apple-ios17.0-simulator" ios.swift -o "$app/Lab"
codesign --force --sign - "$app"
xcrun simctl install "$udid" "$app"
xcrun simctl ui "$udid" appearance light || true
for variant in fora foraRise foraRiseLabel foraRiseGlass dentro dentroRise vazio reapontar dentroLabel foraPaiAlfa; do
  xcrun simctl launch --terminate-running-process "$udid" "$app_id" -variant "$variant"
  sleep 4
  state="$(printf '%s' "$variant" | sed -E 's/([A-Z])/-\1/g' | tr '[:upper:]' '[:lower:]')"
  python3 "$LAB_ROOT/scripts/lab.py" capture ios "$LAB_EXPERIMENT" "$state" --target "$udid"
done
