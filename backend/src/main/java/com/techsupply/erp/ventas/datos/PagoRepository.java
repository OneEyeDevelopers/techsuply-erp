package com.techsupply.erp.ventas.datos;

import com.techsupply.erp.ventas.dominio.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {
}
