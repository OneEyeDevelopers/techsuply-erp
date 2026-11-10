package com.techsupply.erp.seguridad.datos;

import com.techsupply.erp.seguridad.dominio.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
}
