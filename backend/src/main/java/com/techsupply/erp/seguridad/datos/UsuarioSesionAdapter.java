package com.techsupply.erp.seguridad.datos;

import com.techsupply.erp.componentes.autenticacion.UsuarioSesionPort;
import com.techsupply.erp.seguridad.dominio.Usuario;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class UsuarioSesionAdapter implements UsuarioSesionPort {
    private final UsuarioRepository repository;
    public UsuarioSesionAdapter(UsuarioRepository repository) { this.repository = repository; }
    public Optional<UsuarioSesion> buscar(String username) {
        return repository.findByUsername(username).map(this::mapear);
    }
    public void registrarFallo(UsuarioSesion usuario) {
        repository.findByUsername(usuario.username()).ifPresent(entity -> {
            entity.registrarIntentoFallido();
            if (entity.getIntentosFallidos() >= 5) entity.bloquear();
            repository.save(entity);
        });
    }
    public void registrarAcceso(UsuarioSesion usuario, Instant instante) {
        repository.findByUsername(usuario.username()).ifPresent(entity -> {
            entity.registrarAcceso(instante);
            repository.save(entity);
        });
    }
    private UsuarioSesion mapear(Usuario usuario) {
        return new UsuarioSesion(usuario.getUsername(), usuario.getPasswordHash(), usuario.isActivo(),
                usuario.estaBloqueado(Instant.now()), usuario.getIntentosFallidos(),
                usuario.getRoles().stream().map(rol -> rol.getNombre()).toList());
    }
}
