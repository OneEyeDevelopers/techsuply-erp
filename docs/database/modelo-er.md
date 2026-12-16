# Modelo Entidad-Relación
## TechSupply ERP

| Campo | Valor |
|---|---|
| Versión | 1.2 |
| Fecha | 15 de diciembre de 2026 |
| Entrega | Fase 1, 8 de octubre de 2026 |
| Materia | Diseño de Software |
| Profesor | Pulido Prieto Oscar |
| Autor | Alejandro Serrano |
| Repositorio | https://github.com/ALEJANDRO-SERRANO-S/techsupply-erp.git |
| Fuente de verdad | `docs/requirements/SRS.md` (versión 1.2), secciones 4, 6 y 7 |
| Arquitectura | `docs/architecture/SAD.md` (versión 1.2), decisiones AD-07, AD-11 a AD-14 y AD-20 |
| Diagramas de clases asociados | `diagrams/plantuml/clases/` |
| Código DBML del diagrama | `docs/database/modelo-er.dbml` |
| Esquema implementado | Migraciones Flyway en `backend/src/main/resources/db/migration` (V1 crea el esquema; V2 a V8 cargan datos iniciales y ajustes) |
| Contenido | 59 tablas, 413 columnas y 105 claves foráneas |

### Historial de cambios

| Versión | Fecha | Autor | Cambio |
|---|---|---|---|
| 1.1 | 2026-10-06 | Alejandro Serrano | Versión de entrega de la Fase 1 |
| 1.2 | 2026-12-15 | Alejandro Serrano | Alineación con el esquema implementado en las migraciones Flyway V1 a V8: tipos, estados, columnas y restricciones reales; elementos no implementados marcados como pendientes |

---

## 1. Introducción

### 1.1 Propósito

Este documento define el **modelo lógico de datos** de TechSupply ERP: entidades, atributos, claves, relaciones y restricciones. Cumple RT-004 del SRS (base relacional normalizada con integridad referencial) y sirve de base para las migraciones y para las entidades del backend.

### 1.2 Alcance

Incluye:
- El diagrama entidad-relación, publicado en dbdiagram.io a partir del código DBML (`modelo-er.dbml`).
- El diccionario de datos de todas las tablas.
- Las restricciones de integridad, el análisis de normalización y las excepciones controladas.
- Las reglas de seguridad de los datos y los índices recomendados.

- Un resumen de las migraciones Flyway que crean el esquema y cargan los datos iniciales (sección 12).

No incluye:
- El código SQL (`CREATE TABLE`, índices, datos). El esquema implementado está en las migraciones Flyway, que son la referencia de lo construido; este documento las describe.
- Las entidades JPA.

Los tipos que aparecen son **tipos lógicos** equivalentes a los de PostgreSQL y coinciden con los de la migración V1.

**Estado de implementación.** El diccionario de datos (sección 6) coincide con el esquema de la migración V1. Lo que este modelo define y el prototipo aún no implementa se conserva y se marca como **Pendiente (fuera del alcance actual del prototipo)**.

### 1.3 Referencias

| Referencia | Uso |
|---|---|
| SRS 7.1, 7.2 y 7.3 | Entidades, relaciones y reglas de datos de partida |
| SRS 4.1 a 4.8 | Atributos y reglas por módulo |
| SRS 4.5.1 | Catálogo mínimo de cuentas |
| SAD 2.2 y 9 | Decisiones sobre referencias entre módulos, auditoría, bloqueos, numeración y cifrado |

---

## 2. Convenciones

| Aspecto | Convención |
|---|---|
| Nombres | Tablas en plural y columnas en singular, en minúsculas con guiones bajos y sin acentos; igual que el esquema conceptual del SRS |
| Clave primaria | `id` de tipo `bigint`, generada por la base. Las tablas intermedias usan clave compuesta |
| Claves de negocio | Número consecutivo, SKU, código, etcétera, con restricción única |
| Claves foráneas | `<entidad>_id`. Cuando una tabla se relaciona dos veces con la misma entidad o con un rol específico, el nombre indica el rol (por ejemplo, `creada_por_usuario_id`) |
| Tipos | `bigint`, `int`, `varchar(n)`, `text`, `numeric(p,s)`, `boolean`, `date`, `timestamptz`, `bytea`, `jsonb`. Los enteros pequeños (niveles, meses, días, contadores) usan `int`, como en la migración V1 |
| Importes | `numeric(14,2)`; costos `numeric(14,4)`; porcentajes `numeric(5,2)`; cantidades enteras (DM-19) |
| Estados y tipos | Dominio de valores fijo (restricción `CHECK`), con los valores del SRS. Cuando el `CHECK` admite valores que el backend no asigna, el diccionario los indica como "definidos en el esquema, sin uso" |
| Restricciones de tabla | Las que son `CHECK`, `UNIQUE` o clave foránea existen en la migración V1. Las demás las aplica la capa de negocio, salvo las marcadas como pendientes |
| Fechas | `timestamptz` para instantes; `date` para fechas contables y vigencias |
| Columnas de control | Solo `existencias` tiene `version` (bloqueo optimista, además del bloqueo pesimista de fila); aparece en el diccionario. Ninguna tabla tiene `creado_en` ni `actualizado_en`: cada documento guarda su fecha de negocio (`fecha`, `emitido_en`, etc.) y el autor de cada cambio queda en `auditoria`. **Pendiente (fuera del alcance actual del prototipo):** `version`, `creado_en` y `actualizado_en` en el resto de las tablas mutables, y `creado_en` en las inmutables |
| Diagrama | DBML en `modelo-er.dbml`, visible en dbdiagram.io (sección 5). Las tablas se agrupan por módulo y llevan un color por módulo |
| Origen de cada tabla | **SRS-E**: esquema conceptual del enunciado. **SRS-A**: agregada en SRS 7.1. **ER**: agregada por este modelo (sección 11.1) |

---

## 3. Decisiones de modelado

| ID | Decisión | Fundamento |
|---|---|---|
| DM-01 | El modelo cumple la tercera forma normal. Las excepciones son las de la sección 8.2 | RT-004, DAT-02 |
| DM-02 | Todas las relaciones tienen clave foránea en la base, incluso entre módulos. En el código, Compras e Inventario guardan las referencias a otros módulos como identificadores, sin asociación JPA. Ventas, Contabilidad, Nómina y Seguridad sí usan asociaciones JPA hacia entidades de Gestión Maestra (`Cliente`, `Empleado`, `Producto`, `Almacen`, `Departamento`, `RutaEntrega`) y de Seguridad (`Usuario`) | AD-07, DAT-01 |
| DM-03 | No hay borrado físico en maestros ni transacciones: se usa `activo` o `estado` | RN-M02 |
| DM-04 | Los registros inmutables (13 tablas, sección 9) solo admiten inserción; las correcciones se hacen con registros contrarios. En el prototipo lo garantiza la aplicación, que no ofrece operaciones de modificación ni borrado sobre ellos. **Pendiente (fuera del alcance actual del prototipo):** reforzarlo con privilegios de base de datos (sección 9) | RN-I03, RN-F03, RN-V10, RN-S06 |
| DM-05 | Los atributos derivados no se almacenan, salvo las excepciones de la sección 8.2. Los valores derivados se calculan con consultas o vistas | RT-004 |
| DM-06 | Los movimientos de inventario referencian su documento origen con cuatro claves foráneas, de las que exactamente una es no nula; así conservan integridad referencial | RN-I03, DAT-01 |
| DM-07 | Solo tres referencias son polimórficas y sin clave foránea: origen de un asiento, entidad de una autorización y registro de la bitácora (DN-08) | RN-F04, RF-044.1, RF-045 |
| DM-08 | Los historiales por vigencia (`historial_empleado`, `comisiones_vendedor`, `historial_precios_proveedor`) conservan los valores anteriores | RN-M09, RF-002 |
| DM-09 | Los asientos tienen encabezado y partidas. El balance lo verifica la aplicación antes de guardar el asiento, y un `CHECK` por partida exige que solo uno de debe y haber sea mayor que cero. **Pendiente (fuera del alcance actual del prototipo):** la restricción diferida de balance en la base | RN-F01, DA-26 |
| DM-10 | Los documentos guardan instantáneas de precios, tasas y costos al momento de la operación | RN-V01 |
| DM-11 | El salario se guarda cifrado en una columna `bytea`. Lo cifra la aplicación con AES-GCM (`SalarioCifradoConverter`), con la clave de la variable de entorno `SALARIO_CIFRADO_KEY`; la base no usa pgcrypto | RNF-005, RN-M06, AD-20 |
| DM-12 | Los consecutivos se obtienen de la tabla `secuencias`, con bloqueo de fila, y se guardan en cada documento como columna `numero` única | RN-C03, RN-F05, AD-14 |
| DM-13 | Moneda única: no hay columna de moneda ni tipo de cambio | DA-25 |
| DM-14 | Las autorizaciones se registran en una tabla común, con una restricción que impide que quien solicita sea quien autoriza. La tabla `autorizaciones` y su `CHECK` existen. En el prototipo, las autorizaciones implementadas no la usan. El ajuste de inventario guarda quién lo autoriza en `ajustes_inventario.autorizado_por_usuario_id`, y la aplicación impide que lo autorice quien lo capturó. La autorización de una recepción con diferencia de precio también impide que la haga quien la registró, pero no guarda quién autorizó. La reapertura de un periodo queda en `auditoria` con su motivo; la segregación se basa en el rol. **Pendiente (fuera del alcance actual del prototipo):** registrar todas las autorizaciones de la tabla 4.8.3 del SRS en `autorizaciones` | RN-S11, DA-28 |
| DM-15 | El presupuesto de compras de un departamento se compara con la cuenta 1103 Inventarios, porque las compras de mercancía no son un gasto. La tabla `presupuestos` existe. **Pendiente (fuera del alcance actual del prototipo):** el control presupuestario | RF-033, RN-F10, DA-30 |
| DM-16 | Un empleado tiene como máximo un registro vigente en `historial_empleado` y las vigencias no se traslapan. En la base existe la restricción única (empleado_id, vigente_desde). **Pendiente (fuera del alcance actual del prototipo):** la restricción de exclusión de PostgreSQL (extensión btree_gist) | RN-M09 |
| DM-17 | La cantidad pendiente de una línea de orden descuenta solo las unidades ACEPTADAS; las RECHAZADAS y las EN_INSPECCION siguen pendientes | RN-C06 |
| DM-18 | El bloqueo de asientos en un periodo CERRADO se aplica en la capa de negocio. **Pendiente (fuera del alcance actual del prototipo):** el disparador de respaldo en la base | RN-F06 |
| DM-19 | Las cantidades de producto son enteras (piezas) | RF-014 |
| DM-20 | Los saldos, los estados derivados y el crédito disponible se calculan con consultas en los servicios y repositorios de cada módulo. **Pendiente (fuera del alcance actual del prototipo):** exponerlos mediante vistas de lectura, que no cambian el modelo | RN-V06, RF-025.1 |

