package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;

public class ReglaCobroCliente extends ReglaContableBase {
    public ReglaCobroCliente() { super(OrigenAsiento.PAGO_CLIENTE); }
}
