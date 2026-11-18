package com.techsupply.erp.comun.tipos;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

public interface SecuenciaRepository extends JpaRepository<Secuencia, Long> {

    List<Secuencia> findAllByOrderByTipoDocumentoAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Secuencia> findByTipoDocumento(String tipoDocumento);
}
