#!/usr/bin/env bash
# بناء APK — روح الروح
# المتطلبات: JDK 17+ و Android build-tools 34 و platform android-34
# بلا Gradle ولا مكتبات خارجية. عدّل المسارات بمتغيرات البيئة:
#   JAVA_HOME=/path/jdk17 ANDROID_SDK=/path/sdk bash build-apk.sh dist
set -euo pipefail

CALLER_DIR="$PWD"
cd "$(dirname "$0")"

JAVA_HOME="${JAVA_HOME:-$HOME/jdk17}"
SDK="${ANDROID_SDK:-$HOME/android-sdk}"
BT="$SDK/build-tools/34.0.0"
PLATFORM="$SDK/platforms/android-34/android.jar"
OUT="${1:-dist}"
case "$OUT" in /*) ;; *) OUT="$CALLER_DIR/$OUT" ;; esac
VERSION_NAME="1.0.0"
VERSION_CODE=1
KEYSTORE_DIR="keystore-local"          # مستثنى من Git
KEYSTORE="$KEYSTORE_DIR/rooh.jks"
PASS_FILE="$KEYSTORE_DIR/password.txt"

export PATH="$JAVA_HOME/bin:$PATH"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
mkdir -p "$OUT" "$WORK/gen" "$WORK/classes" "$WORK/dex" "$KEYSTORE_DIR"

# كلمة سر التوقيع: من البيئة، أو تُنشأ مرة واحدة وتُحفظ محليًا
if [ -n "${KS_PASS:-}" ]; then
  :
elif [ -f "$PASS_FILE" ]; then
  KS_PASS="$(cat "$PASS_FILE")"
else
  KS_PASS="$(head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 20)"
  printf '%s' "$KS_PASS" > "$PASS_FILE"
  chmod 600 "$PASS_FILE"
fi

echo "==> 1/7 aapt2 compile"
"$BT/aapt2" compile --dir res -o "$WORK/res.zip"

echo "==> 2/7 aapt2 link"
"$BT/aapt2" link \
  -o "$WORK/base.apk" \
  -I "$PLATFORM" \
  --manifest AndroidManifest.xml \
  -R "$WORK/res.zip" \
  -A assets \
  --auto-add-overlay \
  --java "$WORK/gen" \
  --min-sdk-version 23 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME"

echo "==> 3/7 javac"
javac --release 11 -encoding UTF-8 -Xlint:-options \
  -classpath "$PLATFORM" \
  -d "$WORK/classes" \
  $(find src -name '*.java') \
  "$WORK/gen/com/rooh/app/R.java"

echo "==> 4/7 d8"
"$BT/d8" --release \
  --lib "$PLATFORM" \
  --min-api 23 \
  --output "$WORK/dex" \
  $(find "$WORK/classes" -name '*.class')

echo "==> 5/7 APK assembly"
cp "$WORK/base.apk" "$WORK/unsigned.apk"
(cd "$WORK/dex" && zip -q "$WORK/unsigned.apk" classes.dex)

echo "==> 6/7 zipalign"
"$BT/zipalign" -f -p 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"

echo "==> 7/7 apksigner"
if [ ! -f "$KEYSTORE" ]; then
  echo "  إنشاء مفتاح التوقيع المحلي…"
  keytool -genkeypair -keystore "$KEYSTORE" -alias rooh \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" \
    -dname "CN=Rooh Al Rooh, O=Rooh, C=EG"
fi
"$BT/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias rooh \
  --ks-pass "pass:$KS_PASS" \
  --key-pass "pass:$KS_PASS" \
  --out "$OUT/RoohAlRooh-v$VERSION_NAME.apk" \
  "$WORK/aligned.apk"

"$BT/apksigner" verify --print-certs "$OUT/RoohAlRooh-v$VERSION_NAME.apk" | head -3
ls -la "$OUT"
echo "✅ APK جاهز: $OUT/RoohAlRooh-v$VERSION_NAME.apk"
