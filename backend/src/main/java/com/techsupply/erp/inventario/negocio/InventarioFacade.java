package com.techsupply.erp.inventario.negocio;

import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.inventario.datos.ExistenciaRepository;
import com.techsupply.erp.inventario.datos.MovimientoInventarioRepository;
import com.techsupply.erp.inventario.dominio.Existencia;
import com.techsupply.erp.inventario.dominio.MotivoMovimiento;
import com.techsupply.erp.inventario.dominio.MovimientoInventario;
import com.techsupply.erp.inventario.dominio.TipoMovimiento;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventarioFacade implements InventarioApi {

    private final ExistenciaRepository existenciaRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    public InventarioFacade(ExistenciaRepository existenciaRepository,
            MovimientoInventarioRepository movimientoRepository) {
        this.existenciaRepository = existenciaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Override
    public int consultarDisponibilidad(Long productoId, Long almacenId) {
        return existenciaRepository.findByProductoIdAndAlmacenId(productoId, almacenId)
                .map(Existencia::disponible)
                .orElse(0);
    }

    @Override
    @Transactional
    public void registrarEntradaCompra(Long productoId, Long almacenId, int cantidad,
            BigDecimal costoUnitario, Long recepcionId, Long usuarioId) {
        Existencia existencia = existenciaRepository.findByProductoIdAndAlmacenId(productoId, almacenId)
                .orElseGet(() -> new Existencia(productoId, almacenId, 0, BigDecimal.ZERO));
        existencia.registrarEntrada(cantidad, costoUnitario);
        existenciaRepository.save(existencia);
        movimientoRepository.save(new MovimientoInventario(
                productoId, almacenId, TipoMovimiento.ENTRADA, MotivoMovimiento.COMPRA,
                cantidad, costoUnitario, Instant.now(), existencia, recepcionId,
                null, null, null, usuarioId));
    }
}
