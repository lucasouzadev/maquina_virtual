#!/usr/bin/env bash
# Só abre as telas no Safari do iOS Simulator e captura. O fluxo NÃO é executado no iPhone:
# o safaridriver do runner não abriu sessão no simulador (duas rodadas).
set -euo pipefail
udid="${LAB_IOS_UDID:?}"
python3 -m http.server 8000 --bind 127.0.0.1 >/dev/null 2>&1 &
server=$!
trap 'kill $server 2>/dev/null || true' EXIT
sleep 3
for rota in "" "#nova" "#caixa-1" "#busca"; do
  echo "abrindo ${rota:-inicio} $(date -u +%T)"
  xcrun simctl openurl "$udid" "http://localhost:8000/index.html$rota"
  sleep 20
  nome="${rota#\#}"
  python3 "$LAB_ROOT/scripts/lab.py" capture ios "$LAB_EXPERIMENT" "tela-${nome:-inicio}" --target "$udid"
done
