package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.compras.dominio.OrdenCompra;
import com.techsupply.erp.compras.api.DetalleOCDto;
import com.techsupply.erp.compras.api.OrdenCompraRespuesta;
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
                .map(detalle -> new DetalleOCDto(detalle.getId(), detalle.getProductoId(),
                        detalle.getCantidad(), detalle.cantidadPendiente(),
                        detalle.getPrecioUnitario(), detalle.subtotal(),
                        detalle.importeIva()))
                .toList();
        return new OrdenCompraRespuesta(orden.getId(), orden.getNumero(), orden.getFecha(),
                orden.getEstado(), orden.getTotal(), orden.getProveedorId(), detalles);
    }

    public OrdenCompraRespuesta aResumen(OrdenCompra orden) {
        OrdenCompraRespuesta completa = aRespuesta(orden);
        return new OrdenCompraRespuesta(completa.id(), completa.numero(), completa.fecha(),
                completa.estado(), completa.total(), completa.proveedorId(),
                Collections.emptyList());
    }
}
