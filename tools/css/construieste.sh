#!/usr/bin/env bash
# Reface stil.css din clasele Tailwind folosite în pagină + tema.css.
# Se rulează după ORICE clasă nouă în index.html / familie.js / apk.js / rugaciuni.js / autoscroll.js:
#   bash tools/css/construieste.sh          -> scrie stil.css
#   bash tools/css/construieste.sh verifica -> doar spune dacă stil.css e la zi
set -euo pipefail
cd "$(dirname "$0")"
ies=$(mktemp); trap 'rm -f "$ies"' EXIT
npx --yes tailwindcss@3.4.17 -c tailwind.config.js -i intrare.css -o "$ies" --minify 2>/dev/null
printf '/* Fișier generat de tools/css/construieste.sh — nu se editează direct */\n' | cat - "$ies" > "$ies.2"
if [ -f tema.css ]; then { echo; cat tema.css; } >> "$ies.2"; fi
if [ "${1:-}" = verifica ]; then
  if cmp -s "$ies.2" ../../stil.css; then echo "stil.css e la zi"; rm "$ies.2"; else echo "stil.css NU e la zi: rulează tools/css/construieste.sh"; rm "$ies.2"; exit 1; fi
else mv "$ies.2" ../../stil.css; chmod 644 ../../stil.css; echo "stil.css: $(wc -c < ../../stil.css) octeți"; fi
