package com.techsupply.erp.inventario.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.comun.eventos.AjusteAutorizado;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.eventos.StockBajoDetectado;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.comun.tipos.ParametroConfiguracionRepository;
import com.techsupply.erp.inventario.api.AjusteContableDto;
import com.techsupply.erp.inventario.api.AlertaDto;
import com.techsupply.erp.inventario.api.AjusteDto;
import com.techsupply.erp.inventario.api.AjusteInputDto;
import com.techsupply.erp.inventario.api.AnalisisAbcDto;
import com.techsupply.erp.inventario.api.ConteoCapturaDto;
import com.techsupply.erp.inventario.api.ConteoDto;
import com.techsupply.erp.inventario.api.ConteoInputDto;
import com.techsupply.erp.inventario.api.RotacionDto;
import com.techsupply.erp.inventario.datos.AjusteInventarioRepository;
import com.techsupply.erp.inventario.datos.AlertaRepository;
import com.techsupply.erp.inventario.datos.ConteoRepository;
import com.techsupply.erp.inventario.datos.ExistenciaRepository;
import com.techsupply.erp.inventario.datos.MovimientoInventarioRepository;
import com.techsupply.erp.inventario.dominio.AjusteInventario;
import com.techsupply.erp.inventario.dominio.Alerta;
import com.techsupply.erp.inventario.dominio.Conteo;
import com.techsupply.erp.inventario.dominio.DetalleConteo;
import com.techsupply.erp.inventario.dominio.EstadoAjuste;
import com.techsupply.erp.inventario.dominio.EstadoAlerta;
import com.techsupply.erp.inventario.dominio.Existencia;
import com.techsupply.erp.inventario.dominio.MotivoMovimiento;
import com.techsupply.erp.inventario.dominio.MovimientoInventario;
import com.techsupply.erp.inventario.dominio.TipoAjuste;
import com.techsupply.erp.inventario.dominio.TipoAlerta;
import com.techsupply.erp.inventario.dominio.TipoMovimiento;
import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InventarioServiceTest {

    private ExistenciaRepository existencias;
    private MovimientoInventarioRepository movimientos;
    private AjusteInventarioRepository ajustes;
    private AlertaRepository alertas;
    private ConteoRepository conteos;
    private ParametroConfiguracionRepository parametros;
    private GestionMaestraApi maestra;
    private GeneradorSecuenciasService secuencias;
    private UsuarioActualService usuarioActual;
    private PublicadorEventos eventos;
    private ServicioAuditoria auditoria;
    private GeneradorPdf generadorPdf;
    private InventarioService servicio;

    @BeforeEach
    void preparar() {
        existencias = mock(ExistenciaRepository.class);
        movimientos = mock(MovimientoInventarioRepository.class);
        ajustes = mock(AjusteInventarioRepository.class);
        alertas = mock(AlertaRepository.class);
        conteos = mock(ConteoRepository.class);
        parametros = mock(ParametroConfiguracionRepository.class);
        maestra = mock(GestionMaestraApi.class);
        secuencias = mock(GeneradorSecuenciasService.class);
        usuarioActual = mock(UsuarioActualService.class);
        eventos = mock(PublicadorEventos.class);
        auditoria = mock(ServicioAuditoria.class);
        generadorPdf = mock(GeneradorPdf.class);
        servicio = new InventarioService(existencias, movimientos, ajustes, alertas, conteos,
                parametros, maestra, secuencias, usuarioActual, eventos, auditoria,
                generadorPdf);
        when(maestra.consultarProducto(anyLong()))
                .thenAnswer(invocacion -> producto(invocacion.getArgument(0), null));
        when(maestra.consultarAlmacen(anyLong()))
                .thenAnswer(invocacion -> almacen(invocacion.getArgument(0)));
        when(maestra.consultarProductos(anyList()))
                .thenAnswer(invocacion -> ids(invocacion.getArgument(0)));
        when(maestra.consultarAlmacenes(anyList()))
                .thenAnswer(invocacion -> idsAlmacen(invocacion.getArgument(0)));
        when(usuarioActual.id()).thenReturn(7L);
    }

    @Test
    @DisplayName("Entrada por compra actualiza el costo promedio y registra el movimiento")
    void entradaCompraActualizaCostoPromedio() {
        Existencia existencia = existencia(1L, 1L, 10, "100.00");
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(existencias.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        servicio.registrarEntradaCompra(1L, 1L, 5, new BigDecimal("200.00"), 99L, 7L);

        assertEquals(15, existencia.getCantidadFisica());
        assertEquals(new BigDecimal("133.3333"), existencia.getCostoPromedio());
        verify(movimientos).save(any(MovimientoInventario.class));
        verify(auditoria).registrar(any(MovimientoInventario.class), eq(null), any(),
                any());
    }

    @Test
    @DisplayName("CA-014-1: Salida por venta libera la reserva y descuenta la existencia física")
    void salidaVentaLiberaReserva() {
        Existencia existencia = existencia(1L, 1L, 10, "100.00");
        existencia.reservar(4);
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(existencias.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        servicio.registrarSalidaVenta(1L, 1L, 4, 55L, 7L);

        assertEquals(6, existencia.getCantidadFisica());
        assertEquals(0, existencia.getCantidadReservada());
    }

    @Test
    @DisplayName("Un ajuste de bajo monto se aplica de inmediato")
    void ajusteBajoMontoSeAplica() {
        Existencia existencia = existencia(1L, 1L, 10, "100.00");
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(secuencias.generarFolio("AJUSTE", "AJT")).thenReturn("AJT-000001");
        AtomicReference<AjusteInventario> guardado = new AtomicReference<>();
        when(ajustes.saveAndFlush(any())).thenAnswer(invocacion -> {
            AjusteInventario ajuste = invocacion.getArgument(0);
            asignarId(ajuste, 50L);
            guardado.set(ajuste);
            return ajuste;
        });
        when(ajustes.findById(50L)).thenAnswer(invocacion -> Optional.ofNullable(guardado.get()));

        AjusteDto resultado = servicio.crearAjuste(new AjusteInputDto(1L, 1L,
                TipoAjuste.POSITIVO, 5, "Mercancía encontrada en revisión"));

        assertEquals(EstadoAjuste.APLICADO, resultado.estado());
        assertEquals(15, existencia.getCantidadFisica());
        verify(movimientos).save(any(MovimientoInventario.class));
    }

    @Test
    @DisplayName("CA-015-3: Un ajuste que supera el monto de autorización queda pendiente")
    void ajusteAltoMontoQuedaPendiente() {
        Existencia existencia = existencia(1L, 1L, 10, "1000.00");
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(secuencias.generarFolio("AJUSTE", "AJT")).thenReturn("AJT-000002");
        when(ajustes.saveAndFlush(any())).thenAnswer(invocacion -> {
            AjusteInventario ajuste = invocacion.getArgument(0);
            asignarId(ajuste, 51L);
            return ajuste;
        });

        AjusteDto resultado = servicio.crearAjuste(new AjusteInputDto(1L, 1L,
                TipoAjuste.POSITIVO, 10, "Diferencia detectada en auditoría"));

        assertEquals(EstadoAjuste.PENDIENTE, resultado.estado());
        assertEquals(10, existencia.getCantidadFisica());
        verify(movimientos, never()).save(any());
    }

    @Test
    @DisplayName("RN-S11: el capturista no puede autorizar su propio ajuste")
    void noSeAutorizaAjustePropio() {
        AjusteInventario ajuste = new AjusteInventario("AJT-000003", TipoAjuste.NEGATIVO, 2,
                "Merma", 1L, 1L, Instant.now(), 7L);
        asignarId(ajuste, 52L);
        when(ajustes.findById(52L)).thenReturn(Optional.of(ajuste));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> servicio.aprobarAjuste(52L));

        assertTrue(error.getMessage().contains("RN-S11"));
        verify(movimientos, never()).save(any());
    }

    @Test
    @DisplayName("Otro usuario autoriza el ajuste y se aplica al inventario")
    void otroUsuarioAutorizaAjuste() {
        AjusteInventario ajuste = new AjusteInventario("AJT-000004", TipoAjuste.POSITIVO, 2,
                "Conteo", 1L, 1L, Instant.now(), 5L);
        asignarId(ajuste, 53L);
        when(ajustes.findById(53L)).thenReturn(Optional.of(ajuste));
        Existencia existencia = existencia(1L, 1L, 10, "100.00");
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(existencias.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        AjusteDto resultado = servicio.aprobarAjuste(53L);

        assertEquals(EstadoAjuste.APLICADO, resultado.estado());
        assertEquals(12, existencia.getCantidadFisica());
        verify(eventos).publicar(any(AjusteAutorizado.class));
    }

    @Test
    @DisplayName("CA-017-1: la primera salida bajo el umbral genera una sola alerta")
    void alertaStockBajoSeGeneraUnaVez() {
        Existencia existencia = existencia(1L, 1L, 10, "100.00");
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(existencias.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(maestra.consultarProducto(1L)).thenReturn(producto(1L, 5));
        when(existencias.sumarExistenciaFisica(1L)).thenReturn(5L);
        when(alertas.findFirstByProductoIdAndTipoAndEstado(
                1L, TipoAlerta.STOCK_BAJO, EstadoAlerta.ACTIVA)).thenReturn(Optional.empty());

        servicio.registrarSalidaVenta(1L, 1L, 5, 77L, 7L);

        verify(alertas).save(any(Alerta.class));
        verify(eventos).publicar(any(StockBajoDetectado.class));
    }

    @Test
    @DisplayName("CA-017-2: con una alerta activa no se duplica")
    void alertaStockBajoNoSeDuplica() {
        Existencia existencia = existencia(1L, 1L, 10, "100.00");
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(existencias.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(maestra.consultarProducto(1L)).thenReturn(producto(1L, 5));
        when(existencias.sumarExistenciaFisica(1L)).thenReturn(4L);
        when(alertas.findFirstByProductoIdAndTipoAndEstado(
                1L, TipoAlerta.STOCK_BAJO, EstadoAlerta.ACTIVA))
                .thenReturn(Optional.of(new Alerta(TipoAlerta.STOCK_BAJO, 1L, Instant.now())));

        servicio.registrarSalidaVenta(1L, 1L, 6, 78L, 7L);

        verify(alertas, never()).save(any());
        verify(eventos, never()).publicar(any(StockBajoDetectado.class));
    }

    @Test
    @DisplayName("CA-018-1: el análisis ABC clasifica 80/15/5")
    void analisisAbcClasificaPorConsumo() {
        when(movimientos.findAllByFechaAfter(any())).thenReturn(List.of(
                movimiento(1L, TipoMovimiento.SALIDA, MotivoMovimiento.VENTA, 8, "10000.00", 1L),
                movimiento(2L, TipoMovimiento.SALIDA, MotivoMovimiento.VENTA, 15, "1000.00", 2L),
                movimiento(3L, TipoMovimiento.SALIDA, MotivoMovimiento.VENTA, 5, "1000.00", 3L)));
        when(existencias.findAll()).thenReturn(List.of());

        List<AnalisisAbcDto> resultado = servicio.analisisAbc();

        assertEquals(3, resultado.size());
        assertEquals("A", resultado.get(0).clase());
        assertEquals(new BigDecimal("80.00"), resultado.get(0).porcentajeAcumulado());
        assertEquals("B", resultado.get(1).clase());
        assertEquals(new BigDecimal("95.00"), resultado.get(1).porcentajeAcumulado());
        assertEquals("C", resultado.get(2).clase());
        assertEquals(new BigDecimal("100.00"), resultado.get(2).porcentajeAcumulado());
    }

    @Test
    @DisplayName("CA-018-2: rotación 120000/30000 = 4 y 91.25 días")
    void rotacionCalculaVecesYDias() {
        when(movimientos.findAllByFechaAfter(any())).thenReturn(List.of(
                movimiento(1L, TipoMovimiento.SALIDA, MotivoMovimiento.VENTA, 4,
                        "30000.00", 9L)));
        when(existencias.findAll()).thenReturn(List.of(existencia(1L, 1L, 30, "1000.00")));

        List<RotacionDto> resultado = servicio.rotacion();

        assertEquals(1, resultado.size());
        assertEquals(new BigDecimal("4.00"), resultado.get(0).rotacion());
        assertEquals(new BigDecimal("91.25"), resultado.get(0).diasInventario());
    }

    @Test
    @DisplayName("CA-016-1: El conteo de clase A incluye los productos con la existencia del sistema")
    void conteoTomaSnapshotDelSistema() {
        when(existencias.findAllByAlmacenId(1L)).thenReturn(List.of(
                existencia(1L, 1L, 12, "100.00"),
                existencia(2L, 1L, 7, "50.00")));
        when(secuencias.generarFolio("CONTEO", "CNT")).thenReturn("CNT-000001");
        when(conteos.save(any())).thenAnswer(invocacion -> {
            Conteo conteo = invocacion.getArgument(0);
            asignarId(conteo, 60L);
            return conteo;
        });

        ConteoDto resultado = servicio.crearConteo(new ConteoInputDto(1L, "A", null));

        assertEquals("CNT-000001", resultado.numero());
        assertEquals(2, resultado.detalles().size());
        assertEquals(12, resultado.detalles().get(0).cantidadSistema());
    }

    @Test
    @DisplayName("CA-016-2: cerrar un conteo deja ajustes pendientes sin aplicarlos")
    void cerrarConteoGeneraAjustesPendientes() {
        Conteo conteo = new Conteo("CNT-000002", LocalDate.now(), "A", 1L, 7L);
        conteo.agregarDetalle(new DetalleConteo(1L, 10));
        conteo.agregarDetalle(new DetalleConteo(2L, 8));
        conteo.buscarDetalle(1L).capturar(13);
        conteo.buscarDetalle(2L).capturar(8);
        conteo.capturar();
        asignarId(conteo, 61L);
        when(conteos.findById(61L)).thenReturn(Optional.of(conteo));
        when(secuencias.generarFolio("AJUSTE", "AJT")).thenReturn("AJT-000010");

        ConteoDto resultado = servicio.cerrarConteo(61L);

        assertEquals("CERRADO", resultado.estado().name());
        verify(ajustes).save(any(AjusteInventario.class));
        verify(movimientos, never()).save(any());
    }

    @Test
    @DisplayName("La captura exige todas las líneas y detecta diferencias")
    void capturaConteoRegistraDiferencias() {
        Conteo conteo = new Conteo("CNT-000003", LocalDate.now(), "B", 1L, 7L);
        conteo.agregarDetalle(new DetalleConteo(1L, 10));
        asignarId(conteo, 62L);
        when(conteos.findById(62L)).thenReturn(Optional.of(conteo));
        when(conteos.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        ConteoDto resultado = servicio.capturarConteo(62L,
                new ConteoCapturaDto(List.of(new ConteoCapturaDto.Detalle(1L, 7))));

        assertEquals("CAPTURADO", resultado.estado().name());
        assertEquals(-3, resultado.detalles().get(0).diferencia());
    }

    @Test
    @DisplayName("El resumen suma unidades, valor y contadores de alertas")
    void resumenCalculaIndicadores() {
        when(existencias.findAll()).thenReturn(List.of(
                existencia(1L, 1L, 10, "100.00"),
                existencia(2L, 2L, 5, "40.00"),
                existencia(1L, 2L, 3, "100.00")));
        when(alertas.countByEstado(EstadoAlerta.ACTIVA)).thenReturn(2L);
        when(ajustes.countByEstado(EstadoAjuste.PENDIENTE)).thenReturn(1L);

        var resumen = servicio.resumen();

        assertEquals(2, resumen.productosConExistencia());
        assertEquals(18, resumen.unidadesFisicas());
        assertEquals(new BigDecimal("1500.00"), resumen.valorInventario());
        assertEquals(2, resumen.alertasActivas());
        assertEquals(1, resumen.ajustesPendientes());
    }

    @Test
    @DisplayName("Disponibilidad, reserva y liberación respetan las cantidades")
    void disponibilidadReservaLiberacion() {
        Existencia existencia = existencia(1L, 1L, 10, "100.00");
        when(existencias.findByProductoIdAndAlmacenId(1L, 1L)).thenReturn(Optional.of(existencia));
        when(existencias.findAllByProductoId(1L)).thenReturn(List.of(existencia));
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(existencias.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertEquals(10, servicio.consultarDisponibilidad(1L, 1L));
        assertEquals(10, servicio.consultarDisponibilidadTotal(1L));
        servicio.reservar(1L, 1L, 4);
        assertEquals(6, existencia.disponible());
        servicio.liberar(1L, 1L, 2);
        assertEquals(8, existencia.disponible());
    }

    @Test
    @DisplayName("El listado de existencias marca el stock bajo contra el umbral")
    void listarExistenciasMarcaStockBajo() {
        Existencia baja = existencia(1L, 1L, 40, "100.00");
        Existencia suficiente = existencia(2L, 1L, 40, "100.00");
        when(existencias.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(baja, suficiente), PageRequest.of(0, 10), 2));
        when(maestra.consultarProductos(anyList())).thenReturn(List.of(
                producto(1L, 100), producto(2L, 1)));
        when(existencias.sumarExistenciaFisica(1L)).thenReturn(40L);
        when(existencias.sumarExistenciaFisica(2L)).thenReturn(40L);

        var resultado = servicio.listarExistencias(0, 10, null, null, null, true);

        assertEquals(1, resultado.contenido().size());
        assertEquals("SKU-1", resultado.contenido().get(0).sku());
        assertTrue(resultado.contenido().get(0).stockBajo());
    }

    @Test
    @DisplayName("CA-014.1-1: El kardex calcula el saldo cronológico por almacén")
    void kardexCalculaSaldoCronologico() {
        MovimientoInventario entrada = movimiento(1L, TipoMovimiento.ENTRADA,
                MotivoMovimiento.COMPRA, 10, "100.00", 1L);
        MovimientoInventario salida = movimiento(1L, TipoMovimiento.SALIDA,
                MotivoMovimiento.VENTA, 4, "100.00", 2L);
        asignarId(entrada, 1L);
        asignarId(salida, 2L);
        when(movimientos.findAllByProductoIdOrderByFechaAscIdAsc(1L))
                .thenReturn(List.of(entrada, salida));
        when(existencias.findAllByProductoId(1L))
                .thenReturn(List.of(existencia(1L, 1L, 6, "100.00")));

        var resultado = servicio.kardex(1L, null);

        assertEquals(2, resultado.size());
        assertEquals(10, resultado.get(0).saldoPosterior());
        assertEquals(6, resultado.get(1).saldoPosterior());
    }

    @Test
    @DisplayName("Los movimientos paginados conservan el saldo real aunque se filtren")
    void movimientosPaginadosConservanSaldo() {
        MovimientoInventario entrada = movimiento(1L, TipoMovimiento.ENTRADA,
                MotivoMovimiento.COMPRA, 10, "100.00", 1L);
        MovimientoInventario salida = movimiento(1L, TipoMovimiento.SALIDA,
                MotivoMovimiento.VENTA, 4, "100.00", 2L);
        asignarId(entrada, 1L);
        asignarId(salida, 2L);
        when(movimientos.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(salida), PageRequest.of(0, 10), 1));
        when(movimientos.findAllByProductoIdInOrderByFechaAscIdAsc(anyList()))
                .thenReturn(List.of(entrada, salida));
        when(existencias.findAllByProductoId(1L))
                .thenReturn(List.of(existencia(1L, 1L, 6, "100.00")));

        var resultado = servicio.listarMovimientos(0, 10, null, 1L, null, null, null);

        assertEquals(1, resultado.contenido().size());
        assertEquals(6, resultado.contenido().get(0).saldoPosterior());
    }

    @Test
    @DisplayName("RN-S11: tampoco se puede rechazar un ajuste propio")
    void noSeRechazaAjustePropio() {
        AjusteInventario ajuste = new AjusteInventario("AJT-000005", TipoAjuste.POSITIVO, 1,
                "Conteo", 1L, 1L, Instant.now(), 7L);
        asignarId(ajuste, 54L);
        when(ajustes.findById(54L)).thenReturn(Optional.of(ajuste));

        assertThrows(IllegalStateException.class,
                () -> servicio.rechazarAjuste(54L, "No procede"));
    }

    @Test
    @DisplayName("Otro usuario rechaza el ajuste sin mover inventario")
    void otroUsuarioRechazaAjuste() {
        AjusteInventario ajuste = new AjusteInventario("AJT-000006", TipoAjuste.NEGATIVO, 1,
                "Merma", 1L, 1L, Instant.now(), 5L);
        asignarId(ajuste, 55L);
        when(ajustes.findById(55L)).thenReturn(Optional.of(ajuste));

        AjusteDto resultado = servicio.rechazarAjuste(55L, "No hay evidencia");

        assertEquals(EstadoAjuste.RECHAZADO, resultado.estado());
        verify(movimientos, never()).save(any());
    }

    @Test
    @DisplayName("Resolver una alerta la marca como resuelta")
    void resolverAlertaLaMarcaResuelta() {
        Alerta alerta = new Alerta(TipoAlerta.OBSOLETO, 1L, Instant.now());
        asignarId(alerta, 70L);
        when(alertas.findById(70L)).thenReturn(Optional.of(alerta));
        when(alertas.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        var resultado = servicio.resolverAlerta(70L);

        assertEquals(EstadoAlerta.RESUELTA, resultado.estado());
        assertNotNull(resultado.fechaResolucion());
    }

    @Test
    @DisplayName("CA-017-3: un producto sin ventas recientes se marca obsoleto")
    void evaluarObsolescenciaMarcaProducto() {
        Alerta activa = new Alerta(TipoAlerta.OBSOLETO, 2L, Instant.now());
        when(existencias.findAll()).thenReturn(List.of(
                existencia(1L, 1L, 10, "100.00"),
                existencia(2L, 1L, 5, "100.00")));
        when(movimientos.existsByProductoId(1L)).thenReturn(true);
        when(movimientos.existsByProductoId(2L)).thenReturn(true);
        when(movimientos.existsByProductoIdAndTipoAndMotivoAndFechaAfter(
                eq(1L), eq(TipoMovimiento.SALIDA), eq(MotivoMovimiento.VENTA), any()))
                .thenReturn(false);
        when(movimientos.existsByProductoIdAndTipoAndMotivoAndFechaAfter(
                eq(2L), eq(TipoMovimiento.SALIDA), eq(MotivoMovimiento.VENTA), any()))
                .thenReturn(true);
        when(alertas.findFirstByProductoIdAndTipoAndEstado(
                1L, TipoAlerta.OBSOLETO, EstadoAlerta.ACTIVA)).thenReturn(Optional.empty());
        when(alertas.findFirstByProductoIdAndTipoAndEstado(
                2L, TipoAlerta.OBSOLETO, EstadoAlerta.ACTIVA)).thenReturn(Optional.of(activa));

        servicio.evaluarObsolescencia();

        verify(alertas, times(2)).save(any(Alerta.class));
        assertEquals(EstadoAlerta.RESUELTA, activa.getEstado());
    }

    @Test
    @DisplayName("CA-019-2: La etiqueta se genera con el código de barras y la plantilla")
    void etiquetaUsaPlantillaPdf() {
        when(maestra.consultarProducto(1L)).thenReturn(producto(1L, null));
        when(generadorPdf.generar(eq("etiqueta-producto"), any())).thenReturn(new byte[] {1, 2, 3});

        byte[] resultado = servicio.generarEtiqueta(1L);

        assertEquals(3, resultado.length);
        verify(generadorPdf).generar(eq("etiqueta-producto"), any());
    }

    @Test
    @DisplayName("No se permite un ajuste negativo mayor a la existencia disponible")
    void ajusteNegativoExcedidoFalla() {
        Existencia existencia = existencia(1L, 1L, 3, "100.00");
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));

        assertThrows(IllegalArgumentException.class, () -> servicio.crearAjuste(
                new AjusteInputDto(1L, 1L, TipoAjuste.NEGATIVO, 4, "Merma")));
    }

    @Test
    @DisplayName("El barrido diario publica stock bajo solo para productos bajo el umbral")
    void barridoStockBajoPublicaSoloProductosBajoUmbral() {
        when(existencias.findAll()).thenReturn(List.of(
                existencia(1L, 1L, 5, "100.00"), existencia(2L, 1L, 30, "50.00")));
        when(maestra.consultarProductos(List.of(1L, 2L))).thenReturn(
                List.of(producto(1L, 10), producto(2L, 10)));
        when(existencias.sumarExistenciaFisica(1L)).thenReturn(5L);
        when(existencias.sumarExistenciaFisica(2L)).thenReturn(30L);
        when(alertas.findFirstByProductoIdAndTipoAndEstado(
                1L, TipoAlerta.STOCK_BAJO, EstadoAlerta.ACTIVA)).thenReturn(Optional.empty());

        servicio.barridoStockBajo();

        verify(eventos).publicar(argThat(evento -> evento instanceof StockBajoDetectado detectado
                && detectado.productoId().equals(1L)));
        verify(alertas).save(any(Alerta.class));
    }

    @Test
    @DisplayName("El barrido diario publica el evento aunque la alerta ya exista")
    void barridoStockBajoPublicaAunqueLaAlertaYaExista() {
        Alerta activa = new Alerta(TipoAlerta.STOCK_BAJO, 1L, Instant.now());
        when(existencias.findAll()).thenReturn(List.of(existencia(1L, 1L, 3, "100.00")));
        when(maestra.consultarProductos(List.of(1L))).thenReturn(List.of(producto(1L, 10)));
        when(existencias.sumarExistenciaFisica(1L)).thenReturn(3L);
        when(alertas.findFirstByProductoIdAndTipoAndEstado(
                1L, TipoAlerta.STOCK_BAJO, EstadoAlerta.ACTIVA)).thenReturn(Optional.of(activa));

        servicio.barridoStockBajo();

        verify(eventos).publicar(any(StockBajoDetectado.class));
        verify(alertas, never()).save(any(Alerta.class));
    }

    @Test
    @DisplayName("El barrido diario ignora productos sin umbral mínimo configurado")
    void barridoStockBajoIgnoraProductosSinUmbral() {
        when(existencias.findAll()).thenReturn(List.of(existencia(1L, 1L, 2, "100.00")));
        when(maestra.consultarProductos(List.of(1L))).thenReturn(List.of(producto(1L, null)));
        when(existencias.sumarExistenciaFisica(1L)).thenReturn(2L);

        servicio.barridoStockBajo();

        verify(eventos, never()).publicar(any(StockBajoDetectado.class));
    }

    @Test
    @DisplayName("Listar alertas filtra por estado y paga el catálogo de productos")
    void listarAlertasFiltraPorEstado() {
        Alerta activa = new Alerta(TipoAlerta.STOCK_BAJO, 1L, Instant.now());
        when(alertas.findAllByEstadoOrderByFechaGeneracionDesc(EstadoAlerta.ACTIVA))
                .thenReturn(List.of(activa));
        when(maestra.consultarProductos(List.of(1L))).thenReturn(List.of(producto(1L, 10)));

        var pagina = servicio.listarAlertas(0, 10, "ACTIVA");

        assertEquals(1, pagina.totalElementos());
        AlertaDto alerta = pagina.contenido().get(0);
        assertEquals(TipoAlerta.STOCK_BAJO, alerta.tipo());
        assertEquals("SKU-1", alerta.sku());
    }

    @Test
    @DisplayName("Listar alertas sin estado consulta todas")
    void listarAlertasSinEstado() {
        when(alertas.findAll(any(Sort.class)))
                .thenReturn(List.of(new Alerta(TipoAlerta.STOCK_BAJO, 1L, Instant.now()),
                        new Alerta(TipoAlerta.OBSOLETO, 2L, Instant.now())));
        when(maestra.consultarProductos(List.of(1L, 2L)))
                .thenReturn(List.of(producto(1L, 10), producto(2L, 10)));

        var pagina = servicio.listarAlertas(0, 10, null);

        assertEquals(2, pagina.totalElementos());
    }

    @Test
    @DisplayName("Listar alertas con estado inválido lanza")
    void listarAlertasEstadoInvalidoFalla() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.listarAlertas(0, 10, "INEXISTENTE"));
    }

    @Test
    @DisplayName("Resolver una alerta inexistente lanza")
    void resolverAlertaInexistenteFalla() {
        when(alertas.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> servicio.resolverAlerta(99L));
    }

    @Test
    @DisplayName("Listar ajustes mapea estado, folio y catálogos")
    void listarAjustesMapeaFilas() {
        AjusteInventario ajuste = new AjusteInventario("AJT-000099", TipoAjuste.POSITIVO, 3,
                "Diferencia", 1L, 1L, Instant.now(), 7L);
        asignarId(ajuste, 9L);
        when(ajustes.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(ajuste), PageRequest.of(0, 10), 1));
        when(maestra.consultarProductos(List.of(1L))).thenReturn(List.of(producto(1L, 10)));
        when(maestra.consultarAlmacenes(List.of(1L))).thenReturn(List.of(almacen(1L)));

        var pagina = servicio.listarAjustes(0, 10, "APLICADO");

        assertEquals(1, pagina.totalElementos());
        assertEquals("AJT-000099", pagina.contenido().get(0).numero());
    }

    @Test
    @DisplayName("Un ajuste de bajo monto también publica AjusteAutorizado para Contabilidad")
    void ajusteBajoMontoPublicaEvento() {
        Existencia existencia = existencia(1L, 1L, 10, "100.00");
        when(existencias.bloquearPorProductoYAlmacen(1L, 1L)).thenReturn(Optional.of(existencia));
        when(secuencias.generarFolio("AJUSTE", "AJT")).thenReturn("AJT-000010");
        AtomicReference<AjusteInventario> guardado = new AtomicReference<>();
        when(ajustes.saveAndFlush(any())).thenAnswer(invocacion -> {
            AjusteInventario ajuste = invocacion.getArgument(0);
            asignarId(ajuste, 60L);
            guardado.set(ajuste);
            return ajuste;
        });
        when(ajustes.findById(60L)).thenAnswer(invocacion -> Optional.ofNullable(guardado.get()));

        servicio.crearAjuste(new AjusteInputDto(1L, 1L, TipoAjuste.POSITIVO, 2, "Recuento"));

        verify(eventos).publicar(argThat(evento -> evento instanceof AjusteAutorizado autorizado
                && autorizado.ajusteId().equals(60L)));
    }

    @Test
    @DisplayName("consultarAjuste expone tipo, costo y monto para el asiento")
    void consultarAjusteDevuelveDto() {
        AjusteInventario ajuste = new AjusteInventario("AJT-000020", TipoAjuste.NEGATIVO, 3,
                "Merma", 1L, 1L, Instant.now(), 7L);
        asignarId(ajuste, 61L);
        when(ajustes.findById(61L)).thenReturn(Optional.of(ajuste));
        when(existencias.findByProductoIdAndAlmacenId(1L, 1L))
                .thenReturn(Optional.of(existencia(1L, 1L, 7, "100.00")));

        AjusteContableDto dto = servicio.consultarAjuste(61L);

        assertEquals("AJT-000020", dto.numero());
        assertEquals(TipoAjuste.NEGATIVO, dto.tipo());
        assertEquals(3, dto.cantidad());
        assertEquals(new BigDecimal("300.00"), dto.monto());
    }

    @Test
    @DisplayName("CA-015-1: Un ajuste sin motivo se rechaza")
    void ajusteSinMotivoSeRechaza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crearAjuste(new AjusteInputDto(1L, 1L,
                        TipoAjuste.POSITIVO, 1, "   ")));
        verify(ajustes, never()).saveAndFlush(any());
        verify(movimientos, never()).save(any());
    }

    private static Existencia existencia(Long productoId, Long almacenId, int cantidad,
            String costo) {
        return new Existencia(productoId, almacenId, cantidad, new BigDecimal(costo));
    }

    private static MovimientoInventario movimiento(Long productoId, TipoMovimiento tipo,
            MotivoMovimiento motivo, int cantidad, String costo, Long origenId) {
        return new MovimientoInventario(productoId, 1L, tipo, motivo, cantidad,
                new BigDecimal(costo), Instant.now(), null,
                tipo == TipoMovimiento.ENTRADA ? origenId : null,
                tipo == TipoMovimiento.SALIDA ? origenId : null, null, null, 7L);
    }

    private static ProductoDto producto(Long id, Integer umbral) {
        return new ProductoDto(id, "SKU-" + id, "Producto " + id, "pieza",
                new BigDecimal("100.00"), new BigDecimal("16.00"), 1L, 1L,
                umbral, 10, 5, null, true);
    }

    private static AlmacenDto almacen(Long id) {
        return new AlmacenDto(id, "ALM-" + id, "Almacén " + id, "Norte", 1000, true);
    }

    private static List<ProductoDto> ids(List<Long> productos) {
        return productos.stream().distinct().map(id -> producto(id, null)).toList();
    }

    private static List<AlmacenDto> idsAlmacen(List<Long> almacenes) {
        return almacenes.stream().distinct().map(InventarioServiceTest::almacen).toList();
    }

    private static void asignarId(Object entidad, Long id) {
        try {
            var campo = entidad.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidad, id);
        } catch (ReflectiveOperationException excepcion) {
            throw new IllegalStateException(excepcion);
        }
    }
}
