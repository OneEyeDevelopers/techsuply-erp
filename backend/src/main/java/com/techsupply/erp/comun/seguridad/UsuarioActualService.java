package com.techsupply.erp.comun.seguridad;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Expone la identidad del usuario autenticado de la petición actual.
 * El filtro JWT deja el id del usuario en {@code Authentication.getDetails()}
 * a partir del claim {@code uid} del token de acceso.
 */
@Component
public class UsuarioActualService {

    public Long id() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("Se requiere un usuario autenticado");
        }
        Object uid = authentication.getDetails();
        if (uid instanceof Number numero) {
            return numero.longValue();
        }
        if (uid != null && !uid.toString().isBlank()) {
            try {
                return Long.valueOf(uid.toString());
            } catch (NumberFormatException excepcion) {
                // Continúa hacia el error común de abajo.
            }
        }
        throw new IllegalStateException("El token no contiene el identificador del usuario");
    }
}
