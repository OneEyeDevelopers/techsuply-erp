package com.techsupply.erp.maestra.api;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LineaProductoDto", description = "Línea, familia o subfamilia de productos")
public record LineaProductoDto(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Código", example = "COMP") String codigo,
        @Schema(description = "Nombre", example = "Componentes Electrónicos") String nombre,
        @Schema(description = "Nivel (1 línea, 2 familia, 3 subfamilia)", example = "1") int nivel,
        @Schema(description = "Prefijo del SKU (solo nivel 1)", example = "CMP") String prefijoSku,
        @Schema(description = "Línea padre") Long lineaPadreId,
        @Schema(description = "Departamento de imputación") Long departamentoId,
        @Schema(description = "Indica si está activa", example = "true") boolean activo) {
}