---

## 4. Resumen de entidades

| Módulo | Tablas | Cantidad |
|---|---|---|
| Gestión Maestra | `lineas_producto`, `productos`, `proveedores`, `historial_precios_proveedor`, `clientes`, `departamentos`, `empleados`, `historial_empleado`, `almacenes`, `rutas_entrega`, `zonas_entrega` | 11 |
| Compras | `requisiciones`, `detalles_requisicion`, `ordenes_compra`, `detalles_oc`, `recepciones`, `detalles_recepcion`, `devoluciones_proveedor`, `cuentas_por_pagar`, `pagos_proveedor` | 9 |
| Inventario | `existencias`, `movimientos_inventario`, `conteos`, `detalles_conteo`, `ajustes_inventario`, `alertas` | 6 |
| Ventas | `cotizaciones`, `detalles_cotizacion`, `ordenes_venta`, `detalles_ov`, `remisiones`, `detalles_remision`, `facturas`, `pagos`, `envios`, `historial_estados_envio`, `comisiones_vendedor` | 11 |
| Contabilidad | `cuentas_contables`, `periodos_contables`, `asientos_contables`, `partidas_asiento`, `presupuestos` | 5 |
| Nómina y RR. HH. (submódulo) | `periodos_nomina`, `recibos_nomina`, `asistencias`, `vacaciones`, `dias_vacaciones_antiguedad` | 5 |
| Seguridad | `usuarios`, `roles`, `permisos`, `usuarios_roles`, `roles_permisos`, `tokens_renovacion`, `tokens_recuperacion`, `autorizaciones`, `auditoria` | 9 |
| Núcleo compartido | `notificaciones`, `parametros_configuracion`, `secuencias` | 3 |
| **Total** | | **59** |

Por origen: 14 del esquema conceptual del enunciado, 36 agregadas en el SRS 7.1 y 9 agregadas por este modelo.

---

## 5. Diagrama entidad-relación

**Enlace en dbdiagram.io:** https://dbdiagram.io/d/modelo-er-6ac68d5da5ab280419137958

Código fuente del diagrama: `docs/database/modelo-er.dbml`.

---

## 6. Diccionario de datos

### 6.1 Gestión Maestra

#### `lineas_producto`

Clasificación jerárquica de productos (línea, familia, subfamilia).

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-007, RN-M01
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `codigo` | varchar(20) | No | UQ |  | Código de la línea |
| `nombre` | varchar(100) | No |  |  | Nombre |
| `nivel` | int | No |  | 1 a 3 | 1 línea, 2 familia, 3 subfamilia |
| `prefijo_sku` | varchar(6) | Sí | UQ |  | Prefijo del SKU; solo en el nivel 1 |
| `linea_padre_id` | bigint | Sí | FK → lineas_producto |  | Nivel superior |
| `departamento_id` | bigint | Sí | FK → departamentos |  | Departamento al que se imputan las compras (DA-30) |
| `activo` | boolean | No |  |  | Baja lógica |

**Restricciones de tabla:**
- Nivel 1: sin línea padre y con prefijo_sku. Nivel 2 o 3: con línea padre y sin prefijo_sku.

#### `productos`

Catálogo centralizado de productos.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-001, RF-001.1, RF-001.2, RF-007, RN-M01, RN-M03
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `sku` | varchar(20) | No | UQ |  | Código único; lo asigna el sistema (RN-M01) |
| `descripcion` | varchar(200) | No |  |  | Descripción del producto |
| `unidad_medida` | varchar(20) | No |  |  | Unidad de medida (por defecto, pieza) |
| `precio` | numeric(14,2) | No |  | >= 0 | Precio de lista sin IVA (DA-25) |
| `tasa_iva` | numeric(5,2) | No |  | 0 a 100 | Tasa de IVA en porcentaje (por defecto, 16) |
| `linea_producto_id` | bigint | No | FK → lineas_producto |  | Línea, familia o subfamilia asignada |
| `proveedor_principal_id` | bigint | Sí | FK → proveedores |  | Proveedor principal (RN-M03) |
| `umbral_minimo` | int | Sí |  | >= 0 | Punto de reorden (RF-001.2) |
| `cantidad_reorden` | int | Sí |  | > 0 | Cantidad sugerida de reposición |
| `stock_seguridad` | int | Sí |  | >= 0 | Stock de seguridad |
| `codigo_anterior` | varchar(30) | Sí |  |  | Código del sistema anterior (migración) |
| `activo` | boolean | No |  |  | Baja lógica (RF-001.1) |

#### `proveedores`

Catálogo de proveedores.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-002, RN-M08
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `nombre` | varchar(150) | No |  |  | Razón social o nombre |
| `identificador_fiscal` | varchar(20) | Sí | UQ |  | Identificador fiscal opcional (RN-M08) |
| `contacto` | varchar(100) | Sí |  |  | Persona de contacto |
| `telefono` | varchar(30) | Sí |  |  | Teléfono |
| `correo` | varchar(150) | Sí |  |  | Correo para enviar órdenes de compra |
| `direccion` | varchar(300) | Sí |  |  | Dirección |
| `dias_credito` | int | No |  | >= 0 | Condiciones de pago, en días (RN-C08) |
| `activo` | boolean | No |  |  | Baja lógica |

#### `historial_precios_proveedor`

Histórico de precios por proveedor y producto.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-002
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `proveedor_id` | bigint | No | FK → proveedores |  | Proveedor |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `precio` | numeric(14,2) | No |  | >= 0 | Precio registrado |
| `fecha` | timestamptz | No |  |  | Fecha y hora del registro |
| `orden_compra_id` | bigint | Sí | FK → ordenes_compra |  | Orden que originó el precio |
| `recepcion_id` | bigint | Sí | FK → recepciones |  | Recepción que originó el precio |

**Restricciones de tabla:**
- Exactamente uno de orden_compra_id y recepcion_id es no nulo.

#### `clientes`

Catálogo de clientes.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-003, RN-M05, RN-M08
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `nombre` | varchar(150) | No |  |  | Nombre o razón social |
| `identificador_fiscal` | varchar(20) | Sí | UQ |  | Identificador fiscal opcional (RN-M08) |
| `contacto` | varchar(100) | Sí |  |  | Persona de contacto |
| `telefono` | varchar(30) | Sí |  |  | Teléfono |
| `correo` | varchar(150) | Sí |  |  | Correo |
| `direccion` | varchar(300) | Sí |  |  | Dirección de entrega y facturación |
| `limite_credito` | numeric(14,2) | No |  | >= 0 | Límite de crédito (RN-M05) |
| `plazo_credito_dias` | int | No |  | >= 0 | Plazo de crédito en días (por defecto, 30) |
| `zona_entrega_id` | bigint | Sí | FK → zonas_entrega |  | Zona de entrega |
| `ejecutivo_ventas_id` | bigint | Sí | FK → empleados |  | Ejecutivo de ventas asignado |
| `activo` | boolean | No |  |  | Baja lógica |

#### `departamentos`

Catálogo de departamentos.

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-004, RF-033, RF-038
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `codigo` | varchar(20) | No | UQ |  | Código del departamento |
| `nombre` | varchar(100) | No |  |  | Nombre |
| `activo` | boolean | No |  |  | Baja lógica |

#### `empleados`

Datos personales de los empleados.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-004
- **Registro inmutable:** no
- **Uso en el prototipo:** La tabla tiene datos iniciales y otras entidades la referencian (vendedor, usuario, nómina). **Pendiente (fuera del alcance actual del prototipo):** la gestión de empleados (RF-004, CU-04).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero_empleado` | varchar(20) | No | UQ |  | Número de empleado |
| `nombre` | varchar(100) | No |  |  | Nombre |
| `apellidos` | varchar(100) | No |  |  | Apellidos |
| `fecha_nacimiento` | date | Sí |  |  | Fecha de nacimiento |
| `telefono` | varchar(30) | Sí |  |  | Teléfono |
| `correo` | varchar(150) | Sí |  |  | Correo |
| `direccion` | varchar(300) | Sí |  |  | Dirección |
| `fecha_ingreso` | date | No |  |  | Fecha de ingreso (base de la antigüedad) |
| `activo` | boolean | No |  |  | Baja lógica |

#### `historial_empleado`

Puesto, departamento, contrato y salario con su vigencia.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-004, RN-M06, RN-M09
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** no se registran puestos ni salarios; la tabla existe sin datos (RF-004, RN-M09).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `empleado_id` | bigint | No | FK → empleados |  | Empleado |
| `puesto` | varchar(100) | No |  |  | Puesto |
| `departamento_id` | bigint | No | FK → departamentos |  | Departamento |
| `tipo_contrato` | varchar(30) | No |  |  | Tipo de contrato |
| `salario_mensual` | bytea | No |  |  | Salario cifrado por la aplicación con AES-GCM (DM-11, AD-20, RN-M06) |
| `vigente_desde` | date | No |  |  | Inicio de la vigencia |
| `vigente_hasta` | date | Sí |  |  | Fin de la vigencia; nulo si es el vigente |

**Restricciones de tabla:**
- vigente_hasta es nulo o mayor que vigente_desde.
- Único por (empleado_id, vigente_desde).
- **Pendiente (fuera del alcance actual del prototipo):** un empleado tiene como máximo un registro vigente (vigente_hasta nulo) y las vigencias no se traslapan (DM-16).

#### `almacenes`

Catálogo de almacenes.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-005, RN-M07
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `codigo` | varchar(20) | No | UQ |  | Código del almacén |
| `nombre` | varchar(100) | No |  |  | Nombre |
| `ubicacion` | varchar(200) | Sí |  |  | Ubicación |
| `capacidad` | int | Sí |  | > 0 | Capacidad |
| `activo` | boolean | No |  |  | Baja lógica |

#### `rutas_entrega`

Rutas de entrega.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-006
- **Registro inmutable:** no
- **Uso en el prototipo:** La tabla tiene datos iniciales. **Pendiente (fuera del alcance actual del prototipo):** la gestión de rutas de entrega (RF-006).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `codigo` | varchar(20) | No | UQ |  | Código de la ruta |
| `nombre` | varchar(100) | No |  |  | Nombre |
| `transportista` | varchar(100) | Sí |  |  | Transportista asignado (simulado) |
| `activo` | boolean | No |  |  | Baja lógica |

#### `zonas_entrega`

Zonas de entrega atendidas por una ruta.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-006
- **Registro inmutable:** no
- **Uso en el prototipo:** La tabla tiene datos iniciales. **Pendiente (fuera del alcance actual del prototipo):** la gestión de zonas de entrega (RF-006).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `codigo` | varchar(20) | No | UQ |  | Código de la zona |
| `nombre` | varchar(100) | No |  |  | Nombre |
| `ruta_entrega_id` | bigint | Sí | FK → rutas_entrega |  | Ruta que atiende la zona |
| `activo` | boolean | No |  |  | Baja lógica |

### 6.2 Compras

#### `requisiciones`

Requisiciones de compra.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-008, RF-008.1, RN-C02
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `fecha` | timestamptz | No |  |  | Fecha de creación |
| `estado` | varchar(12) | No |  | PENDIENTE, APROBADA, RECHAZADA, CONVERTIDA | Estado (DA-16) |
| `motivo_rechazo` | varchar(300) | Sí |  |  | Motivo si se rechaza |
| `creada_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario que la crea; el sistema en las automáticas |

