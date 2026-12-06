package com.techsupply.erp.inventario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.inventario.api.AjusteDto;
import com.techsupply.erp.inventario.api.AjusteInputDto;
import com.techsupply.erp.inventario.api.ConteoCapturaDto;
import com.techsupply.erp.inventario.api.ConteoDto;
import com.techsupply.erp.inventario.api.ConteoInputDto;
import com.techsupply.erp.inventario.api.RechazoAjusteDto;
import com.techsupply.erp.inventario.api.ResumenInventarioDto;
import com.techsupply.erp.inventario.dominio.EstadoAjuste;
import com.techsupply.erp.inventario.dominio.EstadoConteo;
import com.techsupply.erp.inventario.dominio.TipoAjuste;
import com.techsupply.erp.inventario.negocio.InventarioService;
import com.techsupply.erp.inventario.rest.InventarioController;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class InventarioControllerTest {

    @Test
    void delegaTodosLosEndpointsAlServicio() {
        InventarioService servicio = mock(InventarioService.class);
        InventarioController controlador = new InventarioController(servicio);

        ResumenInventarioDto resumen = new ResumenInventarioDto(1, 2,
                BigDecimal.TEN, 0, 0);
        AjusteDto ajuste = new AjusteDto(1L, "AJT-1", 1L, "SKU", "Producto", 1L, "Central",
                TipoAjuste.POSITIVO, 1, "motivo", EstadoAjuste.PENDIENTE, Instant.now(), 7L, null);
        ConteoDto conteo = new ConteoDto(1L, "CNT-1", 1L, "Central", LocalDate.now(), "A",
                EstadoConteo.PROGRAMADO, List.of());
        AjusteInputDto ajusteInput = new AjusteInputDto(1L, 1L, TipoAjuste.POSITIVO, 1, "x");
        ConteoInputDto conteoInput = new ConteoInputDto(1L, "A", null);
        ConteoCapturaDto captura = new ConteoCapturaDto(List.of());

        when(servicio.resumen()).thenReturn(resumen);
        when(servicio.listarExistencias(0, 20, null, null, null, null)).thenReturn(vacio());
        when(servicio.kardex(1L, null)).thenReturn(List.of());
        when(servicio.listarMovimientos(0, 20, null, null, null, null, null))
                .thenReturn(vacio());
        when(servicio.listarAjustes(0, 20, null)).thenReturn(vacio());
        when(servicio.crearAjuste(ajusteInput)).thenReturn(ajuste);
        when(servicio.aprobarAjuste(1L)).thenReturn(ajuste);
        when(servicio.rechazarAjuste(1L, "no")).thenReturn(ajuste);
        when(servicio.listarAlertas(0, 20, null)).thenReturn(vacio());
        when(servicio.resolverAlerta(1L)).thenReturn(null);
        when(servicio.listarConteos(0, 20, null)).thenReturn(vacio());
        when(servicio.crearConteo(conteoInput)).thenReturn(conteo);
        when(servicio.capturarConteo(1L, captura)).thenReturn(conteo);
        when(servicio.cerrarConteo(1L)).thenReturn(conteo);
        when(servicio.analisisAbc()).thenReturn(List.of());
        when(servicio.rotacion()).thenReturn(List.of());
        when(servicio.generarEtiqueta(1L)).thenReturn(new byte[] {1, 2});

        assertSame(resumen, controlador.resumen());
        assertEquals(0, controlador.existencias(0, 20, null, null, null, null)
                .contenido().size());
        assertEquals(0, controlador.kardex(1L, null).size());
        assertEquals(0, controlador.movimientos(0, 20, null, null, null, null, null)
                .contenido().size());
        assertEquals(0, controlador.ajustes(0, 20, null).contenido().size());
        assertSame(ajuste, controlador.crearAjuste(ajusteInput).getBody());
        assertSame(ajuste, controlador.aprobarAjuste(1L));
        assertSame(ajuste, controlador.rechazarAjuste(1L, new RechazoAjusteDto("no")));
        assertEquals(0, controlador.alertas(0, 20, null).contenido().size());
        assertEquals(null, controlador.resolverAlerta(1L));
        assertEquals(0, controlador.conteos(0, 20, null).contenido().size());
        assertSame(conteo, controlador.crearConteo(conteoInput).getBody());
        assertSame(conteo, controlador.capturarConteo(1L, captura));
        assertSame(conteo, controlador.cerrarConteo(1L));
        assertEquals(0, controlador.analisisAbc().size());
        assertEquals(0, controlador.rotacion().size());
        var etiqueta = controlador.etiqueta(1L);
        assertEquals(MediaType.APPLICATION_PDF, etiqueta.getHeaders().getContentType());
        assertEquals(2, etiqueta.getBody().length);
        verify(servicio).generarEtiqueta(1L);
    }

    private static <T> ResultadoPaginado<T> vacio() {
        return new ResultadoPaginado<>(List.of(), 0, 20, 0, 0);
    }
}
