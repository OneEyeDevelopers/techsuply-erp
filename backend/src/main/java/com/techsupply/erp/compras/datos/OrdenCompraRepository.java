package com.techsupply.erp.compras.datos;

import com.techsupply.erp.compras.dominio.OrdenCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OrdenCompraRepository
        extends JpaRepository<OrdenCompra, Long>, JpaSpecificationExecutor<OrdenCompra> {
}
