#!/usr/bin/env bash
# Rebuild docs/screenshots from a fresh flat world with the mod loaded.
# Needs Java 25 and Xvfb. Removes the local run world mythic-demo first.
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf run/saves/mythic-demo
MYTHIC_SCREENSHOT=1 xvfb-run -a -s "-screen 0 1920x1080x24" ./gradlew runClient
mkdir -p docs/screenshots
for shot in hellenic-layouts hellenic-guardian guardian-boss-bar norse-layouts norse-guardian norse-supply-chest \
  egyptian-layouts egyptian-guardian japanese-guardian; do
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
