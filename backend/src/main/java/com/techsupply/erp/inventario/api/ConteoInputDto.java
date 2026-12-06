package com.techsupply.erp.inventario.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public record ConteoInputDto(
        @NotNull Long almacenId,
        @NotNull @Pattern(regexp = "[ABC]") String claseAbc,
        List<Long> productoIds) {
}
