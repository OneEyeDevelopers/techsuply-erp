package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.compras.api.ComprasApi;
import com.techsupply.erp.compras.datos.OrdenCompraRepository;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.OrdenCompra;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdenCompraService implements ComprasApi {

    private final OrdenCompraRepository ordenCompraRepository;
    private final RequisicionRepository requisicionRepository;
    private final ReglasOrdenCompra reglas;

    public OrdenCompraService(OrdenCompraRepository ordenCompraRepository,
            RequisicionRepository requisicionRepository, ReglasOrdenCompra reglas) {
        this.ordenCompraRepository = ordenCompraRepository;
        this.requisicionRepository = requisicionRepository;
        this.reglas = reglas;
    }

    @Override
    @Transactional
    public OrdenCompra crearDesdeRequisicion(Long requisicionId) {
        if (requisicionId == null) {
            throw new IllegalArgumentException("El id de requisición es obligatorio");
        }
        OrdenCompra orden = requisicionRepository.findById(requisicionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe la requisición " + requisicionId))
                .convertirEnOrden();
        return ordenCompraRepository.save(orden);
    }

    @Override
    @Transactional
    public OrdenCompra emitir(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de orden de compra es obligatorio");
        }
        OrdenCompra orden = ordenCompraRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la orden de compra " + id));
        reglas.validarEmision(orden);
        orden.emitir();
        return ordenCompraRepository.save(orden);
    }
}
