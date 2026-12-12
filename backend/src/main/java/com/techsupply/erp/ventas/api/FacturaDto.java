package com.techsupply.erp.ventas.api;

import com.techsupply.erp.ventas.dominio.EstadoFactura;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FacturaDto(
        Long id,
        String numero,
        Long remisionId,
        String remisionNumero,
        Long ordenVentaId,
        String ordenNumero,
        Long clienteId,
        String clienteNombre,
        LocalDate fecha,
        LocalDate fechaVencimiento,
        BigDecimal montoBase,
        BigDecimal impuestos,
        BigDecimal total,
        BigDecimal saldo,
        EstadoFactura estado,
        List<PagoDto> pagos) {
}
