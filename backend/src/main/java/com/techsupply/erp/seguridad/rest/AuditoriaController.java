package com.techsupply.erp.seguridad.rest;

import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.seguridad.api.RegistroAuditoriaDto;
import com.techsupply.erp.seguridad.datos.RegistroAuditoriaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auditoria")
public class AuditoriaController {

    private final RegistroAuditoriaRepository repository;

    public AuditoriaController(RegistroAuditoriaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
    public ResultadoPaginado<RegistroAuditoriaDto> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResultadoPaginado.de(
                repository.findAllByOrderByFechaDesc(PageRequest.of(page, size))
                        .map(RegistroAuditoriaDto::desde));
    }
}
