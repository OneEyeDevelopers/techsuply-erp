package com.techsupply.erp.ventas.datos;

import com.techsupply.erp.ventas.dominio.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByFacturaIdOrderByFechaAscIdAsc(Long facturaId);
}
