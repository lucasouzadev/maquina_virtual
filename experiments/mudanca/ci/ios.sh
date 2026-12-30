#!/usr/bin/env bash
set -euo pipefail
udid="${LAB_IOS_UDID:?}"
python3 -m http.server 8000 --bind 127.0.0.1 >/dev/null 2>&1 &
server=$!
sudo safaridriver --enable
safaridriver -p 4444 &
driver=$!
trap 'kill $server $driver 2>/dev/null || true' EXIT
sleep 3
export WD_CAPS="{\"browserName\":\"safari\",\"platformName\":\"iOS\",\"safari:useSimulator\":true,\"safari:deviceUDID\":\"$udid\"}"
python3 fluxo.py ios http://127.0.0.1:4444
# O lab exige ao menos uma captura desta execução em LAB_OUTPUT.
python3 "$LAB_ROOT/scripts/lab.py" capture ios "$LAB_EXPERIMENT" fim --target "$udid"
