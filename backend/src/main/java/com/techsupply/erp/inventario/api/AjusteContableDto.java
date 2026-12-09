package com.techsupply.erp.inventario.api;

import com.techsupply.erp.inventario.dominio.TipoAjuste;
import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos contables de un ajuste de inventario aplicado, para el asiento de
 * inventario. El signo lo indica {@code tipo} (POSITIVO/NEGATIVO).
 */
@Schema(name = "AjusteContableDto", description = "Datos contables de un ajuste de inventario")
public record AjusteContableDto(
        Long ajusteId,
        String numero,
        Long productoId,
        Long almacenId,
        TipoAjuste tipo,
        int cantidad,
        BigDecimal costoUnitario,
        BigDecimal monto) {
}
