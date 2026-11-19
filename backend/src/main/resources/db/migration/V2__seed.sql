-- Datos semilla idempotentes para una base PostgreSQL nueva.

ALTER TABLE recepciones
    ADD COLUMN IF NOT EXISTS registrada_por_usuario_id BIGINT;
ALTER TABLE movimientos_inventario
    ADD COLUMN IF NOT EXISTS usuario_id BIGINT;
ALTER TABLE ajustes_inventario
    ADD COLUMN IF NOT EXISTS solicitado_por_usuario_id BIGINT,
    ADD COLUMN IF NOT EXISTS autorizado_por_usuario_id BIGINT;
ALTER TABLE conteos
    ADD COLUMN IF NOT EXISTS usuario_id BIGINT;

DO $$
BEGIN
    UPDATE recepciones SET registrada_por_usuario_id = 1
    WHERE registrada_por_usuario_id IS NULL;
    UPDATE movimientos_inventario SET usuario_id = 1
    WHERE usuario_id IS NULL;
    UPDATE ajustes_inventario SET solicitado_por_usuario_id = 1
    WHERE solicitado_por_usuario_id IS NULL;
    UPDATE conteos SET usuario_id = 1
    WHERE usuario_id IS NULL;

    ALTER TABLE recepciones ALTER COLUMN registrada_por_usuario_id SET NOT NULL;
    ALTER TABLE movimientos_inventario ALTER COLUMN usuario_id SET NOT NULL;
    ALTER TABLE ajustes_inventario ALTER COLUMN solicitado_por_usuario_id SET NOT NULL;
    ALTER TABLE conteos ALTER COLUMN usuario_id SET NOT NULL;
END $$;

DO $$
BEGIN
    ALTER TABLE roles DROP CONSTRAINT IF EXISTS roles_codigo_check;
    ALTER TABLE roles
        ADD CONSTRAINT roles_codigo_check
        CHECK (codigo IN (
            'ADMIN', 'DIRECCION', 'COMPRAS', 'LOGISTICA', 'ALMACEN',
            'VENTAS', 'CONTABILIDAD', 'FINANZAS', 'RRHH', 'AUDITOR', 'CLIENTE'
        ));
END $$;

DO $$
BEGIN
    ALTER TABLE ordenes_compra DROP CONSTRAINT IF EXISTS ordenes_compra_estado_check;
    ALTER TABLE ordenes_compra
        ADD CONSTRAINT ordenes_compra_estado_check
        CHECK (estado IN (
            'BORRADOR', 'EMITIDA', 'ENVIADA', 'PARCIAL',
            'PARCIALMENTE_RECIBIDA', 'RECIBIDA', 'CANCELADA'
        ));

    ALTER TABLE recepciones DROP CONSTRAINT IF EXISTS recepciones_estado_check;
    ALTER TABLE recepciones
        ADD CONSTRAINT recepciones_estado_check
        CHECK (estado IN (
            'EN_REVISION', 'CONFIRMADA', 'RECIBIDA', 'RECHAZADA'
        ));
END $$;

INSERT INTO departamentos (codigo, nombre, activo) VALUES
('DEP-ADM', 'Administración Central', true),
('DEP-LOG', 'Logística y Almacén', true),
('DEP-COM', 'Comercial y Ventas', true),
('DEP-CON', 'Contabilidad y Finanzas', true)
ON CONFLICT (codigo) DO UPDATE SET nombre = EXCLUDED.nombre, activo = EXCLUDED.activo;

INSERT INTO roles (codigo, nombre, descripcion) VALUES
('ADMIN', 'Administrador', 'Acceso total al sistema'),
('DIRECCION', 'Dirección General', 'Consulta general y autorizaciones críticas'),
('COMPRAS', 'Compras', 'Gestión de compras y proveedores'),
('LOGISTICA', 'Logística', 'Gestión de almacenes e inventario'),
('ALMACEN', 'Almacenista', 'Operación de almacenes'),
('VENTAS', 'Ventas', 'Gestión comercial y clientes'),
('CONTABILIDAD', 'Contabilidad', 'Contabilidad y reportes financieros'),
('FINANZAS', 'Finanzas', 'Tesorería y finanzas'),
('RRHH', 'Recursos Humanos', 'Gestión de personal y nómina'),
('AUDITOR', 'Auditor', 'Consulta de auditoría y movimientos'),
('CLIENTE', 'Cliente Portal', 'Acceso restringido al portal')
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, descripcion = EXCLUDED.descripcion;

