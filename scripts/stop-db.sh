#!/bin/bash
# Actian NoSQL szerver leallitas
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "=== Actian NoSQL szerver leallitas ==="
cd "$PROJECT_DIR"

docker compose down

echo "Actian NoSQL szerver leallitva."
