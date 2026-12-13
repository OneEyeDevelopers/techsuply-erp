package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.comun.tipos.Secuencia;
import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.ventas.dominio.Factura;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import com.techsupply.erp.ventas.dominio.Remision;
import java.math.BigDecimal;
import java.time.LocalDate;

public class FabricaDocumentosVenta {

    private final Secuencia secuenciaRemisiones;
    private final Secuencia secuenciaFacturas;
    private final CalculadoraImpuestos calculadoraImpuestos;

    public FabricaDocumentosVenta(Secuencia secuenciaRemisiones, Secuencia secuenciaFacturas,
            CalculadoraImpuestos calculadoraImpuestos) {
        if (secuenciaRemisiones == null || secuenciaFacturas == null || calculadoraImpuestos == null) {
            throw new IllegalArgumentException("Las dependencias de la fábrica son obligatorias");
        }
        this.secuenciaRemisiones = secuenciaRemisiones;
        this.secuenciaFacturas = secuenciaFacturas;
        this.calculadoraImpuestos = calculadoraImpuestos;
    }

    public Remision crearRemision(OrdenVenta orden, Almacen almacen, Long usuarioId) {
        if (orden == null || almacen == null) {
            throw new IllegalArgumentException("Orden y almacén son obligatorios");
        }
        return new Remision(numero(secuenciaRemisiones), orden, almacen, usuarioId);
    }

    public Factura crearFactura(Remision remision) {
        if (remision == null) {
            throw new IllegalArgumentException("La remisión es obligatoria");
        }
        BigDecimal base = BigDecimal.ZERO;
        BigDecimal impuestos = calculadoraImpuestos.calcular(base, BigDecimal.ZERO);
        LocalDate fecha = LocalDate.now();
        return new Factura(numero(secuenciaFacturas), remision, fecha, fecha, base, impuestos);
    }

    private static String numero(Secuencia secuencia) {
        String prefijo = secuencia.getPrefijo() == null ? "" : secuencia.getPrefijo();
        return prefijo + secuencia.siguiente();
    }
}
