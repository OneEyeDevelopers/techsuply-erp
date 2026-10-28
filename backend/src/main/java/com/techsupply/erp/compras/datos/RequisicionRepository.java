package com.techsupply.erp.compras.datos;

import com.techsupply.erp.compras.dominio.Requisicion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequisicionRepository extends JpaRepository<Requisicion, Long> {
}
