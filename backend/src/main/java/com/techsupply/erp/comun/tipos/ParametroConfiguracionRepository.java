package com.techsupply.erp.comun.tipos;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroConfiguracionRepository
        extends JpaRepository<ParametroConfiguracion, Long> {

    Optional<ParametroConfiguracion> findByAmbitoAndClave(String ambito, String clave);
}
