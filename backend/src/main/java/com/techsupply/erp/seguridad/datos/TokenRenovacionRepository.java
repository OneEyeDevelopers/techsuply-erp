package com.techsupply.erp.seguridad.datos;

import com.techsupply.erp.seguridad.dominio.TokenRenovacion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenRenovacionRepository extends JpaRepository<TokenRenovacion, Long> {

    Optional<TokenRenovacion> findByTokenHash(String tokenHash);
}
