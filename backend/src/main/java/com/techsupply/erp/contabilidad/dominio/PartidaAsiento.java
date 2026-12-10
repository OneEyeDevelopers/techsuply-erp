package com.techsupply.erp.contabilidad.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "partidas_asiento")
public class PartidaAsiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int linea;
    private BigDecimal debe;
    private BigDecimal haber;
    @ManyToOne(optional = false)
    @JoinColumn(name = "asiento_id")
    private Asiento asiento;
    @ManyToOne(optional = false)
    @JoinColumn(name = "cuenta_contable_id")
    private CuentaContable cuenta;

    protected PartidaAsiento() {
    }

    public PartidaAsiento(int linea, CuentaContable cuenta, BigDecimal debe, BigDecimal haber) {
        if (linea < 1 || cuenta == null || debe == null || haber == null
                || debe.signum() < 0 || haber.signum() < 0
                || (debe.signum() == 0 && haber.signum() == 0)
                || (debe.signum() > 0 && haber.signum() > 0)) {
            throw new IllegalArgumentException("Datos de partida inválidos");
        }
        this.linea = linea;
        this.cuenta = cuenta;
        this.debe = debe;
        this.haber = haber;
    }

    void asignarAsiento(Asiento asiento) {
        this.asiento = asiento;
    }

    public int getLinea() { return linea; }
    public BigDecimal getDebe() { return debe; }
    public BigDecimal getHaber() { return haber; }
    public CuentaContable getCuenta() { return cuenta; }
    public Asiento getAsiento() { return asiento; }
}
