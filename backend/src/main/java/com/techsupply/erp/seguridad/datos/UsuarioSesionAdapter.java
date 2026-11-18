package com.techsupply.erp.seguridad.datos;

import com.techsupply.erp.componentes.autenticacion.UsuarioSesionPort;
import com.techsupply.erp.seguridad.dominio.Usuario;
import com.techsupply.erp.seguridad.dominio.TokenRenovacion;
import java.time.Instant;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.stereotype.Component;

@Component
public class UsuarioSesionAdapter implements UsuarioSesionPort {
    private final UsuarioRepository repository;
    private final TokenRenovacionRepository tokenRepository;

    public UsuarioSesionAdapter(UsuarioRepository repository,
            TokenRenovacionRepository tokenRepository) {
        this.repository = repository;
        this.tokenRepository = tokenRepository;
    }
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
    @Override
    public void guardarRefreshToken(String username, String refreshToken) {
        repository.findByUsername(username).ifPresent(usuario -> {
            Instant ahora = Instant.now();
            TokenRenovacion token = new TokenRenovacion(
                    hash(refreshToken), ahora, ahora.plus(java.time.Duration.ofDays(7)), usuario);
            tokenRepository.save(token);
        });
    }
    @Override
    public Optional<UsuarioSesion> buscarPorRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return Optional.empty();
        }
        return tokenRepository.findByTokenHash(hash(refreshToken))
                .filter(token -> token.esValido(Instant.now()))
                .map(token -> mapear(token.getUsuario()));
    }
    @Override
    public void revocarRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        tokenRepository.findByTokenHash(hash(refreshToken)).ifPresent(token -> {
            token.revocar();
            tokenRepository.save(token);
        });
    }
    private UsuarioSesion mapear(Usuario usuario) {
        return new UsuarioSesion(usuario.getId(), usuario.getUsername(), usuario.getPasswordHash(), usuario.isActivo(),
                usuario.estaBloqueado(Instant.now()), usuario.getIntentosFallidos(),
                usuario.getRoles().stream().map(rol -> rol.getCodigo()).toList(),
                usuario.getRoles().stream()
                        .flatMap(rol -> rol.getPermisos().stream())
                        .map(permiso -> permiso.getArea() + "_" + permiso.getAccion().name())
                        .distinct()
                        .toList());
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 no está disponible", exception);
        }
    }
}
