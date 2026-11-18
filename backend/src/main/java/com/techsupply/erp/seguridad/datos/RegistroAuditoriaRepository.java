package com.techsupply.erp.seguridad.datos;

import com.techsupply.erp.seguridad.dominio.RegistroAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroAuditoriaRepository extends JpaRepository<RegistroAuditoria, Long> {
    Page<RegistroAuditoria> findAllByOrderByFechaDesc(Pageable pageable);
}