INSERT INTO permisos (area, accion, descripcion) VALUES
('USUARIOS', 'CONSULTAR', 'Consultar usuarios'),
('USUARIOS', 'EDITAR', 'Administrar usuarios'),
('COMPRAS', 'CONSULTAR', 'Consultar compras'),
('COMPRAS', 'EDITAR', 'Crear y modificar compras'),
('COMPRAS', 'AUTORIZAR', 'Autorizar compras'),
('INVENTARIO', 'CONSULTAR', 'Consultar inventario'),
('INVENTARIO', 'EDITAR', 'Modificar inventario'),
('INVENTARIO', 'AUTORIZAR', 'Autorizar ajustes de inventario'),
('VENTAS', 'CONSULTAR', 'Consultar ventas'),
('VENTAS', 'EDITAR', 'Crear y modificar ventas'),
('CONTABILIDAD', 'CONSULTAR', 'Consultar contabilidad'),
('CONTABILIDAD', 'EDITAR', 'Registrar movimientos contables'),
('CONTABILIDAD', 'AUTORIZAR', 'Autorizar movimientos contables'),
('AUDITORIA', 'CONSULTAR', 'Consultar la bitácora'),
('REPORTES', 'CONSULTAR', 'Consultar reportes')
ON CONFLICT (area, accion) DO UPDATE
SET descripcion = EXCLUDED.descripcion;

INSERT INTO empleados (numero_empleado, nombre, apellidos, fecha_ingreso, activo) VALUES
('EMP-001', 'Víctor', 'Córdoba', CURRENT_DATE, true),
('EMP-002', 'Verónica', 'Hernández', CURRENT_DATE, true),
('EMP-003', 'Marcelino', 'Escobar', CURRENT_DATE, true),
('EMP-004', 'Laura', 'Mendoza', CURRENT_DATE, true),
('EMP-005', 'Carlos', 'Vega', CURRENT_DATE, true),
('EMP-006', 'Ana', 'Ramírez', CURRENT_DATE, true)
ON CONFLICT (numero_empleado) DO UPDATE
SET nombre = EXCLUDED.nombre, apellidos = EXCLUDED.apellidos, activo = EXCLUDED.activo;

INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos)
SELECT 'victor_admin', 'victor@techsupply.com',
       '$2a$10$lvlUpbg.TbInqdnWWxUoceFWPbi9ttFqIfYXy8K447EbTybqcyPiO',
       'INTERNO', id, true, 0
FROM empleados WHERE numero_empleado = 'EMP-001'
ON CONFLICT (username) DO UPDATE
SET correo = EXCLUDED.correo, password_hash = EXCLUDED.password_hash,
    activo = EXCLUDED.activo, intentos_fallidos = EXCLUDED.intentos_fallidos;

INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos)
SELECT 'vero_logistica', 'vero@techsupply.com',
       '$2a$10$lvlUpbg.TbInqdnWWxUoceFWPbi9ttFqIfYXy8K447EbTybqcyPiO',
       'INTERNO', id, true, 0
FROM empleados WHERE numero_empleado = 'EMP-002'
ON CONFLICT (username) DO UPDATE
SET correo = EXCLUDED.correo, password_hash = EXCLUDED.password_hash,
    activo = EXCLUDED.activo, intentos_fallidos = EXCLUDED.intentos_fallidos;

INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos)
SELECT 'marce_comercial', 'marce@techsupply.com',
       '$2a$10$lvlUpbg.TbInqdnWWxUoceFWPbi9ttFqIfYXy8K447EbTybqcyPiO',
       'INTERNO', id, true, 0
FROM empleados WHERE numero_empleado = 'EMP-003'
ON CONFLICT (username) DO UPDATE
SET correo = EXCLUDED.correo, password_hash = EXCLUDED.password_hash,
    activo = EXCLUDED.activo, intentos_fallidos = EXCLUDED.intentos_fallidos;

INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos)
SELECT 'laura_compras', 'laura@techsupply.com',
       '$2a$10$lvlUpbg.TbInqdnWWxUoceFWPbi9ttFqIfYXy8K447EbTybqcyPiO',
       'INTERNO', id, true, 0
FROM empleados WHERE numero_empleado = 'EMP-004'
ON CONFLICT (username) DO UPDATE
SET correo = EXCLUDED.correo, password_hash = EXCLUDED.password_hash,
    activo = EXCLUDED.activo, intentos_fallidos = EXCLUDED.intentos_fallidos;

INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos)
SELECT 'carlos_contabilidad', 'carlos@techsupply.com',
       '$2a$10$lvlUpbg.TbInqdnWWxUoceFWPbi9ttFqIfYXy8K447EbTybqcyPiO',
       'INTERNO', id, true, 0
FROM empleados WHERE numero_empleado = 'EMP-005'
ON CONFLICT (username) DO UPDATE
SET correo = EXCLUDED.correo, password_hash = EXCLUDED.password_hash,
    activo = EXCLUDED.activo, intentos_fallidos = EXCLUDED.intentos_fallidos;

INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos)
SELECT 'ana_auditoria', 'ana@techsupply.com',
       '$2a$10$lvlUpbg.TbInqdnWWxUoceFWPbi9ttFqIfYXy8K447EbTybqcyPiO',
       'INTERNO', id, true, 0
FROM empleados WHERE numero_empleado = 'EMP-006'
ON CONFLICT (username) DO UPDATE
SET correo = EXCLUDED.correo, password_hash = EXCLUDED.password_hash,
    activo = EXCLUDED.activo, intentos_fallidos = EXCLUDED.intentos_fallidos;

INSERT INTO usuarios_roles (usuario_id, rol_id)
SELECT u.id, r.id FROM usuarios u CROSS JOIN roles r
WHERE (u.username = 'victor_admin' AND r.codigo = 'ADMIN')
   OR (u.username = 'vero_logistica' AND r.codigo IN ('COMPRAS', 'ALMACEN', 'LOGISTICA'))
   OR (u.username = 'marce_comercial' AND r.codigo = 'VENTAS')
   OR (u.username = 'laura_compras' AND r.codigo = 'COMPRAS')
   OR (u.username = 'carlos_contabilidad' AND r.codigo IN ('CONTABILIDAD', 'FINANZAS'))
   OR (u.username = 'ana_auditoria' AND r.codigo = 'AUDITOR')
ON CONFLICT (usuario_id, rol_id) DO NOTHING;

INSERT INTO roles_permisos (rol_id, permiso_id)
SELECT r.id, p.id
FROM roles r CROSS JOIN permisos p
WHERE r.codigo = 'ADMIN'
   OR (r.codigo = 'COMPRAS' AND p.area = 'COMPRAS')
   OR (r.codigo = 'LOGISTICA' AND p.area = 'INVENTARIO')
   OR (r.codigo = 'ALMACEN' AND p.area = 'INVENTARIO')
   OR (r.codigo = 'VENTAS' AND p.area = 'VENTAS')
   OR (r.codigo = 'CONTABILIDAD' AND p.area = 'CONTABILIDAD')
   OR (r.codigo = 'FINANZAS' AND p.area = 'CONTABILIDAD')
   OR (r.codigo = 'AUDITOR' AND p.area = 'AUDITORIA')
ON CONFLICT (rol_id, permiso_id) DO NOTHING;

INSERT INTO almacenes (codigo, nombre, ubicacion, capacidad, activo) VALUES
('ALM-CEN', 'Almacén Central', 'Zona Norte', 10000, true),
('ALM-SUR', 'Almacén Sur', 'Zona Sur', 6000, true),
('ALM-PRO', 'Almacén de Proceso', 'Parque Industrial', 4000, true)
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, ubicacion = EXCLUDED.ubicacion,
    capacidad = EXCLUDED.capacidad, activo = EXCLUDED.activo;

