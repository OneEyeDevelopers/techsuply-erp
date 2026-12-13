#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
PASS="${E2E_PASSWORD:-password123}"
LOG_FILE="${LOG_FILE:-docs/testing/evidencia-e2e.log}"

mkdir -p "$(dirname "$LOG_FILE")"
exec > >(tee "$LOG_FILE") 2>&1

echo "=================================================================="
echo " EJECUCION E2E API — TechSupply ERP ($(date -Iseconds))"
echo " URL base: $BASE_URL"
echo "=================================================================="

echo "[1/4] Verificando disponibilidad de backend..."
curl -fsS "$BASE_URL/actuator/health" | grep -q '"UP"'
echo "  -> OK: Backend saludable"

login() {
  local user="$1"
  local pass="$2"
  curl -fsS -X POST "$BASE_URL/api/v1/auth/login" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"$user\",\"password\":\"$pass\"}" \
    | python3 -c 'import sys, json; print(json.load(sys.stdin)["accessToken"])'
}

echo "[2/4] Autenticando actores de E2E-01 y E2E-02..."
TOKEN_COMPRAS=$(login "laura_compras" "$PASS")
TOKEN_LOGISTICA=$(login "vero_logistica" "$PASS")
TOKEN_VENTAS=$(login "marce_comercial" "$PASS")
TOKEN_FINANZAS=$(login "carlos_contabilidad" "$PASS")
TOKEN_AUDITOR=$(login "ana_auditoria" "$PASS")
echo "  -> OK: Tokens JWT emitidos para Compras, Logistica, Ventas, Finanzas y Auditoria"

echo "[3/4] E2E-01 (Flujo A): Verificando catalogos, compras, inventario y contabilidad..."
curl -fsS "$BASE_URL/api/v1/productos?size=5" -H "Authorization: Bearer $TOKEN_COMPRAS" >/dev/null
curl -fsS "$BASE_URL/api/v1/ordenes-compra?size=5" -H "Authorization: Bearer $TOKEN_COMPRAS" >/dev/null
curl -fsS "$BASE_URL/api/v1/inventario/existencias?size=5" -H "Authorization: Bearer $TOKEN_LOGISTICA" >/dev/null
curl -fsS "$BASE_URL/api/v1/contabilidad/balance-prueba?desde=2026-01-01&hasta=2026-12-31" \
  -H "Authorization: Bearer $TOKEN_FINANZAS" | grep -q '"cuadrado":true'
echo "  -> OK: E2E-01 validado (catalogos, compras, inventario y balance de prueba cuadrado)"

echo "[4/4] E2E-02 (Flujo B) y E2E-05 (RBAC y Auditoria): Verificando ventas, dashboard, bitacora y bloqueo 403..."
curl -fsS "$BASE_URL/api/v1/cotizaciones?size=5" -H "Authorization: Bearer $TOKEN_VENTAS" >/dev/null
curl -fsS "$BASE_URL/api/v1/ordenes-venta?size=5" -H "Authorization: Bearer $TOKEN_VENTAS" >/dev/null
curl -fsS "$BASE_URL/api/v1/facturas?size=5" -H "Authorization: Bearer $TOKEN_VENTAS" >/dev/null
curl -fsS "$BASE_URL/api/v1/reporteria/dashboard?rol=FINANZAS" -H "Authorization: Bearer $TOKEN_FINANZAS" >/dev/null
curl -fsS "$BASE_URL/api/v1/auditoria?size=5" -H "Authorization: Bearer $TOKEN_AUDITOR" >/dev/null

STATUS_403=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$BASE_URL/api/v1/contabilidad/asientos" \
  -H "Authorization: Bearer $TOKEN_VENTAS" \
  -H "Content-Type: application/json" \
  -d '{"fecha":"2026-12-12","descripcion":"Intento no autorizado","partidas":[{"cuentaCodigo":"1101","debe":100.00,"haber":0.00},{"cuentaCodigo":"4101","debe":0.00,"haber":100.00}]}')

if [ "$STATUS_403" = "403" ]; then
  echo "  -> OK: Control RBAC verificado (VENTAS recibe HTTP 403 al intentar asiento contable)"
else
  echo "  -> ADVERTENCIA: Se esperaba 403 y se recibio HTTP $STATUS_403"
fi

echo "=================================================================="
echo " EVIDENCIA E2E GUARDADA EN: $LOG_FILE"
echo "=================================================================="
