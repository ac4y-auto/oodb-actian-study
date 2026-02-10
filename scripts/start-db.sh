#!/bin/bash
# Actian NoSQL szerver inditas Docker Compose-zal
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "=== Actian NoSQL szerver inditas ==="
cd "$PROJECT_DIR"

docker compose up -d

echo ""
echo "Varakozas a szerver inditasara..."
sleep 5

# Statusz ellenorzes
docker compose ps

echo ""
echo "Actian NoSQL szerver elindult."
echo "Port: 5019"
echo ""
echo "Kovetkezo lepes: ./scripts/create-db.sh"
