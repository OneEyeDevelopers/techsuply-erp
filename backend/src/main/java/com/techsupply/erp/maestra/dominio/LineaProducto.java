package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "lineas_producto")
public class LineaProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codigo;
    private String nombre;
    private int nivel;
    private String prefijoSku;
    private boolean activo;
    @ManyToOne
    @JoinColumn(name = "linea_padre_id")
    private LineaProducto padre;
    @ManyToOne
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    protected LineaProducto() {
    }

    public LineaProducto(Long id) {
        this.id = id;
    }

    public LineaProducto(String codigo, String nombre, int nivel, String prefijoSku,
            LineaProducto padre, Departamento departamento) {
        validar(codigo, nombre, nivel, prefijoSku, padre);
        this.codigo = codigo;
        this.nombre = nombre;
        this.nivel = nivel;
        this.prefijoSku = prefijoSku;
        this.padre = padre;
        this.departamento = departamento;
        this.activo = true;
    }

    public void actualizarDatos(String codigo, String nombre, int nivel, String prefijoSku,
            LineaProducto padre, Departamento departamento) {
        validar(codigo, nombre, nivel, prefijoSku, padre);
        this.codigo = codigo;
        this.nombre = nombre;
        this.nivel = nivel;
        this.prefijoSku = prefijoSku;
        this.padre = padre;
        this.departamento = departamento;
    }

    public void darDeBaja() {
        activo = false;
    }

    private static void validar(String codigo, String nombre, int nivel, String prefijoSku,
            LineaProducto padre) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()
                || nivel < 1 || nivel > 3 || (nivel == 1 && (padre != null
                        || prefijoSku == null || prefijoSku.isBlank()))
                || (nivel > 1 && (padre == null
                        || (prefijoSku != null && !prefijoSku.isBlank())))) {
            throw new IllegalArgumentException("Datos de línea de producto inválidos");
        }
    }

    public LineaProducto raiz() {
        LineaProducto actual = this;
        while (actual.padre != null) {
            actual = actual.padre;
        }
        return actual;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getNivel() { return nivel; }
    public String getPrefijoSku() { return prefijoSku; }
    public boolean isActivo() { return activo; }
    public LineaProducto getPadre() { return padre; }
    public Departamento getDepartamento() { return departamento; }
}
