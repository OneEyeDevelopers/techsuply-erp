#!/usr/bin/env bash
# Genera los PDF de la documentación a partir de su Markdown.
# Requisitos: pandoc y Google Chrome o Chromium (modo sin interfaz).
# Uso: scripts/generar-pdf.sh            (todos los documentos)
#      scripts/generar-pdf.sh SAD diagramas   (solo los indicados)
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
CSS="$RAIZ/scripts/pdf/documento.css"

# nombre | archivo Markdown | página (@page) | CSS adicional del documento
DOCUMENTOS=(
  "SRS|docs/requirements/SRS.md|size: letter; margin: 1.8cm 1.6cm|img { max-height: 20cm; }"
  "SAD|docs/architecture/SAD.md|size: letter; margin: 1.8cm 1.6cm|img { max-height: 20cm; }"
  "modelo-er|docs/database/modelo-er.md|size: letter; margin: 1.8cm 1.6cm|img { max-height: 20cm; }"
  "matriz-componentes|docs/architecture/matriz-componentes.md|size: letter landscape; margin: 1.5cm|table { font-size: 7.5pt; } td code { font-size: 0.85em; }"
  "diagramas|docs/architecture/diagramas.md|size: A4 landscape; margin: 1.2cm|body img { max-height: 12.5cm; }"
)

CHROME="${CHROME:-}"
if [ -z "$CHROME" ]; then
  for c in google-chrome google-chrome-stable chromium chromium-browser; do
    if command -v "$c" >/dev/null 2>&1; then CHROME="$c"; break; fi
  done
fi
command -v pandoc >/dev/null 2>&1 || { echo "Falta pandoc" >&2; exit 1; }
[ -n "$CHROME" ] || { echo "Falta Google Chrome o Chromium (o la variable CHROME)" >&2; exit 1; }

TEMPORALES=()
limpiar() { [ "${#TEMPORALES[@]}" -gt 0 ] && rm -f "${TEMPORALES[@]}"; return 0; }
trap limpiar EXIT

# Perfil temporal de Chrome para no tocar el del usuario.
PERFIL="$(mktemp -d)"
trap 'limpiar; rm -rf "$PERFIL"' EXIT

for entrada in "${DOCUMENTOS[@]}"; do
  IFS='|' read -r nombre md pagina extra <<< "$entrada"
  if [ "$#" -gt 0 ] && [[ ! " $* " == *" $nombre "* ]]; then continue; fi

  origen="$RAIZ/$md"
  dir="$(dirname "$origen")"
  base="$(basename "$origen" .md)"
  # El HTML se escribe junto al Markdown para que sus rutas relativas de imágenes funcionen.
  html="$dir/.$base.pdf.html"
  pagina_css="$dir/.$base.pagina.css"
  pdf="$dir/$base.pdf"
  TEMPORALES+=("$html" "$pagina_css")

  printf '@page { %s; }\n%s\n' "$pagina" "$extra" > "$pagina_css"
  titulo="$(grep -m1 '^# ' "$origen" | sed 's/^# //')"

  echo "→ $md"
  pandoc "$origen" \
    --from markdown+gfm_auto_identifiers+pipe_tables+raw_html+lists_without_preceding_blankline-implicit_figures \
    --columns=100000 \
    --to html5 --standalone \
    --metadata pagetitle="$titulo" \
    --metadata lang=es \
    --css "$CSS" --css "$pagina_css" \
    --output "$html"

  "$CHROME" --headless --disable-gpu \
    --user-data-dir="$PERFIL" \
    --no-pdf-header-footer \
    --run-all-compositor-stages-before-draw \
    --virtual-time-budget=10000 \
    --print-to-pdf="$pdf" \
    "file://$html" 2>/dev/null

  echo "  $(realpath --relative-to="$RAIZ" "$pdf")"
done
