package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.seguridad.dominio.Usuario;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import com.techsupply.erp.ventas.dominio.Remision;
import java.math.BigDecimal;

public class ServicioOrdenesVenta {

    private final PoliticaDescuento politicaDescuento;
    private final CalculadoraImpuestos calculadoraImpuestos;
    private final FabricaDocumentosVenta fabricaDocumentos;
    private final CalculadoraComision calculadoraComision;

    public ServicioOrdenesVenta(PoliticaDescuento politicaDescuento,
            CalculadoraImpuestos calculadoraImpuestos, FabricaDocumentosVenta fabricaDocumentos,
            CalculadoraComision calculadoraComision) {
        this.politicaDescuento = require(politicaDescuento);
        this.calculadoraImpuestos = require(calculadoraImpuestos);
        this.fabricaDocumentos = require(fabricaDocumentos);
        this.calculadoraComision = require(calculadoraComision);
    }

    public BigDecimal calcularDescuento(DetalleOV linea, Usuario usuario) {
        return politicaDescuento.calcular(linea, usuario);
    }

    public BigDecimal calcularImpuestos(BigDecimal base, BigDecimal tasa) {
        return calculadoraImpuestos.calcular(base, tasa);
    }

    public Remision crearRemision(OrdenVenta orden, Almacen almacen, Long usuarioId) {
        return fabricaDocumentos.crearRemision(orden, almacen, usuarioId);
    }

    public BigDecimal calcularComision(com.techsupply.erp.maestra.dominio.Empleado vendedor,
            BigDecimal ventasNetasCobradas) {
        return calculadoraComision.calcular(vendedor, ventasNetasCobradas);
    }

    private static <T> T require(T value) {
        if (value == null) {
            throw new IllegalArgumentException("La dependencia del servicio es obligatoria");
        }
        return value;
    }
}
