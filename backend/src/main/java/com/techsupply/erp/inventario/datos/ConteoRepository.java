package com.techsupply.erp.inventario.datos;

import com.techsupply.erp.inventario.dominio.Conteo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ConteoRepository extends JpaRepository<Conteo, Long>,
        JpaSpecificationExecutor<Conteo> {
}
