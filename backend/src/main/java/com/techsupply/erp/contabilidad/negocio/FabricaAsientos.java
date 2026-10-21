package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.contabilidad.dominio.Asiento;
import java.time.LocalDate;
import java.util.List;

public class FabricaAsientos {

    private final List<ReglaContable> reglas;

    public FabricaAsientos(List<ReglaContable> reglas) {
        if (reglas == null || reglas.isEmpty()) {
            throw new IllegalArgumentException("Debe existir al menos una regla contable");
        }
        this.reglas = List.copyOf(reglas);
    }

    public Asiento crear(EventoContable evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento contable es obligatorio");
        }
        ReglaContable regla = reglas.stream()
                .filter(candidata -> candidata.soporta(evento))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe una regla contable para el origen " + evento.origen()));
        return new Asiento(
                numero(evento),
                LocalDate.ofInstant(evento.ocurridoEn(), java.time.ZoneOffset.UTC),
                "Asiento generado por " + evento.origen(),
                evento.origen(),
                evento.origenId(),
                evento.origenNumero(),
                evento.periodo(),
                evento.usuario(),
                regla.generarPartidas(evento));
    }

    private static String numero(EventoContable evento) {
        return evento.origen().name() + "-" + (evento.origenId() == null ? "MANUAL" : evento.origenId());
    }
}
