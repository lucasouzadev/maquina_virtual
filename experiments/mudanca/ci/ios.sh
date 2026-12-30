#!/usr/bin/env bash
set -euo pipefail
udid="${LAB_IOS_UDID:?}"
python3 -m http.server 8000 --bind 127.0.0.1 >/dev/null 2>&1 &
server=$!
sudo safaridriver --enable
# Abre o Safari do simulador uma vez para ele se registrar como alvo de automação.
xcrun simctl openurl "$udid" http://localhost:8000/index.html
sleep 20
safaridriver --version
safaridriver --diagnose -p 4444 &
driver=$!
trap 'kill $server $driver 2>/dev/null || true' EXIT
sleep 3
export WD_CAPS="{\"browserName\":\"safari\",\"platformName\":\"iOS\",\"safari:useSimulator\":true,\"safari:deviceUDID\":\"$udid\"}"
if ! python3 fluxo.py ios http://127.0.0.1:4444; then
  grep -hiE 'error|host|simulator|capabilit' ~/Library/Logs/com.apple.WebDriver/*.txt 2>/dev/null | tail -40
  exit 1
fi
# O lab exige ao menos uma captura desta execução em LAB_OUTPUT.
python3 "$LAB_ROOT/scripts/lab.py" capture ios "$LAB_EXPERIMENT" fim --target "$udid"