**Restricciones de tabla:**
- motivo_rechazo es obligatorio cuando estado es RECHAZADA.

#### `detalles_requisicion`

Líneas de una requisición.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-008
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `requisicion_id` | bigint | No | FK → requisiciones |  | Requisición |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `cantidad` | int | No |  | > 0 | Cantidad solicitada |

**Restricciones de tabla:**
- Único por (requisicion_id, producto_id).

#### `ordenes_compra`

Órdenes de compra.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-009, RF-009.1, RN-C03, RN-C04, RN-C05
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo (RN-C03) |
| `proveedor_id` | bigint | No | FK → proveedores |  | Proveedor |
| `requisicion_id` | bigint | Sí | FK → requisiciones |  | Requisición de origen; nulo en órdenes manuales |
| `departamento_id` | bigint | No | FK → departamentos |  | Departamento al que se imputa (DA-30) |
| `fecha` | timestamptz | No |  |  | Fecha de creación |
| `estado` | varchar(24) | No |  | BORRADOR, EMITIDA, ENVIADA, PARCIAL, PARCIALMENTE_RECIBIDA, RECIBIDA, CANCELADA | Estado (DA-17). El backend usa BORRADOR, EMITIDA, PARCIALMENTE_RECIBIDA, RECIBIDA y CANCELADA; ENVIADA y PARCIAL están definidos en el esquema, sin uso |
| `total` | numeric(14,2) | No |  | >= 0 | Total con IVA; instantánea (DN-02) |
| `creada_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario que la crea |

#### `detalles_oc`

Líneas de la orden de compra.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-009, RN-C04
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `orden_compra_id` | bigint | No | FK → ordenes_compra |  | Orden de compra |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `cantidad` | int | No |  | > 0 | Cantidad pedida |
| `precio_unitario` | numeric(14,2) | No |  | >= 0 | Precio unitario sin IVA (DN-06) |
| `tasa_iva` | numeric(5,2) | No |  | 0 a 100 | Tasa de IVA aplicada (DN-06) |

**Restricciones de tabla:**
- Único por (orden_compra_id, producto_id).

#### `recepciones`

Recepciones de bienes contra una orden de compra.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-010, RN-C06, RN-C07
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `orden_compra_id` | bigint | No | FK → ordenes_compra |  | Orden contra la que se recibe |
| `almacen_id` | bigint | No | FK → almacenes |  | Almacén que recibe |
| `fecha` | timestamptz | No |  |  | Fecha de recepción |
| `estado` | varchar(24) | No |  | EN_REVISION, CONFIRMADA, RECIBIDA, RECHAZADA | EN_REVISION si hay diferencia de precio y espera autorización (RN-C07); CONFIRMADA al aplicarse. RECIBIDA y RECHAZADA están definidos en el esquema, sin uso |
| `registrada_por_usuario_id` | bigint | No | FK → usuarios |  | Almacenista que la registra |

#### `detalles_recepcion`

Líneas recibidas, con su estado de calidad.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-010, RN-C06
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `recepcion_id` | bigint | No | FK → recepciones |  | Recepción |
| `detalle_oc_id` | bigint | No | FK → detalles_oc |  | Línea de la orden que se recibe |
| `cantidad` | int | No |  | > 0 | Cantidad recibida en ese estado de calidad |
| `precio_unitario_recibido` | numeric(14,2) | No |  | >= 0 | Precio con el que llegó la mercancía |
| `estado_calidad` | varchar(14) | No |  | ACEPTADA, RECHAZADA, EN_INSPECCION | Estado de calidad (sección 1.3 del SRS) |
| `motivo_rechazo` | varchar(300) | Sí |  |  | Motivo si se rechaza |

**Restricciones de tabla:**
- Único por (recepcion_id, detalle_oc_id, estado_calidad): una línea con unidades en distintos estados se registra en varias filas.
- motivo_rechazo es obligatorio cuando estado_calidad es RECHAZADA (CA-010-4).

#### `devoluciones_proveedor`

Devoluciones de mercancía al proveedor.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-011
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `detalle_recepcion_id` | bigint | No | FK → detalles_recepcion |  | Línea recibida que se devuelve |
| `cantidad` | int | No |  | > 0 | Cantidad devuelta |
| `motivo` | varchar(300) | No |  |  | Motivo |
| `fecha` | timestamptz | No |  |  | Fecha |
| `registrada_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario que la registra |

**Restricciones de tabla:**
- La suma devuelta por detalle_recepcion_id no excede su cantidad (regla de aplicación).

#### `cuentas_por_pagar`

Cuentas por pagar generadas por cada recepción aceptada.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-013, RN-C08
- **Registro inmutable:** sí, salvo la columna `estado`

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `recepcion_id` | bigint | No | FK → recepciones, UQ |  | Recepción de origen |
| `monto` | numeric(14,2) | No |  | > 0 | Monto total con IVA |
| `fecha_emision` | date | No |  |  | Fecha de emisión |
| `fecha_vencimiento` | date | No |  | >= fecha_emision | Vencimiento según los días de crédito del proveedor |
| `estado` | varchar(10) | No |  | PENDIENTE, PARCIAL, PAGADA | Estado de pago; se crea en PENDIENTE |

**Restricciones de tabla:**
- Única por recepcion_id: una cuenta por recepción.
- El proveedor y el saldo se derivan (tabla 8.3); el estado se almacena.
- **Pendiente (fuera del alcance actual del prototipo):** el cambio de estado a PARCIAL y PAGADA, porque el registro de pagos a proveedor (RF-013.1) no está implementado.

#### `pagos_proveedor`

Pagos a proveedores (prioridad Could).

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-013.1
- **Registro inmutable:** sí
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** el registro de pagos a proveedor (RF-013.1).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `cuenta_por_pagar_id` | bigint | No | FK → cuentas_por_pagar |  | Cuenta que se paga |
| `monto` | numeric(14,2) | No |  | > 0 | Monto pagado |
| `fecha` | date | No |  |  | Fecha de pago |
| `medio` | varchar(14) | No |  | EFECTIVO, TRANSFERENCIA, CHEQUE, TARJETA | Medio de pago |
| `referencia` | varchar(60) | Sí |  |  | Referencia del pago |
| `registrado_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario que lo registra |

**Restricciones de tabla:**
- **Pendiente (fuera del alcance actual del prototipo):** la suma de pagos no excede el monto de la cuenta, descontadas las devoluciones (CA-013.1-2). La tabla existe, pero el registro de pagos a proveedor no está implementado.

### 6.3 Inventario

#### `existencias`

Existencia por producto y almacén.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-014.1, RF-014.2, RN-I01, RN-I02, RN-I04, RN-F07
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `almacen_id` | bigint | No | FK → almacenes |  | Almacén |
| `cantidad_fisica` | int | No |  | >= 0 | Existencia física (RN-I02) |
| `cantidad_reservada` | int | No |  | >= 0 | Existencia reservada por pedidos confirmados |
| `costo_promedio` | numeric(14,4) | No |  | >= 0 | Costo promedio ponderado (RN-F07) |
| `version` | int | No |  |  | Control de concurrencia |

**Restricciones de tabla:**
- Única por (producto_id, almacen_id).
- cantidad_reservada <= cantidad_fisica (RN-I04).
- Se actualiza con bloqueo pesimista de fila (AD-13) y control de versión (`version`); resumen mantenido, ver DN-01.

#### `movimientos_inventario`

Movimientos de inventario inmutables (kardex).

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-014, RN-I01, RN-I03
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `almacen_id` | bigint | No | FK → almacenes |  | Almacén |
| `tipo` | varchar(8) | No |  | ENTRADA, SALIDA | Tipo |
| `motivo` | varchar(20) | No |  | COMPRA, VENTA, AJUSTE_POSITIVO, AJUSTE_NEGATIVO, DEVOLUCION_COMPRA | Motivo (sección 4.3.1 del SRS) |
| `cantidad` | int | No |  | > 0 | Cantidad |
| `costo_unitario` | numeric(14,4) | No |  | >= 0 | Costo unitario al momento (DN-04) |
| `fecha` | timestamptz | No |  |  | Fecha y hora |
| `usuario_id` | bigint | No | FK → usuarios |  | Usuario que lo origina |
| `recepcion_id` | bigint | Sí | FK → recepciones |  | Origen: recepción |
| `remision_id` | bigint | Sí | FK → remisiones |  | Origen: remisión |
| `ajuste_inventario_id` | bigint | Sí | FK → ajustes_inventario |  | Origen: ajuste |
| `devolucion_proveedor_id` | bigint | Sí | FK → devoluciones_proveedor |  | Origen: devolución a proveedor |

**Restricciones de tabla:**
- Exactamente una de las cuatro claves de origen es no nula.
- COMPRA y AJUSTE_POSITIVO son ENTRADA; VENTA, AJUSTE_NEGATIVO y DEVOLUCION_COMPRA son SALIDA.
- El motivo coincide con el origen: COMPRA con recepción, VENTA con remisión, AJUSTE_* con ajuste y DEVOLUCION_COMPRA con devolución.
- La coherencia entre tipo, motivo y origen la aplica la capa de negocio.
- El saldo acumulado del kardex lo calcula la capa de negocio al consultarlo.

#### `conteos`

Conteos cíclicos.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-016, RN-I09
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `almacen_id` | bigint | No | FK → almacenes |  | Almacén contado |
| `fecha` | date | No |  |  | Fecha programada |
| `clase_abc` | varchar(1) | Sí |  | A, B, C | Clase de productos que se cuenta |
| `estado` | varchar(10) | No |  | PROGRAMADO, CAPTURADO, CERRADO | Estado |
| `usuario_id` | bigint | No | FK → usuarios |  | Responsable |

#### `detalles_conteo`

Líneas de un conteo.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-016
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `conteo_id` | bigint | No | FK → conteos |  | Conteo |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `cantidad_sistema` | int | No |  | >= 0 | Existencia del sistema al contar (DN-07) |
| `cantidad_contada` | int | Sí |  | >= 0 | Cantidad capturada; la diferencia se deriva |

**Restricciones de tabla:**
- Único por (conteo_id, producto_id).

#### `ajustes_inventario`

Ajustes de inventario pendientes o aplicados.

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-015, RF-016, RN-I06
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `almacen_id` | bigint | No | FK → almacenes |  | Almacén |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `tipo` | varchar(8) | No |  | POSITIVO, NEGATIVO | Sentido del ajuste |
| `cantidad` | int | No |  | > 0 | Cantidad |
| `motivo` | varchar(300) | No |  |  | Motivo obligatorio (CA-015-1) |
| `estado` | varchar(10) | No |  | PENDIENTE, APLICADO, RECHAZADO | Pendiente hasta su autorización (CA-015-3) |
| `detalle_conteo_id` | bigint | Sí | FK → detalles_conteo |  | Línea de conteo que lo origina |
| `fecha` | timestamptz | No |  |  | Fecha de captura |
| `solicitado_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario que lo captura |
| `autorizado_por_usuario_id` | bigint | Sí | FK → usuarios |  | Usuario que lo autoriza; la aplicación impide que sea quien lo capturó (RN-S11) |

