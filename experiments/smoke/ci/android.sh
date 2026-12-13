#!/usr/bin/env bash
set -euo pipefail

app_id=dev.lucasouza.maquinavirtual.smoke
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Defina ANDROID_HOME}}"
android_jar="$sdk/platforms/android-35/android.jar"
tools="$sdk/build-tools/35.0.0"
if [[ ! -x "$tools/aapt2" || ! -f "$android_jar" ]]; then
  sdkmanager "build-tools;35.0.0" "platforms;android-35"
fi

work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes"
"$tools/aapt2" link -I "$android_jar" --manifest android/AndroidManifest.xml -o "$work/unsigned.apk"
javac --release 8 -encoding UTF-8 -classpath "$android_jar" -d "$work/classes" android/MainActivity.java
"$tools/d8" --lib "$android_jar" --min-api 23 --output "$work" "$work/classes/dev/lucasouza/maquinavirtual/smoke/MainActivity.class"
(cd "$work" && zip -q unsigned.apk classes.dex)
"$tools/zipalign" -p -f 4 "$work/unsigned.apk" "$work/aligned.apk"
keytool -genkeypair -keystore "$work/smoke.jks" -storepass android -keypass android \
  -alias smoke -dname 'CN=Device Lab Smoke' -keyalg RSA -validity 1
"$tools/apksigner" sign --ks "$work/smoke.jks" --ks-pass pass:android --out "$work/smoke.apk" "$work/aligned.apk"

adb_args=()
if [[ -n "${LAB_ANDROID_SERIAL:-}" ]]; then
  adb_args=(-s "$LAB_ANDROID_SERIAL")
fi
# A new ephemeral signing key makes replacing an older smoke install impossible.
if adb "${adb_args[@]}" shell pm path "$app_id" | grep -q '^package:'; then
  adb "${adb_args[@]}" uninstall "$app_id"
fi
adb "${adb_args[@]}" install "$work/smoke.apk"
adb "${adb_args[@]}" shell am start -W -n "$app_id/.MainActivity"

for attempt in {1..8}; do
  adb "${adb_args[@]}" shell uiautomator dump /data/local/tmp/device-lab.xml
  hierarchy="$(adb "${adb_args[@]}" shell cat /data/local/tmp/device-lab.xml)"
  if [[ "$hierarchy" == *'Device Lab · Android'* ]]; then
    python3 "$LAB_ROOT/scripts/lab.py" capture android "$LAB_EXPERIMENT" inicio
    exit
  fi
  sleep 1
done
echo 'A tela de smoke do Android não apareceu na hierarquia.' >&2
exit 1
