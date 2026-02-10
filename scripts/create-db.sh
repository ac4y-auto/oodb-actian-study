#!/bin/bash
# Adatbazis letrehozasa az Actian NoSQL szerverben
set -e

DB_NAME="${1:-pilotdb}"
CONTAINER="actian-nosql-pilot"

echo "=== Adatbazis letrehozasa: $DB_NAME ==="

# Ellenorizzuk, hogy fut-e a container
if ! docker ps --format '{{.Names}}' | grep -q "^${CONTAINER}$"; then
    echo "HIBA: A '$CONTAINER' container nem fut!"
    echo "Inditsd el elobb: ./scripts/start-db.sh"
    exit 1
fi

# Adatbazis letrehozasa a Versant makedb paranccsal
echo "Adatbazis letrehozasa..."
docker exec "$CONTAINER" makedb "$DB_NAME" || {
    echo "Megjegyzes: Ha az adatbazis mar letezik, ez normalis."
}

echo ""
echo "Adatbazis '$DB_NAME' elkeszult."
echo ""
echo "Kovetkezo lepes: ./gradlew run"
