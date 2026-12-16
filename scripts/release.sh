#!/bin/zsh
# Build, test, sign and package a release APK.
#   scripts/release.sh            -> releases/Chess-v<version>.apk (+ .sha256)
#   scripts/release.sh --publish  -> also create a GitHub release v<version> with the APK (needs `gh auth login`)
#
# Signing settings are read from scripts/release.local.env (git-ignored, see scripts/release.local.env.example).
# The keystore password is never printed or stored in the repository.
set -euo pipefail
cd "$(dirname "$0")/.."

VERSION=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts | head -1)
[[ -f scripts/release.local.env ]] && source scripts/release.local.env
: "${CHESS_KEYSTORE:?set CHESS_KEYSTORE in scripts/release.local.env}"
: "${KEYCHAIN_SERVICE:?set KEYCHAIN_SERVICE in scripts/release.local.env}"
export CHESS_KEYSTORE CHESS_KEY_ALIAS="${CHESS_KEY_ALIAS:-chess}"
export CHESS_KEYSTORE_PASSWORD="$(security find-generic-password -s "$KEYCHAIN_SERVICE" -w)"

./gradlew --console=plain :engine:test :app:assembleRelease

SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
APKSIGNER=$(ls -1 "$SDK"/build-tools/*/apksigner | sort -V | tail -1)
SRC=app/build/outputs/apk/release/app-release.apk
OUT="releases/Chess-v$VERSION.apk"
mkdir -p releases
cp "$SRC" "$OUT"
"$APKSIGNER" verify --verbose "$OUT" | head -5
(cd releases && shasum -a 256 "Chess-v$VERSION.apk" > "Chess-v$VERSION.apk.sha256")
echo "Built $OUT"

if [[ "${1:-}" == "--publish" ]]; then
  NOTES="releases/NOTES-v$VERSION.md"
  [[ -f "$NOTES" ]] || NOTES=/dev/null
  gh release create "v$VERSION" "$OUT" "$OUT.sha256" --title "Chess v$VERSION" --notes-file "$NOTES"
fi