INSERT INTO rutas_entrega (codigo, nombre, transportista, activo) VALUES
('RUT-NORTE', 'Ruta Norte', 'TechSupply Transporte', true),
('RUT-CENTRO', 'Ruta Centro', 'Logística Express', true),
('RUT-SUR', 'Ruta Sur', 'Paquetería Regional', true)
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, transportista = EXCLUDED.transportista, activo = EXCLUDED.activo;

INSERT INTO zonas_entrega (codigo, nombre, ruta_entrega_id, activo)
SELECT 'Z-NORTE', 'Zona Norte', id, true FROM rutas_entrega WHERE codigo = 'RUT-NORTE'
UNION ALL
SELECT 'Z-CENTRO', 'Zona Centro', id, true FROM rutas_entrega WHERE codigo = 'RUT-CENTRO'
UNION ALL
SELECT 'Z-SUR', 'Zona Sur', id, true FROM rutas_entrega WHERE codigo = 'RUT-SUR'
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, ruta_entrega_id = EXCLUDED.ruta_entrega_id, activo = EXCLUDED.activo;

INSERT INTO lineas_producto (codigo, nombre, nivel, prefijo_sku, linea_padre_id, departamento_id, activo)
SELECT 'COMP', 'Componentes Electrónicos', 1, 'CMP', NULL, d.id, true
FROM departamentos d WHERE d.codigo = 'DEP-LOG'
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, nivel = EXCLUDED.nivel, prefijo_sku = EXCLUDED.prefijo_sku,
    linea_padre_id = EXCLUDED.linea_padre_id, departamento_id = EXCLUDED.departamento_id,
    activo = EXCLUDED.activo;

INSERT INTO lineas_producto (codigo, nombre, nivel, prefijo_sku, linea_padre_id, departamento_id, activo)
SELECT 'REDES', 'Redes y Conectividad', 1, 'NET', NULL, d.id, true
FROM departamentos d WHERE d.codigo = 'DEP-LOG'
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, nivel = EXCLUDED.nivel, prefijo_sku = EXCLUDED.prefijo_sku,
    linea_padre_id = EXCLUDED.linea_padre_id, departamento_id = EXCLUDED.departamento_id,
    activo = EXCLUDED.activo;

INSERT INTO lineas_producto (codigo, nombre, nivel, prefijo_sku, linea_padre_id, departamento_id, activo)
SELECT 'COPI', 'Cómputo y Periféricos', 1, 'CPU', NULL, d.id, true
FROM departamentos d WHERE d.codigo = 'DEP-COM'
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, nivel = EXCLUDED.nivel, prefijo_sku = EXCLUDED.prefijo_sku,
    linea_padre_id = EXCLUDED.linea_padre_id, departamento_id = EXCLUDED.departamento_id,
    activo = EXCLUDED.activo;

INSERT INTO lineas_producto (codigo, nombre, nivel, linea_padre_id, departamento_id, activo)
SELECT 'PROC', 'Procesadores', 2, p.id, d.id, true
FROM lineas_producto p CROSS JOIN departamentos d
WHERE p.codigo = 'COMP' AND d.codigo = 'DEP-LOG'
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, nivel = EXCLUDED.nivel, linea_padre_id = EXCLUDED.linea_padre_id,
    departamento_id = EXCLUDED.departamento_id, activo = EXCLUDED.activo;

INSERT INTO lineas_producto (codigo, nombre, nivel, linea_padre_id, departamento_id, activo)
SELECT 'MEM', 'Memorias', 2, p.id, d.id, true
FROM lineas_producto p CROSS JOIN departamentos d
WHERE p.codigo = 'COMP' AND d.codigo = 'DEP-LOG'
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, nivel = EXCLUDED.nivel, linea_padre_id = EXCLUDED.linea_padre_id,
    departamento_id = EXCLUDED.departamento_id, activo = EXCLUDED.activo;

INSERT INTO lineas_producto (codigo, nombre, nivel, linea_padre_id, departamento_id, activo)
SELECT 'INTEL', 'Procesadores Intel', 3, p.id, d.id, true
FROM lineas_producto p CROSS JOIN departamentos d
WHERE p.codigo = 'PROC' AND d.codigo = 'DEP-LOG'
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, nivel = EXCLUDED.nivel, linea_padre_id = EXCLUDED.linea_padre_id,
    departamento_id = EXCLUDED.departamento_id, activo = EXCLUDED.activo;

