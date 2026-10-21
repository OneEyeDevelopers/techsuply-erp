package com.techsupply.erp.compras.dominio;

import com.techsupply.erp.maestra.dominio.Departamento;
import com.techsupply.erp.maestra.dominio.Proveedor;
import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ordenes_compra")
public class OrdenCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private Instant fecha;
    private String estado;
    private BigDecimal total;
    @ManyToOne(optional = false)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;
    @ManyToOne
    @JoinColumn(name = "requisicion_id")
    private Requisicion requisicion;
    @ManyToOne(optional = false)
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;
    @ManyToOne(optional = false)
    @JoinColumn(name = "creada_por_usuario_id")
    private Usuario creadaPor;

    protected OrdenCompra() {
    }

    public OrdenCompra(Long id) { this.id = id; }

    public Long getId() { return id; }
}
