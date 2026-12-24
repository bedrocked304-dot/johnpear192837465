#!/bin/sh
# Builds quest-tools.apk without Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.
set -eu
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}"
BT="$SDK/build-tools/35.0.0"
JAR="$SDK/platforms/android-34/android.jar"
KS=debug.keystore   # local test key, password "android" (Android debug-key convention)

rm -rf build && mkdir -p build/classes build/dex

"$BT/aapt2" link -o build/unsigned.apk --manifest AndroidManifest.xml -I "$JAR" \
  --min-sdk-version 34 --target-sdk-version 34
javac --release 17 -classpath "$JAR" -d build/classes $(find src -name '*.java')
"$BT/d8" --release --min-api 34 --lib "$JAR" --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk

[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -alias questtools -keyalg RSA -keysize 2048 \
  -validity 10000 -storepass android -keypass android -dname "CN=Quest Tools Local" >/dev/null
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --out quest-tools.apk build/aligned.apk
"$BT/apksigner" verify quest-tools.apk
ls -l quest-tools.apk
