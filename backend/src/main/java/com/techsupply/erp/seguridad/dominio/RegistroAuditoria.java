package com.techsupply.erp.seguridad.dominio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

@Entity
@Table(name = "auditoria")
public class RegistroAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "tabla_origen")
    private String tablaOrigen;
    @Column(name = "registro_id")
    private Long registroId;
    @Column(name = "identificador_usuario")
    private String identificadorUsuario;
    @Enumerated(EnumType.STRING)
    private AccionAuditoria accion;
    private Instant fecha;
    @Column(name = "valores_anteriores", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String valoresAnteriores;
    @Column(name = "valores_nuevos", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String valoresNuevos;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    protected RegistroAuditoria() {
    }

    public RegistroAuditoria(String tablaOrigen, Long registroId, String identificadorUsuario,
            AccionAuditoria accion, String valoresAnteriores, String valoresNuevos,
            Usuario usuario) {
        this.tablaOrigen = required(tablaOrigen, "tablaOrigen");
        this.registroId = registroId;
        this.identificadorUsuario = required(identificadorUsuario, "identificadorUsuario");
        this.accion = accion == null ? AccionAuditoria.MODIFICAR : accion;
        this.fecha = Instant.now();
        this.valoresAnteriores = valoresAnteriores;
        this.valoresNuevos = valoresNuevos;
        this.usuario = usuario;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " es obligatorio");
        }
        return value;
    }

    public Long getId() { return id; }
    public String getTablaOrigen() { return tablaOrigen; }
    public Long getRegistroId() { return registroId; }
    public String getIdentificadorUsuario() { return identificadorUsuario; }
    public AccionAuditoria getAccion() { return accion; }
    public Instant getFecha() { return fecha; }
    public String getValoresAnteriores() { return valoresAnteriores; }
    public String getValoresNuevos() { return valoresNuevos; }
    public Usuario getUsuario() { return usuario; }
}
