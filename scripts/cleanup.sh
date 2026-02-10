#!/bin/bash
# Teljes cleanup - adatbazis es container torlese
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "=== Actian NoSQL teljes cleanup ==="
echo "FIGYELEM: Ez torli az adatbazist es a Docker volume-ot!"
read -p "Folytatod? (y/N) " -n 1 -r
echo ""

if [[ $REPLY =~ ^[Yy]$ ]]; then
    cd "$PROJECT_DIR"
    docker compose down -v
    echo "Cleanup kesz. Minden torolve."
else
    echo "Cleanup megszakitva."
fi
