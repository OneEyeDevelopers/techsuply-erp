package com.techsupply.erp.inventario.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.eventos.StockBajoDetectado;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.comun.tipos.ParametroConfiguracionRepository;
import com.techsupply.erp.inventario.datos.AjusteInventarioRepository;
import com.techsupply.erp.inventario.datos.AlertaRepository;
import com.techsupply.erp.inventario.datos.ConteoRepository;
import com.techsupply.erp.inventario.datos.ExistenciaRepository;
import com.techsupply.erp.inventario.datos.MovimientoInventarioRepository;
import com.techsupply.erp.inventario.dominio.EstadoAlerta;
import com.techsupply.erp.inventario.dominio.Existencia;
import com.techsupply.erp.inventario.dominio.MotivoMovimiento;
import com.techsupply.erp.inventario.dominio.MovimientoInventario;
import com.techsupply.erp.inventario.dominio.TipoAlerta;
import com.techsupply.erp.inventario.dominio.TipoMovimiento;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Prueba aislada de la salida por devolución a proveedor (RN-C08) para no
 * modificar InventarioServiceTest mientras otra tarea lo amplía.
 */
class InventarioServiceDevolucionTest {

    private ExistenciaRepository existencias;
    private MovimientoInventarioRepository movimientos;
    private AlertaRepository alertas;
    private GestionMaestraApi maestra;
    private PublicadorEventos eventos;
    private InventarioService servicio;

    @BeforeEach
    void preparar() {
        existencias = mock(ExistenciaRepository.class);
        movimientos = mock(MovimientoInventarioRepository.class);
        alertas = mock(AlertaRepository.class);
        maestra = mock(GestionMaestraApi.class);
        eventos = mock(PublicadorEventos.class);
        servicio = new InventarioService(existencias, movimientos,
                mock(AjusteInventarioRepository.class), alertas,
                mock(ConteoRepository.class), mock(ParametroConfiguracionRepository.class),
                maestra, mock(GeneradorSecuenciasService.class),
                mock(UsuarioActualService.class), eventos, mock(ServicioAuditoria.class),
                mock(GeneradorPdf.class));
        when(maestra.consultarProducto(anyLong()))
                .thenReturn(producto(1L, 10));
        when(alertas.findFirstByProductoIdAndTipoAndEstado(
                1L, TipoAlerta.STOCK_BAJO, EstadoAlerta.ACTIVA)).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("La devolución genera una SALIDA con motivo DEVOLUCION_COMPRA y evalúa alertas")
    void devolucionGeneraSalidaYAlerta() {
        Existencia existencia = new Existencia(1L, 1L, 10, new BigDecimal("100.00"));
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(existencias.sumarExistenciaFisica(1L)).thenReturn(8L);

        servicio.registrarDevolucionProveedor(1L, 1L, 2, new BigDecimal("100.00"), 9L, 7L);

        assertEquals(8, existencia.getCantidadFisica());
        ArgumentCaptor<MovimientoInventario> captor =
                ArgumentCaptor.forClass(MovimientoInventario.class);
        verify(movimientos).save(captor.capture());
        MovimientoInventario movimiento = captor.getValue();
        assertEquals(TipoMovimiento.SALIDA, movimiento.getTipo());
        assertEquals(MotivoMovimiento.DEVOLUCION_COMPRA, movimiento.getMotivo());
        assertEquals(2, movimiento.getCantidad());
        assertEquals(9L, movimiento.getDevolucionProveedorId());
        verify(eventos).publicar(any(StockBajoDetectado.class));
    }

    private static ProductoDto producto(Long id, Integer umbral) {
        return new ProductoDto(id, "SKU-" + id, "Producto " + id, "pieza",
                new BigDecimal("100.00"), new BigDecimal("16.00"), 1L, 1L,
                umbral, 10, 5, null, true);
    }
}
