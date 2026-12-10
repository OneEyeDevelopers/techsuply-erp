package com.techsupply.erp.inventario.negocio;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.comun.eventos.AjusteAutorizado;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.eventos.StockBajoDetectado;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.comun.tipos.ParametroConfiguracionRepository;
import com.techsupply.erp.inventario.api.*;
import com.techsupply.erp.inventario.datos.*;
import com.techsupply.erp.inventario.dominio.*;
import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import jakarta.persistence.EntityNotFoundException;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Casos de uso de Inventario. Cada cambio de stock y su movimiento se guardan
 * en la misma transacción; los cambios de stock generan alertas y auditoría.
 */
@Service
public class InventarioService implements InventarioApi {
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final ExistenciaRepository existencias;
    private final MovimientoInventarioRepository movimientos;
    private final AjusteInventarioRepository ajustes;
    private final AlertaRepository alertas;
    private final ConteoRepository conteos;
    private final ParametroConfiguracionRepository parametros;
    private final GestionMaestraApi maestra;
    private final GeneradorSecuenciasService secuencias;
    private final UsuarioActualService usuarioActual;
    private final PublicadorEventos eventos;
    private final ServicioAuditoria auditoria;
    private final GeneradorPdf generadorPdf;

    public InventarioService(ExistenciaRepository existencias,
            MovimientoInventarioRepository movimientos,
            AjusteInventarioRepository ajustes,
            AlertaRepository alertas,
            ConteoRepository conteos,
            ParametroConfiguracionRepository parametros,
            GestionMaestraApi maestra,
            GeneradorSecuenciasService secuencias,
            UsuarioActualService usuarioActual,
            PublicadorEventos eventos,
            ServicioAuditoria auditoria,
            GeneradorPdf generadorPdf) {
        this.existencias = existencias;
        this.movimientos = movimientos;
        this.ajustes = ajustes;
        this.alertas = alertas;
        this.conteos = conteos;
        this.parametros = parametros;
        this.maestra = maestra;
        this.secuencias = secuencias;
        this.usuarioActual = usuarioActual;
        this.eventos = eventos;
        this.auditoria = auditoria;
        this.generadorPdf = generadorPdf;
    }

