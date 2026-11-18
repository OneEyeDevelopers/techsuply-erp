package com.techsupply.erp.maestra.datos;

import com.techsupply.erp.maestra.dominio.Almacen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AlmacenRepository extends JpaRepository<Almacen, Long>,
        JpaSpecificationExecutor<Almacen> {
}
