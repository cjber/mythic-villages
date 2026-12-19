#!/usr/bin/env bash
# Rebuild docs/screenshots from fresh natural terrain with the mod loaded.
# Needs Java 25 or newer, Xvfb and Pillow. Removes the local run world first.
set -euo pipefail
cd "$(dirname "$0")/.."

java_major() {
  "$1" -version 2>&1 | sed -n 's/.*version "\([0-9][0-9]*\).*/\1/p' | head -n 1
}

if [ -z "${JAVA_HOME:-}" ] || [ "$(java_major "$JAVA_HOME/bin/java" || true)" -lt 25 ] 2>/dev/null; then
  for candidate in /usr/lib/jvm/java-* /usr/lib/jvm/jdk-*; do
    [ -x "$candidate/bin/java" ] || continue
    major="$(java_major "$candidate/bin/java" || true)"
    if [ -n "$major" ] && [ "$major" -ge 25 ]; then
      export JAVA_HOME="$candidate"
      break
    fi
  done
fi

rm -rf run/saves/mythic-demo run/screenshots
MYTHIC_SCREENSHOT=1 xvfb-run -a -s "-screen 0 1920x1080x24" nice ./gradlew --no-daemon runClient
mkdir -p docs/screenshots
for shot in hellenic-village minotaur-guardian norse-village egyptian-village \
  japanese-village kitsune-guardian; do
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done

python3 - <<'PY'
from pathlib import Path
from PIL import Image, ImageStat
shots = [
    "hellenic-village",
    "minotaur-guardian",
    "norse-village",
    "egyptian-village",
    "japanese-village",
    "kitsune-guardian",
]
for name in shots:
    path = Path("docs/screenshots") / f"{name}.png"
    image = Image.open(path).convert("RGB")
    mean = sum(ImageStat.Stat(image).mean) / 3.0
    print(f"{name}: {image.width}x{image.height}, mean brightness {mean:.1f}")
    assert image.width >= 1600 and image.height >= 900, f"{name} is too small"
    assert 25.0 <= mean <= 240.0, f"{name} brightness is out of range"
PY
