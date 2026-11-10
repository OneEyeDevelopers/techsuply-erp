-- ==============================================================================
-- TechSupply ERP — Datos Semilla (Seeders)
-- ==============================================================================

-- 1. DEPARTAMENTOS Y ALMACENES (Base para empleados y líneas)
INSERT INTO departamentos (codigo, nombre, activo) VALUES
('DEP-ADM', 'Administración Central', true),
('DEP-LOG', 'Logística y Almacén', true),
('DEP-COM', 'Comercial y Ventas', true);

INSERT INTO almacenes (codigo, nombre, ubicacion, capacidad, activo) VALUES
('ALM-CEN', 'Oficina Administrativa Central', 'Sede Central', 500, true),
('ALM-LOG', 'Almacén Logístico Principal', 'Bodega Norte', 10000, true),
('ALM-COM', 'Oficina Comercial', 'Centro', 2000, true);

-- 2. ROLES DEL SISTEMA (Estrictamente los códigos del esquema CHECK)
INSERT INTO roles (codigo, nombre, descripcion) VALUES
('ADMIN', 'Administrador', 'Acceso total al sistema'),
('DIRECCION', 'Dirección General', 'Consulta general y autorizaciones críticas'),
('COMPRAS', 'Gerente de Compras', 'Gestión de requisiciones y proveedores'),
('ALMACEN', 'Almacenista', 'Gestión de inventario y entradas/salidas'),
('VENTAS', 'Ejecutivo de Ventas', 'Gestión de cotizaciones, clientes y pedidos'),
('FINANZAS', 'Contador/Finanzas', 'Contabilidad, pagos y estados financieros'),
('RRHH', 'Recursos Humanos', 'Gestión de personal y nómina'),
('AUDITOR', 'Auditor', 'Solo lectura de bitácora y movimientos'),
('CLIENTE', 'Cliente Portal', 'Acceso restringido al portal');

-- 3. EMPLEADOS BASE
INSERT INTO empleados (numero_empleado, nombre, apellidos, fecha_ingreso, activo) VALUES
('EMP-001', 'Víctor', 'Córdoba', CURRENT_DATE, true),
('EMP-002', 'Verónica', 'Hernández', CURRENT_DATE, true),
('EMP-003', 'Marcelino', 'Escobar', CURRENT_DATE, true);

-- 4. USUARIOS Y ASIGNACIÓN DE ROLES (Usuarios internos)
-- Nota: El hash corresponde a 'password123' procesado con BCrypt costo 12
INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos) VALUES
('victor_admin', 'victor@techsupply.com', '$2a$12$R9h/cIPz0gi.URNNX3rubedAK0ReQxNxyWb4Vp7JjR.T72BvYc79y', 'INTERNO', 1, true, 0),
('vero_logistica', 'vero@techsupply.com', '$2a$12$R9h/cIPz0gi.URNNX3rubedAK0ReQxNxyWb4Vp7JjR.T72BvYc79y', 'INTERNO', 2, true, 0),
('marce_comercial', 'marce@techsupply.com', '$2a$12$R9h/cIPz0gi.URNNX3rubedAK0ReQxNxyWb4Vp7JjR.T72BvYc79y', 'INTERNO', 3, true, 0);

INSERT INTO usuarios_roles (usuario_id, rol_id) VALUES
(1, 1), -- Víctor -> ADMIN
(2, 3), -- Vero -> COMPRAS
(2, 4), -- Vero -> ALMACEN
(3, 5), -- Marce -> VENTAS
(3, 6); -- Marce -> FINANZAS

-- 5. CONTABILIDAD (Plan de cuentas nivel 1 y Periodo abierto)
INSERT INTO cuentas_contables (codigo, nombre, tipo, naturaleza, nivel, acepta_movimientos, activa) VALUES
('1101', 'Bancos y caja', 'ACTIVO', 'DEUDORA', 1, true, true),
('1102', 'Clientes', 'ACTIVO', 'DEUDORA', 1, true, true),
('1103', 'Inventarios', 'ACTIVO', 'DEUDORA', 1, true, true),
('1104', 'IVA acreditable', 'ACTIVO', 'DEUDORA', 1, true, true),
('2101', 'Proveedores', 'PASIVO', 'ACREEDORA', 1, true, true),
('2102', 'IVA trasladado', 'PASIVO', 'ACREEDORA', 1, true, true),
('3101', 'Capital Social', 'CAPITAL', 'ACREEDORA', 1, true, true),
('4101', 'Ventas', 'INGRESOS', 'ACREEDORA', 1, true, true),
('5101', 'Costo de ventas', 'COSTOS', 'DEUDORA', 1, true, true),
('6102', 'Gastos operativos', 'GASTOS', 'DEUDORA', 1, true, true);

INSERT INTO periodos_contables (anio, mes, estado) VALUES
(2026, 10, 'ABIERTO');

-- 6. NÚCLEO COMPARTIDO (Secuencias vitales y Parámetros)
INSERT INTO secuencias (tipo_documento, prefijo, ultimo_numero) VALUES
('REQUISICION', 'REQ-', 0),
('ORDEN_COMPRA', 'OC-', 0),
('RECEPCION', 'REC-', 0),
('COTIZACION', 'COT-', 0),
('ORDEN_VENTA', 'OV-', 0),
('REMISION', 'REM-', 0),
('FACTURA', 'FAC-', 0),
('ASIENTO_CONTABLE', 'AST-', 0),
('CONTEO', 'CNT-', 0),
('AJUSTE', 'AJT-', 0);

INSERT INTO parametros_configuracion (ambito, clave, valor, descripcion) VALUES
('COMPRAS', 'TOLERANCIA_RECEPCION', '0', 'Porcentaje de tolerancia en recepción (defecto 0)'),
('VENTAS', 'DIAS_VIGENCIA_COTIZACION', '15', 'Vigencia de cotizaciones en días'),
('VENTAS', 'DESCUENTO_MAX_EJECUTIVO', '5', 'Descuento máximo sin autorización (%)');

-- 7. CATÁLOGOS COMERCIALES (Líneas, Proveedores, Clientes, Productos)
-- Línea padre nivel 1 (requiere prefijo SKU)
INSERT INTO lineas_producto (codigo, nombre, nivel, prefijo_sku, departamento_id, activo) VALUES
('COMP', 'Componentes Electrónicos', 1, 'CMP', 2, true);

INSERT INTO proveedores (nombre, identificador_fiscal, dias_credito, activo) VALUES
('TechImport S.A.', 'TIMP010101A1', 30, true),
('ElectroMayorista Latam', 'ELET010101B2', 60, true);

INSERT INTO clientes (nombre, identificador_fiscal, limite_credito, plazo_credito_dias, ejecutivo_ventas_id, activo) VALUES
('Soluciones Corporativas IT', 'SCI123456789', 50000.00, 30, 3, true),
('Público en General', 'XAXX010101000', 0.00, 0, 3, true);

INSERT INTO productos (sku, descripcion, unidad_medida, precio, tasa_iva, linea_producto_id, proveedor_principal_id, umbral_minimo, cantidad_reorden, stock_seguridad, activo) VALUES
('CMP-000001', 'Procesador Intel Core i5', 'pieza', 3500.00, 16.00, 1, 1, 10, 50, 5, true),
('CMP-000002', 'Memoria RAM 16GB DDR4', 'pieza', 800.00, 16.00, 1, 2, 20, 100, 10, true);
