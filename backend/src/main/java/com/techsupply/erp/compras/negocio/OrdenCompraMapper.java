package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.compras.dominio.OrdenCompra;
import com.techsupply.erp.compras.api.DetalleOCDto;
import com.techsupply.erp.compras.api.OrdenCompraRespuesta;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Collections;

@Component
public class OrdenCompraMapper {

    private final GestionMaestraApi gestionMaestra;

    public OrdenCompraMapper(GestionMaestraApi gestionMaestra) {
        this.gestionMaestra = gestionMaestra;
    }

    public OrdenCompraRespuesta aRespuesta(OrdenCompra orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden de compra es obligatoria");
        }
        List<DetalleOCDto> detalles = orden.getDetalles().stream()
                .map(detalle -> {
                    var producto = gestionMaestra.consultarProducto(detalle.getProductoId());
                    return new DetalleOCDto(detalle.getId(), detalle.getProductoId(),
                        producto.sku(), producto.descripcion(),
                        detalle.getCantidad(), detalle.cantidadPendiente(),
                        detalle.getPrecioUnitario(), detalle.subtotal(),
                        detalle.importeIva());
                })
                .toList();
        return new OrdenCompraRespuesta(orden.getId(), orden.getNumero(), orden.getFecha(),
                orden.getEstado(), orden.getTotal(), orden.getProveedorId(), detalles);
    }

    public OrdenCompraRespuesta aResumen(OrdenCompra orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden de compra es obligatoria");
        }
        return new OrdenCompraRespuesta(orden.getId(), orden.getNumero(), orden.getFecha(),
                orden.getEstado(), orden.getTotal(), orden.getProveedorId(),
                Collections.emptyList());
    }
}
