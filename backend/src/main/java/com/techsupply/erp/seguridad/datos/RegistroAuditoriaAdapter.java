package com.techsupply.erp.seguridad.datos;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.RegistroAuditoriaPort;
import com.techsupply.erp.seguridad.dominio.RegistroAuditoria;
import com.techsupply.erp.seguridad.dominio.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class RegistroAuditoriaAdapter implements RegistroAuditoriaPort {
    private final RegistroAuditoriaRepository repository;
    private final UsuarioRepository usuarioRepository;

    public RegistroAuditoriaAdapter(RegistroAuditoriaRepository repository,
            UsuarioRepository usuarioRepository) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void guardar(String tabla, Long registroId, AccionAuditoria accion,
            String valorAnterior, String valorNuevo) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        String identificador = "sistema";
        Usuario usuario = null;

        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() != null
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            String username = authentication.getName();
            if (username != null && !username.isBlank()) {
                identificador = username;
                Optional<Usuario> encontrado = usuarioRepository.findByUsername(username);
                if (encontrado.isPresent()) {
                    usuario = encontrado.get();
                }
            }
        }

        repository.save(new RegistroAuditoria(tabla, registroId, identificador,
                accion, valorAnterior, valorNuevo, usuario));
    }
}
