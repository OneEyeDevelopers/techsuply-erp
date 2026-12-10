package com.techsupply.erp.contabilidad.api;

import com.techsupply.erp.contabilidad.dominio.Naturaleza;
import com.techsupply.erp.contabilidad.dominio.TipoCuenta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(name = "CuentaContableInputDto", description = "Datos para dar de alta una cuenta en el catálogo contable")
public record CuentaContableInputDto(
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 150) String nombre,
        @NotNull TipoCuenta tipo,
        @NotNull Naturaleza naturaleza,
        @Min(1) int nivel,
        boolean aceptaMovimientos,
        Long padreId) {
}
