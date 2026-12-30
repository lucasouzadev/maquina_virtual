#!/usr/bin/env bash
set -euo pipefail
udid="${LAB_IOS_UDID:?}"
# O safaridriver é o do macOS (27.0): prefere um simulador de iOS que não seja mais novo que ele.
safari="$(defaults read /Applications/Safari.app/Contents/Info CFBundleShortVersionString | cut -d. -f1,2)"
par="$(xcrun simctl list devices available -j | python3 -c '
import json,re,sys
teto=tuple(map(int,sys.argv[1].split(".")))
c=[]
for rt,ds in json.load(sys.stdin)["devices"].items():
    m=re.search(r"\.iOS-(\d+)-(\d+)",rt)
    if m:
        v=(int(m[1]),int(m[2]))
        print("runtime iOS",v,len(ds),file=sys.stderr)
        c+=[(v,d["udid"]) for d in ds if d["name"].startswith("iPhone") and v<=teto]
print(max(c)[1] if c else "")' "$safari")"
if [[ -n "$par" && "$par" != "$udid" ]]; then
  xcrun simctl shutdown "$udid"
  udid="$par"
  xcrun simctl boot "$udid"
  xcrun simctl bootstatus "$udid" -b
fi
xcrun simctl list devices booted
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
  # Sem automação no Safari: ao menos registra como as telas ficam. Não conta como PASS.
  for rota in "" "#nova" "#caixa-1" "#busca"; do
    xcrun simctl openurl "$udid" "http://localhost:8000/index.html$rota"
    sleep 8
    nome="${rota#\#}"
    python3 "$LAB_ROOT/scripts/lab.py" capture ios "$LAB_EXPERIMENT" "tela-${nome:-inicio}" \
      --target "$udid" --output "$LAB_ROOT/artifacts/mudanca/ios"
  done
  exit 1
fi
# O lab exige ao menos uma captura desta execução em LAB_OUTPUT.
python3 "$LAB_ROOT/scripts/lab.py" capture ios "$LAB_EXPERIMENT" fim --target "$udid"
