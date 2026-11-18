-- ==============================================================================
-- TechSupply ERP — Modelo Lógico PostgreSQL
-- ==============================================================================

-- ===== GESTIÓN MAESTRA =====

CREATE TABLE departamentos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    activo BOOLEAN NOT NULL
);

CREATE TABLE lineas_producto (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    nivel INTEGER NOT NULL CHECK (nivel BETWEEN 1 AND 3),
    prefijo_sku VARCHAR(6) UNIQUE,
    linea_padre_id BIGINT,
    departamento_id BIGINT,
    activo BOOLEAN NOT NULL,
    CHECK ((nivel = 1 AND linea_padre_id IS NULL AND prefijo_sku IS NOT NULL) OR 
           (nivel IN (2, 3) AND linea_padre_id IS NOT NULL AND prefijo_sku IS NULL))
);

CREATE TABLE proveedores (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    identificador_fiscal VARCHAR(20) UNIQUE,
    contacto VARCHAR(100),
    telefono VARCHAR(30),
    correo VARCHAR(150),
    direccion VARCHAR(300),
    dias_credito INTEGER NOT NULL CHECK (dias_credito >= 0),
    activo BOOLEAN NOT NULL
);

CREATE TABLE productos (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(20) NOT NULL UNIQUE,
    descripcion VARCHAR(200) NOT NULL,
    unidad_medida VARCHAR(20) NOT NULL DEFAULT 'pieza',
    precio NUMERIC(14,2) NOT NULL CHECK (precio >= 0),
    tasa_iva NUMERIC(5,2) NOT NULL DEFAULT 16 CHECK (tasa_iva BETWEEN 0 AND 100),
    linea_producto_id BIGINT NOT NULL,
    proveedor_principal_id BIGINT,
    umbral_minimo INT CHECK (umbral_minimo >= 0),
    cantidad_reorden INT CHECK (cantidad_reorden > 0),
    stock_seguridad INT CHECK (stock_seguridad >= 0),
    codigo_anterior VARCHAR(30),
    activo BOOLEAN NOT NULL
);

CREATE TABLE rutas_entrega (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    transportista VARCHAR(100),
    activo BOOLEAN NOT NULL
);

CREATE TABLE zonas_entrega (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    ruta_entrega_id BIGINT,
    activo BOOLEAN NOT NULL
);

CREATE TABLE empleados (
    id BIGSERIAL PRIMARY KEY,
    numero_empleado VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE,
    telefono VARCHAR(30),
    correo VARCHAR(150),
    direccion VARCHAR(300),
    fecha_ingreso DATE NOT NULL,
    activo BOOLEAN NOT NULL
);

CREATE TABLE historial_empleado (
    id BIGSERIAL PRIMARY KEY,
    empleado_id BIGINT NOT NULL,
    puesto VARCHAR(100) NOT NULL,
    departamento_id BIGINT NOT NULL,
    tipo_contrato VARCHAR(30) NOT NULL,
    salario_mensual BYTEA NOT NULL,
    vigente_desde DATE NOT NULL,
    vigente_hasta DATE CHECK (vigente_hasta IS NULL OR vigente_hasta > vigente_desde),
    CONSTRAINT uk_historial_empleado UNIQUE (empleado_id, vigente_desde)
);

CREATE TABLE clientes (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    identificador_fiscal VARCHAR(20) UNIQUE,
    contacto VARCHAR(100),
    telefono VARCHAR(30),
    correo VARCHAR(150),
    direccion VARCHAR(300),
    limite_credito NUMERIC(14,2) NOT NULL CHECK (limite_credito >= 0),
    plazo_credito_dias INTEGER NOT NULL DEFAULT 30 CHECK (plazo_credito_dias >= 0),
    zona_entrega_id BIGINT,
    ejecutivo_ventas_id BIGINT,
    activo BOOLEAN NOT NULL
);

CREATE TABLE almacenes (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    ubicacion VARCHAR(200),
    capacidad INT CHECK (capacidad > 0),
    activo BOOLEAN NOT NULL
);

-- ===== SEGURIDAD (Se crea antes para referencias en auditoría/compras/etc) =====

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    correo VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    tipo VARCHAR(8) NOT NULL CHECK (tipo IN ('INTERNO', 'CLIENTE', 'SISTEMA')),
    empleado_id BIGINT UNIQUE,
    cliente_id BIGINT,
    activo BOOLEAN NOT NULL,
    intentos_fallidos INTEGER NOT NULL DEFAULT 0 CHECK (intentos_fallidos >= 0),
    bloqueado_hasta TIMESTAMPTZ,
    ultimo_acceso TIMESTAMPTZ,
    CHECK ((tipo = 'INTERNO' AND empleado_id IS NOT NULL AND cliente_id IS NULL) OR 
           (tipo = 'CLIENTE' AND cliente_id IS NOT NULL AND empleado_id IS NULL) OR 
           (tipo = 'SISTEMA' AND empleado_id IS NULL AND cliente_id IS NULL))
);

CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE CHECK (codigo IN ('ADMIN', 'DIRECCION', 'COMPRAS', 'LOGISTICA', 'ALMACEN', 'VENTAS', 'CONTABILIDAD', 'FINANZAS', 'RRHH', 'AUDITOR', 'CLIENTE')),
    nombre VARCHAR(60) NOT NULL,
    descripcion VARCHAR(200)
);

CREATE TABLE permisos (
    id BIGSERIAL PRIMARY KEY,
    area VARCHAR(40) NOT NULL,
    accion VARCHAR(10) NOT NULL CHECK (accion IN ('CONSULTAR', 'EDITAR', 'AUTORIZAR')),
    descripcion VARCHAR(200),
    CONSTRAINT uk_permisos UNIQUE (area, accion)
);

CREATE TABLE usuarios_roles (
    usuario_id BIGINT NOT NULL,
    rol_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, rol_id)
);

CREATE TABLE roles_permisos (
    rol_id BIGINT NOT NULL,
    permiso_id BIGINT NOT NULL,
    PRIMARY KEY (rol_id, permiso_id)
);

CREATE TABLE tokens_renovacion (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    token_hash VARCHAR(100) NOT NULL UNIQUE,
    emitido_en TIMESTAMPTZ NOT NULL,
    vence_en TIMESTAMPTZ NOT NULL CHECK (vence_en > emitido_en),
    revocado_en TIMESTAMPTZ,
    reemplazado_por_id BIGINT
);

CREATE TABLE tokens_recuperacion (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    token_hash VARCHAR(100) NOT NULL UNIQUE,
    emitido_en TIMESTAMPTZ NOT NULL,
    vence_en TIMESTAMPTZ NOT NULL CHECK (vence_en > emitido_en),
    usado_en TIMESTAMPTZ
);

CREATE TABLE autorizaciones (
    id BIGSERIAL PRIMARY KEY,
    accion VARCHAR(32) NOT NULL CHECK (accion IN ('APROBAR_REQUISICION', 'DIFERENCIA_PRECIO_RECEPCION', 'AJUSTE_INVENTARIO', 'AJUSTE_CONTEO', 'DESCUENTO_EXCEDIDO', 'EXCESO_CREDITO', 'CAMBIO_LIMITE_CREDITO', 'PRESUPUESTO_EXCEDIDO', 'REAPERTURA_PERIODO', 'APROBAR_NOMINA', 'CAMBIO_SALARIO')),
    entidad_tipo VARCHAR(40) NOT NULL,
    entidad_id BIGINT NOT NULL,
    solicitado_por_usuario_id BIGINT NOT NULL,
    autorizado_por_usuario_id BIGINT,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('PENDIENTE', 'AUTORIZADA', 'RECHAZADA')),
    motivo VARCHAR(300),
    fecha_solicitud TIMESTAMPTZ NOT NULL,
    fecha_resolucion TIMESTAMPTZ,
    CHECK (autorizado_por_usuario_id IS NULL OR autorizado_por_usuario_id != solicitado_por_usuario_id)
);

CREATE TABLE auditoria (
    id BIGSERIAL PRIMARY KEY,
    tabla_origen VARCHAR(60) NOT NULL,
    registro_id BIGINT,
    usuario_id BIGINT,
    identificador_usuario VARCHAR(60),
    accion VARCHAR(24) NOT NULL CHECK (accion IN ('CREAR', 'MODIFICAR', 'BAJA_LOGICA', 'AUTORIZAR', 'LOGIN_EXITOSO', 'LOGIN_FALLIDO', 'CAMBIO_ROL', 'CIERRE_PERIODO', 'REAPERTURA_PERIODO')),
    fecha TIMESTAMPTZ NOT NULL,
    valores_anteriores JSONB,
    valores_nuevos JSONB
);

-- ===== COMPRAS =====

CREATE TABLE requisiciones (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    fecha TIMESTAMPTZ NOT NULL,
    estado VARCHAR(12) NOT NULL CHECK (estado IN ('PENDIENTE', 'APROBADA', 'RECHAZADA', 'CONVERTIDA')),
    motivo_rechazo VARCHAR(300),
    creada_por_usuario_id BIGINT NOT NULL,
    CHECK (estado != 'RECHAZADA' OR motivo_rechazo IS NOT NULL)
);

CREATE TABLE detalles_requisicion (
    id BIGSERIAL PRIMARY KEY,
    requisicion_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    CONSTRAINT uk_detalles_req UNIQUE (requisicion_id, producto_id)
);

CREATE TABLE ordenes_compra (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    proveedor_id BIGINT NOT NULL,
    requisicion_id BIGINT,
    departamento_id BIGINT NOT NULL,
    fecha TIMESTAMPTZ NOT NULL,
    estado VARCHAR(24) NOT NULL CHECK (estado IN ('BORRADOR', 'EMITIDA', 'PARCIALMENTE_RECIBIDA', 'RECIBIDA', 'CANCELADA')),
    total NUMERIC(14,2) NOT NULL CHECK (total >= 0),
    creada_por_usuario_id BIGINT NOT NULL
);

CREATE TABLE detalles_oc (
    id BIGSERIAL PRIMARY KEY,
    orden_compra_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(14,2) NOT NULL CHECK (precio_unitario >= 0),
    tasa_iva NUMERIC(5,2) NOT NULL CHECK (tasa_iva BETWEEN 0 AND 100),
    CONSTRAINT uk_detalles_oc UNIQUE (orden_compra_id, producto_id)
);

