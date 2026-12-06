package com.techsupply.erp.inventario.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ConteoCapturaDto(@NotEmpty List<@Valid Detalle> detalles) {
    public record Detalle(@NotNull Long productoId, @Min(0) int cantidadContada) {
    }
}
