package com.techsupply.erp.contabilidad.nomina.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dias_vacaciones_antiguedad")
public class DiasVacacionesAntiguedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int aniosAntiguedad;
    private int dias;

    protected DiasVacacionesAntiguedad() {
    }

    public DiasVacacionesAntiguedad(int aniosAntiguedad, int dias) {
        if (aniosAntiguedad < 1 || dias <= 0) {
            throw new IllegalArgumentException("Antigüedad y días deben ser válidos");
        }
        this.aniosAntiguedad = aniosAntiguedad;
        this.dias = dias;
    }

    public int getAniosAntiguedad() { return aniosAntiguedad; }
    public int getDias() { return dias; }
}
