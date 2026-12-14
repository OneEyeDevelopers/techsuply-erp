package com.techsupply.erp.reporteria.negocio;


import org.springframework.beans.factory.annotation.Autowired;
import com.techsupply.erp.reporteria.api.DashboardRolDto;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

@Component
public class DashboardCache {

    public static final Duration TTL = Duration.ofSeconds(60);

    private record Clave(String rol, LocalDate desde, LocalDate hasta) {
    }

    private record Entrada(DashboardRolDto valor, Instant expiraEn) {
    }

    private final ConcurrentHashMap<Clave, Entrada> entradas = new ConcurrentHashMap<>();
    private final Clock clock;

    @Autowired

    public DashboardCache() {
        this(Clock.systemUTC());
    }

    DashboardCache(Clock clock) {
        this.clock = clock;
    }

    public DashboardRolDto obtenerOCalcular(String rol, LocalDate desde, LocalDate hasta,
            Supplier<DashboardRolDto> proveedor) {
        Instant ahora = clock.instant();
        Clave clave = new Clave(rol, desde, hasta);
        Entrada actual = entradas.get(clave);
        if (actual != null && ahora.isBefore(actual.expiraEn())) {
            DashboardRolDto hit = actual.valor();
            return new DashboardRolDto(
                    hit.rol(), hit.desde(), hit.hasta(), hit.generadoEn(), true, hit.indicadores());
        }
        DashboardRolDto calculado = proveedor.get();
        entradas.put(clave, new Entrada(calculado, ahora.plus(TTL)));
        return calculado;
    }

    public void invalidarTodo() {
        entradas.clear();
    }
}