INSERT INTO proveedores (nombre, identificador_fiscal, contacto, telefono, dias_credito, activo) VALUES
('TechImport S.A.', 'TIMP010101A1', 'Ventas Corporativas', '555-1001', 30, true),
('ElectroMayorista Latam', 'ELET010101B2', 'Compras Mayoristas', '555-1002', 60, true),
('Distribuciones Digitales', 'DIGI010101C3', 'Atención a Clientes', '555-1003', 45, true)
ON CONFLICT (identificador_fiscal) DO UPDATE
SET nombre = EXCLUDED.nombre, contacto = EXCLUDED.contacto, telefono = EXCLUDED.telefono,
    dias_credito = EXCLUDED.dias_credito, activo = EXCLUDED.activo;

INSERT INTO clientes (nombre, identificador_fiscal, limite_credito, plazo_credito_dias,
                      zona_entrega_id, ejecutivo_ventas_id, activo)
SELECT 'Soluciones Corporativas IT', 'SCI123456789', 50000.00, 30,
       z.id, e.id, true
FROM zonas_entrega z CROSS JOIN empleados e
WHERE z.codigo = 'Z-CENTRO' AND e.numero_empleado = 'EMP-003'
ON CONFLICT (identificador_fiscal) DO UPDATE
SET nombre = EXCLUDED.nombre, limite_credito = EXCLUDED.limite_credito,
    plazo_credito_dias = EXCLUDED.plazo_credito_dias, zona_entrega_id = EXCLUDED.zona_entrega_id,
    ejecutivo_ventas_id = EXCLUDED.ejecutivo_ventas_id, activo = EXCLUDED.activo;

INSERT INTO clientes (nombre, identificador_fiscal, limite_credito, plazo_credito_dias,
                      zona_entrega_id, ejecutivo_ventas_id, activo)
SELECT 'Grupo Industrial del Norte', 'GIN123456789', 75000.00, 45,
       z.id, e.id, true
FROM zonas_entrega z CROSS JOIN empleados e
WHERE z.codigo = 'Z-NORTE' AND e.numero_empleado = 'EMP-003'
ON CONFLICT (identificador_fiscal) DO UPDATE
SET nombre = EXCLUDED.nombre, limite_credito = EXCLUDED.limite_credito,
    plazo_credito_dias = EXCLUDED.plazo_credito_dias, zona_entrega_id = EXCLUDED.zona_entrega_id,
    ejecutivo_ventas_id = EXCLUDED.ejecutivo_ventas_id, activo = EXCLUDED.activo;

INSERT INTO clientes (nombre, identificador_fiscal, limite_credito, plazo_credito_dias,
                      zona_entrega_id, ejecutivo_ventas_id, activo)
SELECT 'Público en General', 'XAXX010101000', 0.00, 0,
       z.id, e.id, true
FROM zonas_entrega z CROSS JOIN empleados e
WHERE z.codigo = 'Z-SUR' AND e.numero_empleado = 'EMP-003'
ON CONFLICT (identificador_fiscal) DO UPDATE
SET nombre = EXCLUDED.nombre, limite_credito = EXCLUDED.limite_credito,
    plazo_credito_dias = EXCLUDED.plazo_credito_dias, zona_entrega_id = EXCLUDED.zona_entrega_id,
    ejecutivo_ventas_id = EXCLUDED.ejecutivo_ventas_id, activo = EXCLUDED.activo;

INSERT INTO productos
(sku, descripcion, unidad_medida, precio, tasa_iva, linea_producto_id,
 proveedor_principal_id, umbral_minimo, cantidad_reorden, stock_seguridad, activo)
SELECT v.sku, v.descripcion, 'pieza', v.precio, 16.00, l.id, p.id,
       v.umbral, v.reorden, v.seguridad, true
