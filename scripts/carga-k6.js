import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const PASSWORD = __ENV.K6_PASSWORD || 'password123';

const latenciaConsultas = new Trend('latencia_consultas', true);
const latenciaReportes = new Trend('latencia_reportes', true);
const tasaErrores = new Rate('tasa_errores');

export const options = {
  stages: [
    { duration: '30s', target: 50 },   // Calentamiento
    { duration: '1m',  target: 120 },  // Carga media
    { duration: '1m',  target: 200 },  // Pico objetivo: 200 VUs
    { duration: '30s', target: 0 },    // Enfriamiento
  ],
  thresholds: {
    latencia_consultas: ['p(95)<2000'], // Umbral consultas: p95 < 2 s
    latencia_reportes:  ['p(95)<5000'], // Umbral reportes: p95 < 5 s
    tasa_errores:       ['rate<0.01'],  // Errores < 1 %
  },
};

export function setup() {
  const res = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    JSON.stringify({ username: 'carlos_contabilidad', password: PASSWORD }),
    { headers: { 'Content-Type': 'application/json' } }
  );
  check(res, { 'login setup 200': (r) => r.status === 200 });
  return { token: res.json('accessToken') };
}

export default function (data) {
  const params = {
    headers: { Authorization: `Bearer ${data.token}` },
  };

  // 1. Consultas operativas (umbral p95 < 2000 ms)
  const rProd = http.get(`${BASE_URL}/api/v1/productos?size=20`, params);
  latenciaConsultas.add(rProd.timings.duration);
  const okProd = check(rProd, { 'productos 200': (r) => r.status === 200 });

  const rInv = http.get(`${BASE_URL}/api/v1/inventario/existencias?size=20`, params);
  latenciaConsultas.add(rInv.timings.duration);
  const okInv = check(rInv, { 'existencias 200': (r) => r.status === 200 });

  // 2. Reportes financieros y dashboard (umbral p95 < 5000 ms)
  const rBal = http.get(
    `${BASE_URL}/api/v1/contabilidad/balance-prueba?desde=2026-01-01&hasta=2026-12-31`,
    params
  );
  latenciaReportes.add(rBal.timings.duration);
  const okBal = check(rBal, { 'balance-prueba 200': (r) => r.status === 200 });

  const rDash = http.get(`${BASE_URL}/api/v1/reporteria/dashboard?rol=FINANZAS`, params);
  latenciaReportes.add(rDash.timings.duration);
  const okDash = check(rDash, { 'dashboard 200': (r) => r.status === 200 });

  tasaErrores.add(!(okProd && okInv && okBal && okDash));
  sleep(0.5);
}
