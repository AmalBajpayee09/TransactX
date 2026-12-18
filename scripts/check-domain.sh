#!/usr/bin/env bash
# Runs without Maven, Docker, network access, or installed dependencies.
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
domain=payment-service/src/main/java/com/matcodem/transactx/payment/domain
mapfile -t sources < <(find "$domain/model" "$domain/event" -name '*.java' -type f | sort)
if command -v javac >/dev/null 2>&1; then compiler=(javac); else compiler=(java -m jdk.compiler/com.sun.tools.javac.Main); fi
"${compiler[@]}" -d "$out" "${sources[@]}" tests/TransactionSafetyCheck.java
java -cp "$out" TransactionSafetyCheck