#### `alertas`

Alertas de stock bajo y de stock obsoleto.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-017, RN-I07, RN-I08
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `tipo` | varchar(10) | No |  | STOCK_BAJO, OBSOLETO | Tipo de alerta |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `estado` | varchar(8) | No |  | ACTIVA, RESUELTA | Estado |
| `fecha_generacion` | timestamptz | No |  |  | Fecha de generación |
| `fecha_resolucion` | timestamptz | Sí |  |  | Fecha de resolución |

**Restricciones de tabla:**
- Única por (producto_id, tipo) mientras estado = ACTIVA (índice único parcial, RN-I07).

### 6.4 Ventas

#### `cotizaciones`

Cotizaciones.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-020
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `cliente_id` | bigint | No | FK → clientes |  | Cliente |
| `vendedor_id` | bigint | No | FK → empleados |  | Ejecutivo de ventas |
| `fecha` | date | No |  |  | Fecha |
| `fecha_vigencia` | date | No |  | >= fecha | Vigencia (por defecto, 15 días) |
| `estado` | varchar(10) | No |  | BORRADOR, VIGENTE, ACEPTADA, VENCIDA, CANCELADA | Estado |
| `total` | numeric(14,2) | No |  | >= 0 | Total con IVA; instantánea (DN-02) |

#### `detalles_cotizacion`

Líneas de la cotización.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-020
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `cotizacion_id` | bigint | No | FK → cotizaciones |  | Cotización |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `cantidad` | int | No |  | > 0 | Cantidad |
| `precio_unitario` | numeric(14,2) | No |  | >= 0 | Precio unitario sin IVA (DN-06) |
| `descuento_pct` | numeric(5,2) | No |  | 0 a 100 | Porcentaje de descuento |
| `tasa_iva` | numeric(5,2) | No |  | 0 a 100 | Tasa de IVA (DN-06) |

**Restricciones de tabla:**
- Único por (cotizacion_id, producto_id).

#### `ordenes_venta`

Órdenes de venta.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-021, RF-021.1, RN-V01, RN-V03
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `cliente_id` | bigint | No | FK → clientes |  | Cliente |
| `vendedor_id` | bigint | Sí | FK → empleados |  | Vendedor; puede ser nulo en pedidos del portal |
| `cotizacion_id` | bigint | Sí | FK → cotizaciones |  | Cotización de origen |
| `almacen_id` | bigint | Sí | FK → almacenes |  | Almacén de despacho, asignado al confirmar |
| `canal` | varchar(8) | No |  | INTERNO, PORTAL | Canal de captura |
| `fecha` | timestamptz | No |  |  | Fecha |
| `estado` | varchar(10) | No |  | BORRADOR, CONFIRMADA, REMITIDA, FACTURADA, CANCELADA | Estado |
| `total` | numeric(14,2) | No |  | >= 0 | Total con IVA; instantánea (DN-02) |
| `creada_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario que la crea |

**Restricciones de tabla:**
- almacen_id es obligatorio cuando estado no es BORRADOR.

#### `detalles_ov`

Líneas de la orden de venta.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-021, RF-024, RN-V01, RN-V04
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `orden_venta_id` | bigint | No | FK → ordenes_venta |  | Orden de venta |
| `producto_id` | bigint | No | FK → productos |  | Producto |
| `cantidad` | int | No |  | > 0 | Cantidad |
| `precio_unitario` | numeric(14,2) | No |  | >= 0 | Precio fijado al confirmar, sin IVA (RN-V01) |
| `descuento_pct` | numeric(5,2) | No |  | 0 a 100 | Porcentaje de descuento |
| `tasa_iva` | numeric(5,2) | No |  | 0 a 100 | Tasa de IVA (DN-06) |

**Restricciones de tabla:**
- Único por (orden_venta_id, producto_id).

#### `remisiones`

Remisiones de salida de mercancía.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-023, RN-V08
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `orden_venta_id` | bigint | No | FK → ordenes_venta |  | Orden de venta |
| `almacen_id` | bigint | No | FK → almacenes |  | Almacén de salida |
| `fecha` | timestamptz | No |  |  | Fecha de emisión |
| `emitida_por_usuario_id` | bigint | No | FK → usuarios |  | Almacenista que la emite |

#### `detalles_remision`

Líneas de la remisión.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-023, RN-F07
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `remision_id` | bigint | No | FK → remisiones |  | Remisión |
| `detalle_ov_id` | bigint | No | FK → detalles_ov |  | Línea de la orden que se surte |
| `cantidad` | int | No |  | > 0 | Cantidad entregada |
| `costo_unitario` | numeric(14,4) | No |  | >= 0 | Costo promedio al salir (DN-04) |

**Restricciones de tabla:**
- Único por (remision_id, detalle_ov_id).

#### `facturas`

Facturas internas, sin validez fiscal.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-023, RN-V08, RN-V09, RN-V10, RN-V11
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo |
| `remision_id` | bigint | No | FK → remisiones, UQ |  | Remisión que se factura |
| `fecha` | date | No |  |  | Fecha de emisión |
| `fecha_vencimiento` | date | No |  | >= fecha | Emisión más plazo de crédito (RN-V11) |
| `monto_base` | numeric(14,2) | No |  | >= 0 | Base sin IVA; instantánea (DN-03) |
| `impuestos` | numeric(14,2) | No |  | >= 0 | IVA; instantánea (DN-03) |

**Restricciones de tabla:**
- Única por remision_id: una factura por remisión (RN-V08).
- La orden de venta y el cliente se derivan de la remisión; el saldo y el estado, de los pagos (tabla 8.3).

#### `pagos`

Pagos de clientes.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-025.1, RN-V10
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `factura_id` | bigint | No | FK → facturas |  | Factura que se paga |
| `monto` | numeric(14,2) | No |  | > 0 | Monto pagado |
| `fecha` | date | No |  |  | Fecha de pago |
| `medio` | varchar(14) | No |  | EFECTIVO, TRANSFERENCIA, CHEQUE, TARJETA | Medio de pago |
| `referencia` | varchar(60) | Sí |  |  | Referencia del pago |
| `registrado_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario que lo registra |

**Restricciones de tabla:**
- La suma de pagos de una factura no excede su total (CA-025.1-2).

#### `envios`

Envíos de pedidos.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-026, RN-V14
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** el seguimiento de envíos con el transportista simulado (RF-026).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `orden_venta_id` | bigint | No | FK → ordenes_venta |  | Orden de venta |
| `ruta_entrega_id` | bigint | Sí | FK → rutas_entrega |  | Ruta asignada |
| `estado` | varchar(10) | No |  | PENDIENTE, EN_RUTA, ENTREGADO, INCIDENCIA | Estado actual |
| `referencia_transportista` | varchar(60) | Sí |  |  | Referencia devuelta por el adaptador |
| `fecha_creacion` | timestamptz | No |  |  | Fecha de alta |

#### `historial_estados_envio`

Fechas de cada cambio de estado de un envío.

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-026, CA-026-2
- **Registro inmutable:** sí
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** el seguimiento de envíos (RF-026, CA-026-2).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `envio_id` | bigint | No | FK → envios |  | Envío |
| `estado` | varchar(10) | No |  | PENDIENTE, EN_RUTA, ENTREGADO, INCIDENCIA | Estado alcanzado |
| `fecha` | timestamptz | No |  |  | Fecha y hora del cambio |

#### `comisiones_vendedor`

Porcentaje de comisión de cada vendedor (prioridad Could).

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-024.1, RN-V12
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** el cálculo de comisiones (RF-024.1).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `empleado_id` | bigint | No | FK → empleados |  | Vendedor |
| `porcentaje` | numeric(5,2) | No |  | 0 a 100 | Porcentaje sobre la venta neta cobrada |
| `vigente_desde` | date | No |  |  | Inicio de la vigencia |
| `vigente_hasta` | date | Sí |  |  | Fin de la vigencia |

**Restricciones de tabla:**
- Único por (empleado_id, vigente_desde).

### 6.5 Contabilidad

#### `cuentas_contables`

