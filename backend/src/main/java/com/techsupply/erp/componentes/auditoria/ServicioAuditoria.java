package com.techsupply.erp.componentes.auditoria;

import com.techsupply.erp.comun.tipos.JsonCodec;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class ServicioAuditoria {

    private final RegistroAuditoriaPort repositorio;
    private final JsonCodec jsonCodec;

    public ServicioAuditoria(RegistroAuditoriaPort repositorio, JsonCodec jsonCodec) {
        this.repositorio = repositorio;
        this.jsonCodec = jsonCodec;
    }

    @Transactional
    public void registrar(Object referencia, Object anterior, Object nuevo,
            AccionAuditoria accion) {
        String tabla = referencia == null ? "desconocida" : referencia.getClass().getSimpleName();
        repositorio.guardar(tabla, accion, jsonCodec.toJson(anterior), jsonCodec.toJson(nuevo));
    }
}
