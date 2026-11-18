package com.techsupply.erp.seguridad.negocio;

import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.seguridad.api.RegistroAuditoriaDto;
import com.techsupply.erp.seguridad.datos.RegistroAuditoriaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class AuditoriaService {

    private final RegistroAuditoriaRepository repository;

    public AuditoriaService(RegistroAuditoriaRepository repository) {
        this.repository = repository;
    }

    public ResultadoPaginado<RegistroAuditoriaDto> listar(int page, int size) {
        return ResultadoPaginado.de(
                repository.findAllByOrderByFechaDesc(PageRequest.of(page, size))
                        .map(RegistroAuditoriaDto::desde));
    }
}
