package com.techsupply.erp.seguridad.dominio;

import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.maestra.dominio.Empleado;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String correo;
    @Column(name = "password_hash")
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private TipoUsuario tipo;
    private boolean activo;
    @Column(name = "intentos_fallidos")
    private int intentosFallidos;
    @Column(name = "bloqueado_hasta")
    private Instant bloqueadoHasta;
    @Column(name = "ultimo_acceso")
    private Instant ultimoAcceso;

    @ManyToMany
    @JoinTable(name = "usuarios_roles",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id"))
    private List<Rol> roles = new ArrayList<>();

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TokenRenovacion> tokensRenovacion = new ArrayList<>();

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TokenRecuperacion> tokensRecuperacion = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    protected Usuario() {
    }

    public Usuario(String username, String correo, String passwordHash, TipoUsuario tipo) {
        this.username = required(username, "username");
        this.correo = required(correo, "correo");
        this.passwordHash = required(passwordHash, "passwordHash");
        this.tipo = tipo == null ? TipoUsuario.INTERNO : tipo;
        this.activo = true;
    }

    public void registrarIntentoFallido() {
        intentosFallidos++;
    }

    public void bloquear() {
        bloqueadoHasta = Instant.now().plusSeconds(900);
    }

    public void reiniciarIntentos() {
        intentosFallidos = 0;
        bloqueadoHasta = null;
    }

    public void registrarAcceso(Instant acceso) {
        if (acceso == null) {
            throw new IllegalArgumentException("El acceso es obligatorio");
        }
        ultimoAcceso = acceso;
        reiniciarIntentos();
    }

    public void asignarRol(Rol rol) {
        if (rol == null || roles.contains(rol)) {
            return;
        }
        roles.add(rol);
    }

    public void vincularEmpleado(Empleado empleado) {
        if (tipo != TipoUsuario.INTERNO) {
            throw new IllegalStateException("Solo un usuario interno puede vincular un empleado");
        }
        this.empleado = empleado;
        this.cliente = null;
    }

    public void vincularCliente(Cliente cliente) {
        if (tipo != TipoUsuario.CLIENTE) {
            throw new IllegalStateException("Solo un usuario cliente puede vincular un cliente");
        }
        this.cliente = cliente;
        this.empleado = null;
    }

    public boolean estaBloqueado(Instant ahora) {
        return bloqueadoHasta != null && bloqueadoHasta.isAfter(ahora);
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " es obligatorio");
        }
        return value;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getCorreo() { return correo; }
    public String getPasswordHash() { return passwordHash; }
    public TipoUsuario getTipo() { return tipo; }
    public boolean isActivo() { return activo; }
    public int getIntentosFallidos() { return intentosFallidos; }
    public Instant getBloqueadoHasta() { return bloqueadoHasta; }
    public Instant getUltimoAcceso() { return ultimoAcceso; }
    public List<Rol> getRoles() { return List.copyOf(roles); }
    public Empleado getEmpleado() { return empleado; }
    public Cliente getCliente() { return cliente; }
}
