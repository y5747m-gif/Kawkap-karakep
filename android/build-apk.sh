#!/usr/bin/env bash
# بناء APK — ودجتس كوكب
# المتطلبات: JDK 17+ و Android build-tools 34 و platform android-34
# الافتراضيات تضبط على مسارات بيئة هذه المنصة؛ عدّلها عند الحاجة.
set -euo pipefail

cd "$(dirname "$0")"

JAVA_HOME="${JAVA_HOME:-/home/user/jdk17}"
SDK="${ANDROID_SDK:-/home/user/android-sdk}"
BT="$SDK/build-tools/34.0.0"
PLATFORM="$SDK/platforms/android-34/android.jar"
OUT="${1:-dist}"
VERSION_NAME="1.1.0"
VERSION_CODE=2
KEYSTORE="keystore.kws"
KS_PASS="${KS_PASS:-kawkap-widgets-2026}"

export PATH="$JAVA_HOME/bin:$PATH"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
mkdir -p "$OUT" "$WORK/gen" "$WORK/classes" "$WORK/dex" "$WORK/stub"

echo "==> 1/7 aapt2 compile"
"$BT/aapt2" compile --dir res -o "$WORK/res.zip"

echo "==> 2/7 aapt2 link"
"$BT/aapt2" link \
  -o "$WORK/base.apk" \
  -I "$PLATFORM" \
  --manifest AndroidManifest.xml \
  -R "$WORK/res.zip" \
  --java "$WORK/gen" \
  --auto-add-overlay \
  --min-sdk-version 23 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME"

echo "==> 3/7 javac"
javac --release 11 -encoding UTF-8 \
  -classpath "$PLATFORM" \
  -d "$WORK/stub" \
  $(find stubs -name '*.java')
javac --release 11 -encoding UTF-8 \
  -classpath "$PLATFORM:$WORK/stub" \
  -d "$WORK/classes" \
  $(find src -name '*.java') \
  "$WORK/gen/com/kawkap/widgets/R.java"

echo "==> 4/7 d8"
"$BT/d8" --release \
  --lib "$PLATFORM" \
  --min-api 23 \
  --output "$WORK/dex" \
  $(find "$WORK/classes" -name '*.class')

echo "==> 5/7 APK assembly"
(cd "$WORK/dex" && zip -q "$WORK/base.apk" classes.dex)

echo "==> 6/7 zipalign"
"$BT/zipalign" -f -p 4 "$WORK/base.apk" "$WORK/aligned.apk"

echo "==> 7/7 apksigner"
if [ ! -f "$KEYSTORE" ]; then
  echo "  إنشاء مفتاح التوقيع…"
  keytool -genkeypair -keystore "$KEYSTORE" -alias kawkap \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" \
    -dname "CN=Kawkap Widgets,O=Kawkap,C=EG"
fi
"$BT/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias kawkap \
  --ks-pass "pass:$KS_PASS" \
  --key-pass "pass:$KS_PASS" \
  --out "$OUT/KawkapWidgets-v$VERSION_NAME.apk" \
  "$WORK/aligned.apk"

"$BT/apksigner" verify --print-certs "$OUT/KawkapWidgets-v$VERSION_NAME.apk" | head -6
ls -la "$OUT"
echo "✅ APK جاهز: $OUT/KawkapWidgets-v$VERSION_NAME.apk"