    // Contrato público consumido por Compras y Ventas.
    @Override
    @Transactional(readOnly = true)
    public int consultarDisponibilidad(Long productoId, Long almacenId) {
        validarReferencia(productoId, almacenId);
        return existencias.findByProductoIdAndAlmacenId(productoId, almacenId)
                .map(Existencia::disponible).orElse(0);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal consultarCostoPromedio(Long productoId, Long almacenId) {
        validarReferencia(productoId, almacenId);
        return existencias.findByProductoIdAndAlmacenId(productoId, almacenId)
                .map(Existencia::getCostoPromedio)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public int consultarDisponibilidadTotal(Long productoId) {
        validarProducto(productoId);
        return existencias.findAllByProductoId(productoId).stream()
                .mapToInt(Existencia::disponible).sum();
    }

    @Override
    @Transactional
    public void reservar(Long productoId, Long almacenId, int cantidad) {
        Existencia existencia = bloquearExistencia(productoId, almacenId);
        existencia.reservar(cantidad);
        existencias.save(existencia);
        auditarExistencia(existencia);
    }

    @Override
    @Transactional
    public void liberar(Long productoId, Long almacenId, int cantidad) {
        Existencia existencia = bloquearExistencia(productoId, almacenId);
        existencia.liberar(cantidad);
        existencias.save(existencia);
        auditarExistencia(existencia);
    }

    @Override
    @Transactional
    public void registrarEntradaCompra(Long productoId, Long almacenId, int cantidad,
            BigDecimal costo, Long recepcionId, Long usuarioId) {
        validarReferencia(productoId, almacenId);
        if (recepcionId == null || usuarioId == null) {
            throw new IllegalArgumentException("Recepción y usuario son obligatorios");
        }
        Existencia existencia = bloquearOCrearExistencia(productoId, almacenId);
        existencia.registrarEntrada(cantidad, costo);
        existencias.save(existencia);
        registrarMovimiento(productoId, almacenId, TipoMovimiento.ENTRADA,
                MotivoMovimiento.COMPRA, cantidad, costo, existencia,
                recepcionId, null, null, null, usuarioId);
        evaluarAlertaStockBajo(productoId);
    }

    @Override
    @Transactional(readOnly = true)
    public AjusteContableDto consultarAjuste(Long ajusteId) {
        AjusteInventario ajuste = ajustes.findById(ajusteId).orElseThrow(() ->
                new EntityNotFoundException("No existe el ajuste " + ajusteId));
        Existencia existencia = existencias.findByProductoIdAndAlmacenId(
                ajuste.getProductoId(), ajuste.getAlmacenId()).orElse(null);
        BigDecimal costo = existencia == null ? BigDecimal.ZERO : existencia.getCostoPromedio();
        return new AjusteContableDto(ajuste.getId(), ajuste.getNumero(),
                ajuste.getProductoId(), ajuste.getAlmacenId(), ajuste.getTipo(),
                ajuste.getCantidad(), costo, costo.multiply(BigDecimal.valueOf(ajuste.getCantidad())));
    }

    @Override
    @Transactional
    public void registrarDevolucionProveedor(Long productoId, Long almacenId, int cantidad,
            BigDecimal costo, Long devolucionId, Long usuarioId) {
        validarReferencia(productoId, almacenId);
        if (devolucionId == null || usuarioId == null) {
            throw new IllegalArgumentException("Devolución y usuario son obligatorios");
        }
        Existencia existencia = bloquearExistencia(productoId, almacenId);
        existencia.registrarSalida(cantidad);
        existencias.save(existencia);
        registrarMovimiento(productoId, almacenId, TipoMovimiento.SALIDA,
                MotivoMovimiento.DEVOLUCION_COMPRA, cantidad, costo, existencia,
                null, null, null, devolucionId, usuarioId);
        evaluarAlertaStockBajo(productoId);
    }

    @Override
    @Transactional
    public void registrarSalidaVenta(Long productoId, Long almacenId, int cantidad,
            Long remisionId, Long usuarioId) {
        validarReferencia(productoId, almacenId);
        if (remisionId == null || usuarioId == null) {
            throw new IllegalArgumentException("Remisión y usuario son obligatorios");
        }
        Existencia existencia = bloquearExistencia(productoId, almacenId);
        if (existencia.getCantidadReservada() >= cantidad) {
            existencia.liberar(cantidad);
        }
        existencia.registrarSalida(cantidad);
        existencias.save(existencia);
        registrarMovimiento(productoId, almacenId, TipoMovimiento.SALIDA,
                MotivoMovimiento.VENTA, cantidad, existencia.getCostoPromedio(),
                existencia, null, remisionId, null, null, usuarioId);
        evaluarAlertaStockBajo(productoId);
    }

    @Override
    @Transactional
    public void registrarSalidaAjuste(Long productoId, Long almacenId, int cantidad,
            Long ajusteId, Long usuarioId) {
        registrarMovimientoAjuste(productoId, almacenId, cantidad, false, ajusteId, usuarioId);
    }

    @Override
    @Transactional
    public void registrarEntradaAjuste(Long productoId, Long almacenId, int cantidad,
            Long ajusteId, Long usuarioId) {
        registrarMovimientoAjuste(productoId, almacenId, cantidad, true, ajusteId, usuarioId);
    }

    @Override
    @Transactional
    public void registrarMovimientoAjuste(Long productoId, Long almacenId, int cantidad,
            boolean entrada, Long ajusteId, Long usuarioId) {
        validarReferencia(productoId, almacenId);
        AjusteInventario ajuste = ajustes.findById(ajusteId).orElseThrow(() ->
                new EntityNotFoundException("No existe el ajuste " + ajusteId));
        Existencia existencia = bloquearOCrearExistencia(productoId, almacenId);
        BigDecimal costo = existencia.getCostoPromedio();
        if (entrada) {
            existencia.registrarEntrada(cantidad, costo);
        } else {
            existencia.registrarSalida(cantidad);
        }
        existencias.save(existencia);
        registrarMovimiento(productoId, almacenId,
                entrada ? TipoMovimiento.ENTRADA : TipoMovimiento.SALIDA,
                entrada ? MotivoMovimiento.AJUSTE_POSITIVO : MotivoMovimiento.AJUSTE_NEGATIVO,
                cantidad, costo, existencia, null, null, ajuste, null, usuarioId);
        evaluarAlertaStockBajo(productoId);
    }

    @Transactional(readOnly = true)
    public ResumenInventarioDto resumen() {
        List<Existencia> todas = existencias.findAll();
        Set<Long> productos = new HashSet<>();
        long unidades = 0;
        BigDecimal valor = BigDecimal.ZERO;
        for (Existencia existencia : todas) {
            productos.add(existencia.getProductoId());
            unidades += existencia.getCantidadFisica();
            valor = valor.add(existencia.getCostoPromedio()
                    .multiply(BigDecimal.valueOf(existencia.getCantidadFisica())));
        }
        return new ResumenInventarioDto(productos.size(), unidades,
                valor.setScale(2, RoundingMode.HALF_UP),
                alertas.countByEstado(EstadoAlerta.ACTIVA),
                ajustes.countByEstado(EstadoAjuste.PENDIENTE));
    }

    // Existencias: la búsqueda textual se convierte a IDs de producto antes de consultar la BD.
    @Transactional(readOnly = true)
    public ResultadoPaginado<ExistenciaDto> listarExistencias(int pagina, int tamanio,
            String q, Long productoId, Long almacenId, Boolean soloStockBajo) {
        validarPaginacion(pagina, tamanio);
        Specification<Existencia> spec = Specification.where(null);
        if (productoId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("productoId"), productoId));
        }
        if (almacenId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("almacenId"), almacenId));
        }
        if (q != null && !q.isBlank()) {
            List<Long> ids = maestra.buscarIdsProducto(q);
            if (ids.isEmpty()) {
                return paginaVacia(pagina, tamanio);
            }
            spec = spec.and((root, query, cb) -> root.get("productoId").in(ids));
        }
        Pageable pageable = PageRequest.of(pagina, tamanio,
                Sort.by(Sort.Direction.ASC, "productoId", "almacenId"));
        Page<Existencia> page = existencias.findAll(spec, pageable);
        Catalogos catalogos = catalogos(page.getContent().stream().map(Existencia::getProductoId).toList(),
                page.getContent().stream().map(Existencia::getAlmacenId).toList());
        Map<Long, Long> totalPorProducto = new HashMap<>();
        List<ExistenciaDto> filas = page.getContent().stream()
                .map(e -> existenciaDto(e, catalogos, totalPorProducto))
                .filter(e -> soloStockBajo == null || !soloStockBajo || e.stockBajo())
                .toList();
        if (Boolean.TRUE.equals(soloStockBajo)) {
            return paginar(filas, pagina, tamanio);
        }
        return ResultadoPaginado.de(new PageImpl<>(filas, pageable, page.getTotalElements()));
    }

    @Transactional(readOnly = true)
    public List<MovimientoDto> kardex(Long productoId, Long almacenId) {
        validarProducto(productoId);
        List<MovimientoInventario> filas = movimientos
                .findAllByProductoIdOrderByFechaAscIdAsc(productoId).stream()
                .filter(m -> almacenId == null || almacenId.equals(m.getAlmacenId()))
                .toList();
        Map<Long, Long> netos = new HashMap<>();
        for (MovimientoInventario m : filas) {
            netos.merge(m.getAlmacenId(), m.getTipo() == TipoMovimiento.ENTRADA
                    ? (long) m.getCantidad() : -(long) m.getCantidad(), Long::sum);
        }
        Map<Long, Integer> saldos = new HashMap<>();
        for (Existencia e : existencias.findAllByProductoId(productoId)) {
            if (almacenId == null || almacenId.equals(e.getAlmacenId())) {
                saldos.put(e.getAlmacenId(), (int) (e.getCantidadFisica()
                        - netos.getOrDefault(e.getAlmacenId(), 0L)));
            }
        }
        Catalogos catalogos = catalogos(List.of(productoId), filas.stream()
                .map(MovimientoInventario::getAlmacenId).distinct().toList());
        List<MovimientoDto> resultado = new ArrayList<>();
        for (MovimientoInventario m : filas) {
            int saldo = saldos.getOrDefault(m.getAlmacenId(), 0)
                    + (m.getTipo() == TipoMovimiento.ENTRADA ? m.getCantidad() : -m.getCantidad());
            saldos.put(m.getAlmacenId(), saldo);
            resultado.add(movimientoDto(m, catalogos, saldo));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<MovimientoDto> listarMovimientos(int pagina, int tamanio,
            String q, Long productoId, Long almacenId, String tipo, String motivo) {
        validarPaginacion(pagina, tamanio);
        Specification<MovimientoInventario> spec = Specification.where(null);
        if (productoId != null) {
            spec = spec.and((r, query, cb) -> cb.equal(r.get("productoId"), productoId));
        }
        if (almacenId != null) {
            spec = spec.and((r, query, cb) -> cb.equal(r.get("almacenId"), almacenId));
        }
        if (tipo != null && !tipo.isBlank()) {
            TipoMovimiento valor = TipoMovimiento.valueOf(tipo.toUpperCase());
            spec = spec.and((r, query, cb) -> cb.equal(r.get("tipo"), valor));
        }
        if (motivo != null && !motivo.isBlank()) {
            MotivoMovimiento valor = MotivoMovimiento.valueOf(motivo.toUpperCase());
            spec = spec.and((r, query, cb) -> cb.equal(r.get("motivo"), valor));
        }
        if (q != null && !q.isBlank()) {
            List<Long> ids = maestra.buscarIdsProducto(q);
            if (ids.isEmpty()) {
                return paginaVacia(pagina, tamanio);
            }
            spec = spec.and((r, query, cb) -> r.get("productoId").in(ids));
        }
        Pageable pageable = PageRequest.of(pagina, tamanio,
                Sort.by(Sort.Direction.DESC, "fecha").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<MovimientoInventario> page = movimientos.findAll(spec, pageable);
        Catalogos catalogos = catalogos(page.getContent().stream()
                .map(MovimientoInventario::getProductoId).toList(), page.getContent().stream()
                .map(MovimientoInventario::getAlmacenId).toList());
        // El saldo posterior se calcula con la historia completa del producto y
        // almacén, no solo con las filas de la página, para que siga siendo
        // correcto al filtrar u ordenar la consulta.
        Map<Long, Integer> saldosPorMovimiento = saldosPorMovimiento(page.getContent());
        List<MovimientoDto> contenido = page.getContent().stream()
                .map(m -> movimientoDto(m, catalogos,
                        saldosPorMovimiento.getOrDefault(m.getId(), 0)))
                .toList();
        return ResultadoPaginado.de(new PageImpl<>(contenido, pageable, page.getTotalElements()));
    }

    private Map<Long, Integer> saldosPorMovimiento(List<MovimientoInventario> filas) {
        if (filas.isEmpty()) {
            return Map.of();
        }
        List<Long> productoIds = filas.stream()
                .map(MovimientoInventario::getProductoId).distinct().toList();
        List<MovimientoInventario> historia = movimientos
                .findAllByProductoIdInOrderByFechaAscIdAsc(productoIds);
        Map<ClaveSaldo, Long> netos = new HashMap<>();
        for (MovimientoInventario movimiento : historia) {
            ClaveSaldo clave = claveSaldo(movimiento.getProductoId(), movimiento.getAlmacenId());
            netos.merge(clave, movimiento.getTipo() == TipoMovimiento.ENTRADA
                    ? (long) movimiento.getCantidad() : -(long) movimiento.getCantidad(), Long::sum);
        }
        Map<ClaveSaldo, Integer> saldos = new HashMap<>();
        for (Long productoId : productoIds) {
            for (Existencia existencia : existencias.findAllByProductoId(productoId)) {
                ClaveSaldo clave = claveSaldo(productoId, existencia.getAlmacenId());
                saldos.put(clave, (int) (existencia.getCantidadFisica()
                        - netos.getOrDefault(clave, 0L)));
            }
        }
        Map<Long, Integer> resultado = new HashMap<>();
        for (MovimientoInventario movimiento : historia) {
            ClaveSaldo clave = claveSaldo(movimiento.getProductoId(), movimiento.getAlmacenId());
            int saldo = saldos.getOrDefault(clave, 0)
                    + (movimiento.getTipo() == TipoMovimiento.ENTRADA
                            ? movimiento.getCantidad() : -movimiento.getCantidad());
            saldos.put(clave, saldo);
            resultado.put(movimiento.getId(), saldo);
        }
        return resultado;
    }

    private static ClaveSaldo claveSaldo(Long productoId, Long almacenId) {
        return new ClaveSaldo(productoId, almacenId);
    }

    private record ClaveSaldo(Long productoId, Long almacenId) {
    }

    // Ajustes con aprobación cuando el valor excede el parámetro configurado.
    @Transactional
    public AjusteDto crearAjuste(AjusteInputDto input) {
        if (input == null || input.motivo() == null || input.motivo().isBlank()) {
            throw new IllegalArgumentException("El motivo del ajuste es obligatorio");
        }
        maestra.consultarProducto(input.productoId());
        maestra.consultarAlmacen(input.almacenId());
        Existencia existencia = bloquearOCrearExistencia(input.productoId(), input.almacenId());
        if (input.tipo() == TipoAjuste.NEGATIVO && input.cantidad() > existencia.disponible()) {
            throw new IllegalArgumentException("El ajuste dejaría la existencia disponible en negativo");
        }
        Long usuarioId = usuarioActualId();
        AjusteInventario ajuste = ajustes.saveAndFlush(new AjusteInventario(
                secuencias.generarFolio("AJUSTE", "AJT"), input.tipo(), input.cantidad(),
                input.motivo().trim(), input.productoId(), input.almacenId(), Instant.now(), usuarioId));
        BigDecimal valor = existencia.getCostoPromedio().multiply(BigDecimal.valueOf(input.cantidad()));
        BigDecimal umbral = parametroDecimal("MONTO_AUTORIZACION_AJUSTE", BigDecimal.valueOf(5000));
        if (valor.compareTo(umbral) <= 0) {
            ajuste.aplicar();
            ajustes.save(ajuste);
            aplicarAjuste(ajuste, usuarioId);
            // Contabilidad necesita el evento para TODO ajuste aplicado, no solo
            // los autorizados por monto (RN-S11).
            eventos.publicar(new AjusteAutorizado(ajuste.getId()));
        }
        auditoria.registrar(ajuste, null, ajuste, AccionAuditoria.CREAR);
        return mapearAjustes(List.of(ajuste)).get(0);
    }

    @Transactional
    public AjusteDto aprobarAjuste(Long id) {
        AjusteInventario ajuste = ajustes.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe el ajuste " + id));
        Long usuarioId = usuarioActualId();
        if (Objects.equals(ajuste.getSolicitadoPorUsuarioId(), usuarioId)) {
            throw new IllegalStateException("No puedes autorizar tu propio ajuste (RN-S11)");
        }
        ajuste.autorizar(usuarioId);
        ajuste.aplicar();
        ajustes.save(ajuste);
        aplicarAjuste(ajuste, usuarioId);
        eventos.publicar(new AjusteAutorizado(ajuste.getId()));
        auditoria.registrar(ajuste, null, ajuste, AccionAuditoria.AUTORIZAR);
        return mapearAjustes(List.of(ajuste)).get(0);
    }

    @Transactional
    public AjusteDto rechazarAjuste(Long id, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo del rechazo es obligatorio");
        }
        AjusteInventario ajuste = ajustes.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe el ajuste " + id));
        if (Objects.equals(ajuste.getSolicitadoPorUsuarioId(), usuarioActualId())) {
            throw new IllegalStateException("No puedes resolver tu propio ajuste (RN-S11)");
        }
        ajuste.rechazar();
        ajustes.save(ajuste);
        auditoria.registrar(ajuste, null, Map.of("motivo", motivo), AccionAuditoria.AUTORIZAR);
        return mapearAjustes(List.of(ajuste)).get(0);
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<AjusteDto> listarAjustes(int pagina, int tamanio, String estado) {
        validarPaginacion(pagina, tamanio);
        Specification<AjusteInventario> spec = Specification.where(null);
        if (estado != null && !estado.isBlank()) {
            EstadoAjuste valor = EstadoAjuste.valueOf(estado.toUpperCase());
            spec = spec.and((r, query, cb) -> cb.equal(r.get("estado"), valor));
        }
        Pageable pageable = PageRequest.of(pagina, tamanio,
                Sort.by(Sort.Direction.DESC, "fecha").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<AjusteInventario> page = ajustes.findAll(spec, pageable);
        return ResultadoPaginado.de(new PageImpl<>(mapearAjustes(page.getContent()),
                pageable, page.getTotalElements()));
    }

    // Conteos cíclicos: capturar, comparar contra snapshot y proponer ajustes.
    @Transactional
    public ConteoDto crearConteo(ConteoInputDto input) {
        if (input == null) {
            throw new IllegalArgumentException("Los datos del conteo son obligatorios");
        }
        maestra.consultarAlmacen(input.almacenId());
        List<Existencia> stock = existencias.findAllByAlmacenId(input.almacenId());
        Map<Long, Existencia> porProducto = stock.stream().collect(Collectors.toMap(
                Existencia::getProductoId, Function.identity(), (a, b) -> a));
        Set<Long> ids = input.productoIds() == null || input.productoIds().isEmpty()
                ? porProducto.keySet() : Set.copyOf(input.productoIds());
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("No hay productos en el almacén para contar");
        }
        Conteo conteo = new Conteo(secuencias.generarFolio("CONTEO", "CNT"),
                LocalDate.now(), input.claseAbc(), input.almacenId(), usuarioActualId());
        for (Long id : ids) {
            maestra.consultarProducto(id);
            Existencia existencia = porProducto.get(id);
            conteo.agregarDetalle(new DetalleConteo(id,
                    existencia == null ? 0 : existencia.getCantidadFisica()));
        }
        Conteo guardado = conteos.save(conteo);
        auditoria.registrar(guardado, null, guardado, AccionAuditoria.CREAR);
        return conteoDto(guardado);
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<ConteoDto> listarConteos(int pagina, int tamanio, String estado) {
        validarPaginacion(pagina, tamanio);
        Specification<Conteo> spec = Specification.where(null);
        if (estado != null && !estado.isBlank()) {
            EstadoConteo valor = EstadoConteo.valueOf(estado.toUpperCase());
            spec = spec.and((r, query, cb) -> cb.equal(r.get("estado"), valor));
        }
        Pageable pageable = PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "fecha"));
        Page<Conteo> page = conteos.findAll(spec, pageable);
        return ResultadoPaginado.de(new PageImpl<>(page.getContent().stream()
                .map(this::conteoDto).toList(), pageable, page.getTotalElements()));
    }

    @Transactional
    public ConteoDto capturarConteo(Long id, ConteoCapturaDto input) {
        Conteo conteo = conteos.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe el conteo " + id));
        if (input == null) {
            throw new IllegalArgumentException("La captura del conteo es obligatoria");
        }
        Set<Long> vistos = new HashSet<>();
        for (ConteoCapturaDto.Detalle detalle : input.detalles()) {
            if (!vistos.add(detalle.productoId())) {
                throw new IllegalArgumentException("Producto repetido en el conteo");
            }
            conteo.buscarDetalle(detalle.productoId()).capturar(detalle.cantidadContada());
        }
        conteo.capturar();
        Conteo guardado = conteos.save(conteo);
        auditoria.registrar(guardado, null, guardado, AccionAuditoria.MODIFICAR);
        return conteoDto(guardado);
    }

    @Transactional
    public ConteoDto cerrarConteo(Long id) {
        Conteo conteo = conteos.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe el conteo " + id));
        conteo.cerrar();
        conteos.save(conteo);
        Long usuarioId = usuarioActualId();
        for (DetalleConteo detalle : conteo.getDetalles()) {
            int diferencia = detalle.diferencia();
            if (diferencia == 0) {
                continue;
            }
            AjusteInventario ajuste = new AjusteInventario(
                    secuencias.generarFolio("AJUSTE", "AJT"),
                    diferencia > 0 ? TipoAjuste.POSITIVO : TipoAjuste.NEGATIVO,
                    Math.abs(diferencia), "Diferencia del conteo " + conteo.getNumero(),
                    detalle.getProductoId(), conteo.getAlmacenId(), Instant.now(), usuarioId);
            ajuste.asociarDetalleConteo(detalle);
            ajustes.save(ajuste);
        }
        auditoria.registrar(conteo, null, conteo, AccionAuditoria.MODIFICAR);
        return conteoDto(conteo);
    }

    // Alertas activas y resueltas.
    @Transactional(readOnly = true)
    public ResultadoPaginado<AlertaDto> listarAlertas(int pagina, int tamanio, String estado) {
        validarPaginacion(pagina, tamanio);
        List<Alerta> filas = estado == null || estado.isBlank()
                ? alertas.findAll(Sort.by(Sort.Direction.DESC, "fechaGeneracion"))
                : alertas.findAllByEstadoOrderByFechaGeneracionDesc(
                        EstadoAlerta.valueOf(estado.toUpperCase()));
        return paginar(mapearAlertas(filas), pagina, tamanio);
    }

    @Transactional
    public AlertaDto resolverAlerta(Long id) {
        Alerta alerta = alertas.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe la alerta " + id));
        alerta.resolver();
        Alerta guardada = alertas.save(alerta);
        auditoria.registrar(guardada, null, guardada, AccionAuditoria.MODIFICAR);
        return mapearAlertas(List.of(guardada)).get(0);
    }

    @Scheduled(cron = "${techsupply.inventario.obsolescencia-cron:0 0 6 * * *}")
    @Transactional
    public void evaluarObsolescencia() {
        Instant limite = Instant.now().minusSeconds(
                (long) parametroEntero("DIAS_OBSOLESCENCIA", 180) * 86400L);
        Set<Long> ids = existencias.findAll().stream().map(Existencia::getProductoId)
                .collect(Collectors.toSet());
        for (Long id : ids) {
            boolean salidaReciente = movimientos.existsByProductoIdAndTipoAndMotivoAndFechaAfter(
                    id, TipoMovimiento.SALIDA, MotivoMovimiento.VENTA, limite);
            if (movimientos.existsByProductoId(id) && !salidaReciente) {
                crearAlertaSiNoExiste(id, TipoAlerta.OBSOLETO);
            } else {
                resolverAlertaActiva(id, TipoAlerta.OBSOLETO);
            }
        }
    }

    /**
     * Barrido diario que detecta productos ya por debajo del umbral mínimo y
     * publica {@link StockBajoDetectado} para que Compras genere la requisición
     * automática (RF-008). Complementa la evaluación en línea que ocurre tras
     * cada movimiento; la deduplicación de requisiciones abiertas la resuelve
     * el escucha de Compras (RN-C02).
     */
    @Scheduled(cron = "${techsupply.inventario.stock-bajo-cron:0 0 6 * * *}")
    @Transactional
    public void barridoStockBajo() {
        List<Long> ids = existencias.findAll().stream()
                .map(Existencia::getProductoId).distinct().toList();
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, ProductoDto> productos = productosPorId(ids);
        for (Long id : ids) {
            ProductoDto producto = productos.get(id);
            if (producto == null || producto.umbralMinimo() == null) {
                continue;
            }
            long total = existencias.sumarExistenciaFisica(id);
            if (total <= producto.umbralMinimo()) {
                crearAlertaSiNoExiste(id, TipoAlerta.STOCK_BAJO);
                eventos.publicar(new StockBajoDetectado(id,
                        BigDecimal.valueOf(total), BigDecimal.valueOf(producto.umbralMinimo())));
            }
        }
    }

    // Reportes operativos para Inventario y para el módulo de Reportería.
    @Transactional(readOnly = true)
    public List<AnalisisAbcDto> analisisAbc() {
        Instant desde = Instant.now().minusSeconds(365L * 86400L);
        Map<Long, BigDecimal> valores = new HashMap<>();
        for (MovimientoInventario movimiento : movimientos.findAllByFechaAfter(desde)) {
            if (movimiento.getTipo() == TipoMovimiento.SALIDA
                    && movimiento.getMotivo() == MotivoMovimiento.VENTA) {
                valores.merge(movimiento.getProductoId(), movimiento.getCostoUnitario()
                        .multiply(BigDecimal.valueOf(movimiento.getCantidad())), BigDecimal::add);
            }
        }
        existencias.findAll().forEach(e -> valores.putIfAbsent(e.getProductoId(), BigDecimal.ZERO));
        BigDecimal total = valores.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<Long, ProductoDto> productos = productosPorId(new ArrayList<>(valores.keySet()));
        List<Map.Entry<Long, BigDecimal>> orden = valores.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed()).toList();
        BigDecimal acumulado = BigDecimal.ZERO;
        List<AnalisisAbcDto> resultado = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> item : orden) {
            // La clase se decide con la participación acumulada previa: el primer
            // producto siempre pertenece al grupo A (regla 80/15/5 del SRS).
            BigDecimal porcentajePrevio = total.signum() == 0 ? BigDecimal.ZERO
                    : acumulado.multiply(CIEN).divide(total, 2, RoundingMode.HALF_UP);
            String clase = total.signum() == 0 ? "C"
                    : porcentajePrevio.compareTo(BigDecimal.valueOf(80)) < 0 ? "A"
                    : porcentajePrevio.compareTo(BigDecimal.valueOf(95)) < 0 ? "B" : "C";
            acumulado = acumulado.add(item.getValue());
            BigDecimal porcentaje = total.signum() == 0 ? BigDecimal.ZERO
                    : acumulado.multiply(CIEN).divide(total, 2, RoundingMode.HALF_UP);
            ProductoDto producto = productos.get(item.getKey());
            if (producto != null) {
                resultado.add(new AnalisisAbcDto(producto.id(), producto.sku(),
                        producto.descripcion(), item.getValue(), porcentaje, clase));
            }
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<RotacionDto> rotacion() {
        Instant desde = Instant.now().minusSeconds(365L * 86400L);
        Map<Long, BigDecimal> costoVentas = new HashMap<>();
        for (MovimientoInventario movimiento : movimientos.findAllByFechaAfter(desde)) {
            if (movimiento.getTipo() == TipoMovimiento.SALIDA
                    && movimiento.getMotivo() == MotivoMovimiento.VENTA) {
                costoVentas.merge(movimiento.getProductoId(), movimiento.getCostoUnitario()
                        .multiply(BigDecimal.valueOf(movimiento.getCantidad())), BigDecimal::add);
            }
        }
        Map<Long, BigDecimal> valorStock = new HashMap<>();
        for (Existencia existencia : existencias.findAll()) {
            valorStock.merge(existencia.getProductoId(), existencia.getCostoPromedio()
                    .multiply(BigDecimal.valueOf(existencia.getCantidadFisica())), BigDecimal::add);
        }
        Set<Long> ids = new HashSet<>(costoVentas.keySet());
        ids.addAll(valorStock.keySet());
        Map<Long, ProductoDto> productos = productosPorId(new ArrayList<>(ids));
        List<RotacionDto> resultado = new ArrayList<>();
        for (Long id : ids) {
            ProductoDto producto = productos.get(id);
            if (producto == null) {
                continue;
            }
            BigDecimal costo = costoVentas.getOrDefault(id, BigDecimal.ZERO);
            BigDecimal promedio = valorStock.getOrDefault(id, BigDecimal.ZERO);
            BigDecimal veces = promedio.signum() == 0 ? BigDecimal.ZERO
                    : costo.divide(promedio, 2, RoundingMode.HALF_UP);
            BigDecimal dias = veces.signum() == 0 ? BigDecimal.ZERO
                    : BigDecimal.valueOf(365).divide(veces, 2, RoundingMode.HALF_UP);
            resultado.add(new RotacionDto(id, producto.sku(), producto.descripcion(),
                    costo, promedio, veces, dias));
        }
        return resultado.stream()
                .sorted(Comparator.comparing(RotacionDto::rotacion).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public byte[] generarEtiqueta(Long productoId) {
        ProductoDto producto = maestra.consultarProducto(productoId);
        try {
            BitMatrix codigo = new MultiFormatWriter().encode(
                    producto.sku(), BarcodeFormat.CODE_128, 520, 130);
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(codigo, "PNG", salida);
            Map<String, Object> modelo = new LinkedHashMap<>();
            modelo.put("sku", producto.sku());
            modelo.put("descripcion", producto.descripcion());
            modelo.put("codigoBase64", Base64.getEncoder().encodeToString(salida.toByteArray()));
            return generadorPdf.generar("etiqueta-producto", modelo);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar la etiqueta del producto", e);
        }
    }

    private Existencia bloquearExistencia(Long productoId, Long almacenId) {
        validarReferencia(productoId, almacenId);
        return existencias.bloquearPorProductoYAlmacen(productoId, almacenId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No hay existencia configurada para producto y almacén"));
    }

    private void auditarExistencia(Existencia existencia) {
        auditoria.registrar("existencias", existencia.getId(), null, existencia,
                AccionAuditoria.MODIFICAR);
    }

    private Existencia bloquearOCrearExistencia(Long productoId, Long almacenId) {
        validarReferencia(productoId, almacenId);
        maestra.consultarProducto(productoId);
        maestra.consultarAlmacen(almacenId);
        return existencias.bloquearPorProductoYAlmacen(productoId, almacenId)
                .orElseGet(() -> existencias.saveAndFlush(
                        new Existencia(productoId, almacenId, 0, BigDecimal.ZERO)));
    }

    private void registrarMovimiento(Long productoId, Long almacenId, TipoMovimiento tipo,
            MotivoMovimiento motivo, int cantidad, BigDecimal costo, Existencia existencia,
            Long recepcionId, Long remisionId, AjusteInventario ajuste,
            Long devolucionId, Long usuarioId) {
        MovimientoInventario movimiento = new MovimientoInventario(productoId, almacenId,
                tipo, motivo, cantidad, costo, Instant.now(), existencia,
                recepcionId, remisionId, ajuste, devolucionId, usuarioId);
        movimientos.save(movimiento);
        auditoria.registrar(movimiento, null, movimiento, AccionAuditoria.CREAR);
    }

    private void evaluarAlertaStockBajo(Long productoId) {
        ProductoDto producto = maestra.consultarProducto(productoId);
        Integer minimo = producto.umbralMinimo();
        if (minimo == null) {
            return;
        }
        long total = existencias.sumarExistenciaFisica(productoId);
        if (total <= minimo) {
            if (crearAlertaSiNoExiste(productoId, TipoAlerta.STOCK_BAJO)) {
                eventos.publicar(new StockBajoDetectado(productoId,
                        BigDecimal.valueOf(total), BigDecimal.valueOf(minimo)));
            }
        } else {
            resolverAlertaActiva(productoId, TipoAlerta.STOCK_BAJO);
        }
    }

    private boolean crearAlertaSiNoExiste(Long productoId, TipoAlerta tipo) {
        if (alertas.findFirstByProductoIdAndTipoAndEstado(
                productoId, tipo, EstadoAlerta.ACTIVA).isPresent()) {
            return false;
        }
        alertas.save(new Alerta(tipo, productoId, Instant.now()));
        return true;
    }

    private void resolverAlertaActiva(Long productoId, TipoAlerta tipo) {
        alertas.findFirstByProductoIdAndTipoAndEstado(productoId, tipo, EstadoAlerta.ACTIVA)
                .ifPresent(alerta -> {
                    alerta.resolver();
                    alertas.save(alerta);
                });
    }

    private void aplicarAjuste(AjusteInventario ajuste, Long usuarioId) {
        registrarMovimientoAjuste(ajuste.getProductoId(), ajuste.getAlmacenId(),
                ajuste.getCantidad(), ajuste.getTipo() == TipoAjuste.POSITIVO,
                ajuste.getId(), usuarioId);
    }

    private Catalogos catalogos(List<Long> productoIds, List<Long> almacenIds) {
        return new Catalogos(productosPorId(productoIds), almacenesPorId(almacenIds));
    }

    private Map<Long, ProductoDto> productosPorId(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return maestra.consultarProductos(ids.stream().distinct().toList()).stream()
                .collect(Collectors.toMap(ProductoDto::id, Function.identity(), (a, b) -> a));
    }

    private Map<Long, AlmacenDto> almacenesPorId(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return maestra.consultarAlmacenes(ids.stream().distinct().toList()).stream()
                .collect(Collectors.toMap(AlmacenDto::id, Function.identity(), (a, b) -> a));
    }

    private ExistenciaDto existenciaDto(Existencia existencia, Catalogos catalogos,
            Map<Long, Long> totalPorProducto) {
        ProductoDto producto = catalogos.productos().get(existencia.getProductoId());
        AlmacenDto almacen = catalogos.almacenes().get(existencia.getAlmacenId());
        long total = totalPorProducto.computeIfAbsent(existencia.getProductoId(),
                existencias::sumarExistenciaFisica);
        boolean bajo = producto != null && producto.umbralMinimo() != null
                && total <= producto.umbralMinimo();
        return new ExistenciaDto(existencia.getId(), existencia.getProductoId(),
                producto == null ? "" : producto.sku(),
                producto == null ? "" : producto.descripcion(), existencia.getAlmacenId(),
                almacen == null ? "" : almacen.nombre(), existencia.getCantidadFisica(),
                existencia.getCantidadReservada(), existencia.disponible(),
                existencia.getCostoPromedio(), producto == null ? null : producto.umbralMinimo(), bajo);
    }

    private MovimientoDto movimientoDto(MovimientoInventario movimiento, Catalogos catalogos,
            int saldo) {
        ProductoDto producto = catalogos.productos().get(movimiento.getProductoId());
        AlmacenDto almacen = catalogos.almacenes().get(movimiento.getAlmacenId());
        return new MovimientoDto(movimiento.getId(), movimiento.getProductoId(),
                producto == null ? "" : producto.sku(),
                producto == null ? "" : producto.descripcion(), movimiento.getAlmacenId(),
                almacen == null ? "" : almacen.nombre(), movimiento.getTipo(),
                movimiento.getMotivo(), movimiento.getCantidad(), movimiento.getCostoUnitario(),
                movimiento.getFecha(), movimiento.getUsuarioId(), referencia(movimiento), saldo);
    }

    private static String referencia(MovimientoInventario movimiento) {
        if (movimiento.getRecepcionId() != null) return "Recepción #" + movimiento.getRecepcionId();
        if (movimiento.getRemisionId() != null) return "Remisión #" + movimiento.getRemisionId();
        if (movimiento.getAjusteInventario() != null) {
            return "Ajuste " + movimiento.getAjusteInventario().getNumero();
        }
        if (movimiento.getDevolucionProveedorId() != null) {
            return "Devolución #" + movimiento.getDevolucionProveedorId();
        }
        return "—";
    }

    private List<AjusteDto> mapearAjustes(List<AjusteInventario> filas) {
        Catalogos catalogos = catalogos(filas.stream()
                        .map(AjusteInventario::getProductoId).toList(),
                filas.stream().map(AjusteInventario::getAlmacenId).toList());
        return filas.stream().map(ajuste -> {
            ProductoDto producto = catalogos.productos().get(ajuste.getProductoId());
            AlmacenDto almacen = catalogos.almacenes().get(ajuste.getAlmacenId());
            return new AjusteDto(ajuste.getId(), ajuste.getNumero(), ajuste.getProductoId(),
                    producto == null ? "" : producto.sku(),
                    producto == null ? "" : producto.descripcion(), ajuste.getAlmacenId(),
                    almacen == null ? "" : almacen.nombre(), ajuste.getTipo(),
                    ajuste.getCantidad(), ajuste.getMotivo(), ajuste.getEstado(),
                    ajuste.getFecha(), ajuste.getSolicitadoPorUsuarioId(),
                    ajuste.getAutorizadoPorUsuarioId());
        }).toList();
    }

    private List<AlertaDto> mapearAlertas(List<Alerta> filas) {
        Map<Long, ProductoDto> productos = productosPorId(
                filas.stream().map(Alerta::getProductoId).distinct().toList());
        return filas.stream().map(alerta -> {
            ProductoDto producto = productos.get(alerta.getProductoId());
            return new AlertaDto(alerta.getId(), alerta.getProductoId(),
                    producto == null ? "" : producto.sku(),
                    producto == null ? "" : producto.descripcion(), alerta.getTipo(),
                    alerta.getEstado(), alerta.getFechaGeneracion(), alerta.getFechaResolucion());
        }).toList();
    }

    private List<ConteoDto> mapearConteos(List<Conteo> filas) {
        Catalogos catalogos = catalogos(filas.stream()
                        .flatMap(c -> c.getDetalles().stream())
                        .map(DetalleConteo::getProductoId).toList(),
                filas.stream().map(Conteo::getAlmacenId).toList());
        return filas.stream().map(conteo -> conteoDto(conteo, catalogos)).toList();
    }

    private ConteoDto conteoDto(Conteo conteo) {
        return conteoDto(conteo, catalogos(conteo.getDetalles().stream()
                .map(DetalleConteo::getProductoId).toList(), List.of(conteo.getAlmacenId())));
    }

    private ConteoDto conteoDto(Conteo conteo, Catalogos catalogos) {
        AlmacenDto almacen = catalogos.almacenes().get(conteo.getAlmacenId());
        List<ConteoDto.Detalle> detalleDtos = conteo.getDetalles().stream().map(detalle -> {
            ProductoDto producto = catalogos.productos().get(detalle.getProductoId());
            return new ConteoDto.Detalle(detalle.getProductoId(),
                    producto == null ? "" : producto.sku(),
                    producto == null ? "" : producto.descripcion(),
                    detalle.getCantidadSistema(), detalle.getCantidadContada(),
                    detalle.estaCapturado() ? detalle.diferencia() : null);
        }).toList();
        return new ConteoDto(conteo.getId(), conteo.getNumero(), conteo.getAlmacenId(),
                almacen == null ? "" : almacen.nombre(), conteo.getFecha(),
                conteo.getClaseAbc(), conteo.getEstado(), detalleDtos);
    }

    private BigDecimal parametroDecimal(String clave, BigDecimal defecto) {
        return parametros.findByAmbitoAndClave("INVENTARIO", clave).map(parametro -> {
            try { return new BigDecimal(parametro.getValor()); }
            catch (NumberFormatException ignored) { return defecto; }
        }).orElse(defecto);
    }

    private int parametroEntero(String clave, int defecto) {
        return parametros.findByAmbitoAndClave("INVENTARIO", clave).map(parametro -> {
            try { return Integer.parseInt(parametro.getValor()); }
            catch (NumberFormatException ignored) { return defecto; }
        }).orElse(defecto);
    }

    private long usuarioActualId() {
        try { return usuarioActual.id(); }
        catch (IllegalStateException ignored) { return 1L; }
    }

    private static void validarProducto(Long id) {
        if (id == null) throw new IllegalArgumentException("El producto es obligatorio");
    }

    private static void validarReferencia(Long productoId, Long almacenId) {
        if (productoId == null || almacenId == null) {
            throw new IllegalArgumentException("Producto y almacén son obligatorios");
        }
    }

    private static void validarPaginacion(int pagina, int tamanio) {
        if (pagina < 0 || tamanio < 1 || tamanio > 200) {
            throw new IllegalArgumentException("Página >= 0 y tamaño entre 1 y 200");
        }
    }

    private static <T> ResultadoPaginado<T> paginar(List<T> filas, int pagina, int tamanio) {
        validarPaginacion(pagina, tamanio);
        int desde = Math.min(pagina * tamanio, filas.size());
        int hasta = Math.min(desde + tamanio, filas.size());
        return ResultadoPaginado.de(new PageImpl<>(filas.subList(desde, hasta),
                PageRequest.of(pagina, tamanio), filas.size()));
    }

    private static <T> ResultadoPaginado<T> paginaVacia(int pagina, int tamanio) {
        validarPaginacion(pagina, tamanio);
        return ResultadoPaginado.de(new PageImpl<>(List.of(), PageRequest.of(pagina, tamanio), 0));
    }

    private record Catalogos(Map<Long, ProductoDto> productos,
            Map<Long, AlmacenDto> almacenes) {
    }
}