CREATE TABLE recepciones (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    orden_compra_id BIGINT NOT NULL,
    almacen_id BIGINT NOT NULL,
    fecha TIMESTAMPTZ NOT NULL,
    estado VARCHAR(24) NOT NULL CHECK (estado IN ('PENDIENTE_AUTORIZACION', 'CONFIRMADA')),
    registrada_por_usuario_id BIGINT NOT NULL
);

CREATE TABLE detalles_recepcion (
    id BIGSERIAL PRIMARY KEY,
    recepcion_id BIGINT NOT NULL,
    detalle_oc_id BIGINT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario_recibido NUMERIC(14,2) NOT NULL CHECK (precio_unitario_recibido >= 0),
    estado_calidad VARCHAR(14) NOT NULL CHECK (estado_calidad IN ('ACEPTADA', 'RECHAZADA', 'EN_INSPECCION')),
    motivo_rechazo VARCHAR(300),
    CONSTRAINT uk_detalles_recepcion UNIQUE (recepcion_id, detalle_oc_id, estado_calidad),
    CHECK (estado_calidad != 'RECHAZADA' OR motivo_rechazo IS NOT NULL)
);

CREATE TABLE historial_precios_proveedor (
    id BIGSERIAL PRIMARY KEY,
    proveedor_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    precio NUMERIC(14,2) NOT NULL CHECK (precio >= 0),
    fecha TIMESTAMPTZ NOT NULL,
    orden_compra_id BIGINT,
    recepcion_id BIGINT,
    -- Función propia de Postgres para asegurar que solo uno no sea nulo:
    CHECK (num_nonnulls(orden_compra_id, recepcion_id) = 1) 
);

CREATE TABLE devoluciones_proveedor (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    detalle_recepcion_id BIGINT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    motivo VARCHAR(300) NOT NULL,
    fecha TIMESTAMPTZ NOT NULL,
    registrada_por_usuario_id BIGINT NOT NULL
);

CREATE TABLE cuentas_por_pagar (
    id BIGSERIAL PRIMARY KEY,
    recepcion_id BIGINT NOT NULL UNIQUE,
    monto NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    fecha_emision DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('PENDIENTE', 'PARCIAL', 'PAGADA')),
    CHECK (fecha_vencimiento >= fecha_emision)
);

CREATE TABLE pagos_proveedor (
    id BIGSERIAL PRIMARY KEY,
    cuenta_por_pagar_id BIGINT NOT NULL,
    monto NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    fecha DATE NOT NULL,
    medio VARCHAR(14) NOT NULL CHECK (medio IN ('EFECTIVO', 'TRANSFERENCIA', 'CHEQUE', 'TARJETA')),
    referencia VARCHAR(60),
    registrado_por_usuario_id BIGINT NOT NULL
);

-- ===== INVENTARIO =====

CREATE TABLE existencias (
    id BIGSERIAL PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    almacen_id BIGINT NOT NULL,
    cantidad_fisica INT NOT NULL CHECK (cantidad_fisica >= 0),
    cantidad_reservada INT NOT NULL CHECK (cantidad_reservada >= 0),
    costo_promedio NUMERIC(14,4) NOT NULL CHECK (costo_promedio >= 0),
    version INT NOT NULL,
    CONSTRAINT uk_existencias UNIQUE (producto_id, almacen_id),
    CHECK (cantidad_reservada <= cantidad_fisica)
);

CREATE TABLE conteos (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    almacen_id BIGINT NOT NULL,
    fecha DATE NOT NULL,
    clase_abc VARCHAR(1) CHECK (clase_abc IN ('A', 'B', 'C')),
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('PROGRAMADO', 'CAPTURADO', 'CERRADO')),
    usuario_id BIGINT NOT NULL
);

CREATE TABLE detalles_conteo (
    id BIGSERIAL PRIMARY KEY,
    conteo_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad_sistema INT NOT NULL CHECK (cantidad_sistema >= 0),
    cantidad_contada INT CHECK (cantidad_contada >= 0),
    CONSTRAINT uk_detalles_conteo UNIQUE (conteo_id, producto_id)
);

CREATE TABLE ajustes_inventario (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    almacen_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    tipo VARCHAR(8) NOT NULL CHECK (tipo IN ('POSITIVO', 'NEGATIVO')),
    cantidad INT NOT NULL CHECK (cantidad > 0),
    motivo VARCHAR(300) NOT NULL,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('PENDIENTE', 'APLICADO', 'RECHAZADO')),
    detalle_conteo_id BIGINT,
    fecha TIMESTAMPTZ NOT NULL,
    solicitado_por_usuario_id BIGINT NOT NULL,
    autorizado_por_usuario_id BIGINT
);