FROM (VALUES
 ('CMP-000001','Procesador Intel Core i5',3500.00,10,50,5),
 ('CMP-000002','Memoria RAM 16GB DDR4',800.00,20,100,10),
 ('CMP-000003','SSD NVMe 1TB',2100.00,15,60,8),
 ('CMP-000004','Tarjeta Madre ATX',2600.00,8,30,4),
 ('NET-000001','Switch Administrable 24 puertos',4800.00,5,20,3),
 ('NET-000002','Access Point WiFi 6',3200.00,6,24,3),
 ('NET-000003','Cable UTP Cat6 305m',2800.00,4,16,2),
 ('CPU-000001','Laptop Empresarial 14"',18500.00,3,12,2),
 ('CPU-000002','Monitor Profesional 27"',6200.00,4,16,2),
 ('CPU-000003','Docking Station USB-C',2900.00,5,20,3),
 ('CPU-000004','Teclado Mecánico',1450.00,10,40,5),
 ('CPU-000005','Mouse óptico inalámbrico',550.00,25,80,10)
) AS v(sku, descripcion, precio, umbral, reorden, seguridad)
CROSS JOIN LATERAL (
    SELECT id FROM lineas_producto
    WHERE codigo = CASE WHEN v.sku LIKE 'CMP-%' THEN 'INTEL'
                        WHEN v.sku LIKE 'NET-%' THEN 'REDES'
                        ELSE 'COPI' END
) l
CROSS JOIN LATERAL (
    SELECT id FROM proveedores
    ORDER BY id
    LIMIT 1
) p
ON CONFLICT (sku) DO UPDATE
SET descripcion = EXCLUDED.descripcion, unidad_medida = EXCLUDED.unidad_medida,
    precio = EXCLUDED.precio, tasa_iva = EXCLUDED.tasa_iva,
    linea_producto_id = EXCLUDED.linea_producto_id,
    proveedor_principal_id = EXCLUDED.proveedor_principal_id,
    umbral_minimo = EXCLUDED.umbral_minimo,
    cantidad_reorden = EXCLUDED.cantidad_reorden,
    stock_seguridad = EXCLUDED.stock_seguridad, activo = EXCLUDED.activo;

INSERT INTO existencias
(producto_id, almacen_id, cantidad_fisica, cantidad_reservada, costo_promedio, version)
SELECT p.id, a.id,
       CASE p.sku
         WHEN 'CMP-000001' THEN 6
         WHEN 'CMP-000002' THEN 12
         ELSE 40
       END,
       0, p.precio, 1
FROM productos p CROSS JOIN almacenes a
WHERE p.sku IN (
 'CMP-000001','CMP-000002','CMP-000003','CMP-000004','NET-000001',
 'NET-000002','NET-000003','CPU-000001','CPU-000002','CPU-000003'
)
AND a.codigo = 'ALM-CEN'
ON CONFLICT (producto_id, almacen_id) DO UPDATE
SET cantidad_fisica = EXCLUDED.cantidad_fisica,
    cantidad_reservada = EXCLUDED.cantidad_reservada,
    costo_promedio = EXCLUDED.costo_promedio,
    version = existencias.version + 1;

INSERT INTO ajustes_inventario
(numero, almacen_id, producto_id, tipo, cantidad, motivo, estado,
 detalle_conteo_id, fecha, solicitado_por_usuario_id, autorizado_por_usuario_id)
SELECT 'AJT-' || LPAD(p.id::text, 6, '0'),
       a.id, p.id, 'POSITIVO',
       CASE WHEN p.sku IN ('CMP-000001', 'CMP-000002') THEN 20 ELSE 50 END,
       'Inventario inicial y carga semilla', 'APLICADO',
       NULL, CURRENT_TIMESTAMP, u.id, u.id
FROM productos p CROSS JOIN almacenes a
CROSS JOIN usuarios u
WHERE p.sku IN (
 'CMP-000001','CMP-000002','CMP-000003','CMP-000004','NET-000001',
 'NET-000002','NET-000003','CPU-000001','CPU-000002','CPU-000003'
)
AND a.codigo = 'ALM-CEN'
AND u.username = 'victor_admin'
ON CONFLICT (numero) DO UPDATE
SET estado = EXCLUDED.estado,
    motivo = EXCLUDED.motivo,
    autorizado_por_usuario_id = EXCLUDED.autorizado_por_usuario_id;

