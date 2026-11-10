package com.techsupply.erp.inventario.datos;

import com.techsupply.erp.inventario.dominio.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
}
