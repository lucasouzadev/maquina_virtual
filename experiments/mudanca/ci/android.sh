#!/usr/bin/env bash
set -euo pipefail
work="$(mktemp -d)"
version="$(adb shell dumpsys package com.android.chrome | sed -n 's/.*versionName=//p' | head -1 | tr -d '\r')"
[[ -n "$version" ]] || { echo 'BLOCKED: a imagem do emulador não tem Chrome.' >&2; exit 1; }
# O chromedriver precisa ser da mesma versão principal do Chrome do emulador.
link="$(curl -fsSL https://googlechromelabs.github.io/chrome-for-testing/latest-versions-per-milestone-with-downloads.json |
  python3 -c 'import json,sys; m=json.load(sys.stdin)["milestones"][sys.argv[1]]; print(next(d["url"] for d in m["downloads"]["chromedriver"] if d["platform"]=="linux64"))' "${version%%.*}")"
curl -fsSL "$link" -o "$work/cd.zip"
unzip -q "$work/cd.zip" -d "$work"
python3 -m http.server 8000 --bind 127.0.0.1 >/dev/null 2>&1 &
server=$!
"$work/chromedriver-linux64/chromedriver" --port=4444 >"$work/driver.log" 2>&1 &
driver=$!
trap 'kill $server $driver 2>/dev/null || true; rm -rf "$work"' EXIT
adb reverse tcp:8000 tcp:8000
sleep 3
export WD_CAPS='{"browserName":"chrome","goog:loggingPrefs":{"browser":"ALL"},"goog:chromeOptions":{"androidPackage":"com.android.chrome"}}'
python3 fluxo.py android http://127.0.0.1:4444
# O lab exige ao menos uma captura desta execução em LAB_OUTPUT.
python3 "$LAB_ROOT/scripts/lab.py" capture android "$LAB_EXPERIMENT" fim