Plan de cuentas jerárquico.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-028
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `codigo` | varchar(20) | No | UQ |  | Código de la cuenta |
| `nombre` | varchar(150) | No |  |  | Nombre |
| `tipo` | varchar(10) | No |  | ACTIVO, PASIVO, CAPITAL, INGRESOS, COSTOS, GASTOS | Tipo |
| `naturaleza` | varchar(9) | No |  | DEUDORA, ACREEDORA | Naturaleza |
| `nivel` | int | No |  | >= 1 | Nivel en la jerarquía |
| `cuenta_padre_id` | bigint | Sí | FK → cuentas_contables |  | Cuenta superior |
| `acepta_movimientos` | boolean | No |  |  | Verdadero solo en cuentas de detalle (CA-028-2) |
| `activa` | boolean | No |  |  | Baja lógica |

#### `periodos_contables`

Periodos contables mensuales.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-029.2, RN-F06
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `anio` | int | No |  |  | Año |
| `mes` | int | No |  | 1 a 12 | Mes |
| `estado` | varchar(8) | No |  | ABIERTO, CERRADO | Estado |
| `cerrado_por_usuario_id` | bigint | Sí | FK → usuarios |  | Usuario que cerró el periodo |
| `fecha_cierre` | timestamptz | Sí |  |  | Fecha del cierre |

**Restricciones de tabla:**
- Único por (anio, mes).

#### `asientos_contables`

Encabezado de los asientos contables.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-029, RF-029.1, RF-034, RN-F01 a RN-F05
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `numero` | varchar(20) | No | UQ |  | Número consecutivo (RN-F05) |
| `fecha` | date | No |  |  | Fecha contable |
| `periodo_contable_id` | bigint | No | FK → periodos_contables |  | Periodo al que pertenece |
| `descripcion` | varchar(300) | No |  |  | Descripción obligatoria |
| `origen_tipo` | varchar(24) | No |  | RECEPCION, DEVOLUCION_PROVEEDOR, PAGO_PROVEEDOR, REMISION, FACTURA, PAGO_CLIENTE, AJUSTE_INVENTARIO, NOMINA_APROBADA, NOMINA_PAGADA, MANUAL | Tipo del documento origen (RN-F04) |
| `origen_id` | bigint | Sí |  |  | Identificador del documento origen (DN-08) |
| `origen_numero` | varchar(30) | Sí |  |  | Número del documento origen |
| `contraasiento_de_id` | bigint | Sí | FK → asientos_contables, UQ |  | Asiento que corrige (RN-F03) |
| `usuario_id` | bigint | No | FK → usuarios |  | Usuario que lo origina |

**Restricciones de tabla:**
- origen_id es nulo si y solo si origen_tipo es MANUAL.
- contraasiento_de_id es único: un asiento se corrige una sola vez.
- Se rechaza el asiento si su periodo está CERRADO (RN-F06); lo valida la capa de negocio. **Pendiente (fuera del alcance actual del prototipo):** el disparador de respaldo en la base (DM-18).

#### `partidas_asiento`

Partidas (cargos y abonos) de un asiento.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-029, RN-F01
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `asiento_id` | bigint | No | FK → asientos_contables |  | Asiento |
| `linea` | int | No |  | >= 1 | Número de línea |
| `cuenta_contable_id` | bigint | No | FK → cuentas_contables |  | Cuenta de detalle |
| `debe` | numeric(14,2) | No |  | >= 0 | Cargo |
| `haber` | numeric(14,2) | No |  | >= 0 | Abono |

**Restricciones de tabla:**
- Único por (asiento_id, linea).
- Exactamente una de debe y haber es mayor que cero.
- Por asiento, la suma de debe es igual a la suma de haber (RN-F01); lo valida la capa de negocio antes de guardar. **Pendiente (fuera del alcance actual del prototipo):** la restricción diferida al confirmar (DM-09).
- La cuenta debe estar activa y aceptar movimientos (regla de aplicación).

#### `presupuestos`

Presupuesto por departamento, cuenta y mes.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-033, RN-F10, DA-30
- **Registro inmutable:** no
- **Uso en el prototipo:** Existe una consulta del presupuesto del mes por departamento, sin uso en los flujos. **Pendiente (fuera del alcance actual del prototipo):** la captura del presupuesto y el control presupuestario (RF-033).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `departamento_id` | bigint | No | FK → departamentos |  | Departamento |
| `cuenta_contable_id` | bigint | No | FK → cuentas_contables |  | Cuenta presupuestada |
| `anio` | int | No |  |  | Año |
| `mes` | int | No |  | 1 a 12 | Mes |
| `monto` | numeric(14,2) | No |  | >= 0 | Monto presupuestado |

**Restricciones de tabla:**
- Único por (departamento_id, cuenta_contable_id, anio, mes).

### 6.6 Nómina y RR. HH. (submódulo)

#### `periodos_nomina`

Periodos de nómina.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-036, RN-H05, RN-H09
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** el cálculo, la aprobación y el pago de la nómina (RF-036).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `fecha_inicio` | date | No |  |  | Inicio del periodo |
| `fecha_fin` | date | No |  | >= fecha_inicio | Fin del periodo |
| `estado` | varchar(10) | No |  | BORRADOR, APROBADA, PAGADA | Estado |
| `calculado_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario de RR. HH. que calculó |
| `fecha_aprobacion` | timestamptz | Sí |  |  | Fecha de aprobación |
| `fecha_pago` | timestamptz | Sí |  |  | Fecha de pago |

**Restricciones de tabla:**
- Único por (fecha_inicio, fecha_fin).
- **Pendiente (fuera del alcance actual del prototipo):** la aprobación la registra la tabla autorizaciones, con aprobador distinto de quien calculó (RN-S11). Las tablas de nómina existen, pero el cálculo, la aprobación y el pago de la nómina no están implementados.

#### `recibos_nomina`

Recibo de nómina por empleado y periodo.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-036, RF-038, RN-H01 a RN-H04, RN-H08
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** el cálculo de la nómina (RF-036).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `periodo_nomina_id` | bigint | No | FK → periodos_nomina |  | Periodo |
| `empleado_id` | bigint | No | FK → empleados |  | Empleado |
| `departamento_id` | bigint | No | FK → departamentos |  | Departamento vigente en el periodo (DN-05) |
| `dias_periodo` | int | No |  | > 0 | Días del periodo (15 en el quincenal) |
| `faltas` | int | No |  | >= 0 | Faltas injustificadas |
| `salario_diario` | numeric(14,2) | No |  | >= 0 | Salario mensual entre 30 (DN-05, RN-H01) |
| `percepciones_brutas` | numeric(14,2) | No |  | >= 0 | Días del periodo por salario diario |
| `descuento_faltas` | numeric(14,2) | No |  | >= 0 | Faltas por salario diario (RN-H02) |
| `retencion` | numeric(14,2) | No |  | >= 0 | Retención configurable (RN-H03) |

**Restricciones de tabla:**
- Único por (periodo_nomina_id, empleado_id).
- faltas <= dias_periodo.
- El neto se deriva: percepciones_brutas − descuento_faltas − retencion (RN-H04).

#### `asistencias`

Registro de asistencias y faltas.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-037
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** el registro de asistencia (RF-037).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `empleado_id` | bigint | No | FK → empleados |  | Empleado |
| `fecha` | date | No |  |  | Fecha |
| `tipo` | varchar(20) | No |  | ASISTENCIA, FALTA_JUSTIFICADA, FALTA_INJUSTIFICADA | Tipo de registro |
| `registrada_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario de RR. HH. |

**Restricciones de tabla:**
- Único por (empleado_id, fecha).

#### `vacaciones`

Solicitudes y periodos de vacaciones.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-037, RN-H07
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** la gestión de vacaciones (RF-037).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `empleado_id` | bigint | No | FK → empleados |  | Empleado |
| `fecha_inicio` | date | No |  |  | Inicio |
| `fecha_fin` | date | No |  | >= fecha_inicio | Fin |
| `dias` | int | No |  | > 0 | Días solicitados |
| `estado` | varchar(10) | No |  | SOLICITADA, APROBADA, RECHAZADA | Estado |
| `motivo` | varchar(300) | Sí |  |  | Motivo o comentario |
| `registrada_por_usuario_id` | bigint | No | FK → usuarios |  | Usuario de RR. HH. |

**Restricciones de tabla:**
- El saldo (días ganados menos tomados) se deriva; no se aprueba una solicitud mayor al saldo (CA-037-1).

#### `dias_vacaciones_antiguedad`

Tabla configurable de días de vacaciones por antigüedad.

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-037, RN-H07
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** la tabla configurable de vacaciones (RF-037, RN-H07).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `anios_antiguedad` | int | No | UQ | >= 1 | Años de antigüedad |
| `dias` | int | No |  | > 0 | Días de vacaciones que corresponden |

### 6.7 Seguridad

#### `usuarios`

Usuarios internos, de portal y del sistema.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-046, RF-046.1, RN-S01, RN-S03, RN-S09, RN-S10
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `username` | varchar(60) | No | UQ |  | Nombre de usuario |
| `correo` | varchar(150) | No | UQ |  | Correo (recuperación de contraseña) |
| `password_hash` | varchar(100) | No |  |  | Hash BCrypt (RN-S01) |
| `tipo` | varchar(8) | No |  | INTERNO, CLIENTE, SISTEMA | Tipo de usuario |
| `empleado_id` | bigint | Sí | FK → empleados, UQ |  | Empleado vinculado (usuarios internos) |
| `cliente_id` | bigint | Sí | FK → clientes |  | Cliente vinculado (usuarios del portal) |
| `activo` | boolean | No |  |  | Baja lógica (RN-S09) |
| `intentos_fallidos` | int | No |  | >= 0 | Intentos consecutivos fallidos (RN-S03) |
| `bloqueado_hasta` | timestamptz | Sí |  |  | Fin del bloqueo temporal |
| `ultimo_acceso` | timestamptz | Sí |  |  | Último inicio de sesión exitoso |

**Restricciones de tabla:**
- INTERNO exige empleado_id y no cliente_id; CLIENTE exige cliente_id y no empleado_id; SISTEMA no tiene ninguno (RN-S10).
- empleado_id es único cuando no es nulo.

#### `roles`

Roles de usuario.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-044
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `codigo` | varchar(20) | No | UQ | ADMIN, DIRECCION, COMPRAS, LOGISTICA, ALMACEN, VENTAS, CONTABILIDAD, FINANZAS, RRHH, AUDITOR, CLIENTE | Código del rol. LOGISTICA y CONTABILIDAD se suman a los roles de la matriz 4.8.1 del SRS |
| `nombre` | varchar(60) | No |  |  | Nombre del rol |
| `descripcion` | varchar(200) | Sí |  |  | Descripción |

#### `permisos`

