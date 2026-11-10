package com.techsupply.erp.compras.rest;

import com.techsupply.erp.compras.dominio.OrdenCompra;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Collections;

@Component
public class OrdenCompraMapper {

    public OrdenCompraRespuesta aRespuesta(OrdenCompra orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden de compra es obligatoria");
        }
        List<DetalleOCDto> detalles = orden.getDetalles().stream()
                .map(detalle -> new DetalleOCDto(detalle.getId(), detalle.getProducto().getId(),
                        detalle.getCantidad(), detalle.getPrecioUnitario(), detalle.subtotal(),
                        detalle.importeIva()))
                .toList();
        return new OrdenCompraRespuesta(orden.getId(), orden.getNumero(), orden.getFecha(),
                orden.getEstado(), orden.getTotal(), detalles);
    }

    public OrdenCompraRespuesta aResumen(OrdenCompra orden) {
        OrdenCompraRespuesta completa = aRespuesta(orden);
        return new OrdenCompraRespuesta(completa.id(), completa.numero(), completa.fecha(),
                completa.estado(), completa.total(), Collections.emptyList());
    }
}
