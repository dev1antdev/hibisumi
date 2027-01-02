#!/bin/sh
cd "$(dirname "$0")/.."
export APP_PORT=18080 DB_PORT=15432
app="docker compose -p hibisumi-test -f ../compose.yaml"
trap '$app down -v' EXIT
$app up -d --build --wait && npx playwright test "$@" || { $app logs --tail 100; exit 1; }
