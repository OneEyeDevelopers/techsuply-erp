import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { API_URL } from '../core/config';
import { ContabilidadService } from './contabilidad.service';

describe('ContabilidadService', () => {
  let service: ContabilidadService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ContabilidadService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('consulta el mayor general con código de cuenta y rango de fechas', () => {
    service.consultarMayorGeneral('1101', '2026-12-01', '2026-12-31').subscribe();

    const req = httpMock.expectOne(
      (r) =>
        r.url === `${API_URL}/v1/contabilidad/mayor-general` &&
        r.params.get('codigoCuenta') === '1101' &&
        r.params.get('desde') === '2026-12-01' &&
        r.params.get('hasta') === '2026-12-31',
    );
    expect(req.request.method).toBe('GET');
    req.flush({ movimientos: [] });
  });

  it('envía POST para generar contraasiento de una póliza', () => {
    service.generarContraasiento(15, 'Reversa de prueba').subscribe();

    const req = httpMock.expectOne(`${API_URL}/v1/contabilidad/asientos/15/contraasiento`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ motivo: 'Reversa de prueba' });
    req.flush({ id: 16, numero: 'AS-000016' });
  });
});