Permisos por área y acción.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-044
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `area` | varchar(40) | No |  |  | Área de la matriz 4.8.1 del SRS |
| `accion` | varchar(10) | No |  | CONSULTAR, EDITAR, AUTORIZAR | Acción |
| `descripcion` | varchar(200) | Sí |  |  | Descripción |

**Restricciones de tabla:**
- Único por (area, accion).

#### `usuarios_roles`

Asignación de roles a usuarios.

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-044, RF-046
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `usuario_id` | bigint | No | PK, FK → usuarios |  | Usuario |
| `rol_id` | bigint | No | PK, FK → roles |  | Rol |

**Restricciones de tabla:**
- Clave primaria compuesta (usuario_id, rol_id).

#### `roles_permisos`

Permisos concedidos a cada rol.

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-044
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `rol_id` | bigint | No | PK, FK → roles |  | Rol |
| `permiso_id` | bigint | No | PK, FK → permisos |  | Permiso |

**Restricciones de tabla:**
- Clave primaria compuesta (rol_id, permiso_id).

#### `tokens_renovacion`

Tokens de renovación de sesión.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RF-046.1, RN-S02
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `usuario_id` | bigint | No | FK → usuarios |  | Usuario |
| `token_hash` | varchar(100) | No | UQ |  | Hash del token; nunca el token (RN-S08) |
| `emitido_en` | timestamptz | No |  |  | Fecha de emisión |
| `vence_en` | timestamptz | No |  | > emitido_en | Vencimiento (7 días) |
| `revocado_en` | timestamptz | Sí |  |  | Fecha de revocación |
| `reemplazado_por_id` | bigint | Sí | FK → tokens_renovacion |  | Token que lo sustituyó en la rotación. **Pendiente (fuera del alcance actual del prototipo):** la entidad no mapea esta columna; al rotar, el token anterior se revoca sin enlazarlo con el nuevo |

#### `tokens_recuperacion`

Enlaces temporales de recuperación de contraseña.

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-046.2, AD-25
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** la recuperación de contraseña por correo (RF-046.2).

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `usuario_id` | bigint | No | FK → usuarios |  | Usuario |
| `token_hash` | varchar(100) | No | UQ |  | Hash del token |
| `emitido_en` | timestamptz | No |  |  | Fecha de emisión |
| `vence_en` | timestamptz | No |  | > emitido_en | Vencimiento (1 hora) |
| `usado_en` | timestamptz | Sí |  |  | Fecha de uso |

#### `autorizaciones`

Registro de solicitudes y autorizaciones de operaciones.

- **Origen:** Entidad agregada por este modelo (sección 11.1)
- **Requisitos y reglas:** RF-044.1, RN-S11, SRS 4.8.3
- **Registro inmutable:** no
- **Uso en el prototipo:** **Pendiente (fuera del alcance actual del prototipo):** el registro de autorizaciones en esta tabla (DM-14). Las autorizaciones implementadas se guardan en el propio documento o en la bitácora.

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `accion` | varchar(32) | No |  | APROBAR_REQUISICION, DIFERENCIA_PRECIO_RECEPCION, AJUSTE_INVENTARIO, AJUSTE_CONTEO, DESCUENTO_EXCEDIDO, EXCESO_CREDITO, CAMBIO_LIMITE_CREDITO, PRESUPUESTO_EXCEDIDO, REAPERTURA_PERIODO, APROBAR_NOMINA, CAMBIO_SALARIO | Acción de la tabla 4.8.3 |
| `entidad_tipo` | varchar(40) | No |  |  | Tipo de entidad afectada (DN-08) |
| `entidad_id` | bigint | No |  |  | Identificador de la entidad afectada (DN-08) |
| `solicitado_por_usuario_id` | bigint | No | FK → usuarios |  | Quien captura la operación |
| `autorizado_por_usuario_id` | bigint | Sí | FK → usuarios |  | Quien autoriza |
| `estado` | varchar(10) | No |  | PENDIENTE, AUTORIZADA, RECHAZADA | Estado |
| `motivo` | varchar(300) | Sí |  |  | Motivo |
| `fecha_solicitud` | timestamptz | No |  |  | Fecha de la solicitud |
| `fecha_resolucion` | timestamptz | Sí |  |  | Fecha de la resolución |

**Restricciones de tabla:**
- autorizado_por_usuario_id es distinto de solicitado_por_usuario_id (RN-S11).

#### `auditoria`

Bitácora de auditoría de solo escritura.

- **Origen:** Esquema conceptual del enunciado (SRS 7.1)
- **Requisitos y reglas:** RF-045, RN-S06 a RN-S08
- **Registro inmutable:** sí

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `tabla_origen` | varchar(60) | No |  |  | Tabla o evento auditado (DN-08) |
| `registro_id` | bigint | Sí |  |  | Registro afectado (DN-08) |
| `usuario_id` | bigint | Sí | FK → usuarios |  | Usuario; nulo si no se identificó |
| `identificador_usuario` | varchar(60) | Sí |  |  | Nombre de usuario intentado en un inicio de sesión fallido |
| `accion` | varchar(24) | No |  | CREAR, MODIFICAR, BAJA_LOGICA, AUTORIZAR, LOGIN_EXITOSO, LOGIN_FALLIDO, CAMBIO_ROL, CIERRE_PERIODO, REAPERTURA_PERIODO | Acción |
| `fecha` | timestamptz | No |  |  | Fecha y hora |
| `valores_anteriores` | jsonb | Sí |  |  | Valores antes del cambio |
| `valores_nuevos` | jsonb | Sí |  |  | Valores después del cambio |

**Restricciones de tabla:**
- Nunca guarda contraseñas ni tokens (RN-S08).

### 6.8 Núcleo compartido

#### `notificaciones`

Notificaciones por correo, SMS y en la aplicación.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** Componente Notificaciones, RF-008, RF-017
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `canal` | varchar(5) | No |  | EMAIL, SMS, APP | Canal |
| `usuario_id` | bigint | Sí | FK → usuarios |  | Usuario destinatario |
| `rol_id` | bigint | Sí | FK → roles |  | Rol destinatario |
| `destinatario_externo` | varchar(150) | Sí |  |  | Correo o teléfono de un destinatario externo |
| `asunto` | varchar(200) | No |  |  | Asunto |
| `cuerpo` | text | No |  |  | Contenido |
| `estado` | varchar(10) | No |  | PENDIENTE, ENVIADA, FALLIDA, LEIDA | Estado |
| `fecha_creacion` | timestamptz | No |  |  | Fecha de creación |
| `fecha_envio` | timestamptz | Sí |  |  | Fecha de envío |

**Restricciones de tabla:**
- Al menos uno de usuario_id, rol_id y destinatario_externo es no nulo.

#### `parametros_configuracion`

Parámetros configurables del sistema.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** DA-25, RN-I06, RN-V05, RN-V07
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `ambito` | varchar(40) | No |  |  | Ámbito del parámetro (inventario, ventas, nómina) |
| `clave` | varchar(100) | No |  |  | Clave |
| `valor` | varchar(200) | No |  |  | Valor |
| `descripcion` | varchar(200) | Sí |  |  | Descripción |

**Restricciones de tabla:**
- Único por (ambito, clave).

#### `secuencias`

Numeración consecutiva de documentos.

- **Origen:** Entidad agregada en el SRS 7.1
- **Requisitos y reglas:** RN-C03, RN-F05, RN-V08, AD-14 del SAD
- **Registro inmutable:** no

| Columna | Tipo | Nulo | Clave | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | bigint | No | PK |  | Identificador |
| `tipo_documento` | varchar(30) | No | UQ |  | Tipo de documento numerado |
| `prefijo` | varchar(10) | Sí |  |  | Prefijo del número |
| `ultimo_numero` | bigint | No |  | >= 0 | Último número asignado; se bloquea la fila (AD-14) |

---

## 7. Integridad y reglas de negocio en la base

| Regla | Mecanismo en la base | Tabla o columna |
|---|---|---|
| RN-M01 SKU único e inmutable | Restricción única; la aplicación no lo modifica | `productos.sku` |
| RN-M03 Un proveedor principal por producto | Una sola columna de clave foránea | `productos.proveedor_principal_id` |
| RN-M08 Identificador fiscal único | Restricción única sobre valores no nulos | `clientes`, `proveedores` |
| RN-I02 Sin existencia negativa | `CHECK` | `existencias.cantidad_fisica` |
| RN-I04 Reservada no excede la física | `CHECK` | `existencias` |
| RN-I03 Movimientos inmutables | La aplicación solo inserta movimientos. **Pendiente (fuera del alcance actual del prototipo):** privilegios de solo inserción (sección 9) | `movimientos_inventario` |
| RN-I07 Una alerta activa por producto y tipo | Índice único parcial | `alertas` |
| RN-I10 Movimientos concurrentes serializados | Bloqueo pesimista de la fila de existencia y columna `version` (bloqueo optimista) | `existencias` |
| RN-C03, RN-F05 Numeración consecutiva | Tabla `secuencias` con bloqueo pesimista de fila y restricción única del número | `secuencias` y columnas `numero` |
| RN-C06 Recepción no excede lo pendiente | Regla de aplicación bajo bloqueo de la orden; la cantidad pendiente se deriva | `detalles_recepcion` |
| RN-F01 Asiento balanceado | Validación de la aplicación antes de guardar y `CHECK` de debe o haber por partida. **Pendiente (fuera del alcance actual del prototipo):** restricción diferida a nivel de transacción (DM-09) | `partidas_asiento` |
| RN-F03 Corrección con contraasiento | Clave foránea única | `asientos_contables.contraasiento_de_id` |
| RN-F04 Referencia al documento origen | Tipo e identificador del origen; `origen_tipo` es obligatorio | `asientos_contables` |
| RN-F06 Periodo cerrado no admite asientos | Regla de aplicación. **Pendiente (fuera del alcance actual del prototipo):** disparador de respaldo (DM-18) | `periodos_contables` |
| RN-V08 Una factura por remisión | Restricción única | `facturas.remision_id` |
| RN-V10 Facturas y pagos no se editan | La aplicación no ofrece edición ni borrado. **Pendiente (fuera del alcance actual del prototipo):** privilegios de solo inserción (sección 9) | `facturas`, `pagos` |
| RN-S06 Bitácora de solo escritura | La aplicación solo inserta registros. **Pendiente (fuera del alcance actual del prototipo):** privilegios de solo inserción (sección 9) | `auditoria` |
| RN-S10 Vínculo del usuario | `CHECK` según el tipo | `usuarios` |
| RN-S11 Quien captura no autoriza | `CHECK` | `autorizaciones` |
| RN-M06 Salario protegido | Columna `bytea` cifrada por la aplicación con AES-GCM (DM-11) | `historial_empleado.salario_mensual` |
| RN-M09 Historial de puesto y salario | Restricción única (empleado_id, vigente_desde). **Pendiente (fuera del alcance actual del prototipo):** vigencias sin traslape con restricción de exclusión (DM-16) | `historial_empleado` |
| RN-I06, RN-S11 Ajuste autorizado por otro usuario | Columna `autorizado_por_usuario_id`; la aplicación impide que autorice quien capturó | `ajustes_inventario` |

