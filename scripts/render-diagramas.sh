#!/usr/bin/env bash
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
FUENTES="$RAIZ/diagrams/plantuml"
SALIDA="$RAIZ/diagrams/rendered"

# Sin argumentos regenera todo; con argumentos solo esos (ej. clases/compras)
if [ "$#" -gt 0 ]; then
  ARCHIVOS=()
  for d in "$@"; do ARCHIVOS+=("$FUENTES/$d.puml"); done
else
  mapfile -t ARCHIVOS < <(find "$FUENTES" -name '*.puml' | sort)
fi

for f in "${ARCHIVOS[@]}"; do
  tipo="$(basename "$(dirname "$f")")"
  mkdir -p "$SALIDA/$tipo"
  echo "→ $tipo/$(basename "$f")"
  plantuml -tpng -tsvg -o "$SALIDA/$tipo" "$f"
done
