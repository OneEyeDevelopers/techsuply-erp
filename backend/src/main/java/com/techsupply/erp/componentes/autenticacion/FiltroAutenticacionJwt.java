package com.techsupply.erp.componentes.autenticacion;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class FiltroAutenticacionJwt extends OncePerRequestFilter {

    private final ProveedorJwt proveedorJwt;

    public FiltroAutenticacionJwt(ProveedorJwt proveedorJwt) {
        this.proveedorJwt = proveedorJwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = proveedorJwt.validar(header.substring(7));
                String roles = claims.get("roles", String.class);
                List<String> authorities = new ArrayList<>(
                        AuthorityUtils.commaSeparatedStringToAuthorityList(
                                roles == null ? "" : roles).stream().map(Object::toString).toList());
                Object permisos = claims.get("permisos");
                if (permisos instanceof List<?> permisosList) {
                    permisosList.stream()
                            .map(Object::toString)
                            .forEach(authorities::add);
                }
                var authentication = new UsernamePasswordAuthenticationToken(claims.getSubject(),
                        null,
                        authorities.stream()
                                .map(permisosAuthority -> new org.springframework.security.core.authority
                                        .SimpleGrantedAuthority(permisosAuthority))
                                .toList());
                authentication.setDetails(claims.get("uid"));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (RuntimeException exception) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
