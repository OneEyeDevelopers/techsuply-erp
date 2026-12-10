import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import { FacturaVenta, PagoFactura, RegistrarPagoInput } from '../shared/modelos';

@Injectable({ providedIn: 'root' })
export class FacturasService {
  private readonly http = inject(HttpClient);

  listar() {
    return this.http.get<FacturaVenta[]>(`${API_URL}/facturas`);
  }

  obtener(id: number) {
    return this.http.get<FacturaVenta>(`${API_URL}/facturas/${id}`);
  }

  emitirDesdeRemision(remisionId: number) {
    return this.http.post<FacturaVenta>(`${API_URL}/facturas/desde-remision/${remisionId}`, {});
  }

  registrarPago(facturaId: number, entrada: RegistrarPagoInput) {
    return this.http.post<PagoFactura>(`${API_URL}/facturas/${facturaId}/pagos`, entrada);
  }
}
