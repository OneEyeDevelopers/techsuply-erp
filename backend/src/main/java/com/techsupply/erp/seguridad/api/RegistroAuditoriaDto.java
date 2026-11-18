package com.techsupply.erp.seguridad.api;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.seguridad.dominio.RegistroAuditoria;
import java.time.Instant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "RegistroAuditoriaDto", description = "Registro de la bitácora")
public record RegistroAuditoriaDto(
        Long id,
        String tablaOrigen,
        Long registroId,
        String identificadorUsuario,
        AccionAuditoria accion,
        Instant fecha,
        String valoresAnteriores,
        String valoresNuevos) {

    public static RegistroAuditoriaDto desde(RegistroAuditoria registro) {
        return new RegistroAuditoriaDto(
                registro.getId(),
                registro.getTablaOrigen(),
                registro.getRegistroId(),
                registro.getIdentificadorUsuario(),
                registro.getAccion(),
                registro.getFecha(),
                registro.getValoresAnteriores(),
                registro.getValoresNuevos());
    }
}
