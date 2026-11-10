package com.techsupply.erp.contabilidad.nomina.dominio;

import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "periodos_nomina")
public class PeriodoNomina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    @Enumerated(EnumType.STRING)
    private EstadoNomina estado;
    private Instant fechaAprobacion;
    private Instant fechaPago;
    @ManyToOne(optional = false)
    @JoinColumn(name = "calculado_por_usuario_id")
    private Usuario calculadoPor;
    @OneToMany(mappedBy = "periodo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReciboNomina> recibos = new ArrayList<>();

    protected PeriodoNomina() {
    }

    public PeriodoNomina(Long id) {
        this.id = id;
    }

    public PeriodoNomina(LocalDate fechaInicio, LocalDate fechaFin, Usuario calculadoPor) {
        if (fechaInicio == null || fechaFin == null || fechaFin.isBefore(fechaInicio)
                || calculadoPor == null) {
            throw new IllegalArgumentException("Datos de periodo de nómina inválidos");
        }
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.calculadoPor = calculadoPor;
        this.estado = EstadoNomina.BORRADOR;
    }

    public void agregarRecibo(ReciboNomina recibo) {
        if (estado != EstadoNomina.BORRADOR || recibo == null) {
            throw new IllegalStateException("No se puede modificar el periodo de nómina");
        }
        recibos.add(recibo);
    }

    public void calcular() {
        if (estado != EstadoNomina.BORRADOR) {
            throw new IllegalStateException("Solo se puede calcular una nómina en borrador");
        }
        if (recibos.isEmpty()) {
            throw new IllegalStateException("La nómina debe contener al menos un recibo");
        }
    }

    public void aprobar(Usuario usuario) {
        if (estado != EstadoNomina.BORRADOR || recibos.isEmpty()) {
            throw new IllegalStateException("La nómina no está lista para aprobarse");
        }
        if (usuario == null || mismoUsuario(usuario, calculadoPor)) {
            throw new IllegalArgumentException("El aprobador debe ser distinto del calculador");
        }
        estado = EstadoNomina.APROBADA;
        fechaAprobacion = Instant.now();
    }

    public void registrarPago() {
        if (estado != EstadoNomina.APROBADA) {
            throw new IllegalStateException("Solo se puede pagar una nómina aprobada");
        }
        estado = EstadoNomina.PAGADA;
        fechaPago = Instant.now();
    }

    private static boolean mismoUsuario(Usuario primero, Usuario segundo) {
        return primero == segundo || (primero.getId() != null && primero.getId().equals(segundo.getId()));
    }

    public Long getId() { return id; }
    public EstadoNomina getEstado() { return estado; }
    public List<ReciboNomina> getRecibos() { return List.copyOf(recibos); }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
}
