package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.reporteria.api.CatalogoReporteDto;
import com.techsupply.erp.reporteria.api.ReporteGeneradoDto;
import com.techsupply.erp.reporteria.datos.ReportesConsultasRepository;
import com.techsupply.erp.reporteria.dominio.ReporteTabular;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportesExportablesService {

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static final List<CatalogoReporteDto> CATALOGO = List.of(
            new CatalogoReporteDto("REP-01", "Ventas por cliente", "VENTAS",
                    "Facturación, cobranza y saldo pendiente agrupado por cliente", true),
            new CatalogoReporteDto("REP-02", "Antigüedad de saldos por cobrar", "FINANZAS",
                    "Clasificación de cartera vencida por tramos de antigüedad (CxC)", true),
            new CatalogoReporteDto("REP-03", "Rotación de inventario", "INVENTARIO",
                    "Existencia actual, unidades desplazadas, valorización e índice de rotación", true),
            new CatalogoReporteDto("REP-04", "Balance de prueba", "CONTABILIDAD",
                    "Saldos iniciales, movimientos de cargos/abonos y saldos finales por cuenta", true),
            new CatalogoReporteDto("REP-05", "Estado de resultados", "CONTABILIDAD",
                    "Ingresos, costos y gastos operativos del periodo", true),
            new CatalogoReporteDto("REP-06", "Balance general", "CONTABILIDAD",
                    "Situación financiera de activos, pasivos y capital a fecha de corte", true),
            new CatalogoReporteDto("REP-07", "Flujo de caja (método directo)", "FINANZAS",
                    "Entradas y salidas reales de efectivo por categoría operativa", false),
            new CatalogoReporteDto("REP-08", "Antigüedad de cuentas por pagar", "COMPRAS",
                    "Obligaciones pendientes con proveedores clasificadas por vencimiento", false),
            new CatalogoReporteDto("REP-09", "Compras por proveedor", "COMPRAS",
                    "Órdenes de compra emitidas y monto acumulado por proveedor", false),
            new CatalogoReporteDto("REP-10", "Órdenes de venta del periodo", "VENTAS",
                    "Detalle operativo de pedidos de venta por canal y estado", false),
            new CatalogoReporteDto("REP-11", "Cotizaciones por estado", "VENTAS",
                    "Seguimiento comercial de cotizaciones emitidas y convertidas", false),
            new CatalogoReporteDto("REP-12", "Existencias valorizadas por almacén", "INVENTARIO",
                    "Inventario físico, reservado, costo promedio y valor total por almacén", false),
            new CatalogoReporteDto("REP-13", "Alertas activas de inventario", "INVENTARIO",
                    "Productos con stock bajo, agotado o próximo a caducar", false),
            new CatalogoReporteDto("REP-14", "Movimientos de inventario del periodo", "INVENTARIO",
                    "Resumen de entradas, salidas y ajustes de almacén", false),
            new CatalogoReporteDto("REP-15", "Nómina por departamento", "RH",
                    "Percepciones, deducciones y neto pagado por área organizacional", false),
            new CatalogoReporteDto("REP-16", "Bitácora de auditoría del periodo", "AUDITORIA",
                    "Resumen de eventos auditados por entidad y tipo de acción", false));

    private final ReportesConsultasRepository consultas;
    private final ExportadorCsv exportadorCsv;
    private final ExportadorPdf exportadorPdf;
    private final ValidadorNegocio validador;
    private final Clock clock;

    public ReportesExportablesService(ReportesConsultasRepository consultas,
            GeneradorPdf generadorPdf,
            ValidadorNegocio validador) {
        this(consultas, new ExportadorCsv(), new ExportadorPdf(generadorPdf), validador, Clock.systemUTC());
    }

    ReportesExportablesService(ReportesConsultasRepository consultas,
            ExportadorCsv exportadorCsv,
            ExportadorPdf exportadorPdf,
            ValidadorNegocio validador,
            Clock clock) {
        this.consultas = consultas;
        this.exportadorCsv = exportadorCsv;
        this.exportadorPdf = exportadorPdf;
        this.validador = validador;
        this.clock = clock;
    }

    public List<CatalogoReporteDto> listarCatalogo() {
        return CATALOGO;
    }

    @Transactional(readOnly = true)
    public ReporteGeneradoDto generar(String claveReporte, LocalDate desde, LocalDate hasta,
            String usuarioSolicitante) {
        ReporteTabular tabular = construirTabular(claveReporte, desde, hasta, usuarioSolicitante);
        return new ReporteGeneradoDto(
                tabular.clave(),
                tabular.titulo(),
                tabular.fechaGeneracion(),
                tabular.usuario(),
                tabular.parametros(),
                tabular.columnas(),
                tabular.filas(),
                tabular.leyenda());
    }

    @Transactional(readOnly = true)
    public byte[] exportar(String claveReporte, String formato, LocalDate desde, LocalDate hasta,
            String usuarioSolicitante) {
        validador.exigir(formato != null && !formato.isBlank(), "formato",
                "El formato de exportación es obligatorio (PDF o CSV)");
        String fmt = formato.trim().toUpperCase(Locale.ROOT);
        validador.exigir("PDF".equals(fmt) || "CSV".equals(fmt), "formato",
                "Formato no soportado: " + formato + ". Use PDF o CSV");

        ReporteTabular tabular = construirTabular(claveReporte, desde, hasta, usuarioSolicitante);
        return "PDF".equals(fmt)
                ? exportadorPdf.exportarTabular(tabular)
                : exportadorCsv.exportarTabular(tabular);
    }

    private ReporteTabular construirTabular(String claveReporte, LocalDate desde, LocalDate hasta,
            String usuarioSolicitante) {
        validador.exigir(claveReporte != null && !claveReporte.isBlank(), "clave",
                "La clave del reporte es obligatoria (REP-01 a REP-16)");
        String clave = claveReporte.trim().toUpperCase(Locale.ROOT);
        CatalogoReporteDto meta = CATALOGO.stream()
                .filter(c -> c.clave().equals(clave))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No existe el reporte " + claveReporte));

        LocalDate hoy = LocalDate.now(ReportesConsultasRepository.ZONA_MEXICO);
        LocalDate fechaDesde = desde != null ? desde : hoy.withDayOfMonth(1);
        LocalDate fechaHasta = hasta != null ? hasta : hoy;
        validador.exigir(!fechaHasta.isBefore(fechaDesde), "hasta",
                "La fecha final no puede ser anterior a la fecha inicial");

        String usuario = (usuarioSolicitante == null || usuarioSolicitante.isBlank())
                ? "sistema"
                : usuarioSolicitante.trim();
        String fechaGeneracion = ZonedDateTime.ofInstant(
                clock.instant(), ReportesConsultasRepository.ZONA_MEXICO).format(FORMATO_FECHA_HORA);

        Map<String, String> parametros = new LinkedHashMap<>();
        parametros.put("desde", fechaDesde.toString());
        parametros.put("hasta", fechaHasta.toString());

        List<String> columnas;
        List<List<String>> filas;

        switch (clave) {
            case "REP-01" -> {
                columnas = List.of("Cliente", "Facturas", "Subtotal", "IVA", "Total Facturado", "Cobrado", "Saldo");
                filas = consultas.ventasPorCliente(fechaDesde, fechaHasta);
            }
            case "REP-02" -> {
                parametros.clear();
                parametros.put("fechaCorte", fechaHasta.toString());
                columnas = List.of("Cliente", "Factura", "Emisión", "Vencimiento", "Días vencidos", "Tramo", "Saldo");
                filas = consultas.antiguedadSaldosCxc(fechaHasta);
            }
            case "REP-03" -> {
                columnas = List.of("SKU", "Producto", "Existencia actual", "Salidas periodo", "Valor inventario", "Índice rotación");
                filas = consultas.rotacionInventario(fechaDesde, fechaHasta);
            }
            case "REP-04" -> {
                columnas = List.of("Código", "Cuenta contable", "Tipo", "Saldo inicial", "Cargos (Debe)", "Abonos (Haber)", "Saldo final");
                filas = consultas.balancePrueba(fechaDesde, fechaHasta);
            }
            case "REP-05" -> {
                columnas = List.of("Rubro", "Código", "Cuenta contable", "Importe");
                filas = consultas.estadoResultados(fechaDesde, fechaHasta);
            }
            case "REP-06" -> {
                parametros.clear();
                parametros.put("fechaCorte", fechaHasta.toString());
                columnas = List.of("Clasificación", "Código", "Cuenta contable", "Saldo acumulado");
                filas = consultas.balanceGeneral(fechaHasta);
            }
            case "REP-07" -> {
                columnas = List.of("Origen operativo", "Entradas efectivo", "Salidas efectivo", "Flujo neto");
                filas = consultas.flujoCajaDirecto(fechaDesde, fechaHasta);
            }
            case "REP-08" -> {
                parametros.clear();
                parametros.put("fechaCorte", fechaHasta.toString());
                columnas = List.of("Proveedor", "Recepción", "Vencimiento", "Días vencidos", "Tramo", "Saldo");
                filas = consultas.antiguedadCxp(fechaHasta);
            }
            case "REP-09" -> {
                columnas = List.of("Proveedor", "Órdenes de compra", "Monto total");
                filas = consultas.comprasPorProveedor(fechaDesde, fechaHasta);
            }
            case "REP-10" -> {
                columnas = List.of("Folio OV", "Cliente", "Canal", "Estado", "Total");
                filas = consultas.ordenesVentaPeriodo(fechaDesde, fechaHasta);
            }
            case "REP-11" -> {
                columnas = List.of("Estado", "Cantidad", "Monto total");
                filas = consultas.cotizacionesPorEstado(fechaDesde, fechaHasta);
            }
            case "REP-12" -> {
                parametros.clear();
                parametros.put("fechaCorte", fechaHasta.toString());
                columnas = List.of("Almacén", "SKU", "Producto", "Física", "Reservada", "Costo promedio", "Valor total");
                filas = consultas.existenciasValorizadas();
            }
            case "REP-13" -> {
                parametros.clear();
                parametros.put("estado", "ACTIVA");
                columnas = List.of("ID Alerta", "Tipo", "SKU", "Producto", "Estado");
                filas = consultas.alertasInventarioActivas();
            }
            case "REP-14" -> {
                columnas = List.of("Tipo movimiento", "SKU", "Producto", "Operaciones", "Unidades");
                filas = consultas.movimientosInventarioPeriodo(fechaDesde, fechaHasta);
            }
            case "REP-15" -> {
                columnas = List.of("Departamento", "Recibos", "Percepciones brutas", "Deducciones", "Neto pagado");
                filas = consultas.nominaPorDepartamento(fechaDesde, fechaHasta);
            }
            case "REP-16" -> {
                columnas = List.of("Entidad", "Acción", "Eventos registrados");
                filas = consultas.bitacoraAuditoriaPeriodo(fechaDesde, fechaHasta);
            }
            default -> throw new NoSuchElementException("Reporte no implementado: " + clave);
        }

        return new ReporteTabular(
                meta.clave(),
                meta.nombre(),
                fechaGeneracion,
                usuario,
                parametros,
                columnas,
                filas,
                ReporteTabular.LEYENDA_OFICIAL);
    }
}
