package com.techsupply.erp.contabilidad.datos;

import com.techsupply.erp.contabilidad.dominio.Asiento;
import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AsientoRepository extends JpaRepository<Asiento, Long>, JpaSpecificationExecutor<Asiento> {

    boolean existsByOrigenTipoAndOrigenId(OrigenAsiento origenTipo, Long origenId);

    boolean existsByContraasientoDe_Id(Long asientoId);

    Optional<Asiento> findFirstByOrigenTipoAndOrigenId(OrigenAsiento origenTipo, Long origenId);

    List<Asiento> findByOrigenTipoAndOrigenIdOrderByFechaAscIdAsc(OrigenAsiento origenTipo, Long origenId);

    List<Asiento> findByPeriodo_IdOrderByFechaAscIdAsc(Long periodoId);
}
