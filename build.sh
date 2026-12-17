#!/usr/bin/env bash
# Build Nút nổi Circlet (plain-Java Android app) into build/app.apk — no Gradle needed.
#
# Needs: JDK 17 (javac, keytool), aapt2, d8, apksigner, python3 and android.jar (API 36).
#   SDK_JAR=/path/to/android-36/android.jar bash build.sh
# Optional:
#   ANDROID_JAR=/path/to/android.jar (same as SDK_JAR)
#   KEYDIR=./keys (created on first build; holds the signing keystore + password)
set -euo pipefail
P=$(cd "$(dirname "$0")" && pwd)
SDK_JAR=${SDK_JAR:-${ANDROID_JAR:-$HOME/android-sdk/android-36/android.jar}}
KEYDIR=${KEYDIR:-$P/keys}
OUT=$P/build

[ -f "$SDK_JAR" ] || { echo "android.jar not found at $SDK_JAR (set SDK_JAR)" >&2; exit 1; }
for t in javac d8 aapt2 apksigner keytool python3; do
  command -v "$t" >/dev/null || { echo "$t missing" >&2; exit 1; }
done

prop() { [ -f "$P/app.properties" ] && sed -n "s/^$1=//p" "$P/app.properties" | head -1 || true; }
VCODE=$(prop versionCode); VCODE=${VCODE:-1}
VNAME=$(prop versionName); VNAME=${VNAME:-1.0}
MINSDK=$(prop minSdk); MINSDK=${MINSDK:-26}

rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "1/5 Resources"
RES=()
if [ -d "$P/res" ] && [ -n "$(ls -A "$P/res")" ]; then
  aapt2 compile --dir "$P/res" -o "$OUT/res.zip"
  RES=("$OUT/res.zip")
fi
ASSETS=()
[ -d "$P/assets" ] && ASSETS=(-A "$P/assets")
aapt2 link -I "$SDK_JAR" --manifest "$P/AndroidManifest.xml" \
  --min-sdk-version "$MINSDK" --target-sdk-version 36 \
  --version-code "$VCODE" --version-name "$VNAME" \
  "${ASSETS[@]}" --java "$OUT/gen" -o "$OUT/base.apk" "${RES[@]}"

echo "2/5 Java"
LIBJARS=()
if [ -d "$P/libs" ]; then
  while IFS= read -r j; do [ -n "$j" ] && LIBJARS+=("$j"); done < <(find "$P/libs" -name '*.jar' | sort)
fi
CP="$SDK_JAR"
for j in "${LIBJARS[@]}"; do CP="$CP:$j"; done
javac --release 8 -classpath "$CP" -Xlint:-options -encoding UTF-8 -nowarn \
  -d "$OUT/classes" $(find "$P/java" "$OUT/gen" -name '*.java')

echo "3/5 Dex"
d8 --release --min-api "$MINSDK" --lib "$SDK_JAR" --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class') "${LIBJARS[@]}"

echo "4/5 Package"
python3 - "$OUT/base.apk" "$OUT/dex/classes.dex" "$OUT/unsigned.apk" <<'PY'
import sys, zipfile
src, dex, dst = sys.argv[1:]
with zipfile.ZipFile(src) as zin, zipfile.ZipFile(dst, "w") as zout:
    entries = [(i, zin.read(i.filename)) for i in zin.infolist()]
    entries.append((zipfile.ZipInfo("classes.dex"), open(dex, "rb").read()))
    entries[-1][0].compress_type = zipfile.ZIP_DEFLATED
    for info, data in entries:
        out = zipfile.ZipInfo(info.filename, date_time=info.date_time)
        out.compress_type = info.compress_type
        out.external_attr = info.external_attr
        if out.compress_type == zipfile.ZIP_STORED:
            start = zout.fp.tell() + 30 + len(out.filename.encode())
            out.extra = b"\0" * ((-start) % 4)
        zout.writestr(out, data)
PY

echo "5/5 Sign"
if [ ! -f "$KEYDIR/release.jks" ]; then
  mkdir -p "$KEYDIR"; chmod 700 "$KEYDIR"
  head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 24 > "$KEYDIR/password"
  chmod 600 "$KEYDIR/password"
  keytool -genkeypair -keystore "$KEYDIR/release.jks" -alias release -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$(cat "$KEYDIR/password")" -keypass "$(cat "$KEYDIR/password")" \
    -dname "CN=Circlet Floating Button" >/dev/null 2>&1
fi
apksigner sign --ks "$KEYDIR/release.jks" --ks-key-alias release \
  --ks-pass "file:$KEYDIR/password" --out "$OUT/app.apk" "$OUT/unsigned.apk"
apksigner verify "$OUT/app.apk"
echo "Built $OUT/app.apk"
