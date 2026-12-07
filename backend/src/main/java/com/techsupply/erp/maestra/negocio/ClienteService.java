package com.techsupply.erp.maestra.negocio;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.crud.AbstractCrudService;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.ClienteInputDto;
import com.techsupply.erp.maestra.datos.ClienteRepository;
import com.techsupply.erp.maestra.dominio.Cliente;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService extends AbstractCrudService<Cliente, ClienteDto, Long> {

    public ClienteService(ClienteRepository repositorio, ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        super(repositorio, validador, auditoria);
    }

    @Transactional
    public ClienteDto crear(ClienteInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        ClienteDto entrada = new ClienteDto(null, dto.nombre(), dto.identificadorFiscal(),
                dto.contacto(), dto.telefono(), dto.correo(), dto.direccion(),
                dto.limiteCredito(), dto.plazoCreditoDias(), true);
        return super.crear(entrada);
    }

    @Transactional
    public ClienteDto actualizar(Long id, ClienteInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        ClienteDto entrada = new ClienteDto(id, dto.nombre(), dto.identificadorFiscal(),
                dto.contacto(), dto.telefono(), dto.correo(), dto.direccion(),
                dto.limiteCredito(), dto.plazoCreditoDias(), true);
        return super.actualizar(id, entrada);
    }

    public ResultadoPaginado<ClienteDto> buscar(FiltroBusqueda filtro) {
        return super.buscar(filtro, "nombre", "identificadorFiscal", "correo");
    }

    @Override
    protected ClienteDto toDto(Cliente entidad) {
        return new ClienteDto(entidad.getId(), entidad.getNombre(), entidad.getIdentificadorFiscal(),
                entidad.getContacto(), entidad.getTelefono(), entidad.getCorreo(), entidad.getDireccion(),
                entidad.getLimiteCredito(), entidad.getPlazoCreditoDias(), entidad.isActivo());
    }

    @Override
    protected Cliente fromDto(ClienteDto dto) {
        Cliente cliente = new Cliente(dto.nombre(), dto.limiteCredito(), dto.plazoCreditoDias());
        cliente.actualizarDatos(dto.nombre(), dto.identificadorFiscal(), dto.contacto(),
                dto.telefono(), dto.correo(), dto.direccion(),
                dto.limiteCredito(), dto.plazoCreditoDias());
        return cliente;
    }

    @Override
    protected Cliente actualizarEntidad(Cliente entidad, ClienteDto dto) {
        entidad.actualizarDatos(dto.nombre(), dto.identificadorFiscal(), dto.contacto(),
                dto.telefono(), dto.correo(), dto.direccion(),
                dto.limiteCredito(), dto.plazoCreditoDias());
        return entidad;
    }

    @Override
    protected void marcarBaja(Cliente entidad) {
        entidad.darDeBaja();
    }
}
