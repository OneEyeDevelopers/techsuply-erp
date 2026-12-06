package com.techsupply.erp.inventario.datos;

import com.techsupply.erp.inventario.dominio.AjusteInventario;
import com.techsupply.erp.inventario.dominio.EstadoAjuste;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AjusteInventarioRepository extends JpaRepository<AjusteInventario, Long>,
        JpaSpecificationExecutor<AjusteInventario> {

    long countByEstado(EstadoAjuste estado);
}
