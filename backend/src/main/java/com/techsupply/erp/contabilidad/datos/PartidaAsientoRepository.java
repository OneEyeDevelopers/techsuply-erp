package com.techsupply.erp.contabilidad.datos;

import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartidaAsientoRepository extends JpaRepository<PartidaAsiento, Long> {
}
