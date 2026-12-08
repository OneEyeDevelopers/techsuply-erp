package com.techsupply.erp.ventas.datos;

import com.techsupply.erp.ventas.dominio.Cotizacion;
import com.techsupply.erp.ventas.dominio.EstadoCotizacion;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long>, JpaSpecificationExecutor<Cotizacion> {

    List<Cotizacion> findAllByEstadoAndFechaVigenciaBefore(EstadoCotizacion estado, LocalDate fecha);
}
