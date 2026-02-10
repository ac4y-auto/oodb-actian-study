#!/bin/bash
# Actian NoSQL szerver statusz lekerdezese
set -e

CONTAINER="actian-nosql-pilot"

echo "=== Actian NoSQL szerver statusz ==="
echo ""

# Container statusz
echo "--- Docker Container ---"
docker ps --filter "name=$CONTAINER" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" 2>/dev/null || {
    echo "Nem fut a container."
}

echo ""

# Ha fut a container, lekerdezzuk a szerver statuszt
if docker ps --format '{{.Names}}' | grep -q "^${CONTAINER}$"; then
    echo "--- Szerver Info ---"
    docker exec "$CONTAINER" oscp -s localhost -p status 2>/dev/null || {
        echo "Szerver statusz nem elerheto."
    }

    echo ""
    echo "--- Adatbazisok ---"
    docker exec "$CONTAINER" oscp -s localhost -p listdb 2>/dev/null || {
        echo "Adatbazis lista nem elerheto."
    }
else
    echo "A szerver nem fut. Inditsd el: ./scripts/start-db.sh"
fi
