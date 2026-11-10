package com.techsupply.erp.maestra.datos;

import com.techsupply.erp.maestra.dominio.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
