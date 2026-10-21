package com.techsupply.erp.compras.dominio;

import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "requisiciones")
public class Requisicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private Instant fecha;
    private String estado;
    @ManyToOne(optional = false)
    @JoinColumn(name = "creada_por_usuario_id")
    private Usuario creadaPor;

    protected Requisicion() {
    }

    public Requisicion(Long id) { this.id = id; }

    public Long getId() { return id; }
}
