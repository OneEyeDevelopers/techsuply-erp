package com.techsupply.erp.contabilidad.datos;

import com.techsupply.erp.contabilidad.dominio.PeriodoContable;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PeriodoContableRepository extends JpaRepository<PeriodoContable, Long> {

    Optional<PeriodoContable> findByAnioAndMes(int anio, int mes);

    List<PeriodoContable> findAllByOrderByAnioDescMesDesc();
}
