package com.techsupply.erp.componentes.auditoria;

public interface RegistroAuditoriaPort {
    void guardar(String tabla, Long registroId, AccionAuditoria accion,
            String valorAnterior, String valorNuevo);
}
