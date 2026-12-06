package com.techsupply.erp.inventario.api;

import jakarta.validation.constraints.NotBlank;

public record RechazoAjusteDto(@NotBlank String motivo) {
}
