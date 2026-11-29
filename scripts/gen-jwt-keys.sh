#!/usr/bin/env bash
# Generates the RS256 key pair used for JWTs and prints both halves as single-line Base64,
# ready to paste into .env:
#
#   JWT_PRIVATE_KEY  -> auth service only (signs tokens). Keep it secret.
#   JWT_PUBLIC_KEY   -> gateway (verifies tokens). Not secret.
#
# Usage:  ./scripts/gen-jwt-keys.sh            print to stdout
#         ./scripts/gen-jwt-keys.sh >> .env    append to .env
set -euo pipefail

command -v openssl >/dev/null || { echo "openssl is required" >&2; exit 1; }

tmp="$(mktemp)"
trap 'rm -f "$tmp"' EXIT

openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$tmp" 2>/dev/null

# PKCS#8 DER private key, X.509 DER public key; -A keeps the Base64 on one line
private_key="$(openssl pkcs8 -topk8 -nocrypt -in "$tmp" -outform DER | openssl base64 -A)"
public_key="$(openssl pkey -in "$tmp" -pubout -outform DER | openssl base64 -A)"

echo "JWT_PRIVATE_KEY=${private_key}"
echo "JWT_PUBLIC_KEY=${public_key}"
