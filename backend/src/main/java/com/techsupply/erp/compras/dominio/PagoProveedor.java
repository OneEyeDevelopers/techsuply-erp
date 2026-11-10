package com.techsupply.erp.compras.dominio;

import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "pagos_proveedor")
public class PagoProveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal monto;
    private LocalDate fecha;
    @Enumerated(EnumType.STRING)
    private MedioPago medio;
    private String referencia;
    @ManyToOne(optional = false)
    @JoinColumn(name = "cuenta_por_pagar_id")
    private CuentaPorPagar cuentaPorPagar;
    @ManyToOne(optional = false)
    @JoinColumn(name = "registrado_por_usuario_id")
    private Usuario registradoPor;

    protected PagoProveedor() {}

    public PagoProveedor(BigDecimal monto, LocalDate fecha, MedioPago medio, String referencia,
            Usuario registradoPor) {
        if (monto == null || monto.signum() <= 0 || fecha == null || medio == null || registradoPor == null) {
            throw new IllegalArgumentException("Datos de pago inválidos");
        }
        this.monto = monto;
        this.fecha = fecha;
        this.medio = medio;
        this.referencia = referencia;
        this.registradoPor = registradoPor;
    }

    void asignarCuenta(CuentaPorPagar cuentaPorPagar) { this.cuentaPorPagar = cuentaPorPagar; }
    public BigDecimal getMonto() { return monto; }
}
