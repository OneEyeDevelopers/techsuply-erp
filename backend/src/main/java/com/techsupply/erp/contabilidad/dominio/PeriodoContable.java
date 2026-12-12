package com.techsupply.erp.contabilidad.dominio;

import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "periodos_contables")
public class PeriodoContable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int anio;
    private int mes;
    @Enumerated(EnumType.STRING)
    private EstadoPeriodo estado;
    @JoinColumn(name = "cerrado_por_usuario_id")
    @ManyToOne
    private Usuario cerradoPor;
    private Instant fechaCierre;

    protected PeriodoContable() {
    }

    public PeriodoContable(int anio, int mes) {
        if (anio < 1 || mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Año o mes contable inválido");
        }
        this.anio = anio;
        this.mes = mes;
        this.estado = EstadoPeriodo.ABIERTO;
    }

    public void cerrar(Usuario usuario) {
        if (estado != EstadoPeriodo.ABIERTO || usuario == null) {
            throw new IllegalStateException("El periodo no puede cerrarse");
        }
        estado = EstadoPeriodo.CERRADO;
        cerradoPor = usuario;
        fechaCierre = Instant.now();
    }

    public void reabrir(Usuario usuario, String motivo) {
        if (estado != EstadoPeriodo.CERRADO || usuario == null
                || motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Usuario y motivo son obligatorios para reabrir");
        }
        estado = EstadoPeriodo.ABIERTO;
        cerradoPor = null;
        fechaCierre = null;
    }

    public boolean admiteAsientos() {
        return estado == EstadoPeriodo.ABIERTO;
    }

    public EstadoPeriodo getEstado() { return estado; }

    public Long getId() { return id; }
    public int getAnio() { return anio; }
    public int getMes() { return mes; }
    public com.techsupply.erp.seguridad.dominio.Usuario getCerradoPor() { return cerradoPor; }
    public Instant getFechaCierre() { return fechaCierre; }
}
