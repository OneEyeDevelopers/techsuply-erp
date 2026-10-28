package com.techsupply.erp.seguridad.datos;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.RegistroAuditoriaPort;
import com.techsupply.erp.seguridad.dominio.RegistroAuditoria;
import org.springframework.stereotype.Component;

@Component
public class RegistroAuditoriaAdapter implements RegistroAuditoriaPort {
    private final RegistroAuditoriaRepository repository;

    public RegistroAuditoriaAdapter(RegistroAuditoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void guardar(String tabla, AccionAuditoria accion, String anterior, String nuevo) {
        repository.save(new RegistroAuditoria(tabla, null, "sistema", accion, anterior, nuevo, null));
    }
}