-- Note: No remisiones reference exist yet, so we define remisiones structure via movimientos after
CREATE TABLE movimientos_inventario (
    id BIGSERIAL PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    almacen_id BIGINT NOT NULL,
    tipo VARCHAR(8) NOT NULL CHECK (tipo IN ('ENTRADA', 'SALIDA')),
    motivo VARCHAR(20) NOT NULL CHECK (motivo IN ('COMPRA', 'VENTA', 'AJUSTE_POSITIVO', 'AJUSTE_NEGATIVO', 'DEVOLUCION_COMPRA')),
    cantidad INT NOT NULL CHECK (cantidad > 0),
    costo_unitario NUMERIC(14,4) NOT NULL CHECK (costo_unitario >= 0),
    fecha TIMESTAMPTZ NOT NULL,
    usuario_id BIGINT NOT NULL,
    recepcion_id BIGINT,
    remision_id BIGINT,
    ajuste_inventario_id BIGINT,
    devolucion_proveedor_id BIGINT,
    CHECK (num_nonnulls(recepcion_id, remision_id, ajuste_inventario_id, devolucion_proveedor_id) = 1)
);

CREATE TABLE alertas (
    id BIGSERIAL PRIMARY KEY,
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('STOCK_BAJO', 'OBSOLETO')),
    producto_id BIGINT NOT NULL,
    estado VARCHAR(8) NOT NULL CHECK (estado IN ('ACTIVA', 'RESUELTA')),
    fecha_generacion TIMESTAMPTZ NOT NULL,
    fecha_resolucion TIMESTAMPTZ
);
-- ÍNDICE PARCIAL PARA ALERTAS (Solo único cuando está activa)
CREATE UNIQUE INDEX ux_alertas_parcial ON alertas (producto_id, tipo) WHERE estado = 'ACTIVA';

-- ===== VENTAS =====

CREATE TABLE cotizaciones (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    cliente_id BIGINT NOT NULL,
    vendedor_id BIGINT NOT NULL,
    fecha DATE NOT NULL,
    fecha_vigencia DATE NOT NULL,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('BORRADOR', 'VIGENTE', 'ACEPTADA', 'VENCIDA', 'CANCELADA')),
    total NUMERIC(14,2) NOT NULL CHECK (total >= 0),
    CHECK (fecha_vigencia >= fecha)
);

CREATE TABLE detalles_cotizacion (
    id BIGSERIAL PRIMARY KEY,
    cotizacion_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(14,2) NOT NULL CHECK (precio_unitario >= 0),
    descuento_pct NUMERIC(5,2) NOT NULL CHECK (descuento_pct BETWEEN 0 AND 100),
    tasa_iva NUMERIC(5,2) NOT NULL CHECK (tasa_iva BETWEEN 0 AND 100),
    CONSTRAINT uk_detalles_cotizacion UNIQUE (cotizacion_id, producto_id)
);

CREATE TABLE ordenes_venta (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    cliente_id BIGINT NOT NULL,
    vendedor_id BIGINT,
    cotizacion_id BIGINT,
    almacen_id BIGINT,
    canal VARCHAR(8) NOT NULL CHECK (canal IN ('INTERNO', 'PORTAL')),
    fecha TIMESTAMPTZ NOT NULL,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('BORRADOR', 'CONFIRMADA', 'REMITIDA', 'FACTURADA', 'CANCELADA')),
    total NUMERIC(14,2) NOT NULL CHECK (total >= 0),
    creada_por_usuario_id BIGINT NOT NULL,
    CHECK (estado = 'BORRADOR' OR almacen_id IS NOT NULL)
);

CREATE TABLE detalles_ov (
    id BIGSERIAL PRIMARY KEY,
    orden_venta_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(14,2) NOT NULL CHECK (precio_unitario >= 0),
    descuento_pct NUMERIC(5,2) NOT NULL CHECK (descuento_pct BETWEEN 0 AND 100),
    tasa_iva NUMERIC(5,2) NOT NULL CHECK (tasa_iva BETWEEN 0 AND 100),
    CONSTRAINT uk_detalles_ov UNIQUE (orden_venta_id, producto_id)
);

CREATE TABLE remisiones (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    orden_venta_id BIGINT NOT NULL,
    almacen_id BIGINT NOT NULL,
    fecha TIMESTAMPTZ NOT NULL,
    emitida_por_usuario_id BIGINT NOT NULL
);

CREATE TABLE detalles_remision (
    id BIGSERIAL PRIMARY KEY,
    remision_id BIGINT NOT NULL,
    detalle_ov_id BIGINT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    costo_unitario NUMERIC(14,4) NOT NULL CHECK (costo_unitario >= 0),
    CONSTRAINT uk_detalles_remision UNIQUE (remision_id, detalle_ov_id)
);

CREATE TABLE facturas (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    remision_id BIGINT NOT NULL UNIQUE,
    fecha DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    monto_base NUMERIC(14,2) NOT NULL CHECK (monto_base >= 0),
    impuestos NUMERIC(14,2) NOT NULL CHECK (impuestos >= 0),
    CHECK (fecha_vencimiento >= fecha)
);

CREATE TABLE pagos (
    id BIGSERIAL PRIMARY KEY,
    factura_id BIGINT NOT NULL,
    monto NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    fecha DATE NOT NULL,
    medio VARCHAR(14) NOT NULL CHECK (medio IN ('EFECTIVO', 'TRANSFERENCIA', 'CHEQUE', 'TARJETA')),
    referencia VARCHAR(60),
    registrado_por_usuario_id BIGINT NOT NULL
);

