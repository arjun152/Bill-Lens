#!/usr/bin/env bash
# Builds a signed release APK. Needs ANDROID_HOME, KEYSTORE_FILE and KEYSTORE_PASSWORD.
set -euo pipefail
: "${ANDROID_HOME:?}" "${KEYSTORE_FILE:?}" "${KEYSTORE_PASSWORD:?}"
VERSION_CODE="${VERSION_CODE:-1}"
BT="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"
JAR="$ANDROID_HOME/platforms/android-34/android.jar"

rm -rf out && mkdir -p out/classes out/gen
"$BT/aapt" package -f -m -J out/gen -M AndroidManifest.xml -S res -I "$JAR"
javac -nowarn --release 8 -cp "$JAR" -d out/classes src/*.java out/gen/com/billlens/app/R.java
"$BT/d8" --release --min-api 26 --lib "$JAR" --output out $(find out/classes -name '*.class')
"$BT/aapt" package -f -M AndroidManifest.xml -S res -A assets -I "$JAR" \
  --version-code "$VERSION_CODE" --version-name "1.0.$VERSION_CODE" --replace-version -F out/unsigned.apk
(cd out && "$BT/aapt" add unsigned.apk classes.dex >/dev/null)
"$BT/zipalign" -f 4 out/unsigned.apk out/aligned.apk
"$BT/apksigner" sign --ks "$KEYSTORE_FILE" --ks-pass env:KEYSTORE_PASSWORD --out out/BillLens.apk out/aligned.apk
"$BT/apksigner" verify out/BillLens.apk
