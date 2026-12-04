#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
KEYSTORE_DIR="$ROOT_DIR/keystore"
KEYSTORE_FILE="$KEYSTORE_DIR/astra-release.jks"
PROPS_FILE="$ROOT_DIR/keystore.properties"

ALIAS="${ASTRA_KEY_ALIAS:-astra_release}"
PASS="${ASTRA_KEYSTORE_PASSWORD:-AstraRelease2026!}"

mkdir -p "$KEYSTORE_DIR"

if [[ -f "$KEYSTORE_FILE" ]]; then
  echo "Keystore already exists at $KEYSTORE_FILE"
else
  keytool -genkeypair \
    -v \
    -keystore "$KEYSTORE_FILE" \
    -alias "$ALIAS" \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -storepass "$PASS" \
    -keypass "$PASS" \
    -dname "CN=ASTRA Release, OU=Mobile, O=ASTRA, L=Local, ST=NA, C=IN"
fi

cat > "$PROPS_FILE" <<EOF
storeFile=keystore/astra-release.jks
storePassword=$PASS
keyAlias=$ALIAS
keyPassword=$PASS
EOF

echo "Generated release signing config at $PROPS_FILE (pointing to $KEYSTORE_FILE)"