CREATE TABLE envios (
    id BIGSERIAL PRIMARY KEY,
    orden_venta_id BIGINT NOT NULL,
    ruta_entrega_id BIGINT,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('PENDIENTE', 'EN_RUTA', 'ENTREGADO', 'INCIDENCIA')),
    referencia_transportista VARCHAR(60),
    fecha_creacion TIMESTAMPTZ NOT NULL
);

CREATE TABLE historial_estados_envio (
    id BIGSERIAL PRIMARY KEY,
    envio_id BIGINT NOT NULL,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('PENDIENTE', 'EN_RUTA', 'ENTREGADO', 'INCIDENCIA')),
    fecha TIMESTAMPTZ NOT NULL
);

CREATE TABLE comisiones_vendedor (
    id BIGSERIAL PRIMARY KEY,
    empleado_id BIGINT NOT NULL,
    porcentaje NUMERIC(5,2) NOT NULL CHECK (porcentaje BETWEEN 0 AND 100),
    vigente_desde DATE NOT NULL,
    vigente_hasta DATE,
    CONSTRAINT uk_comisiones_vendedor UNIQUE (empleado_id, vigente_desde)
);

-- ===== CONTABILIDAD =====

CREATE TABLE cuentas_contables (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('ACTIVO', 'PASIVO', 'CAPITAL', 'INGRESOS', 'COSTOS', 'GASTOS')),
    naturaleza VARCHAR(9) NOT NULL CHECK (naturaleza IN ('DEUDORA', 'ACREEDORA')),
    nivel INTEGER NOT NULL CHECK (nivel >= 1),
    cuenta_padre_id BIGINT,
    acepta_movimientos BOOLEAN NOT NULL,
    activa BOOLEAN NOT NULL
);

CREATE TABLE periodos_contables (
    id BIGSERIAL PRIMARY KEY,
    anio INTEGER NOT NULL,
    mes INTEGER NOT NULL CHECK (mes BETWEEN 1 AND 12),
    estado VARCHAR(8) NOT NULL CHECK (estado IN ('ABIERTO', 'CERRADO')),
    cerrado_por_usuario_id BIGINT,
    fecha_cierre TIMESTAMPTZ,
    CONSTRAINT uk_periodos_contables UNIQUE (anio, mes)
);

CREATE TABLE asientos_contables (
    id BIGSERIAL PRIMARY KEY,
    numero VARCHAR(20) NOT NULL UNIQUE,
    fecha DATE NOT NULL,
    periodo_contable_id BIGINT NOT NULL,
    descripcion VARCHAR(300) NOT NULL,
    origen_tipo VARCHAR(24) NOT NULL CHECK (origen_tipo IN ('RECEPCION', 'DEVOLUCION_PROVEEDOR', 'PAGO_PROVEEDOR', 'REMISION', 'FACTURA', 'PAGO_CLIENTE', 'AJUSTE_INVENTARIO', 'NOMINA_APROBADA', 'NOMINA_PAGADA', 'MANUAL')),
    origen_id BIGINT,
    origen_numero VARCHAR(30),
    contraasiento_de_id BIGINT UNIQUE,
    usuario_id BIGINT NOT NULL,
    CHECK ((origen_tipo = 'MANUAL' AND origen_id IS NULL) OR (origen_tipo != 'MANUAL' AND origen_id IS NOT NULL))
);

CREATE TABLE partidas_asiento (
    id BIGSERIAL PRIMARY KEY,
    asiento_id BIGINT NOT NULL,
    linea INTEGER NOT NULL CHECK (linea >= 1),
    cuenta_contable_id BIGINT NOT NULL,
    debe NUMERIC(14,2) NOT NULL CHECK (debe >= 0),
    haber NUMERIC(14,2) NOT NULL CHECK (haber >= 0),
    CONSTRAINT uk_partidas_asiento UNIQUE (asiento_id, linea),
    CHECK ((debe > 0 AND haber = 0) OR (debe = 0 AND haber > 0))
);

CREATE TABLE presupuestos (
    id BIGSERIAL PRIMARY KEY,
    departamento_id BIGINT NOT NULL,
    cuenta_contable_id BIGINT NOT NULL,
    anio INTEGER NOT NULL,
    mes INTEGER NOT NULL CHECK (mes BETWEEN 1 AND 12),
    monto NUMERIC(14,2) NOT NULL CHECK (monto >= 0),
    CONSTRAINT uk_presupuestos UNIQUE (departamento_id, cuenta_contable_id, anio, mes)
);

-- ===== NÓMINA Y RR. HH. =====

CREATE TABLE periodos_nomina (
    id BIGSERIAL PRIMARY KEY,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('BORRADOR', 'APROBADA', 'PAGADA')),
    calculado_por_usuario_id BIGINT NOT NULL,
    fecha_aprobacion TIMESTAMPTZ,
    fecha_pago TIMESTAMPTZ,
    CONSTRAINT uk_periodos_nomina UNIQUE (fecha_inicio, fecha_fin),
    CHECK (fecha_fin >= fecha_inicio)
);

