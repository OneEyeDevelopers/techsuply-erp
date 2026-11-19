package com.techsupply.erp.maestra.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LineaProductoInputDto", description = "Datos para crear o actualizar una línea")
public record LineaProductoInputDto(
        @Schema(description = "Código", example = "COMP") @NotBlank String codigo,
        @Schema(description = "Nombre", example = "Componentes Electrónicos") @NotBlank String nombre,
        @Schema(description = "Nivel (1 línea, 2 familia, 3 subfamilia)", example = "1")
                @NotNull @Min(1) @Max(3) Integer nivel,
        @Schema(description = "Prefijo del SKU (solo nivel 1)", example = "CMP") String prefijoSku,
        @Schema(description = "Línea padre (niveles 2 y 3)") Long lineaPadreId,
        @Schema(description = "Departamento de imputación") Long departamentoId) {
}
