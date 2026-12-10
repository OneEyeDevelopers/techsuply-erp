package com.techsupply.erp.contabilidad.datos;

import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

@Component
public class ReferenciasContabilidad {

    @PersistenceContext
    private EntityManager entityManager;

    public Usuario usuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("El identificador de usuario es obligatorio");
        }
        return entityManager.getReference(Usuario.class, usuarioId);
    }
}
