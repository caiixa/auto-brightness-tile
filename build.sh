#!/usr/bin/env bash
# 构建 auto-brightness-tile（Windows + git-bash；无需 Android Studio）
# 依赖：Android build-tools 35 + platform-35 android.jar（见 README）
set -e
cd "$(dirname "$0")"

BT=/d/Android/sdk/android-15            # build-tools 35 目录
ANDROID_JAR="D:/Android/sdk/android-35/android.jar"
JDK8=/d/Java/jdk1.8.0_301               # javac 8 即可
JDK_NEW=/d/Java/jdk24                   # d8 / apksigner 需要 Java 11+

rm -rf build && mkdir -p build/gen build/classes build/dex

"$BT/aapt2.exe" compile --dir res -o build/res.zip
"$BT/aapt2.exe" link -o build/app-raw.apk --manifest AndroidManifest.xml \
  -I "$ANDROID_JAR" build/res.zip --java build/gen \
  --min-sdk-version 29 --target-sdk-version 35

"$JDK8/bin/javac.exe" -encoding UTF-8 -source 8 -target 8 \
  -bootclasspath "$ANDROID_JAR" -d build/classes \
  build/gen/com/caiixa/abtile/R.java \
  src/com/caiixa/abtile/AutoBrightnessTileService.java \
  src/com/caiixa/abtile/MainActivity.java

"$JDK_NEW/bin/java.exe" -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 \
  --lib "$ANDROID_JAR" --min-api 29 --output build/dex build/classes/com/caiixa/abtile/*.class

python - <<'PY'
import zipfile
z = zipfile.ZipFile('build/app-raw.apk', 'a'); z.write('build/dex/classes.dex', 'classes.dex'); z.close()
PY

"$BT/zipalign.exe" -f 4 build/app-raw.apk build/app-aligned.apk

# 签名（首次会生成 keystore；改成你自己的口令）
if [ ! -f build/abtile.keystore ]; then
  "$JDK_NEW/bin/keytool.exe" -genkeypair -keystore build/abtile.keystore -alias abtile \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass android123 -keypass android123 -dname "CN=abtile"
fi
"$JDK_NEW/bin/java.exe" -jar "$BT/lib/apksigner.jar" sign \
  --ks build/abtile.keystore --ks-pass pass:android123 --key-pass pass:android123 \
  --v1-signing-enabled true --v2-signing-enabled true \
  --out build/app-signed.apk build/app-aligned.apk

echo "OK -> build/app-signed.apk"