---

## 8. Normalización

### 8.1 Análisis

| Forma normal | Cumplimiento |
|---|---|
| 1FN | Todas las columnas son atómicas. Los grupos repetidos están en tablas hijas: líneas de documentos, `historial_estados_envio`, `historial_empleado`, `usuarios_roles`, `roles_permisos`. `auditoria.valores_anteriores` y `valores_nuevos` son `jsonb` porque guardan una instantánea opaca de una fila cualquiera, no atributos consultables del dominio |
| 2FN | Las tablas con clave sustituta cumplen por definición. Las dos tablas con clave compuesta (`usuarios_roles`, `roles_permisos`) no tienen atributos no clave |
| 3FN | No hay dependencias transitivas, salvo las excepciones de la sección 8.2. Para lograrlo, el modelo omite atributos que el SRS 7.1 listaba pero que se derivan de otros (sección 8.3) |

Decisiones tomadas para cumplir 3FN:
- El puesto, el departamento, el contrato y el salario de un empleado están en `historial_empleado`, no en `empleados`, porque dependen de la vigencia.
- La factura referencia solo a la remisión; la orden de venta y el cliente se obtienen por la relación.
- Los pagos referencian solo a la factura; el cliente se obtiene por la relación.
- La cuenta por pagar referencia solo a la recepción; el proveedor se obtiene por la relación.
- Los estados de catálogo con valores fijos se modelan como restricciones, no como tablas.

### 8.2 Desnormalizaciones controladas

| ID | Dónde | Qué se almacena | Por qué |
|---|---|---|---|
| DN-01 | `existencias` | Cantidad física, cantidad reservada y costo promedio | Resumen de los movimientos y de las órdenes confirmadas. Es necesario para el bloqueo de fila (RN-I10), la disponibilidad inmediata (RF-014.2) y el costo promedio ponderado, que depende del orden de las entradas. Se actualiza en la misma transacción que el movimiento y se concilia con una prueba |
| DN-02 | `ordenes_compra`, `ordenes_venta`, `cotizaciones` | `total` con IVA | El SRS 7.1 lo define. Se recalcula mientras el documento está en borrador y se congela al emitirlo o confirmarlo |
| DN-03 | `facturas` | `monto_base` e `impuestos` | Instantánea del documento emitido, que es inmutable (RN-V10) |
| DN-04 | `movimientos_inventario`, `detalles_remision` | `costo_unitario` | Costo vigente al momento; no puede recalcularse después (RN-F07) |
| DN-05 | `recibos_nomina` | `salario_diario`, `departamento_id` y los importes | Instantánea de un cálculo aprobado e inmutable (RN-H05); el salario o el departamento pueden cambiar después |
| DN-06 | Tablas `detalles_*` | `precio_unitario` y `tasa_iva` | Valores históricos de la operación (RN-V01), no copias de lo vigente |
| DN-07 | `detalles_conteo` | `cantidad_sistema` | Existencia al momento del conteo, necesaria para calcular la diferencia |
| DN-08 | `asientos_contables`, `autorizaciones`, `auditoria` | Tipo e identificador de la entidad referida, sin clave foránea | La referencia apunta a muchas tablas distintas. La integridad se garantiza con el dominio de `tipo` y con la aplicación |

### 8.3 Atributos derivados que no se almacenan

| Atributo | Cómo se obtiene | Requisito |
|---|---|---|
| Total de factura | `monto_base` + `impuestos` | RF-023 |
| Saldo de factura | Total menos la suma de sus `pagos` | RF-025.1 |
| Estado de factura (EMITIDA, PARCIAL, PAGADA, VENCIDA) | Según el saldo y `fecha_vencimiento` | SRS 4.4.1 |
| Cliente y orden de venta de una factura o un pago | Factura → remisión → orden de venta | RF-021 |
| Saldo de cuenta por pagar | `monto` menos pagos menos devoluciones valoradas | RF-013, RF-011 |
| Proveedor de una cuenta por pagar | Recepción → orden de compra | RF-013 |
| Cantidad pendiente de una línea de orden | `cantidad` menos las unidades de `detalles_recepcion` ACEPTADAS (DM-17) | RN-C06 |
| Diferencia de un conteo | `cantidad_contada` menos `cantidad_sistema` | RF-016 |
| Existencia disponible | `cantidad_fisica` − `cantidad_reservada` | RF-014.2 |
| Saldo acumulado del kardex | Cálculo de la capa de negocio sobre `movimientos_inventario` y `existencias` | RF-014.1 |
| Margen de un producto | (`precio` − costo promedio) ÷ `precio` | RN-M04 |
| Crédito disponible de un cliente | `limite_credito` − saldo de facturas − total de órdenes CONFIRMADAS sin facturar | RN-V06 |
| Neto de un recibo | `percepciones_brutas` − `descuento_faltas` − `retencion` | RN-H04 |
| Saldo de vacaciones | Días por antigüedad menos días APROBADOS | RN-H07 |
| Costo de personal por departamento | Suma de percepciones netas de los recibos | RN-H08 |
| Comisión de un vendedor | Porcentaje vigente × base de las facturas pagadas por completo | RN-V12 |
| Saldo de una cuenta contable | Suma de sus partidas | RF-030 |
| Rotación y clasificación ABC | Cálculos de reporte sobre movimientos y existencias | RF-018 |

En el prototipo estos valores se calculan con consultas en los servicios y repositorios. El estado de una cuenta por pagar no se deriva: se almacena en `cuentas_por_pagar.estado`. **Pendiente (fuera del alcance actual del prototipo):** exponer estas consultas mediante vistas de lectura (DM-20), que no cambian el modelo.

---

## 9. Seguridad de los datos

### 9.1 Roles de base de datos

**Pendiente (fuera del alcance actual del prototipo):** las secciones 9.1 y 9.2. En el prototipo, Flyway y el backend usan el mismo usuario de base de datos, configurado por variables de entorno.

| Rol | Uso | Permisos |
|---|---|---|
| `erp_migrador` | Lo usa Flyway al arrancar | Propietario del esquema: crea y modifica tablas, restricciones y datos iniciales |
| `erp_aplicacion` | Lo usa el backend en ejecución | Solo DML con los permisos de la tabla 9.2; sin permisos de esquema (AD-12) |

### 9.2 Privilegios del rol de aplicación

| Grupo | Privilegios | Tablas |
|---|---|---|
| Solo inserción | `SELECT` e `INSERT` | `historial_precios_proveedor`, `devoluciones_proveedor`, `cuentas_por_pagar`, `pagos_proveedor`, `movimientos_inventario`, `remisiones`, `detalles_remision`, `facturas`, `pagos`, `historial_estados_envio`, `asientos_contables`, `partidas_asiento`, `auditoria` |
| Con borrado de líneas en borrador | `SELECT`, `INSERT`, `UPDATE` y `DELETE` | `detalles_requisicion`, `detalles_oc`, `detalles_cotizacion`, `detalles_ov`, `usuarios_roles`, `roles_permisos` |
| Resto | `SELECT`, `INSERT` y `UPDATE`; sin `DELETE` | `lineas_producto`, `productos`, `proveedores`, `clientes`, `departamentos`, `empleados`, `historial_empleado`, `almacenes`, `rutas_entrega`, `zonas_entrega`, `requisiciones`, `ordenes_compra`, `recepciones`, `detalles_recepcion`, `existencias`, `conteos`, `detalles_conteo`, `ajustes_inventario`, `alertas`, `cotizaciones`, `ordenes_venta`, `envios`, `comisiones_vendedor`, `cuentas_contables`, `periodos_contables`, `presupuestos`, `periodos_nomina`, `recibos_nomina`, `asistencias`, `vacaciones`, `dias_vacaciones_antiguedad`, `usuarios`, `roles`, `permisos`, `tokens_renovacion`, `tokens_recuperacion`, `autorizaciones`, `notificaciones`, `parametros_configuracion`, `secuencias` |

### 9.3 Datos sensibles

| Dato | Protección |
|---|---|
| `historial_empleado.salario_mensual` | Cifrado por la aplicación con AES-GCM; la clave se inyecta como secreto en `SALARIO_CIFRADO_KEY` (AD-29) |
| `usuarios.password_hash` | Hash BCrypt; nunca la contraseña |
| `tokens_renovacion.token_hash`, `tokens_recuperacion.token_hash` | Solo el hash (SHA-256 en los tokens de renovación) |
| `auditoria` | No guarda contraseñas ni tokens (RN-S08) |

---

## 10. Índices recomendados

Esto es una guía para las migraciones, no un script. La columna "Estado" indica qué existe en la migración V1.

| Tipo | Índices | Estado |
|---|---|---|
| Automáticos | Clave primaria y restricciones únicas de cada tabla | Implementado |
| Claves foráneas | Un índice por cada clave foránea de las tablas con volumen: `movimientos_inventario`, `partidas_asiento`, `detalles_*`, `pagos`, `auditoria` y las demás | Pendiente (fuera del alcance actual del prototipo) |
| Consulta frecuente | `movimientos_inventario (producto_id, almacen_id, fecha)` para el kardex | Pendiente (fuera del alcance actual del prototipo) |
| | `existencias (producto_id, almacen_id)` (única) | Implementado (restricción única `uk_existencias`) |
| | `ordenes_venta (cliente_id, estado)` y `facturas (fecha_vencimiento)` para crédito y antigüedad de saldos | Pendiente (fuera del alcance actual del prototipo) |
| | `pagos (factura_id)` y `pagos_proveedor (cuenta_por_pagar_id)` para los saldos derivados | Pendiente (fuera del alcance actual del prototipo) |
| | `partidas_asiento (cuenta_contable_id)` y `asientos_contables (periodo_contable_id, fecha)` para mayor y balance | Pendiente (fuera del alcance actual del prototipo) |
| | `auditoria (tabla_origen, registro_id)` y `auditoria (usuario_id, fecha)` para la consulta del auditor | Pendiente (fuera del alcance actual del prototipo) |
| | `productos (linea_producto_id)` y búsqueda por descripción | Pendiente (fuera del alcance actual del prototipo) |
| | `notificaciones (usuario_id, estado)` para los avisos de la aplicación | Pendiente (fuera del alcance actual del prototipo) |
| Parciales | `alertas (producto_id, tipo)` único donde `estado = 'ACTIVA'` | Implementado (`ux_alertas_parcial`) |
| | `historial_empleado (empleado_id)` único donde `vigente_hasta` es nulo | Pendiente (fuera del alcance actual del prototipo) |

