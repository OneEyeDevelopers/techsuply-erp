package com.techsupply.erp.ventas.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.eventos.FacturaEmitida;
import com.techsupply.erp.comun.eventos.PagoRegistrado;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.seguridad.dominio.TipoUsuario;
import com.techsupply.erp.seguridad.dominio.Usuario;
import com.techsupply.erp.ventas.datos.FacturaRepository;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import com.techsupply.erp.ventas.datos.PagoRepository;
import com.techsupply.erp.ventas.datos.RemisionRepository;
import com.techsupply.erp.ventas.dominio.CanalVenta;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import com.techsupply.erp.ventas.dominio.EstadoFactura;
import com.techsupply.erp.ventas.dominio.EstadoOrdenVenta;
import com.techsupply.erp.ventas.dominio.Factura;
import com.techsupply.erp.ventas.dominio.MedioPago;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import com.techsupply.erp.ventas.dominio.Pago;
import com.techsupply.erp.ventas.dominio.Remision;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class FacturaYPagoServiceTest {

    @Test
    @DisplayName("RF-023: Emite factura desde remisión, marca orden FACTURADA y publica FacturaEmitida")
    void emiteFacturaDesdeRemisionYPublicaEvento() {
        FacturaRepository facturaRepo = mock(FacturaRepository.class);
        RemisionRepository remisionRepo = mock(RemisionRepository.class);
        OrdenVentaRepository ordenRepo = mock(OrdenVentaRepository.class);
        GeneradorSecuenciasService secuencias = mock(GeneradorSecuenciasService.class);
        PublicadorEventos eventos = mock(PublicadorEventos.class);
        ServicioAuditoria auditoria = mock(ServicioAuditoria.class);

        Cliente cliente = new Cliente("Industrias Norte", new BigDecimal("50000.00"), 30);
        ReflectionTestUtils.setField(cliente, "id", 10L);
        Almacen almacen = mock(Almacen.class);
        when(almacen.getId()).thenReturn(1L);
        Usuario creador = new Usuario("Marce", "marce@techsupply.com", "hash", TipoUsuario.INTERNO);
        OrdenVenta orden = new OrdenVenta(
                "OV-000001", cliente, null, CanalVenta.values()[0], almacen, creador, null);
        Producto prod = mock(Producto.class);
        when(prod.getId()).thenReturn(3L);
        orden.agregarDetalle(new DetalleOV(prod, 2, new BigDecimal("10000.00"), BigDecimal.ZERO, new BigDecimal("16.00")));
        orden.confirmar();
        orden.marcarRemitida();

        Remision remision = new Remision("REM-000001", orden, almacen, 1L);
        ReflectionTestUtils.setField(remision, "id", 7L);

        when(facturaRepo.findByRemisionId(7L)).thenReturn(Optional.empty());
        when(remisionRepo.findById(7L)).thenReturn(Optional.of(remision));
        when(secuencias.generarFolio("FACTURA", "FAC")).thenReturn("FAC-000001");
        when(facturaRepo.save(any(Factura.class))).thenAnswer(inv -> {
            Factura f = inv.getArgument(0);
            ReflectionTestUtils.setField(f, "id", 15L);
            return f;
        });

        PagoRepository pagoRepo = mock(PagoRepository.class);
        FacturaService service = new FacturaService(
                facturaRepo, remisionRepo, ordenRepo, pagoRepo, secuencias, eventos, auditoria);

        var dto = service.emitirDesdeRemision(7L);

        assertEquals("FAC-000001", dto.numero());
        assertEquals(new BigDecimal("20000.00"), dto.montoBase());
        assertEquals(new BigDecimal("3200.00"), dto.impuestos());
        assertEquals(new BigDecimal("23200.00"), dto.total());
        assertEquals(dto.fecha().plusDays(30), dto.fechaVencimiento());
        assertEquals(EstadoOrdenVenta.FACTURADA, orden.getEstado());
        verify(eventos).publicar(any(FacturaEmitida.class));
    }

    @Test
    @DisplayName("CA-025.1-1 / CA-025.1-2: Registra pago parcial válido, rechaza exceso sobre saldo y publica PagoRegistrado")
    void registraPagoYValidaSaldo() {
        FacturaRepository facturaRepo = mock(FacturaRepository.class);
        PagoRepository pagoRepo = mock(PagoRepository.class);
        UsuarioActualService usuarioActual = mock(UsuarioActualService.class);
        PublicadorEventos eventos = mock(PublicadorEventos.class);
        ServicioAuditoria auditoria = mock(ServicioAuditoria.class);

        Cliente cliente = mock(Cliente.class);
        when(cliente.getId()).thenReturn(10L);
        OrdenVenta orden = mock(OrdenVenta.class);
        when(orden.getCliente()).thenReturn(cliente);
        Remision remision = mock(Remision.class);
        when(remision.getOrdenVenta()).thenReturn(orden);
        Factura factura = new Factura("FAC-000001", remision,
                LocalDate.of(2026, 12, 10), LocalDate.of(2027, 1, 9),
                new BigDecimal("10000.00"), new BigDecimal("1600.00"));
        ReflectionTestUtils.setField(factura, "id", 15L);

        when(facturaRepo.findById(15L)).thenReturn(Optional.of(factura));
        when(facturaRepo.saveAndFlush(any(Factura.class))).thenAnswer(inv -> {
            Factura f = inv.getArgument(0);
            @SuppressWarnings("unchecked") var lista = (java.util.List<Pago>) ReflectionTestUtils.getField(f, "pagos");
            for (Pago p : lista) {
                if (p.getId() == null) {
                    ReflectionTestUtils.setField(p, "id", 99L);
                }
            }
            return f;
        });
        when(usuarioActual.id()).thenReturn(4L);

        PagoService service = new PagoService(
                facturaRepo, pagoRepo, usuarioActual, eventos, new ValidadorNegocio(), auditoria);

        assertThrows(ExcepcionValidacion.class,
                () -> service.registrar(15L, new BigDecimal("12000.00"), MedioPago.TRANSFERENCIA, "REF-ERR"));

        var pagoDto = service.registrar(15L, new BigDecimal("5000.00"), MedioPago.TRANSFERENCIA, "SPEI-991");

        assertEquals(99L, pagoDto.id());
        assertEquals(new BigDecimal("5000.00"), pagoDto.monto());
        assertEquals(new BigDecimal("6600.00"), factura.saldo());
        assertEquals(EstadoFactura.PARCIAL, factura.estado());
        verify(eventos).publicar(any(PagoRegistrado.class));
    }

    @Test
    @DisplayName("CA-023-2: Dos facturas generadas seguidas obtienen folios FAC- consecutivos sin duplicados")
    void emiteDosFacturasConFoliosConsecutivos() {
        FacturaRepository facturaRepo = mock(FacturaRepository.class);
        RemisionRepository remisionRepo = mock(RemisionRepository.class);
        OrdenVentaRepository ordenRepo = mock(OrdenVentaRepository.class);
        PagoRepository pagoRepo = mock(PagoRepository.class);
        GeneradorSecuenciasService secuencias = mock(GeneradorSecuenciasService.class);
        PublicadorEventos eventos = mock(PublicadorEventos.class);
        ServicioAuditoria auditoria = mock(ServicioAuditoria.class);

        Cliente cliente = new Cliente("Industrias Norte", new BigDecimal("50000.00"), 30);
        ReflectionTestUtils.setField(cliente, "id", 10L);
        Almacen almacen = mock(Almacen.class);
        when(almacen.getId()).thenReturn(1L);
        Usuario creador = new Usuario("Marce", "marce@techsupply.com", "hash", TipoUsuario.INTERNO);
        Producto prod = mock(Producto.class);
        when(prod.getId()).thenReturn(3L);

        OrdenVenta ov1 = new OrdenVenta("OV-000010", cliente, null, CanalVenta.values()[0], almacen, creador, null);
        ov1.agregarDetalle(new DetalleOV(prod, 1, new BigDecimal("1000.00"), BigDecimal.ZERO, new BigDecimal("16.00")));
        ov1.confirmar();
        ov1.marcarRemitida();
        Remision rem1 = new Remision("REM-000010", ov1, almacen, 1L);
        ReflectionTestUtils.setField(rem1, "id", 10L);

        OrdenVenta ov2 = new OrdenVenta("OV-000011", cliente, null, CanalVenta.values()[0], almacen, creador, null);
        ov2.agregarDetalle(new DetalleOV(prod, 2, new BigDecimal("1000.00"), BigDecimal.ZERO, new BigDecimal("16.00")));
        ov2.confirmar();
        ov2.marcarRemitida();
        Remision rem2 = new Remision("REM-000011", ov2, almacen, 1L);
        ReflectionTestUtils.setField(rem2, "id", 11L);

        when(facturaRepo.findByRemisionId(10L)).thenReturn(Optional.empty());
        when(facturaRepo.findByRemisionId(11L)).thenReturn(Optional.empty());
        when(remisionRepo.findById(10L)).thenReturn(Optional.of(rem1));
        when(remisionRepo.findById(11L)).thenReturn(Optional.of(rem2));
        when(secuencias.generarFolio("FACTURA", "FAC")).thenReturn("FAC-000001", "FAC-000002");
        when(facturaRepo.save(any(Factura.class))).thenAnswer(inv -> {
            Factura f = inv.getArgument(0);
            ReflectionTestUtils.setField(f, "id", f.getNumero().endsWith("1") ? 101L : 102L);
            return f;
        });

        FacturaService service = new FacturaService(
                facturaRepo, remisionRepo, ordenRepo, pagoRepo, secuencias, eventos, auditoria);

        var f1 = service.emitirDesdeRemision(10L);
        var f2 = service.emitirDesdeRemision(11L);

        assertEquals("FAC-000001", f1.numero());
        assertEquals("FAC-000002", f2.numero());
    }
}
