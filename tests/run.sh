#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac -encoding UTF-8 --release 17 -d "$OUT" app/src/main/java/com/powerchess/game/Engine.java tests/EngineTest.java
java -cp "$OUT" com.powerchess.game.EngineTest
