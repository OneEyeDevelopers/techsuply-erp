package com.techsupply.erp.contabilidad.datos;

import com.techsupply.erp.contabilidad.dominio.CuentaContable;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaContableRepository extends JpaRepository<CuentaContable, Long> {

    Optional<CuentaContable> findByCodigo(String codigo);

    List<CuentaContable> findAllByOrderByCodigoAsc();
}
