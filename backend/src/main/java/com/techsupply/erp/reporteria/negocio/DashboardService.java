package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.reporteria.api.DashboardRolDto;
import com.techsupply.erp.reporteria.api.KpiDashboardDto;
import com.techsupply.erp.reporteria.datos.DashboardConsultasRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private static final Set<String> ROLES_SOPORTADOS = Set.of(
            "ADMIN", "DIRECCION", "FINANZAS", "CONTABILIDAD",
            "VENTAS", "COMPRAS", "ALMACEN", "INVENTARIO", "LOGISTICA", "RRHH", "AUDITOR");

    private final DashboardConsultasRepository consultas;
    private final DashboardCache cache;
    private final ValidadorNegocio validador;
    private final Clock clock;

    @Autowired
    public DashboardService(DashboardConsultasRepository consultas,
            DashboardCache cache,
            ValidadorNegocio validador) {
        this(consultas, cache, validador, Clock.systemUTC());
    }

    DashboardService(DashboardConsultasRepository consultas,
            DashboardCache cache,
            ValidadorNegocio validador,
            Clock clock) {
        this.consultas = consultas;
        this.cache = cache;
        this.validador = validador;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public DashboardRolDto consultarPorRol(String rolSolicitado, LocalDate desde, LocalDate hasta) {
        validador.exigir(rolSolicitado != null && !rolSolicitado.isBlank(), "rol",
                "El rol del usuario es obligatorio para consultar el dashboard");
        String rol = normalizarRol(rolSolicitado);
        validador.exigir(ROLES_SOPORTADOS.contains(rol), "rol",
                "Rol no soportado para dashboard: " + rolSolicitado);

        LocalDate hoy = LocalDate.now(DashboardConsultasRepository.ZONA_MEXICO);
        LocalDate fechaDesde = desde != null ? desde : hoy.withDayOfMonth(1);
        LocalDate fechaHasta = hasta != null ? hasta : hoy;
        validador.exigir(!fechaHasta.isBefore(fechaDesde), "hasta",
                "La fecha final no puede ser anterior a la fecha inicial");

        return cache.obtenerOCalcular(rol, fechaDesde, fechaHasta,
                () -> construirDashboard(rol, fechaDesde, fechaHasta));
    }

    private DashboardRolDto construirDashboard(String rol, LocalDate desde, LocalDate hasta) {
        List<KpiDashboardDto> indicadores = switch (rol) {
            case "ADMIN", "DIRECCION" -> indicadoresDireccion(desde, hasta);
            case "FINANZAS", "CONTABILIDAD" -> indicadoresFinanzas(desde, hasta);
            case "VENTAS" -> indicadoresVentas(desde, hasta);
            case "COMPRAS" -> indicadoresCompras(desde, hasta);
            case "ALMACEN", "INVENTARIO", "LOGISTICA" -> indicadoresInventario(desde, hasta);
            case "RRHH" -> indicadoresRh(desde, hasta);
            case "AUDITOR" -> indicadoresAuditor(desde, hasta);
            default -> List.of();
        };
        return new DashboardRolDto(rol, desde, hasta, clock.instant(), false, indicadores);
    }

    private List<KpiDashboardDto> indicadoresDireccion(LocalDate desde, LocalDate hasta) {
        List<KpiDashboardDto> kpis = new ArrayList<>();
        kpis.add(KpiDashboardDto.moneda("ventasNetas", "Ventas netas del periodo (sin IVA)",
                consultas.sumarVentasNetasFacturadas(desde, hasta), "VENTAS"));
        kpis.add(KpiDashboardDto.moneda("totalFacturado", "Total facturado (con IVA)",
                consultas.sumarTotalFacturadoConImpuestos(desde, hasta), "VENTAS"));
        kpis.add(KpiDashboardDto.moneda("cobranzaRealizada", "Cobranza realizada del periodo",
                consultas.sumarCobranza(desde, hasta), "FINANZAS"));
        kpis.add(KpiDashboardDto.moneda("utilidadNeta", "Utilidad neta contable",
                consultas.calcularUtilidadNetaContable(desde, hasta), "CONTABILIDAD"));
        kpis.add(KpiDashboardDto.moneda("carteraVencida", "Cartera vencida por cobrar",
                consultas.sumarCarteraVencida(hasta), "FINANZAS"));
        kpis.add(KpiDashboardDto.moneda("cuentasPorPagar", "Cuentas por pagar pendientes",
                consultas.sumarCuentasPorPagarPendientes(), "COMPRAS"));
        kpis.add(KpiDashboardDto.moneda("valorInventario", "Valor total de inventario",
                consultas.sumarValorInventario(), "INVENTARIO"));
        kpis.add(KpiDashboardDto.conteo("ordenesCompraActivas", "Órdenes de compra activas",
                consultas.contarOrdenesCompraActivas(), "COMPRAS"));
        return kpis;
    }

    private List<KpiDashboardDto> indicadoresFinanzas(LocalDate desde, LocalDate hasta) {
        List<KpiDashboardDto> kpis = new ArrayList<>();
        kpis.add(KpiDashboardDto.moneda("efectivoDisponible", "Efectivo en bancos y caja",
                consultas.calcularSaldoEfectivoBancos(hasta), "TESORERIA"));
        kpis.add(KpiDashboardDto.moneda("ventasNetas", "Ventas netas del periodo (sin IVA)",
                consultas.sumarVentasNetasFacturadas(desde, hasta), "INGRESOS"));
        kpis.add(KpiDashboardDto.moneda("totalFacturado", "Total facturado (con IVA)",
                consultas.sumarTotalFacturadoConImpuestos(desde, hasta), "INGRESOS"));
        kpis.add(KpiDashboardDto.moneda("carteraPorCobrar", "Saldo por cobrar a clientes",
                consultas.sumarCarteraPorCobrarTotal(), "CXC"));
        kpis.add(KpiDashboardDto.moneda("carteraVencida", "Cartera vencida",
                consultas.sumarCarteraVencida(hasta), "CXC"));
        kpis.add(KpiDashboardDto.moneda("cuentasPorPagar", "Cuentas por pagar pendientes",
                consultas.sumarCuentasPorPagarPendientes(), "CXP"));
        kpis.add(KpiDashboardDto.moneda("utilidadNeta", "Resultado neto del periodo",
                consultas.calcularUtilidadNetaContable(desde, hasta), "CONTABILIDAD"));
        kpis.add(KpiDashboardDto.conteo("asientosPeriodo", "Asientos contables registrados",
                consultas.contarAsientosContables(desde, hasta), "CONTABILIDAD"));
        return kpis;
    }

    private List<KpiDashboardDto> indicadoresVentas(LocalDate desde, LocalDate hasta) {
        List<KpiDashboardDto> kpis = new ArrayList<>();
        kpis.add(KpiDashboardDto.moneda("ventasNetas", "Ventas netas del periodo (sin IVA)",
                consultas.sumarVentasNetasFacturadas(desde, hasta), "VENTAS"));
        kpis.add(KpiDashboardDto.moneda("totalFacturado", "Total facturado (con IVA)",
                consultas.sumarTotalFacturadoConImpuestos(desde, hasta), "VENTAS"));
        kpis.add(KpiDashboardDto.conteo("facturasEmitidas", "Facturas emitidas",
                consultas.contarFacturasEmitidas(desde, hasta), "VENTAS"));
        kpis.add(KpiDashboardDto.moneda("cobranzaRealizada", "Cobranza del periodo",
                consultas.sumarCobranza(desde, hasta), "COBRANZA"));
        kpis.add(KpiDashboardDto.moneda("carteraPorCobrar", "Saldo pendiente por cobrar",
                consultas.sumarCarteraPorCobrarTotal(), "COBRANZA"));
        kpis.add(KpiDashboardDto.conteo("ordenesVentaActivas", "Órdenes de venta activas",
                consultas.contarOrdenesVentaActivas(desde, hasta), "VENTAS"));
        kpis.add(KpiDashboardDto.conteo("cotizacionesPendientes", "Cotizaciones en seguimiento",
                consultas.contarCotizacionesPendientes(desde, hasta), "COMERCIAL"));
        return kpis;
    }

    private List<KpiDashboardDto> indicadoresCompras(LocalDate desde, LocalDate hasta) {
        List<KpiDashboardDto> kpis = new ArrayList<>();
        kpis.add(KpiDashboardDto.moneda("montoOrdenesCompra", "Monto en órdenes de compra",
                consultas.sumarOrdenesCompraPeriodo(desde, hasta), "COMPRAS"));
        kpis.add(KpiDashboardDto.conteo("ordenesCompraActivas", "Órdenes de compra activas",
                consultas.contarOrdenesCompraActivas(), "COMPRAS"));
        kpis.add(KpiDashboardDto.conteo("requisicionesPendientes", "Requisiciones pendientes",
                consultas.contarRequisicionesPendientes(), "COMPRAS"));
        kpis.add(KpiDashboardDto.conteo("recepcionesPeriodo", "Recepciones confirmadas",
                consultas.contarRecepcionesPeriodo(desde, hasta), "ABASTECIMIENTO"));
        kpis.add(KpiDashboardDto.moneda("cuentasPorPagar", "Cuentas por pagar pendientes",
                consultas.sumarCuentasPorPagarPendientes(), "FINANZAS"));
        return kpis;
    }

    private List<KpiDashboardDto> indicadoresInventario(LocalDate desde, LocalDate hasta) {
        List<KpiDashboardDto> kpis = new ArrayList<>();
        kpis.add(KpiDashboardDto.moneda("valorInventario", "Valor total de inventario",
                consultas.sumarValorInventario(), "INVENTARIO"));
        kpis.add(KpiDashboardDto.conteo("unidadesDisponibles", "Unidades disponibles en almacén",
                consultas.sumarUnidadesDisponibles(), "INVENTARIO"));
        kpis.add(KpiDashboardDto.conteo("alertasActivas", "Alertas activas de stock",
                consultas.contarAlertasInventarioActivas(), "ALERTAS"));
        kpis.add(KpiDashboardDto.conteo("movimientosPeriodo", "Movimientos de inventario del periodo",
                consultas.contarMovimientosInventario(desde, hasta), "OPERACION"));
        return kpis;
    }

    private List<KpiDashboardDto> indicadoresRh(LocalDate desde, LocalDate hasta) {
        List<KpiDashboardDto> kpis = new ArrayList<>();
        kpis.add(KpiDashboardDto.conteo("empleadosActivos", "Empleados activos",
                consultas.contarEmpleadosActivos(), "CAPITAL_HUMANO"));
        kpis.add(KpiDashboardDto.moneda("nominaNetaPeriodo", "Nómina neta del periodo",
                consultas.sumarNominaNetaPeriodo(desde, hasta), "NOMINA"));
        return kpis;
    }

    private List<KpiDashboardDto> indicadoresAuditor(LocalDate desde, LocalDate hasta) {
        List<KpiDashboardDto> kpis = new ArrayList<>();
        kpis.add(KpiDashboardDto.conteo("eventosAuditoria", "Eventos registrados en auditoría",
                consultas.contarEventosAuditoria(desde, hasta), "AUDITORIA"));
        kpis.add(KpiDashboardDto.conteo("asientosPeriodo", "Asientos contables del periodo",
                consultas.contarAsientosContables(desde, hasta), "CONTABILIDAD"));
        kpis.add(KpiDashboardDto.moneda("ventasNetas", "Ventas netas conciliadas (sin IVA)",
                consultas.sumarVentasNetasFacturadas(desde, hasta), "VENTAS"));
        kpis.add(KpiDashboardDto.conteo("alertasActivas", "Alertas operativas activas",
                consultas.contarAlertasInventarioActivas(), "CONTROL_INTERNO"));
        return kpis;
    }

    private static String normalizarRol(String rol) {
        String limpio = rol.trim().toUpperCase(Locale.ROOT);
        return limpio.startsWith("ROLE_") ? limpio.substring(5) : limpio;
    }
}
