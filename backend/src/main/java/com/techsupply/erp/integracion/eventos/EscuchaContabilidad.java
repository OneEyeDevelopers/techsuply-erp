package com.techsupply.erp.integracion.eventos;

import com.techsupply.erp.compras.api.ComprasApi;
import com.techsupply.erp.comun.eventos.AjusteAutorizado;
import com.techsupply.erp.comun.eventos.DevolucionRegistrada;
import com.techsupply.erp.comun.eventos.EventoDominio;
import com.techsupply.erp.comun.eventos.FacturaEmitida;
import com.techsupply.erp.comun.eventos.NominaAprobada;
import com.techsupply.erp.comun.eventos.NominaPagada;
import com.techsupply.erp.comun.eventos.PagoRegistrado;
import com.techsupply.erp.comun.eventos.RecepcionConfirmada;
import com.techsupply.erp.comun.eventos.RemisionEmitida;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.contabilidad.api.ContabilidadApi;
import com.techsupply.erp.contabilidad.api.PartidaInputDto;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.inventario.dominio.TipoAjuste;
import com.techsupply.erp.ventas.api.VentasApi;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Genera los asientos contables automáticos de la tabla 4.5.2 del SRS a partir
 * de los eventos de dominio publicados por Compras, Inventario y Ventas.
 */
@Component
public class EscuchaContabilidad {

    private static final String CTA_BANCOS = "1101";
    private static final String CTA_CLIENTES = "1102";
    private static final String CTA_INVENTARIOS = "1103";
    private static final String CTA_IVA_ACREDITABLE = "1104";
    private static final String CTA_PROVEEDORES = "2101";
    private static final String CTA_IVA_TRASLADADO = "2102";
    private static final String CTA_VENTAS = "4101";
    private static final String CTA_COSTO_VENTAS = "5101";
    private static final String CTA_AJUSTES_INVENTARIO = "5102";

    private final ContabilidadApi contabilidadApi;
    private final ComprasApi comprasApi;
    private final InventarioApi inventarioApi;
    private final VentasApi ventasApi;
    private final UsuarioActualService usuarioActual;

    public EscuchaContabilidad() {
        this(null, null, null, null, null);
    }

    @Autowired
    public EscuchaContabilidad(ContabilidadApi contabilidadApi,
            ComprasApi comprasApi,
            InventarioApi inventarioApi,
            VentasApi ventasApi,
            UsuarioActualService usuarioActual) {
        this.contabilidadApi = contabilidadApi;
        this.comprasApi = comprasApi;
        this.inventarioApi = inventarioApi;
        this.ventasApi = ventasApi;
        this.usuarioActual = usuarioActual;
    }

    @EventListener
    @Transactional
    public void contabilizarRecepcion(RecepcionConfirmada evento) {
        require(evento);
        requireDependencias(contabilidadApi, comprasApi);
        var recepcion = comprasApi.consultarRecepcion(evento.recepcionId());
        List<PartidaInputDto> partidas = new ArrayList<>();
        partidas.add(PartidaInputDto.cargo(CTA_INVENTARIOS, recepcion.base()));
        if (recepcion.iva().signum() > 0) {
            partidas.add(PartidaInputDto.cargo(CTA_IVA_ACREDITABLE, recepcion.iva()));
        }
        partidas.add(PartidaInputDto.abono(CTA_PROVEEDORES, recepcion.total()));

        contabilidadApi.registrarAsiento(
                "RECEPCION",
                recepcion.recepcionId(),
                recepcion.numero(),
                evento.ocurridoEn(),
                "Recepción de mercancía " + recepcion.numero(),
                usuarioActualOFallback(),
                partidas);
    }

    @EventListener
    @Transactional
    public void contabilizarDevolucion(DevolucionRegistrada evento) {
        require(evento);
        requireDependencias(contabilidadApi, comprasApi);
        var devolucion = comprasApi.consultarDevolucion(evento.devolucionId());
        List<PartidaInputDto> partidas = new ArrayList<>();
        partidas.add(PartidaInputDto.cargo(CTA_PROVEEDORES, devolucion.total()));
        partidas.add(PartidaInputDto.abono(CTA_INVENTARIOS, devolucion.base()));
        if (devolucion.iva().signum() > 0) {
            partidas.add(PartidaInputDto.abono(CTA_IVA_ACREDITABLE, devolucion.iva()));
        }

        contabilidadApi.registrarAsiento(
                "DEVOLUCION_PROVEEDOR",
                devolucion.devolucionId(),
                devolucion.numero(),
                evento.ocurridoEn(),
                "Devolución a proveedor " + devolucion.numero(),
                usuarioActualOFallback(),
                partidas);
    }

