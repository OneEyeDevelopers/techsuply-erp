package com.techsupply.erp.compras.datos;

import com.techsupply.erp.compras.dominio.CuentaPorPagar;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaPorPagarRepository extends JpaRepository<CuentaPorPagar, Long> {
}