INSERT INTO movimientos_inventario
(producto_id, almacen_id, tipo, motivo, cantidad, costo_unitario, fecha,
 usuario_id, recepcion_id, remision_id, ajuste_inventario_id, devolucion_proveedor_id)
SELECT p.id, a.id, 'ENTRADA', 'AJUSTE_POSITIVO',
       aj.cantidad, p.precio, CURRENT_TIMESTAMP, u.id,
       NULL, NULL, aj.id, NULL
FROM ajustes_inventario aj
JOIN productos p ON p.id = aj.producto_id
JOIN almacenes a ON a.id = aj.almacen_id
CROSS JOIN usuarios u
WHERE u.username = 'victor_admin'
AND NOT EXISTS (
    SELECT 1
    FROM movimientos_inventario m
    WHERE m.ajuste_inventario_id = aj.id
);

INSERT INTO cuentas_contables
(codigo, nombre, tipo, naturaleza, nivel, acepta_movimientos, activa) VALUES
('1101', 'Bancos y caja', 'ACTIVO', 'DEUDORA', 1, true, true),
('1102', 'Clientes', 'ACTIVO', 'DEUDORA', 1, true, true),
('1103', 'Inventarios', 'ACTIVO', 'DEUDORA', 1, true, true),
('1104', 'IVA acreditable', 'ACTIVO', 'DEUDORA', 1, true, true),
('2101', 'Proveedores', 'PASIVO', 'ACREEDORA', 1, true, true),
('2102', 'IVA trasladado', 'PASIVO', 'ACREEDORA', 1, true, true),
('3101', 'Capital Social', 'CAPITAL', 'ACREEDORA', 1, true, true),
('4101', 'Ventas', 'INGRESOS', 'ACREEDORA', 1, true, true),
('5101', 'Costo de ventas', 'COSTOS', 'DEUDORA', 1, true, true),
('6102', 'Gastos operativos', 'GASTOS', 'DEUDORA', 1, true, true)
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre, tipo = EXCLUDED.tipo, naturaleza = EXCLUDED.naturaleza,
    nivel = EXCLUDED.nivel, acepta_movimientos = EXCLUDED.acepta_movimientos,
    activa = EXCLUDED.activa;

INSERT INTO periodos_contables (anio, mes, estado)
VALUES (2026, 11, 'ABIERTO')
ON CONFLICT (anio, mes) DO UPDATE SET estado = EXCLUDED.estado;

INSERT INTO secuencias (tipo_documento, prefijo, ultimo_numero) VALUES
('REQUISICION', 'REQ', 0),
('ORDEN_COMPRA', 'OC', 0),
('RECEPCION', 'REC', 0),
('COTIZACION', 'COT', 0),
('ORDEN_VENTA', 'OV', 0),
('REMISION', 'REM', 0),
('FACTURA', 'FAC', 0),
('ASIENTO_CONTABLE', 'AST', 0),
('CONTEO', 'CNT', 0),
('AJUSTE', 'AJT', 0)
ON CONFLICT (tipo_documento) DO UPDATE
SET prefijo = EXCLUDED.prefijo;

INSERT INTO parametros_configuracion (ambito, clave, valor, descripcion) VALUES
('INVENTARIO', 'UMBRAL_STOCK_BAJO_GLOBAL', '10', 'Umbral global de alerta de inventario'),
('INVENTARIO', 'STOCK_MINIMO_DEFAULT', '5', 'Stock mínimo predeterminado'),
('INVENTARIO', 'CANTIDAD_REORDEN_DEFAULT', '20', 'Cantidad predeterminada de reorden'),
('INVENTARIO', 'PERMITIR_STOCK_NEGATIVO', 'false', 'Permite o impide salidas que dejan stock negativo'),
('COMPRAS', 'TOLERANCIA_RECEPCION', '0', 'Porcentaje de tolerancia en recepción'),
('VENTAS', 'DIAS_VIGENCIA_COTIZACION', '15', 'Vigencia de cotizaciones en días'),
('VENTAS', 'DESCUENTO_MAX_EJECUTIVO', '5', 'Descuento máximo sin autorización')
ON CONFLICT (ambito, clave) DO UPDATE
SET valor = EXCLUDED.valor, descripcion = EXCLUDED.descripcion;
