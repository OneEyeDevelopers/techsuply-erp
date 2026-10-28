package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.contabilidad.dominio.Asiento;
import com.techsupply.erp.contabilidad.dominio.CuentaContable;
import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import com.techsupply.erp.contabilidad.dominio.PeriodoContable;
import com.techsupply.erp.comun.eventos.EventoContable;
import java.util.function.Function;
import java.time.LocalDate;
import java.util.List;

public class FabricaAsientos {

    private final List<ReglaContable> reglas;
    private final Function<Long, PeriodoContable> periodos;
    private final Function<Long, com.techsupply.erp.seguridad.dominio.Usuario> usuarios;
    private final Function<Long, CuentaContable> cuentas;

    public FabricaAsientos(List<ReglaContable> reglas,
            Function<Long, PeriodoContable> periodos,
            Function<Long, com.techsupply.erp.seguridad.dominio.Usuario> usuarios,
            Function<Long, CuentaContable> cuentas) {
        if (reglas == null || reglas.isEmpty()) {
            throw new IllegalArgumentException("Debe existir al menos una regla contable");
        }
        this.reglas = List.copyOf(reglas);
        this.periodos = requireResolver(periodos, "periodos");
        this.usuarios = requireResolver(usuarios, "usuarios");
        this.cuentas = requireResolver(cuentas, "cuentas");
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
        OrigenAsiento origen = OrigenAsiento.valueOf(evento.origen());
        List<PartidaAsiento> partidas = regla.generarPartidas(evento).stream()
                .map(partida -> new PartidaAsiento(partida.linea(),
                        requireResolved(cuentas.apply(partida.cuentaId()), "cuenta", partida.cuentaId()),
                        partida.debe(), partida.haber()))
                .toList();
        return new Asiento(
                numero(evento),
                LocalDate.ofInstant(evento.ocurridoEn(), java.time.ZoneOffset.UTC),
                "Asiento generado por " + evento.origen(),
                origen,
                evento.origenId(),
                evento.origenNumero(),
                requireResolved(periodos.apply(evento.periodoId()), "periodo", evento.periodoId()),
                requireResolved(usuarios.apply(evento.usuarioId()), "usuario", evento.usuarioId()),
                partidas);
    }

    private static <T> Function<Long, T> requireResolver(Function<Long, T> resolver, String name) {
        if (resolver == null) {
            throw new IllegalArgumentException("El resolvedor de " + name + " es obligatorio");
        }
        return resolver;
    }

    private static <T> T requireResolved(T value, String name, Long id) {
        if (value == null) {
            throw new IllegalArgumentException("No existe " + name + " con identificador " + id);
        }
        return value;
    }

    private static String numero(EventoContable evento) {
        return evento.origen() + "-" + (evento.origenId() == null ? "MANUAL" : evento.origenId());
    }
}
