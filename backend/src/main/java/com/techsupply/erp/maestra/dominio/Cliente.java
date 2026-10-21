package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String identificadorFiscal;
    private String contacto;
    private String telefono;
    private String correo;
    private String direccion;
    private BigDecimal limiteCredito;
    private Integer plazoCreditoDias;
    private boolean activo;
    @ManyToOne
    @JoinColumn(name = "zona_entrega_id")
    private ZonaEntrega zonaEntrega;
    @ManyToOne
    @JoinColumn(name = "ejecutivo_ventas_id")
    private Empleado ejecutivoVentas;

    protected Cliente() {
    }

    public Cliente(Long id) {
        this.id = id;
    }

    public Cliente(String nombre, BigDecimal limiteCredito, Integer plazoCreditoDias) {
        if (nombre == null || nombre.isBlank() || limiteCredito == null || limiteCredito.signum() < 0
                || plazoCreditoDias == null || plazoCreditoDias < 0) {
            throw new IllegalArgumentException("Datos de cliente incompletos o inválidos");
        }
        this.nombre = nombre;
        this.limiteCredito = limiteCredito;
        this.plazoCreditoDias = plazoCreditoDias;
        this.activo = true;
    }

    public Long getId() {
        return id;
    }
}
