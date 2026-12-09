package com.techsupply.erp.ventas.datos;

import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.maestra.dominio.Empleado;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

@Component
public class ReferenciasVentas {

    @PersistenceContext
    private EntityManager entityManager;

    public Cliente cliente(Long id) {
        return entityManager.getReference(Cliente.class, id);
    }

    public Empleado empleado(Long id) {
        return entityManager.getReference(Empleado.class, id);
    }

    public Producto producto(Long id) {
        return entityManager.getReference(Producto.class, id);
    }

    public Almacen almacen(Long id) {
        return entityManager.getReference(Almacen.class, id);
    }

    public Usuario usuario(Long id) {
        return entityManager.getReference(Usuario.class, id);
    }
}
