package com.techsupply.erp.componentes.crud;

public interface CrudService<D, ID> {
    D crear(D dto);
    D obtenerPorId(ID id);
    D actualizar(ID id, D dto);
    void bajaLogica(ID id);
    void eliminar(ID id);
}
