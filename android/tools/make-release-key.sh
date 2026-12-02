#!/usr/bin/env bash
# Creates your own signing key for Tactical HUD (android/release.jks + android/keystore.properties).
# Both files are git-ignored. Back them up: without them you can't ship updates that install over
# an APK signed with this key.
#
# NOTE: an APK signed with a different key can't be installed over one signed with the debug key.
# Back up learned portraits first (app → Learned → Back up), uninstall, install, then restore.
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ -e release.jks || -e keystore.properties ]]; then
  echo "release.jks / keystore.properties already exist; refusing to overwrite." >&2
  exit 1
fi

pass="$(head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 24)"
keytool -genkeypair -v \
  -keystore release.jks -alias tacticalhud \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass "$pass" -keypass "$pass" \
  -dname "CN=Tactical HUD"

cat > keystore.properties <<EOF
storeFile=release.jks
storePassword=$pass
keyAlias=tacticalhud
keyPassword=$pass
EOF
chmod 600 keystore.properties release.jks
echo "Created release.jks and keystore.properties. Back both up somewhere safe."
