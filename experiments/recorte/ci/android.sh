#!/usr/bin/env bash
set -euo pipefail

app_id=dev.lucasouza.recorte
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Defina ANDROID_HOME}}"
android_jar="$sdk/platforms/android-35/android.jar"
tools="$sdk/build-tools/35.0.0"
if [[ ! -x "$tools/aapt2" || ! -f "$android_jar" ]]; then
  sdkmanager "build-tools;35.0.0" "platforms;android-35"
fi

work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes" "$work/assets"
python3 android/bundle_web.py "$work/assets/index.html"
"$tools/aapt2" link --debug-mode -I "$android_jar" -A "$work/assets" --manifest android/AndroidManifest.xml -o "$work/unsigned.apk"
javac --release 8 -encoding UTF-8 -classpath "$android_jar" -d "$work/classes" android/MainActivity.java
jar --create --file "$work/classes.jar" -C "$work/classes" .
"$tools/d8" --lib "$android_jar" --min-api 24 --output "$work" "$work/classes.jar"
(cd "$work" && zip -q unsigned.apk classes.dex)
"$tools/zipalign" -p -f 4 "$work/unsigned.apk" "$work/aligned.apk"
keytool -genkeypair -keystore "$work/recorte.jks" -storepass android -keypass android \
  -alias recorte -dname 'CN=Recorte QA' -keyalg RSA -validity 1
"$tools/apksigner" sign --ks "$work/recorte.jks" --ks-pass pass:android --out "$work/recorte.apk" "$work/aligned.apk"

adb_args=()
if [[ -n "${LAB_ANDROID_SERIAL:-}" ]]; then
  adb_args=(-s "$LAB_ANDROID_SERIAL")
fi
# A new ephemeral signing key makes replacing an older recorte install impossible.
if adb "${adb_args[@]}" shell pm path "$app_id" | grep -q '^package:'; then
  adb "${adb_args[@]}" uninstall "$app_id"
fi
adb "${adb_args[@]}" install "$work/recorte.apk"
if [[ "${GITHUB_ACTIONS:-}" == true ]]; then
  # The hosted AVD can show a background Pixel Launcher ANR over the foreground app.
  adb "${adb_args[@]}" shell am force-stop com.google.android.apps.nexuslauncher
fi
adb "${adb_args[@]}" logcat -c
adb "${adb_args[@]}" shell am start -W -n "$app_id/.MainActivity"

for attempt in {1..20}; do
  readiness="$(adb "${adb_args[@]}" logcat -d -s RecorteQA)"
  if [[ "$readiness" == *'Tela inicial pronta'* ]]; then break; fi
  sleep 1
done
if [[ "$readiness" != *'Tela inicial pronta'* ]]; then
  echo 'O WebView não confirmou a abertura da tela inicial do Android.' >&2
  adb "${adb_args[@]}" logcat -d -s RecorteQA chromium AndroidRuntime | tail -40
  exit 1
fi
python3 "$LAB_ROOT/scripts/lab.py" capture android "$LAB_EXPERIMENT" inicio
node --experimental-websocket android/verify_catalog.mjs
python3 "$LAB_ROOT/scripts/lab.py" capture android "$LAB_EXPERIMENT" salvos

if [[ "${RECORTE_RUN_MAESTRO:-0}" != 1 ]]; then exit 0; fi

# Start the optional Maestro run with the same fresh state as the Device Lab test.
adb "${adb_args[@]}" shell pm clear "$app_id"
adb "${adb_args[@]}" shell am start -W -n "$app_id/.MainActivity"
if ! command -v maestro >/dev/null 2>&1; then
  curl --fail --silent --show-error --location 'https://get.maestro.mobile.dev' | MAESTRO_VERSION=2.11.0 bash
  export PATH="$HOME/.maestro/bin:$PATH"
fi

export MAESTRO_CLI_NO_ANALYTICS=1
export JAVA_OPTS="${JAVA_OPTS:-} -Xmx512m -XX:ActiveProcessorCount=2"
maestro_args=()
if [[ -n "${LAB_ANDROID_SERIAL:-}" ]]; then
  maestro_args=(--device "$LAB_ANDROID_SERIAL")
fi
if ! maestro "${maestro_args[@]}" test --test-output-dir "$work/maestro" maestro/catalogo.yaml; then
  adb "${adb_args[@]}" shell uiautomator dump /data/local/tmp/recorte.xml
  adb "${adb_args[@]}" shell cat /data/local/tmp/recorte.xml
  adb "${adb_args[@]}" logcat -d -s RecorteQA chromium AndroidRuntime | tail -40
  exit 1
fi
