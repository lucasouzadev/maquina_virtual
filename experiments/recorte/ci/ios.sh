#!/usr/bin/env bash
set -euo pipefail

app_id=dev.lucasouza.recorte
udid="${LAB_IOS_UDID:?Selecione um simulador com scripts/lab.py boot-ios}"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
app="$work/Recorte.app"
mkdir -p "$app"
cp ios-Info.plist "$app/Info.plist"
cp -R web "$app/web"
sdk="$(xcrun --sdk iphonesimulator --show-sdk-path)"
xcrun --sdk iphonesimulator swiftc -parse-as-library -sdk "$sdk" \
  -target "$(uname -m)-apple-ios17.0-simulator" ios.swift -o "$app/Recorte"
codesign --force --sign - "$app"
xcrun simctl install "$udid" "$app"
container="$(xcrun simctl get_app_container "$udid" "$app_id" data)"
marker="$container/tmp/recorte-qa-ready"

for state in inicio grade conversa; do
  rm -f "$marker"
  xcrun simctl launch --terminate-running-process "$udid" "$app_id" --qa "$state"
  for attempt in {1..30}; do
    if [[ -s "$marker" ]]; then break; fi
    sleep 1
  done
  if [[ ! -s "$marker" || "$(cat "$marker")" != "$state" ]]; then
    echo "A tela $state não confirmou a abertura no iOS Simulator." >&2
    exit 1
  fi
  python3 "$LAB_ROOT/scripts/lab.py" capture ios "$LAB_EXPERIMENT" "$state" --target "$udid"
done
