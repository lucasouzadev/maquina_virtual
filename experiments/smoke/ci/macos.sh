#!/usr/bin/env bash
set -euo pipefail

work="$(mktemp -d)"
app_pid=''
cleanup() {
  if [[ -n "$app_pid" ]]; then
    kill "$app_pid" 2>/dev/null || true
    wait "$app_pid" 2>/dev/null || true
  fi
  rm -rf "$work"
}
trap cleanup EXIT

xcrun swiftc macos.swift -o "$work/device-lab"
"$work/device-lab" "$work/window-id" &
app_pid=$!
for attempt in {1..20}; do
  if [[ -s "$work/window-id" ]]; then
    python3 "$LAB_ROOT/scripts/lab.py" capture macos "$LAB_EXPERIMENT" inicio --target "$(cat "$work/window-id")"
    exit
  fi
  kill -0 "$app_pid"
  sleep 1
done
echo 'A janela AppKit não abriu.' >&2
exit 1
