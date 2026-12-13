#!/usr/bin/env bash
set -euo pipefail

app_id=dev.lucasouza.maquinavirtual.smoke
udid="${LAB_IOS_UDID:?Execute scripts/lab.py boot-ios e exporte o UDID}"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

app="$work/Lab.app"
mkdir -p "$app"
cp ios-Info.plist "$app/Info.plist"
sdk="$(xcrun --sdk iphonesimulator --show-sdk-path)"
xcrun --sdk iphonesimulator swiftc -parse-as-library \
  -sdk "$sdk" -target "$(uname -m)-apple-ios17.0-simulator" ios.swift -o "$app/Lab"
codesign --force --sign - "$app"
xcrun simctl status_bar "$udid" override --time '9:41' --dataNetwork wifi --wifiMode active --wifiBars 3 --cellularMode active --cellularBars 4 --batteryState unplugged --batteryLevel 100
xcrun simctl install "$udid" "$app"
container="$(xcrun simctl get_app_container "$udid" "$app_id" data)"
marker="$container/tmp/device-lab-ready"
rm -f "$marker"
xcrun simctl launch --terminate-running-process "$udid" "$app_id"
for attempt in {1..20}; do
  if [[ -s "$marker" ]]; then
    python3 "$LAB_ROOT/scripts/lab.py" capture ios "$LAB_EXPERIMENT" inicio --target "$udid"
    exit
  fi
  sleep 1
done
echo 'A tela UIKit não apareceu após o lançamento.' >&2
exit 1
