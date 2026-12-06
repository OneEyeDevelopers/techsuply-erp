package com.techsupply.erp.compras.api;

import com.techsupply.erp.compras.dominio.EstadoOrdenCompra;
import com.techsupply.erp.comun.tipos.JsonCodec;
import com.techsupply.erp.comun.tipos.JsonConvertible;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "OrdenCompraRespuesta", description = "Orden de compra resultante")
public record OrdenCompraRespuesta(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Folio", example = "OC-000001") String numero,
        @Schema(description = "Fecha de emisión") Instant fecha,
        @Schema(description = "Estado", example = "EMITIDA") EstadoOrdenCompra estado,
        @Schema(description = "Total", example = "40600.00") BigDecimal total,
        @Schema(description = "Proveedor", example = "1") Long proveedorId,
        @Schema(description = "Detalles de la orden") List<DetalleOCDto> detalles) implements JsonConvertible {

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("id", id);
        valores.put("numero", numero);
        valores.put("fecha", fecha);
        valores.put("estado", estado);
        valores.put("total", total);
        valores.put("proveedorId", proveedorId);
        valores.put("detalles", detalles);
        return valores;
    }

    public static OrdenCompraRespuesta fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, OrdenCompraRespuesta.class);
    }
}