---

## 11. Relación con el SRS y con el modelo de clases

### 11.1 Entidades agregadas por este modelo

El SRS 7.1 listó las entidades principales. Este modelo agrega nueve tablas para poder cumplir 3FN o para dar soporte a un requisito ya existente. Ninguna introduce funcionalidades nuevas.

| Tabla | Por qué se agrega | Requisito |
|---|---|---|
| `departamentos` | El SRS usa "departamento" en empleados, presupuestos y costos de personal. Un catálogo evita repetir y desalinear el texto | RF-004, RF-033, RF-038 |
| `ajustes_inventario` | Un ajuste puede quedar pendiente de autorización antes de generar el movimiento | RF-015, RN-I06, CA-015-3 |
| `historial_estados_envio` | El SRS pide fechas de cada estado del envío; son un grupo repetido y se separan por 1FN | RF-026, CA-026-2 |
| `comisiones_vendedor` | El porcentaje de comisión es configurable por vendedor (prioridad *Could*) | RF-024.1, RN-V12 |
| `dias_vacaciones_antiguedad` | La tabla de días por antigüedad es configurable | RN-H07 |
| `usuarios_roles` | Tabla intermedia de la relación muchos a muchos entre usuarios y roles | RF-044, RF-046 |
| `roles_permisos` | Tabla intermedia de la relación muchos a muchos entre roles y permisos | RF-044 |
| `tokens_recuperacion` | La recuperación de contraseña guarda el hash de un enlace temporal | RF-046.2 |
| `autorizaciones` | Registra quién solicita y quién autoriza cada operación de la tabla 4.8.3 | RF-044.1, RN-S11 |

### 11.2 Atributos del SRS 7.1 que cambian

| Atributo del SRS 7.1 | Tratamiento |
|---|---|
| `empleados`: puesto, departamento, salario | Pasan a `historial_empleado` (vigencia) |
| `facturas`: orden de venta, estado | Se derivan (tabla 8.3) |
| `pagos`: cliente | Se deriva de la factura |
| `cuentas_por_pagar`: proveedor, saldo, estado | El proveedor y el saldo se derivan (tabla 8.3); el estado se almacena |
| `envios`: fechas de estado | Pasan a `historial_estados_envio` |
| `recibos_nomina`: percepciones, neto | Se guardan percepciones brutas y descuentos; las percepciones netas y el neto se derivan |
| `asientos_contables`: cuenta, debe, haber | Pasan a `partidas_asiento` (DA-26) |
| `movimientos_inventario`: documento origen | Cuatro claves foráneas nulas, de las que una es obligatoria (DM-06) |
| `permisos`: código del permiso | Se obtiene de `area` y `accion` |

El SRS recoge estos cambios en su sección 7.4.

### 11.3 Clases de dominio y tablas

Los diagramas de clases (`diagrams/plantuml/clases/`) usan los nombres de la columna "Clase". Los atributos de cada clase corresponden a columnas de la tabla indicada, en `camelCase`.

| Módulo | Clase → tabla |
|---|---|
| Gestión Maestra | Producto → `productos`; LineaProducto → `lineas_producto`; Proveedor → `proveedores`; HistorialPrecioProveedor → `historial_precios_proveedor`; Cliente → `clientes`; Departamento → `departamentos`; Empleado → `empleados`; HistorialEmpleado → `historial_empleado`; Almacen → `almacenes`; RutaEntrega → `rutas_entrega`; ZonaEntrega → `zonas_entrega` |
| Compras | Requisicion → `requisiciones`; DetalleRequisicion → `detalles_requisicion`; OrdenCompra → `ordenes_compra`; DetalleOC → `detalles_oc`; Recepcion → `recepciones`; DetalleRecepcion → `detalles_recepcion`; DevolucionProveedor → `devoluciones_proveedor`; CuentaPorPagar → `cuentas_por_pagar`; PagoProveedor → `pagos_proveedor` |
| Inventario | Existencia → `existencias`; MovimientoInventario → `movimientos_inventario`; AjusteInventario → `ajustes_inventario`; Conteo → `conteos`; DetalleConteo → `detalles_conteo`; Alerta → `alertas` |
| Ventas | Cotizacion → `cotizaciones`; DetalleCotizacion → `detalles_cotizacion`; OrdenVenta → `ordenes_venta`; DetalleOV → `detalles_ov`; Remision → `remisiones`; DetalleRemision → `detalles_remision`; Factura → `facturas`; Pago → `pagos`; Envio → `envios`; HistorialEstadoEnvio → `historial_estados_envio`; ComisionVendedor → `comisiones_vendedor` |
| Contabilidad | CuentaContable → `cuentas_contables`; PeriodoContable → `periodos_contables`; Asiento → `asientos_contables`; PartidaAsiento → `partidas_asiento`; Presupuesto → `presupuestos` |
| Nómina y RR. HH. | PeriodoNomina → `periodos_nomina`; ReciboNomina → `recibos_nomina`; Asistencia → `asistencias`; Vacaciones → `vacaciones`; DiasVacacionesAntiguedad → `dias_vacaciones_antiguedad` |
| Seguridad | Usuario → `usuarios`; Rol → `roles`; Permiso → `permisos`; TokenRenovacion → `tokens_renovacion`; TokenRecuperacion → `tokens_recuperacion`; Autorizacion → `autorizaciones`; RegistroAuditoria → `auditoria` |
| Núcleo compartido | Notificacion → `notificaciones`; ParametroConfiguracion → `parametros_configuracion`; Secuencia → `secuencias` |

Las tablas intermedias `usuarios_roles` y `roles_permisos` se representan como asociaciones muchos a muchos en el diagrama de clases.

---

## 12. Migraciones y datos iniciales

El esquema lo crea y versiona Flyway al arrancar el backend (`spring.flyway`, ubicación `classpath:db/migration`). Las migraciones están en `backend/src/main/resources/db/migration` y son la referencia de lo implementado.

| Migración | Contenido |
|---|---|
| `V1__schema.sql` | Esquema completo: 59 tablas, 413 columnas, 105 claves foráneas, restricciones `CHECK` y `UNIQUE`, e índice único parcial `ux_alertas_parcial` |
| `V2__seed.sql` | Datos iniciales: departamentos, roles, permisos, usuarios internos de demostración con sus empleados y roles, almacenes, rutas y zonas de entrega, líneas de producto, proveedores, clientes, productos con existencias, ajustes y movimientos de inventario iniciales, catálogo base de cuentas, periodo contable 2026-11, secuencias y parámetros |
| `V3__roles_demo.sql` | Asigna el rol COMPRAS a un usuario de demostración |
| `V4__usuarios_demo.sql` | Agrega dos usuarios de demostración con sus empleados, con los roles DIRECCION y RRHH |
| `V5__parametros_inventario.sql` | Parámetros de inventario para autorización de ajustes, obsolescencia y frecuencia de conteos |
| `V6__sincroniza_secuencias_inventario.sql` | Ajusta las secuencias AJUSTE y CONTEO al mayor número ya registrado |
| `V7__contabilidad_base.sql` | Completa el catálogo de cuentas (2103, 2104, 3102, 3103, 5102, 6101) y abre los periodos 2026-12 a 2027-12 |
| `V8__corrige_nombres_catalogo_contable.sql` | Corrige los nombres de las cuentas 2103, 2104 y 6101 |

### 12.1 Datos de referencia que dependen del modelo

**Roles** (`roles.codigo`): ADMIN, DIRECCION, COMPRAS, LOGISTICA, ALMACEN, VENTAS, CONTABILIDAD, FINANZAS, RRHH, AUDITOR y CLIENTE.

**Secuencias** (`secuencias`, DM-12):

| `tipo_documento` | `prefijo` |
|---|---|
| REQUISICION | REQ |
| ORDEN_COMPRA | OC |
| RECEPCION | REC |
| COTIZACION | COT |
| ORDEN_VENTA | OV |
| REMISION | REM |
| FACTURA | FAC |
| ASIENTO_CONTABLE | AST |
| CONTEO | CNT |
| AJUSTE | AJT |

**Catálogo de cuentas** (`cuentas_contables`, nivel 1, todas aceptan movimientos): 1101 Bancos y caja, 1102 Clientes, 1103 Inventarios, 1104 IVA acreditable, 2101 Proveedores, 2102 IVA trasladado, 2103 Sueldos por pagar, 2104 Retenciones por pagar, 3101 Capital Social, 3102 Resultados de ejercicios anteriores, 3103 Resultado del ejercicio, 4101 Ventas, 5101 Costo de ventas, 5102 Mermas y ajustes de inventario, 6101 Sueldos y salarios y 6102 Gastos operativos.

**Periodos contables:** 2026-11 a 2027-12, todos en estado ABIERTO.

**Parámetros** (`parametros_configuracion`):

| Ámbito | Clave | Valor |
|---|---|---|
| INVENTARIO | UMBRAL_STOCK_BAJO_GLOBAL | 10 |
| INVENTARIO | STOCK_MINIMO_DEFAULT | 5 |
| INVENTARIO | CANTIDAD_REORDEN_DEFAULT | 20 |
| INVENTARIO | PERMITIR_STOCK_NEGATIVO | false |
| INVENTARIO | MONTO_AUTORIZACION_AJUSTE | 5000 |
| INVENTARIO | DIAS_OBSOLESCENCIA | 180 |
| INVENTARIO | FRECUENCIA_CONTEO_A_DIAS | 30 |
| INVENTARIO | FRECUENCIA_CONTEO_B_DIAS | 90 |
| INVENTARIO | FRECUENCIA_CONTEO_C_DIAS | 180 |
| COMPRAS | TOLERANCIA_RECEPCION | 0 |
| VENTAS | DIAS_VIGENCIA_COTIZACION | 15 |
| VENTAS | DESCUENTO_MAX_EJECUTIVO | 5 |
