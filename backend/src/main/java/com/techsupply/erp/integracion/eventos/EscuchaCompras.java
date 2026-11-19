package com.techsupply.erp.integracion.eventos;

import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.DetalleRequisicion;
import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import com.techsupply.erp.compras.dominio.Requisicion;
import com.techsupply.erp.comun.eventos.StockBajoDetectado;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import java.util.List;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * RF-008: cuando el inventario detecta stock bajo, Compras genera una
 * requisición automática con la cantidad de reorden configurada.
 */
@Component
public class EscuchaCompras {

    private final RequisicionRepository requisicionRepository;
    private final GestionMaestraApi gestionMaestra;
    private final GeneradorSecuenciasService generadorSecuencias;
    private final UsuarioActualService usuarioActual;
    private final ServicioNotificaciones notificaciones;

    public EscuchaCompras(RequisicionRepository requisicionRepository,
            GestionMaestraApi gestionMaestra,
            GeneradorSecuenciasService generadorSecuencias,
            UsuarioActualService usuarioActual,
            ServicioNotificaciones notificaciones) {
        this.requisicionRepository = requisicionRepository;
        this.gestionMaestra = gestionMaestra;
        this.generadorSecuencias = generadorSecuencias;
        this.usuarioActual = usuarioActual;
        this.notificaciones = notificaciones;
    }

    @EventListener
    @Transactional
    public void crearRequisicion(StockBajoDetectado evento) {
        if (evento == null || evento.productoId() == null) {
            throw new IllegalArgumentException("El evento es obligatorio");
        }
        // RN-C02: no duplicar si ya existe una requisición abierta para el producto.
        boolean abierta = requisicionRepository
                .findFirstByDetalles_ProductoIdAndEstadoIn(evento.productoId(),
                        List.of(EstadoRequisicion.PENDIENTE, EstadoRequisicion.APROBADA))
                .isPresent();
        if (abierta) {
            return;
        }
        var producto = gestionMaestra.consultarProducto(evento.productoId());
        if (producto.cantidadReorden() == null) {
            // CA-001.2-2: sin cantidad de reorden no se genera; la advertencia
            // de configuración incompleta se muestra en el módulo de inventario.
            return;
        }
        Requisicion requisicion = new Requisicion(
                generadorSecuencias.generarFolio("REQUISICION", "REQ"), usuarioActualOFallback());
        requisicion.agregarDetalle(
                new DetalleRequisicion(evento.productoId(), producto.cantidadReorden()));
        Requisicion guardada = requisicionRepository.save(requisicion);
        notificaciones.notificar("COMPRAS",
                "Stock bajo: requisición " + guardada.getNumero()
                        + " generada para " + producto.sku());
    }

    private Long usuarioActualOFallback() {
        try {
            return usuarioActual.id();
        } catch (IllegalStateException excepcion) {
            // Operaciones de sistema (sin usuario HTTP): se atribuye al usuario 1.
            return 1L;
        }
    }
}
