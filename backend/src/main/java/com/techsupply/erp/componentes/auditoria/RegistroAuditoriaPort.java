package com.techsupply.erp.componentes.auditoria;

public interface RegistroAuditoriaPort {
    void guardar(String tabla, AccionAuditoria accion, String anterior, String nuevo);
}
