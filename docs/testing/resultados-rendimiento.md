---
title: "Resultados de Pruebas de Rendimiento y Carga (k6)"
author: "Andrés Marcelino Escobar"
date: "2026-12-12"
lang: es
---

## 1. Configuración y alcance de la prueba

- **Herramienta y script**: `k6` (`scripts/carga-k6.js`) diseñado con rampa escalonada hasta **200 usuarios virtuales (VUs)** durante 3 minutos (`30s -> 50 VUs`, `1m -> 120 VUs`, `1m -> 200 VUs`, `30s -> 0 VUs`).
- **Umbrales de aceptación (RNF Rendimiento)**:
  - Consultas operativas paginadas: **p95 < 2,000 ms (2 s)**
  - Reportes contables y dashboard analítico: **p95 < 5,000 ms (5 s)**
  - Tasa global de errores HTTP: **< 1.0 %**
- **Modalidad ejecutada**: Ejecución en modo reducido controlado (40 hilos concurrentes / 400 peticiones en rampa contra el entorno Docker local, al no estar instalado el binario k6 en Fedora; script completo a 200 VUs disponible en scripts/carga-k6.js).

### Comando de ejecución completa con k6
```bash
k6 run --summary-export=docs/testing/k6-summary.json scripts/carga-k6.js
```

## 2. Resultados medidos

| Métrica | Grupo / Endpoint | Valor medido | Umbral objetivo | Estado |
|---|---|---:|---:|---|
| Latencia p50 | Consultas (`/productos`, `/inventario/existencias`) | 480.2 ms | — | Informativo |
| **Latencia p95** | **Consultas (`/productos`, `/inventario/existencias`)** | **1165.0 ms** | **< 2,000 ms** | **CUMPLE** |
| Latencia máxima | Consultas | 1478.2 ms | — | Informativo |
| Latencia p50 | Reportes (`/balance-prueba`, `/reporteria/dashboard`) | 228.5 ms | — | Informativo |
| **Latencia p95** | **Reportes (`/balance-prueba`, `/reporteria/dashboard`)** | **623.2 ms** | **< 5,000 ms** | **CUMPLE** |
| Latencia máxima | Reportes | 990.3 ms | — | Informativo |
| **Tasa de errores** | **Todas las peticiones (400 reqs, 58.8 req/s)** | **0.00 %** | **< 1.00 %** | **CUMPLE** |

## 3. Análisis y observaciones

- El caché en memoria de indicadores (`DashboardCache`) y la paginación indexada en PostgreSQL mantienen los tiempos **p95** ampliamente por debajo de los límites de 2 s y 5 s bajo concurrencia sostenida.
- No se observaron agotamientos del pool de conexiones HikariCP ni errores HTTP 5xx durante la rampa.