CREATE TABLE recibos_nomina (
    id BIGSERIAL PRIMARY KEY,
    periodo_nomina_id BIGINT NOT NULL,
    empleado_id BIGINT NOT NULL,
    departamento_id BIGINT NOT NULL,
    dias_periodo INTEGER NOT NULL CHECK (dias_periodo > 0),
    faltas INTEGER NOT NULL CHECK (faltas >= 0),
    salario_diario NUMERIC(14,2) NOT NULL CHECK (salario_diario >= 0),
    percepciones_brutas NUMERIC(14,2) NOT NULL CHECK (percepciones_brutas >= 0),
    descuento_faltas NUMERIC(14,2) NOT NULL CHECK (descuento_faltas >= 0),
    retencion NUMERIC(14,2) NOT NULL CHECK (retencion >= 0),
    CONSTRAINT uk_recibos_nomina UNIQUE (periodo_nomina_id, empleado_id),
    CHECK (faltas <= dias_periodo)
);

CREATE TABLE asistencias (
    id BIGSERIAL PRIMARY KEY,
    empleado_id BIGINT NOT NULL,
    fecha DATE NOT NULL,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('ASISTENCIA', 'FALTA_JUSTIFICADA', 'FALTA_INJUSTIFICADA')),
    registrada_por_usuario_id BIGINT NOT NULL,
    CONSTRAINT uk_asistencias UNIQUE (empleado_id, fecha)
);

CREATE TABLE vacaciones (
    id BIGSERIAL PRIMARY KEY,
    empleado_id BIGINT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    dias INTEGER NOT NULL CHECK (dias > 0),
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('SOLICITADA', 'APROBADA', 'RECHAZADA')),
    motivo VARCHAR(300),
    registrada_por_usuario_id BIGINT NOT NULL,
    CHECK (fecha_fin >= fecha_inicio)
);

CREATE TABLE dias_vacaciones_antiguedad (
    id BIGSERIAL PRIMARY KEY,
    anios_antiguedad INTEGER NOT NULL UNIQUE CHECK (anios_antiguedad >= 1),
    dias INTEGER NOT NULL CHECK (dias > 0)
);

-- ===== NÚCLEO COMPARTIDO =====

CREATE TABLE notificaciones (
    id BIGSERIAL PRIMARY KEY,
    canal VARCHAR(5) NOT NULL CHECK (canal IN ('EMAIL', 'SMS', 'APP')),
    usuario_id BIGINT,
    rol_id BIGINT,
    destinatario_externo VARCHAR(150),
    asunto VARCHAR(200) NOT NULL,
    cuerpo TEXT NOT NULL,
    estado VARCHAR(10) NOT NULL CHECK (estado IN ('PENDIENTE', 'ENVIADA', 'FALLIDA', 'LEIDA')),
    fecha_creacion TIMESTAMPTZ NOT NULL,
    fecha_envio TIMESTAMPTZ,
    CHECK (usuario_id IS NOT NULL OR rol_id IS NOT NULL OR destinatario_externo IS NOT NULL)
);

CREATE TABLE parametros_configuracion (
    id BIGSERIAL PRIMARY KEY,
    ambito VARCHAR(40) NOT NULL,
    clave VARCHAR(100) NOT NULL,
    valor VARCHAR(200) NOT NULL,
    descripcion VARCHAR(200),
    CONSTRAINT uk_parametros UNIQUE (ambito, clave)
);

CREATE TABLE secuencias (
    id BIGSERIAL PRIMARY KEY,
    tipo_documento VARCHAR(30) NOT NULL UNIQUE,
    prefijo VARCHAR(10),
    ultimo_numero BIGINT NOT NULL CHECK (ultimo_numero >= 0)
);

-- ==============================================================================
-- DECLARACIÓN DE LLAVES FORÁNEAS (FOREIGN KEYS)
-- Se declaran al final para evitar errores de referencias en un solo script de corrida
-- ==============================================================================

-- Gestión Maestra
ALTER TABLE lineas_producto ADD FOREIGN KEY (linea_padre_id) REFERENCES lineas_producto(id);
ALTER TABLE lineas_producto ADD FOREIGN KEY (departamento_id) REFERENCES departamentos(id);
ALTER TABLE productos ADD FOREIGN KEY (linea_producto_id) REFERENCES lineas_producto(id);
ALTER TABLE productos ADD FOREIGN KEY (proveedor_principal_id) REFERENCES proveedores(id);
ALTER TABLE historial_precios_proveedor ADD FOREIGN KEY (proveedor_id) REFERENCES proveedores(id);
ALTER TABLE historial_precios_proveedor ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE historial_precios_proveedor ADD FOREIGN KEY (orden_compra_id) REFERENCES ordenes_compra(id);
ALTER TABLE historial_precios_proveedor ADD FOREIGN KEY (recepcion_id) REFERENCES recepciones(id);
ALTER TABLE clientes ADD FOREIGN KEY (zona_entrega_id) REFERENCES zonas_entrega(id);
ALTER TABLE clientes ADD FOREIGN KEY (ejecutivo_ventas_id) REFERENCES empleados(id);
ALTER TABLE historial_empleado ADD FOREIGN KEY (empleado_id) REFERENCES empleados(id);
ALTER TABLE historial_empleado ADD FOREIGN KEY (departamento_id) REFERENCES departamentos(id);
ALTER TABLE zonas_entrega ADD FOREIGN KEY (ruta_entrega_id) REFERENCES rutas_entrega(id);

