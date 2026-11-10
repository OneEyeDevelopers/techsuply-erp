package com.techsupply.erp.comun.tipos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecuenciaRepository extends JpaRepository<Secuencia, Long> {

    List<Secuencia> findAllByOrderByTipoDocumentoAsc();
}
