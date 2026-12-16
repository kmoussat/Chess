#!/bin/zsh
# Build the signed Android App Bundle (.aab) for a Google Play upload.
#   scripts/play-bundle.sh   -> releases/Chess-v<version>.aab (+ .sha256) and releases/mapping-v<version>.txt
#
# Same signing settings as scripts/release.sh (scripts/release.local.env, password from the macOS Keychain).
# With Play App Signing, the key used here is the *upload key*; Google re-signs the app for users.
set -euo pipefail
cd "$(dirname "$0")/.."

VERSION=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts | head -1)
[[ -f scripts/release.local.env ]] && source scripts/release.local.env
: "${CHESS_KEYSTORE:?set CHESS_KEYSTORE in scripts/release.local.env}"
: "${KEYCHAIN_SERVICE:?set KEYCHAIN_SERVICE in scripts/release.local.env}"
export CHESS_KEYSTORE CHESS_KEY_ALIAS="${CHESS_KEY_ALIAS:-chess}"
export CHESS_KEYSTORE_PASSWORD="$(security find-generic-password -s "$KEYCHAIN_SERVICE" -w)"

./gradlew --console=plain :engine:test :app:bundleRelease

SRC=app/build/outputs/bundle/release/app-release.aab
OUT="releases/Chess-v$VERSION.aab"
mkdir -p releases
cp "$SRC" "$OUT"
cp app/build/outputs/mapping/release/mapping.txt "releases/mapping-v$VERSION.txt"
jarsigner -verify "$OUT" | head -2
(cd releases && shasum -a 256 "Chess-v$VERSION.aab" > "Chess-v$VERSION.aab.sha256")
echo "Built $OUT ($(du -h "$OUT" | cut -f1))"