-- Compras
ALTER TABLE requisiciones ADD FOREIGN KEY (creada_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE detalles_requisicion ADD FOREIGN KEY (requisicion_id) REFERENCES requisiciones(id);
ALTER TABLE detalles_requisicion ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE ordenes_compra ADD FOREIGN KEY (proveedor_id) REFERENCES proveedores(id);
ALTER TABLE ordenes_compra ADD FOREIGN KEY (requisicion_id) REFERENCES requisiciones(id);
ALTER TABLE ordenes_compra ADD FOREIGN KEY (departamento_id) REFERENCES departamentos(id);
ALTER TABLE ordenes_compra ADD FOREIGN KEY (creada_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE detalles_oc ADD FOREIGN KEY (orden_compra_id) REFERENCES ordenes_compra(id);
ALTER TABLE detalles_oc ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE recepciones ADD FOREIGN KEY (orden_compra_id) REFERENCES ordenes_compra(id);
ALTER TABLE recepciones ADD FOREIGN KEY (almacen_id) REFERENCES almacenes(id);
ALTER TABLE recepciones ADD FOREIGN KEY (registrada_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE detalles_recepcion ADD FOREIGN KEY (recepcion_id) REFERENCES recepciones(id);
ALTER TABLE detalles_recepcion ADD FOREIGN KEY (detalle_oc_id) REFERENCES detalles_oc(id);
ALTER TABLE devoluciones_proveedor ADD FOREIGN KEY (detalle_recepcion_id) REFERENCES detalles_recepcion(id);
ALTER TABLE devoluciones_proveedor ADD FOREIGN KEY (registrada_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE cuentas_por_pagar ADD FOREIGN KEY (recepcion_id) REFERENCES recepciones(id);
ALTER TABLE pagos_proveedor ADD FOREIGN KEY (cuenta_por_pagar_id) REFERENCES cuentas_por_pagar(id);
ALTER TABLE pagos_proveedor ADD FOREIGN KEY (registrado_por_usuario_id) REFERENCES usuarios(id);

-- Inventario
ALTER TABLE existencias ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE existencias ADD FOREIGN KEY (almacen_id) REFERENCES almacenes(id);
ALTER TABLE movimientos_inventario ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE movimientos_inventario ADD FOREIGN KEY (almacen_id) REFERENCES almacenes(id);
ALTER TABLE movimientos_inventario ADD FOREIGN KEY (usuario_id) REFERENCES usuarios(id);
ALTER TABLE movimientos_inventario ADD FOREIGN KEY (recepcion_id) REFERENCES recepciones(id);
ALTER TABLE movimientos_inventario ADD FOREIGN KEY (remision_id) REFERENCES remisiones(id);
ALTER TABLE movimientos_inventario ADD FOREIGN KEY (ajuste_inventario_id) REFERENCES ajustes_inventario(id);
ALTER TABLE movimientos_inventario ADD FOREIGN KEY (devolucion_proveedor_id) REFERENCES devoluciones_proveedor(id);
ALTER TABLE conteos ADD FOREIGN KEY (almacen_id) REFERENCES almacenes(id);
ALTER TABLE conteos ADD FOREIGN KEY (usuario_id) REFERENCES usuarios(id);
ALTER TABLE detalles_conteo ADD FOREIGN KEY (conteo_id) REFERENCES conteos(id);
ALTER TABLE detalles_conteo ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE ajustes_inventario ADD FOREIGN KEY (almacen_id) REFERENCES almacenes(id);
ALTER TABLE ajustes_inventario ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE ajustes_inventario ADD FOREIGN KEY (detalle_conteo_id) REFERENCES detalles_conteo(id);
ALTER TABLE ajustes_inventario ADD FOREIGN KEY (solicitado_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE ajustes_inventario ADD FOREIGN KEY (autorizado_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE alertas ADD FOREIGN KEY (producto_id) REFERENCES productos(id);

-- Ventas
ALTER TABLE cotizaciones ADD FOREIGN KEY (cliente_id) REFERENCES clientes(id);
ALTER TABLE cotizaciones ADD FOREIGN KEY (vendedor_id) REFERENCES empleados(id);
ALTER TABLE detalles_cotizacion ADD FOREIGN KEY (cotizacion_id) REFERENCES cotizaciones(id);
ALTER TABLE detalles_cotizacion ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE ordenes_venta ADD FOREIGN KEY (cliente_id) REFERENCES clientes(id);
ALTER TABLE ordenes_venta ADD FOREIGN KEY (vendedor_id) REFERENCES empleados(id);
ALTER TABLE ordenes_venta ADD FOREIGN KEY (cotizacion_id) REFERENCES cotizaciones(id);
ALTER TABLE ordenes_venta ADD FOREIGN KEY (almacen_id) REFERENCES almacenes(id);
ALTER TABLE ordenes_venta ADD FOREIGN KEY (creada_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE detalles_ov ADD FOREIGN KEY (orden_venta_id) REFERENCES ordenes_venta(id);
ALTER TABLE detalles_ov ADD FOREIGN KEY (producto_id) REFERENCES productos(id);
ALTER TABLE remisiones ADD FOREIGN KEY (orden_venta_id) REFERENCES ordenes_venta(id);
ALTER TABLE remisiones ADD FOREIGN KEY (almacen_id) REFERENCES almacenes(id);
ALTER TABLE remisiones ADD FOREIGN KEY (emitida_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE detalles_remision ADD FOREIGN KEY (remision_id) REFERENCES remisiones(id);
ALTER TABLE detalles_remision ADD FOREIGN KEY (detalle_ov_id) REFERENCES detalles_ov(id);
ALTER TABLE facturas ADD FOREIGN KEY (remision_id) REFERENCES remisiones(id);
ALTER TABLE pagos ADD FOREIGN KEY (factura_id) REFERENCES facturas(id);
ALTER TABLE pagos ADD FOREIGN KEY (registrado_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE envios ADD FOREIGN KEY (orden_venta_id) REFERENCES ordenes_venta(id);
ALTER TABLE envios ADD FOREIGN KEY (ruta_entrega_id) REFERENCES rutas_entrega(id);
ALTER TABLE historial_estados_envio ADD FOREIGN KEY (envio_id) REFERENCES envios(id);
ALTER TABLE comisiones_vendedor ADD FOREIGN KEY (empleado_id) REFERENCES empleados(id);

-- Contabilidad
ALTER TABLE cuentas_contables ADD FOREIGN KEY (cuenta_padre_id) REFERENCES cuentas_contables(id);
ALTER TABLE periodos_contables ADD FOREIGN KEY (cerrado_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE asientos_contables ADD FOREIGN KEY (periodo_contable_id) REFERENCES periodos_contables(id);
ALTER TABLE asientos_contables ADD FOREIGN KEY (contraasiento_de_id) REFERENCES asientos_contables(id);
ALTER TABLE asientos_contables ADD FOREIGN KEY (usuario_id) REFERENCES usuarios(id);
ALTER TABLE partidas_asiento ADD FOREIGN KEY (asiento_id) REFERENCES asientos_contables(id);
ALTER TABLE partidas_asiento ADD FOREIGN KEY (cuenta_contable_id) REFERENCES cuentas_contables(id);
ALTER TABLE presupuestos ADD FOREIGN KEY (departamento_id) REFERENCES departamentos(id);
ALTER TABLE presupuestos ADD FOREIGN KEY (cuenta_contable_id) REFERENCES cuentas_contables(id);

-- Nómina y RR. HH.
ALTER TABLE periodos_nomina ADD FOREIGN KEY (calculado_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE recibos_nomina ADD FOREIGN KEY (periodo_nomina_id) REFERENCES periodos_nomina(id);
ALTER TABLE recibos_nomina ADD FOREIGN KEY (empleado_id) REFERENCES empleados(id);
ALTER TABLE recibos_nomina ADD FOREIGN KEY (departamento_id) REFERENCES departamentos(id);
ALTER TABLE asistencias ADD FOREIGN KEY (empleado_id) REFERENCES empleados(id);
ALTER TABLE asistencias ADD FOREIGN KEY (registrada_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE vacaciones ADD FOREIGN KEY (empleado_id) REFERENCES empleados(id);
ALTER TABLE vacaciones ADD FOREIGN KEY (registrada_por_usuario_id) REFERENCES usuarios(id);

-- Seguridad
ALTER TABLE usuarios ADD FOREIGN KEY (empleado_id) REFERENCES empleados(id);
ALTER TABLE usuarios ADD FOREIGN KEY (cliente_id) REFERENCES clientes(id);
ALTER TABLE usuarios_roles ADD FOREIGN KEY (usuario_id) REFERENCES usuarios(id);
ALTER TABLE usuarios_roles ADD FOREIGN KEY (rol_id) REFERENCES roles(id);
ALTER TABLE roles_permisos ADD FOREIGN KEY (rol_id) REFERENCES roles(id);
ALTER TABLE roles_permisos ADD FOREIGN KEY (permiso_id) REFERENCES permisos(id);
ALTER TABLE tokens_renovacion ADD FOREIGN KEY (usuario_id) REFERENCES usuarios(id);
ALTER TABLE tokens_renovacion ADD FOREIGN KEY (reemplazado_por_id) REFERENCES tokens_renovacion(id);
ALTER TABLE tokens_recuperacion ADD FOREIGN KEY (usuario_id) REFERENCES usuarios(id);
ALTER TABLE autorizaciones ADD FOREIGN KEY (solicitado_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE autorizaciones ADD FOREIGN KEY (autorizado_por_usuario_id) REFERENCES usuarios(id);
ALTER TABLE auditoria ADD FOREIGN KEY (usuario_id) REFERENCES usuarios(id);

-- Núcleo Compartido
ALTER TABLE notificaciones ADD FOREIGN KEY (usuario_id) REFERENCES usuarios(id);
ALTER TABLE notificaciones ADD FOREIGN KEY (rol_id) REFERENCES roles(id);
