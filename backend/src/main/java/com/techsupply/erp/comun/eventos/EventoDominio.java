package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonConvertible;
import java.time.Instant;

public interface EventoDominio extends JsonConvertible {

    Instant ocurridoEn();
}