    @EventListener
    @Transactional
    public void contabilizarRemision(RemisionEmitida evento) {
        require(evento);
        requireDependencias(contabilidadApi, ventasApi);
        var remision = ventasApi.consultarRemisionContable(evento.remisionId());
        if (remision.costoTotal().signum() <= 0) {
            return;
        }
        List<PartidaInputDto> partidas = List.of(
                PartidaInputDto.cargo(CTA_COSTO_VENTAS, remision.costoTotal()),
                PartidaInputDto.abono(CTA_INVENTARIOS, remision.costoTotal()));

        contabilidadApi.registrarAsiento(
                "REMISION",
                remision.remisionId(),
                remision.numero(),
                evento.ocurridoEn(),
                "Costo de venta remisión " + remision.numero(),
                usuarioActualOFallback(),
                partidas);
    }

    @EventListener
    @Transactional
    public void contabilizarFactura(FacturaEmitida evento) {
        require(evento);
        requireDependencias(contabilidadApi, ventasApi);
        var factura = ventasApi.consultarFacturaContable(evento.facturaId());
        List<PartidaInputDto> partidas = new ArrayList<>();
        partidas.add(PartidaInputDto.cargo(CTA_CLIENTES, factura.total()));
        partidas.add(PartidaInputDto.abono(CTA_VENTAS, factura.base()));
        if (factura.iva().signum() > 0) {
            partidas.add(PartidaInputDto.abono(CTA_IVA_TRASLADADO, factura.iva()));
        }

        contabilidadApi.registrarAsiento(
                "FACTURA",
                factura.facturaId(),
                factura.numero(),
                evento.ocurridoEn(),
                "Factura de venta " + factura.numero(),
                usuarioActualOFallback(),
                partidas);
    }

    @EventListener
    @Transactional
    public void contabilizarPago(PagoRegistrado evento) {
        require(evento);
        requireDependencias(contabilidadApi, ventasApi);
        var pago = ventasApi.consultarPagoContable(evento.pagoId());
        List<PartidaInputDto> partidas = List.of(
                PartidaInputDto.cargo(CTA_BANCOS, pago.monto()),
                PartidaInputDto.abono(CTA_CLIENTES, pago.monto()));

        contabilidadApi.registrarAsiento(
                "PAGO_CLIENTE",
                pago.pagoId(),
                pago.facturaNumero(),
                evento.ocurridoEn(),
                "Cobro de factura " + pago.facturaNumero(),
                usuarioActualOFallback(),
                partidas);
    }

    @EventListener
    @Transactional
    public void contabilizarAjuste(AjusteAutorizado evento) {
        require(evento);
        requireDependencias(contabilidadApi, inventarioApi);
        var ajuste = inventarioApi.consultarAjuste(evento.ajusteId());
        BigDecimal monto = ajuste.monto();
        if (monto == null || monto.signum() <= 0) {
            return;
        }
        List<PartidaInputDto> partidas = ajuste.tipo() == TipoAjuste.POSITIVO
                ? List.of(
                        PartidaInputDto.cargo(CTA_INVENTARIOS, monto),
                        PartidaInputDto.abono(CTA_AJUSTES_INVENTARIO, monto))
                : List.of(
                        PartidaInputDto.cargo(CTA_AJUSTES_INVENTARIO, monto),
                        PartidaInputDto.abono(CTA_INVENTARIOS, monto));

        contabilidadApi.registrarAsiento(
                "AJUSTE_INVENTARIO",
                ajuste.ajusteId(),
                ajuste.numero(),
                evento.ocurridoEn(),
                "Ajuste de inventario " + ajuste.numero(),
                usuarioActualOFallback(),
                partidas);
    }

    @EventListener
    public void contabilizarNominaAprobada(NominaAprobada evento) {
        require(evento);
    }

    @EventListener
    public void contabilizarNominaPagada(NominaPagada evento) {
        require(evento);
    }

    /**
     * Resuelve el usuario autenticado en el contexto HTTP actual; cuando el evento
     * proviene de un proceso automático o tarea programada sin sesión activa, utiliza
     * la cuenta técnica de sistema (ID 1).
     */
    private Long usuarioActualOFallback() {
        if (usuarioActual == null) {
            return 1L;
        }
        try {
            return usuarioActual.id();
        } catch (IllegalStateException ex) {
            return 1L;
        }
    }

    private static void require(EventoDominio evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento es obligatorio");
        }
    }

    private static void requireDependencias(Object... deps) {
        for (Object d : deps) {
            if (d == null) {
                throw new IllegalStateException("Dependencia requerida no configurada en EscuchaContabilidad");
            }
        }
    }
}
