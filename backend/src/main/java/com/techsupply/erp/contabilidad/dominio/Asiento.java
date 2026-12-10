package com.techsupply.erp.contabilidad.dominio;

import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "asientos_contables")
public class Asiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private LocalDate fecha;
    private String descripcion;
    @Enumerated(EnumType.STRING)
    private OrigenAsiento origenTipo;
    private Long origenId;
    private String origenNumero;
    @ManyToOne(optional = false)
    @JoinColumn(name = "periodo_contable_id")
    private PeriodoContable periodo;
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    @OneToOne
    @JoinColumn(name = "contraasiento_de_id", unique = true)
    private Asiento contraasientoDe;
    @OneToMany(mappedBy = "asiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PartidaAsiento> partidas = new ArrayList<>();

    protected Asiento() {
    }

    public Asiento(String numero, LocalDate fecha, String descripcion, OrigenAsiento origenTipo,
            Long origenId, String origenNumero, PeriodoContable periodo, Usuario usuario,
            List<PartidaAsiento> partidas) {
        if (numero == null || numero.isBlank() || fecha == null || descripcion == null
                || descripcion.isBlank() || origenTipo == null || periodo == null || usuario == null
                || (origenTipo == OrigenAsiento.MANUAL && origenId != null)
                || (origenTipo != OrigenAsiento.MANUAL && origenId == null)
                || partidas == null || partidas.size() < 2) {
            throw new IllegalArgumentException("Datos de asiento incompletos o inválidos");
        }
        if (!periodo.admiteAsientos()) {
            throw new IllegalStateException("El periodo no admite asientos");
        }
        this.numero = numero;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.origenTipo = origenTipo;
        this.origenId = origenId;
        this.origenNumero = origenNumero;
        this.periodo = periodo;
        this.usuario = usuario;
        this.partidas.addAll(partidas);
        this.partidas.forEach(partida -> partida.asignarAsiento(this));
        if (!estaBalanceado()) {
            throw new IllegalArgumentException("El asiento debe estar balanceado");
        }
    }

    public Asiento(String numero, LocalDate fecha, String descripcion, PeriodoContable periodo,
            Usuario usuario, List<PartidaAsiento> partidas) {
        this(numero, fecha, descripcion, OrigenAsiento.MANUAL, null, null, periodo, usuario, partidas);
    }

    public boolean estaBalanceado() {
        BigDecimal debe = partidas.stream()
                .map(PartidaAsiento::getDebe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal haber = partidas.stream()
                .map(PartidaAsiento::getHaber)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return debe.compareTo(haber) == 0;
    }

    public Asiento contraasiento() {
        List<PartidaAsiento> reversas = partidas.stream()
                .map(partida -> new PartidaAsiento(partida.getLinea(), partida.getCuenta(),
                        partida.getHaber(), partida.getDebe()))
                .toList();
        Asiento contraasiento = new Asiento(numero + "-C", fecha, "Contraasiento de " + numero,
                periodo, usuario, reversas);
        contraasiento.contraasientoDe = this;
        return contraasiento;
    }

    public String getNumero() { return numero; }
    public List<PartidaAsiento> getPartidas() { return List.copyOf(partidas); }
    public PeriodoContable getPeriodo() { return periodo; }

    public Long getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
    public OrigenAsiento getOrigenTipo() { return origenTipo; }
    public Long getOrigenId() { return origenId; }
    public String getOrigenNumero() { return origenNumero; }
    public Usuario getUsuario() { return usuario; }
    public Asiento getContraasientoDe() { return contraasientoDe; }
}
