package com.techsupply.erp.maestra.datos;

import com.techsupply.erp.maestra.dominio.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
}
