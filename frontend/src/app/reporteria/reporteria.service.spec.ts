import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { API_URL } from '../core/config';
import { ReporteriaService } from './reporteria.service';

describe('ReporteriaService', () => {
  let service: ReporteriaService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ReporteriaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('consulta dashboard por periodo y rol opcional', () => {
    service.consultarDashboard('2026-12-01', '2026-12-31', 'FINANZAS').subscribe();

    const req = httpMock.expectOne(
      (r) =>
        r.url === `${API_URL}/v1/reporteria/dashboard` &&
        r.params.get('desde') === '2026-12-01' &&
        r.params.get('hasta') === '2026-12-31' &&
        r.params.get('rol') === 'FINANZAS',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ rol: 'FINANZAS', indicadores: [] });
  });

  it('solicita exportación binaria PDF de un reporte del catálogo', () => {
    service.descargarReporte('REP-01', 'PDF', '2026-12-01', '2026-12-31').subscribe();

    const req = httpMock.expectOne(
      (r) =>
        r.url === `${API_URL}/v1/reporteria/reportes/REP-01/exportar` &&
        r.params.get('formato') === 'PDF',
    );
    expect(req.request.method).toBe('GET');
    expect(req.request.responseType).toBe('blob');
    req.flush(new Blob(['%PDF-1.4'], { type: 'application/pdf' }));
  });
});
