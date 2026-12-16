# Especificación de Requisitos de Software (SRS)
## Sistema ERP para TechSupply Solutions

| Campo | Valor |
|---|---|
| Versión | 1.4 |
| Fecha | 15 de diciembre de 2026 |
| Entrega | Fase 1, 8 de octubre de 2026 |
| Materia | Diseño de Software |
| Profesor | Pulido Prieto Oscar |
| Autor | Alejandro Serrano |
| Equipo de proyecto | Víctor Eduardo Córdoba Bravo, Andrés Marcelino Escobar, Verónica Hernández Francisco, Alejandro Serrano |
| Repositorio | https://github.com/ALEJANDRO-SERRANO-S/techsupply-erp.git |

### Historial de cambios

| Versión | Fecha | Autor | Cambio |
|---|---|---|---|
| 1.0 | 2026-10-03 | Alejandro Serrano | Primera versión completa del SRS |
| 1.1 | 2026-10-05 | Alejandro Serrano | Alineación con el SAD y el modelo ER: sección 7.4 y referencias a los diagramas |
| 1.2 | 2026-10-06 | Alejandro Serrano | Versión de entrega de la Fase 1: entrevistas formales (Anexo A), decisiones de alcance (DA) formalizadas en la sección 2.6, y matriz de trazabilidad con los criterios de aceptación como verificación |
| 1.3 | 2026-12-15 | Alejandro Serrano | Alineación con el sistema implementado: se eliminan los requisitos, casos de uso, reglas y criterios no implementados, y se corrigen los que divergen del backend (roles, permisos, eventos, cuentas, reportes e indicadores) |
| 1.4 | 2026-12-15 | Alejandro Serrano | Estrategia de verificación alineada con las pruebas del proyecto: unitarias, de arquitectura, de extremo a extremo contra el sistema desplegado y de carga |

**Convención de este documento.** Cada requisito o decisión indica su origen:
- **[Enunciado]**: aparece de forma explícita en el documento de la actividad.
- **[Rúbrica]**: aparece en la rúbrica de evaluación.
- **[Decisión]**: decisión de alcance del proyecto para resolver una ambigüedad u omisión del enunciado; se formaliza en la sección 2.6.

---

## 1. Introducción

### 1.1 Propósito

Este documento especifica los requisitos del Sistema de Gestión Empresarial (ERP) de la empresa ficticia **TechSupply Solutions**, desarrollado como proyecto final académico. Está dirigido a:

- El equipo de desarrollo, como base para el diseño (SAD), la implementación y las pruebas.
- El profesor, como referencia para evaluar el análisis de requisitos.

### 1.2 Alcance

**Contexto de la organización** [Enunciado]. TechSupply Solutions distribuye componentes electrónicos y suministros de TI en la región latinoamericana. Tiene 12 años de operación, más de 80 colaboradores y tres sedes: oficina administrativa central, almacén logístico y oficina comercial.

**Problemática que el sistema resuelve** [Enunciado]:
- Sistemas fragmentados (hojas de cálculo, contabilidad heredada, inventario en papeleta).
- Pérdida y duplicación de información.
- Procesos manuales con cuellos de botella en compras, ventas e inventario.
- Falta de reportes unificados en tiempo real.
- Desintegración entre ventas, inventario y finanzas.

**El sistema** integra, en una sola plataforma, los siguientes módulos [Enunciado]:

1. Gestión Maestra
2. Compras
3. Inventario
4. Ventas
5. Contabilidad
6. Reportería
7. Seguridad

Dentro de Contabilidad, el submódulo **Nómina y RR. HH.** aporta el reporte de costos de personal por departamento (RF-038).

**Objetivos del sistema** [Enunciado]:

| ID | Objetivo |
|---|---|
| OE-01 | Integración operacional de compras, ventas, inventario y contabilidad |
| OE-02 | Automatización de procesos; reducción de errores humanos en 85 % |
| OE-03 | Trazabilidad: toda transacción registrada, verificable y auditable |
| OE-04 | Inteligencia de negocio: reportes y dashboards en tiempo real |
| OE-05 | Escalabilidad: arquitectura extensible sin afectar el núcleo |
| OT-01 | Documentar la arquitectura con el modelo de 4+1 vistas |
| OT-02 | Implementar componentes reutilizables que reduzcan el tiempo de desarrollo y faciliten el mantenimiento |
| OT-03 | Separar las responsabilidades entre las capas de presentación, lógica de negocio y datos |
| OT-04 | Crear una base de datos relacional normalizada que garantice la integridad referencial |

**Fuera de alcance** [Decisión DA-10]. Para evitar crecimiento de alcance, no se incluyen:
- Multimoneda.
- Control por lotes y números de serie.
- Facturación con validez fiscal (CFDI y timbrado ante un PAC).
- Pasarela de pagos en línea.
- Traspasos entre almacenes.
- Nómina fiscal real (cálculo de ISR e IMSS).
- Devoluciones de venta, notas de crédito a clientes y anulación de facturas.
- Entregas parciales y pedidos pendientes (*backorders*) en ventas.
- Portal de clientes y pedidos en línea.
- Cálculo, aprobación y pago de la nómina; asistencia y vacaciones; gestión de empleados.
- Control presupuestario y reportes fiscales internos de IVA y retenciones.
- Envíos con transportista, rutas de entrega y comisiones de vendedores.
- Pagos a proveedores y evaluación del rendimiento de proveedores.
- Cancelación de órdenes de venta.
- Administración de usuarios y roles desde la aplicación, y recuperación o cambio de contraseña.

### 1.3 Definiciones, acrónimos y abreviaturas

**Acrónimos**

| Término | Significado |
|---|---|
| ERP | Enterprise Resource Planning, Sistema de Gestión Empresarial |
| SRS | Software Requirements Specification |
| SAD | Software Architecture Document |
| 4+1 | Modelo de 4+1 vistas de arquitectura (lógica, procesos, implementación, despliegue y casos de uso) |
| RF / RNF / RN / RT | Requisito funcional / no funcional / regla de negocio / restricción técnica |
| OC / OV | Orden de compra / orden de venta |
| SKU | Código único de producto |
| RBAC | Control de acceso basado en roles |
| JWT | JSON Web Token |
| SLO | Objetivo de nivel de servicio |
| MoSCoW | Priorización: Must, Should, Could, Won't |

**Definiciones de términos que el enunciado deja abiertos.** El equipo adopta las siguientes definiciones, basadas en prácticas habituales de la industria. Son decisiones del proyecto [Decisión DA-11].

| Término | Definición adoptada |
|---|---|
| Tiempo real | El stock se actualiza dentro de la misma transacción de base de datos que lo origina. Los dashboards se calculan a petición, con caché de a lo sumo 60 s |
| Umbral mínimo (punto de reorden) | Demanda diaria × tiempo de entrega + stock de seguridad; configurable por producto |
| Stock obsoleto | Producto sin salidas durante 180 días o más; el plazo es configurable (parámetro `DIAS_OBSOLESCENCIA`) |
| Clasificación ABC | A = productos que acumulan el 80 % del valor de consumo anual; B = el siguiente 15 %; C = el último 5 % |
| Rotación de inventario | Costo de ventas ÷ inventario promedio; días de inventario = 365 ÷ rotación |
| Calidad en la recepción | Estado por línea recibida (aceptada, rechazada, en inspección) con motivo; tolerancia de cantidad configurable (por defecto, 0 %) |
| Margen bruto | (Ventas netas − costo de ventas) ÷ ventas netas |
| Margen operativo | Utilidad operativa ÷ ventas netas |
| Rentabilidad por cliente | Suma, por cliente, de (ingreso neto − costo de ventas) |
| Crédito disponible | Límite de crédito − saldo pendiente (facturas no pagadas y órdenes confirmadas sin facturar) |
| Método de costeo | Costo promedio ponderado |
| Autenticación robusta | Contraseñas almacenadas con BCrypt, tokens JWT de vida corta con renovación, bloqueo tras intentos fallidos y RBAC |

### 1.4 Referencias

| Referencia | Uso |
|---|---|
| Enunciado de la actividad "Proyecto final: Sistema ERP para TechSupply Solutions" (UV, 2026) | Fuente principal |
| Rúbrica de evaluación del proyecto final | Criterios de aceptación y calidad |
| ISO/IEC/IEEE 29148:2018, *Requirements engineering* | Estructura del SRS |
| Kruchten, P. (1995). *The 4+1 View Model of Architecture*. IEEE Software | Modelo de vistas |

### 1.5 Visión general del documento

| Sección | Contenido |
|---|---|
| 1 | Introducción (este apartado) |
| 2 | Descripción general: perspectiva, funciones, usuarios, restricciones, decisiones de alcance y dependencias |
| 3 | Procesos de negocio actuales y deseados |
| 4 | Requisitos funcionales por módulo |
| 5 | Requisitos no funcionales |
| 6 | Reglas de negocio |
| 7 | Requisitos de datos (nivel conceptual) |
| 8 | Interfaces externas |
| 9 | Documentación y entregables |
| 10 | Criterios de aceptación y verificación |
| 11 | Matriz de trazabilidad |
| 12 | Apéndices (entrevistas simuladas, decisiones, cambios) |

---

## 2. Descripción general

### 2.1 Perspectiva del producto

El ERP **reemplaza** el conjunto de herramientas dispares que hoy usa TechSupply Solutions [Enunciado]. Es un sistema web con arquitectura en cinco capas [Enunciado, obligatoria según DA-12]:

1. Presentación
2. Servicios (API REST)
3. Lógica de negocio
4. Acceso a datos
5. Persistencia

**Relaciones entre módulos** [Enunciado]:

| Origen | Destino | Relación |
|---|---|---|
| Inventario | Compras | Al bajar del umbral mínimo se genera una requisición |
| Compras | Inventario | La recepción de bienes genera una entrada *(inferido)* |
| Compras | Contabilidad | Integración automática con cuentas por pagar |
| Ventas | Inventario | Verificación de disponibilidad; la confirmación reserva y la remisión genera la salida *(inferido, DA-19)* |
| Compras, Ventas, Inventario | Contabilidad | Asientos contables automáticos |
| Todos | Reportería | Dashboards y reportes |
| Seguridad | Todos | Autenticación, roles y auditoría |

**Interfaces con el entorno:**

| Interfaz | Descripción | Tratamiento |
|---|---|---|
| SAT | Facturación | Documentos internos, sin envío ni timbrado [DA-09] |
| Correo, SMS y en-app | Notificaciones | Correo y SMS con adaptadores simulados; notificaciones en la aplicación [DA-08] |
| Códigos de barras | Captura en el almacén físico | Lector tipo teclado y etiquetas Code128 [DA-08] |

Las relaciones entre módulos e interfaces se representan en los diagramas de componentes y de despliegue del SAD (`diagrams/plantuml/arquitectura/componentes.puml` y `diagrams/plantuml/arquitectura/despliegue.puml`).

### 2.2 Funciones del producto

La priorización usa MoSCoW. **Must** = indispensable para el flujo de punta a punta; **Should** = comprometido pero recortable al final; **Could** = solo si el tiempo lo permite. Los identificadores RF provienen del análisis del enunciado.

| Módulo | Must | Should | Could |
|---|---|---|---|
| Gestión Maestra | RF-001 productos con SKU, RF-002 proveedores, RF-003 clientes, RF-005 almacenes, RF-007 categorización | — | — |
| Compras | RF-008 requisición automática, RF-009 órdenes de compra, RF-010 recepción verificada, RF-013 integración con cuentas por pagar | RF-011 devoluciones | — |
| Inventario | RF-014 movimientos en tiempo real, RF-015 ajustes, RF-017 alertas de stock | RF-016 conteos cíclicos, RF-018 rotación y ABC, RF-019 códigos de barras | — |
| Ventas | RF-021 órdenes de venta, RF-022 disponibilidad y precios, RF-023 documentos, RF-024 impuestos y descuentos, RF-025 crédito | RF-020 cotizaciones | — |
| Contabilidad | RF-028 plan de cuentas, RF-029 asientos automáticos, RF-030 mayor general, RF-031 balance de prueba, RF-032 estados financieros, RF-034 trazabilidad documento → asiento | — | — |
| Reportería | RF-039 dashboards, RF-040 reportes parametrizables | RF-041 análisis ABC, RF-042 rentabilidad por cliente, RF-043 margen operativo | — |
| Seguridad | RF-044 control de acceso por roles, RF-045 auditoría de cambios, RF-046.1 inicio de sesión | — | — |
| Nómina y RR. HH. | — | — | RF-038 costos de personal |

Los dos flujos que deben operar completos de punta a punta son:
- **Compra a pago:** requisición → orden de compra → recepción → entrada de inventario → cuenta por pagar → asiento.
- **Pedido a cobro:** cotización → orden de venta → verificación de crédito y disponibilidad → remisión y salida de inventario → factura → pago → asiento.

El detalle de cada requisito se desarrolla en la sección 4.

### 2.3 Clases de usuario y características

| Rol | Descripción | Origen |
|---|---|---|
| Dirección / Gerencia | Consume dashboards y reportes ejecutivos | [Enunciado] |
| Gerente de compras | Gestiona proveedores, requisiciones y órdenes de compra | [Enunciado] |
| Almacenista | Registra recepciones, movimientos y conteos; usa códigos de barras | Inferido de [Enunciado] |
| Logística | Opera inventario, ajustes y conteos junto con el almacén | Inferido |
| Ejecutivo de ventas | Gestiona clientes, cotizaciones y pedidos | Inferido |
| Finanzas | Registra asientos manuales, cierra periodos, emite facturas manuales y registra pagos de clientes | Inferido |
| Contabilidad | Administra el plan de cuentas y consulta los reportes contables | Inferido |
| RR. HH. | Consulta el reporte y el dashboard de personal | Inferido de P5 |
| Administrador del sistema | Tiene acceso a todas las operaciones y a la bitácora | Inferido de [Enunciado] "Gestión de usuarios" |
| Auditor | Consulta la bitácora de auditoría con permisos de solo lectura | Inferido de [Enunciado] "Auditoría de cambios" |

La definición formal de roles y permisos está en la sección 4.8.1. El enunciado no define tamaños ni perfiles técnicos de estos usuarios.

### 2.4 Entorno operativo

| Elemento | Decisión del equipo |
|---|---|
| Cliente | Navegador web moderno |
| Frontend | Angular + TypeScript |
| Backend | Java + Spring Boot |
| API | REST con OpenAPI 3 y Swagger UI |
| Seguridad | Spring Security + JWT |
| Persistencia | PostgreSQL con Spring Data JPA / Hibernate |
| Contenedores | Docker + Docker Compose |
| Control de versiones | Git + GitHub |

El enunciado indica que el stack sugerido no es obligatorio [Enunciado]; esta es la elección del equipo.

### 2.5 Restricciones de diseño e implementación

| ID | Restricción | Carácter | Fuente |
|---|---|---|---|
| RT-001 | Arquitectura documentada con el modelo 4+1 vistas | Obligatoria | [Enunciado] |
| RT-002 | Componentes reutilizables; mínimo 5 implementados | Obligatoria | [Enunciado] |
| RT-003 | Separación de responsabilidades entre presentación, lógica de negocio y datos | Obligatoria | [Enunciado] |
| RT-004 | Base de datos relacional normalizada con integridad referencial | Obligatoria | [Enunciado] |
| RT-005 | Arquitectura en cinco capas | Obligatoria [DA-12] | [Enunciado] |
| RT-006 | Stack tecnológico | Recomendación; el equipo adopta el de la sección 2.4 | [Enunciado] |
| RT-007 | Git con rama `main` estable y entrega final en Eminus | Obligatoria | [Enunciado] |
| RT-008 | Documentación de la API (OpenAPI/Swagger) | Obligatoria como entregable | [Enunciado] |
| RT-009 | Patrones de diseño (MVC, DAO, Factory) | Requisito de aprobación | [Rúbrica] |
| RT-010 | Pruebas unitarias con cobertura mínima de 70 % | Obligatoria | [Enunciado] |
| RT-011 | Cobertura mínima de 80 % de los requerimientos | Obligatoria | [Enunciado] |
| RT-012 | Documentos entregados en PDF y en español | Decisión del equipo | [Decisión] |

**Metas de calidad** adoptadas por el equipo [DA-06], a partir del nivel excelente de la rúbrica:
- Al menos 7 componentes reutilizables, cada uno usado en 3 o más contextos.
- Cobertura de pruebas de 80 % o más.
- 90 % o más de funcionalidades implementadas.
- Base de datos en tercera forma normal.
- Integración continua configurada.

### 2.6 Decisiones de alcance y dependencias

**Decisiones de alcance.** Resuelven ambigüedades u omisiones del enunciado y forman parte del alcance del proyecto.

| ID | Decisión |
|---|---|
| DA-03 | El desarrollo se organiza en 4 sprints de 2 semanas más una semana final de integración, pruebas y documentación |
| DA-04 | Entregable del 8 de octubre: SRS, SAD (4+1), diagramas UML (casos de uso, clases, secuencia, actividad, componentes y despliegue), modelo entidad-relación, entrevistas simuladas y procesos actuales y deseados. Entregable del 15 de octubre: matriz de componentes reutilizables |
| DA-05 | La fecha límite es el cierre de la actividad (17 de diciembre de 2026, 23:45). Congelamiento de código el 14 de diciembre |
| DA-06 | Se adoptan como metas los umbrales del nivel excelente de la rúbrica (sección 2.5) |
| DA-07 | Se aplican como mínimo los patrones MVC, DAO/Repository y Factory, además de Strategy, Observer y Adapter, con una tabla patrón → ubicación → justificación en el SAD |
| DA-08 | Las integraciones externas (correo y SMS) se simulan mediante el patrón Adapter. Los códigos de barras usan un lector tipo teclado y etiquetas Code128 |
| DA-09 | La facturación es un documento interno, sin validez fiscal ante el SAT |
| DA-10 | Se excluye lo listado como fuera de alcance en la sección 1.2 |
| DA-11 | Los términos ambiguos se definen según la sección 1.3 |
| DA-12 | El diagrama de cinco capas del enunciado se trata como obligatorio y se verifica con pruebas de arquitectura |
| DA-13 | La disponibilidad de 99.5 % se define como SLO mensual (hasta 3.6 h de caída), con mantenimiento planificado de hasta 1 h incluido. La carga de 200 usuarios simultáneos se verifica con pruebas de carga (p95 < 2 s en consultas y < 5 s en reportes) |
| DA-14 | Una sola matriz de trazabilidad maestra: requisito → caso de uso → componente o endpoint → caso de prueba |
| DA-15 | La participación de cada integrante se evidencia en GitHub: tareas asignadas, revisión cruzada de pull requests, rama `main` protegida y registro de contribuciones por sprint |
| DA-16 | Las requisiciones son revisadas por el gerente de compras (aprobadas o rechazadas) antes de generar una orden de compra |
| DA-17 | Estados de la orden de compra: BORRADOR, EMITIDA, PARCIALMENTE_RECIBIDA, RECIBIDA, CANCELADA |
| DA-18 | Se permiten recepciones parciales; la tolerancia de cantidad por defecto es 0 %; una diferencia de precio exige la autorización de otro usuario de Compras |
| DA-19 | Existencia disponible = física − reservada; la reserva se crea al confirmar la orden de venta y la salida se registra al emitir la remisión |
| DA-20 | No se permite existencia negativa; los movimientos son inmutables y se corrigen con un movimiento contrario |
| DA-21 | La existencia se controla por producto y almacén; el umbral mínimo se evalúa sobre la suma de todos los almacenes |
| DA-23 | Ventas no maneja entregas parciales ni pedidos pendientes: cada línea de un pedido se confirma completa o se rechaza por falta de disponibilidad |
| DA-24 | Las facturas son inmutables. Devoluciones de venta, notas de crédito y anulación de facturas quedan fuera de alcance; los errores se corrigen antes de facturar |
| DA-25 | Moneda única: peso mexicano (MXN). Los precios de lista no incluyen IVA; la tasa general es 16 % y se configura por producto |
| DA-26 | La contabilidad usa partida doble: cada asiento tiene encabezado y partidas, con periodos mensuales y ejercicio igual al año calendario |
| DA-28 | Segregación de funciones: quien captura una operación no puede autorizarla; las autorizaciones se asignan por rol según la tabla 4.8.3 |
| DA-29 | El calendario de sprints, la asignación de requisitos a sprints y el orden de recorte son los de la sección 9.2 |

**Dependencias.**

| ID | Dependencia | Impacto |
|---|---|---|
| DEP-01 | Entorno de ejecución con Docker y Docker Compose | Despliegue, pruebas y demostración (sección 2.4) |
| DEP-02 | Servidor SMTP de pruebas (Mailpit) en Docker Compose | Notificaciones (IS-03) |
| DEP-03 | Navegador web moderno: últimas dos versiones de Chrome, Firefox o Edge | Aplicación web (RNF-013) |
| DEP-04 | PostgreSQL 16 | Persistencia; el cifrado del salario lo hace la aplicación con AES-GCM (RNF-005) |

---

## 3. Procesos de negocio actuales y deseados

### 3.1 Alcance de la sección

Esta sección describe los procesos de compras, inventario, ventas y contabilidad del enunciado: el estado actual (AS-IS), el estado con el ERP (TO-BE), los actores, los datos y las excepciones. El estado actual proviene solo del enunciado. Los pasos del estado deseado se derivan de los requisitos de la sección 4 y se contrastan con las entrevistas simuladas del Anexo A. Los diagramas de actividad y de secuencia correspondientes forman la vista de procesos del SAD.

### 3.2 Proceso de compras (P1)

**Estado actual** [Enunciado]:
- Las solicitudes de compra se generan por correo electrónico o en papel.
- El gerente de compras verifica proveedores con búsquedas manuales en archivos.
- Las órdenes de compra se mecanografían en documentos Word.
- El seguimiento se hace con llamadas telefónicas y correos.

**Estado deseado:**

| Paso | Actividad | Actor | Requisito |
|---|---|---|---|
| 1 | La existencia total de un producto baja al umbral mínimo y el sistema genera una requisición | Sistema | RF-008 |
| 2 | El gerente de compras revisa la requisición y la aprueba o rechaza con motivo | Gerente de compras | RF-008.1 |
| 3 | El sistema propone el proveedor principal y el último precio histórico y genera la orden de compra en borrador | Sistema | RF-009, RF-002 |
| 4 | El gerente revisa y emite la orden; el sistema genera el PDF y lo envía al proveedor por correo | Gerente de compras | RF-009 |
| 5 | Llega la mercancía; el almacenista registra la recepción contra la orden, línea por línea | Almacenista | RF-010 |
| 6 | El sistema verifica cantidad, calidad y precio; las diferencias de precio requieren la autorización de otro usuario de Compras | Sistema, gerente de compras | RF-010 |
| 7 | Las unidades aceptadas entran al inventario y se recalcula el costo promedio | Sistema | RF-014, RF-029.3 |
| 8 | El sistema registra la cuenta por pagar y genera el asiento contable | Sistema | RF-013, RF-029 |
| 9 | Si hay unidades rechazadas, se registra la devolución al proveedor | Almacenista, gerente de compras | RF-011 |

**Datos que usa:** productos, proveedores, umbral mínimo y existencias. **Datos que produce:** requisición, orden de compra y su detalle, recepción, movimiento de inventario, cuenta por pagar, asiento y registro en el histórico de precios.

**Excepciones:** recepción parcial (la orden pasa a PARCIALMENTE_RECIBIDA), recepción mayor que lo pendiente (se rechaza), diferencia de precio (autorización), mercancía rechazada (no entra a inventario), cancelación de una orden en borrador o emitida sin recepciones.

### 3.3 Proceso de inventario (P2)

**Estado actual** [Enunciado]:
- Conteos manuales irregulares que causan desajustes frecuentes.
- Varios sistemas de codificación que generan confusión.
- Sin trazabilidad de movimientos (entradas, salidas, ajustes).
- Sin categorización por línea, proveedor o rentabilidad.

**Estado deseado:**

| Paso | Actividad | Actor | Requisito |
|---|---|---|---|
| 1 | Cada producto tiene un SKU único y una clasificación multinivel | Gerente de compras | RF-001, RF-007 |
| 2 | Toda entrada, salida o ajuste se registra como movimiento inmutable, por almacén | Sistema, almacenista | RF-014 |
| 3 | El producto se identifica por su SKU leído con un lector de código de barras, y se imprimen etiquetas Code128 | Almacenista | RF-019 |
| 4 | Los conteos cíclicos comparan lo contado contra el sistema y proponen ajustes | Almacenista | RF-016 |
| 5 | Los ajustes exigen motivo y, sobre un monto configurable, la autorización de otro usuario | Almacenista, Finanzas | RF-015 |
| 6 | El sistema alerta del stock bajo y del obsoleto | Sistema | RF-017 |
| 7 | La gerencia consulta rotación y clasificación ABC | Gerencia | RF-018, RF-041 |

**Datos:** productos, almacenes, movimientos, existencias y reservas. **Excepciones:** salida mayor que la existencia (rechazada), movimiento erróneo (se corrige con un movimiento contrario), producto inactivo.

### 3.4 Proceso de ventas y pedidos (P3)

**Estado actual** [Enunciado]:
- Pedidos capturados manualmente por teléfono o correo.
- Verificación manual de disponibilidad, frecuentemente incorrecta.
- Facturas generadas en un sistema contable independiente.
- Seguimiento del crédito mediante llamadas de cobranza.

**Estado deseado:**

| Paso | Actividad | Actor | Requisito |
|---|---|---|---|
| 1 | El ejecutivo captura la cotización y la convierte en orden de venta | Ejecutivo de ventas | RF-020, RF-021 |
| 2 | El sistema calcula impuestos y descuentos por línea | Sistema | RF-024 |
| 3 | Al confirmar, el sistema valida el crédito del cliente; si lo excede, rechaza la confirmación | Sistema | RF-025 |
| 4 | El sistema verifica la disponibilidad de cada línea | Sistema | RF-022 |
| 5 | La confirmación reserva las existencias | Sistema | RF-014.2 |
| 6 | El almacén emite la remisión; se registra la salida de inventario | Almacenista | RF-023, RF-014 |
| 7 | El sistema genera la factura y el asiento de venta y de costo | Sistema | RF-023, RF-029 |
| 8 | Finanzas registra los pagos y se actualiza el crédito disponible | Finanzas | RF-025.1 |

**Datos:** clientes, productos, existencias, precios, cotizaciones, órdenes de venta y su detalle, remisiones, facturas y pagos. **Excepciones:** línea sin disponibilidad (se rechaza la confirmación), pedido que excede el crédito (se rechaza la confirmación), cotización vencida (no se convierte).

### 3.5 Proceso de contabilidad y finanzas (P4)

**Estado actual** [Enunciado]:
- Contabilidad desacoplada del área operativa, con retrasos.
- Conciliación manual entre ventas, compras e inventario.
- Reportes financieros quincenales.
- Sin control presupuestario por departamento.
- Auditoría difícil por registros fragmentados.

**Estado deseado:**

| Paso | Actividad | Actor | Requisito |
|---|---|---|---|
| 1 | Cada transacción operativa genera su asiento automático con referencia al documento origen | Sistema | RF-029, RF-034 |
| 2 | El mayor y el balance de prueba se actualizan al instante | Sistema | RF-030, RF-031 |
| 3 | El sistema genera el Estado de Resultados, el Balance General y el Flujo de Caja | Sistema, contador | RF-032 |
| 4 | Finanzas registra los asientos manuales necesarios y cierra los periodos; Dirección puede reabrirlos con motivo | Finanzas, Dirección | RF-029.1, RF-029.2 |

**Datos:** plan de cuentas, periodos, asientos y partidas. **Excepciones:** asiento desbalanceado (rechazado), periodo cerrado (rechazado), fallo del asiento (se revierte el documento origen).

### 3.6 Flujos de punta a punta

El sistema opera dos flujos completos de punta a punta.

**Flujo A: compra a pago.** Requisición → aprobación → orden de compra → recepción → entrada de inventario → cuenta por pagar → asiento.

**Flujo B: pedido a cobro.** Cotización → orden de venta → verificación de crédito y disponibilidad → confirmación y reserva → remisión y salida → factura → asientos de costo y venta → pago → asiento de cobro.

### 3.7 Relaciones entre procesos

| Origen | Destino | Relación | Fuente |
|---|---|---|---|
| Inventario | Compras | El umbral mínimo genera requisiciones | Explícito [P1] |
| Compras | Inventario | La recepción genera una entrada | Inferido |
| Compras | Contabilidad | Cuentas por pagar y asientos | Explícito [P1, P4] |
| Ventas | Inventario | Disponibilidad, reserva y salida | Explícito [P3], detalle DA-19 |
| Ventas | Contabilidad | Factura, costo y cobro | Explícito [P4] |
| Todos | Reportería | Dashboards y reportes | Explícito [MOD] |

---

## 4. Requisitos funcionales por módulo

### 4.0 Convenciones

**Identificadores.**
- `RF-0xx`: requisito funcional tomado del análisis del enunciado.
- `RF-0xx.n`: requisito derivado. El enunciado no lo pide con ese detalle, pero es necesario para que el requisito principal funcione. Siempre es un [Decisión].
- `CA-0xx-n`: criterio de aceptación del requisito `RF-0xx`. Cada criterio será un caso de prueba en la matriz de trazabilidad.

**Origen.**
- **Explícito**: aparece en el enunciado.
- **Derivado**: lo añade el equipo; se registra como decisión de alcance (DA-16 en adelante).

**Prioridad.** MoSCoW, como en la sección 2.2.

**Formato de los criterios.** Dado (precondición), Cuando (acción), Entonces (resultado verificable).

**Componentes reutilizables.** La columna "Componentes" indica cuáles de los 7 componentes del enunciado consume cada requisito. Sirve como evidencia de reutilización en múltiples contextos:

| Sigla | Componente |
|---|---|
| AUT | Autenticación |
| BUS | Búsqueda avanzada |
| REP | Reportería |
| AUD | Auditoría |
| NOT | Notificaciones |
| VAL | Validación |
| CRUD | CRUD |

### 4.1 Módulo de Gestión Maestra

![Figura 1. Casos de uso de Gestión Maestra](../../diagrams/rendered/casos-uso/gestion-maestra.png)

*Figura 1. Casos de uso de Gestión Maestra (`diagrams/plantuml/casos-uso/gestion-maestra.puml`).*

#### 4.1.1 Entidades maestras y atributos

| Entidad | Atributos que da el enunciado | Atributos que añade el equipo [Decisión] |
|---|---|---|
| Producto | SKU, descripción, precio, categoría, proveedor principal | Unidad de medida, costo promedio (calculado), umbral mínimo, cantidad de reorden, stock de seguridad, tasa de IVA, código anterior (opcional), estado |
| Proveedor | Nombre, contacto, dirección, condiciones de pago | Identificador fiscal (opcional), correo, estado, histórico de precios |
| Cliente | Nombre, contacto, dirección, límite de crédito, zona de entrega | Plazo de crédito en días, ejecutivo de ventas asignado, identificador fiscal (opcional), teléfono, correo, estado |
| Almacén | Código, ubicación, capacidad | Estado |
| Línea de producto | "Línea de producto" como nivel de categorización | Jerarquía de hasta tres niveles (línea, familia, subfamilia) |

#### 4.1.2 Requisitos

| ID | Requisito | Pri. | Origen | Dependencias | Componentes |
|---|---|---|---|---|---|
| RF-001 | El sistema mantendrá un catálogo centralizado de productos, cada uno con un SKU único asignado por el sistema | Must | Explícito [MOD, P2] | RF-007 | CRUD, VAL, BUS, AUD |
| RF-001.1 | El sistema dará de baja los productos de forma lógica: un producto inactivo deja de ofrecerse en documentos nuevos y se conserva en el historial | Must | Derivado | RF-001 | CRUD, AUD |
| RF-001.2 | El sistema permitirá definir por producto el umbral mínimo, la cantidad de reorden y el stock de seguridad | Must | Derivado de [P1] | RF-001 | CRUD, VAL |
| RF-002 | El sistema mantendrá un catálogo centralizado de proveedores con condiciones de pago y un histórico de precios por producto, que se alimenta con cada orden de compra emitida | Must | Explícito [P1, MOD] | RF-001 | CRUD, VAL, BUS, AUD |
| RF-003 | El sistema mantendrá el catálogo de clientes con límite y plazo de crédito, zona de entrega y ejecutivo asignado | Must | Explícito [P3, MOD] | RF-025 | CRUD, VAL, BUS, AUD |
| RF-005 | El sistema mantendrá el catálogo de almacenes | Must | Explícito [MOD, BD] | — | CRUD, VAL |
| RF-007 | El sistema clasificará los productos por línea de producto (hasta tres niveles) y por proveedor principal, y permitirá filtrarlos por ambos | Must | Explícito [P2], niveles derivados | RF-001, RF-002 | BUS, REP |

#### 4.1.3 Reglas específicas

| ID | Regla | Origen |
|---|---|---|
| RN-M01 | El SKU tiene el formato `<prefijo de línea>-<consecutivo de seis dígitos>`, es único y no puede modificarse | Derivado de RN-002; resuelve el problema de "múltiples sistemas de codificación" [P2] |
| RN-M02 | Un registro maestro con movimientos o documentos asociados no se elimina; solo se da de baja de forma lógica | Derivado, coherente con RN-001 |
| RN-M03 | Un producto tiene como máximo un proveedor principal activo | Derivado de [BD] `productos.proveedor principal` |
| RN-M04 | El margen de ganancia es (precio − costo promedio) ÷ precio | Definición del equipo |
| RN-M05 | El límite de crédito de un cliente no puede ser negativo y solo lo modifican los roles con edición de clientes (tabla 4.8.1) | Derivado |
| RN-M07 | El código de un almacén es único | Derivado |
| RN-M08 | Si se captura el identificador fiscal de un cliente o proveedor, debe ser único | Derivado |

#### 4.1.4 Criterios de aceptación

| ID | Dado | Cuando | Entonces |
|---|---|---|---|
| CA-001-1 | Un producto nuevo de la línea "Memorias" sin SKU | Se guarda | El sistema asigna un SKU con el prefijo de la línea y el siguiente consecutivo |
| CA-001-2 | Un producto existente | Se intenta cambiar su SKU | El sistema lo impide |
| CA-001-3 | Un producto con precio negativo o descripción vacía | Se intenta guardar | El sistema lo rechaza e indica el campo con error |
| CA-001.1-1 | Un producto con movimientos de inventario | Se elimina | El sistema lo da de baja de forma lógica y lo conserva en el historial |
| CA-001.1-2 | Un producto inactivo | Se captura en una cotización nueva | El sistema lo rechaza; los documentos anteriores lo conservan |
| CA-001.2-1 | Un umbral mínimo negativo | Se intenta guardar | El sistema lo rechaza |
| CA-001.2-2 | Un producto sin umbral definido | Se evalúa el stock bajo | No se genera alerta ni requisición |
| CA-002-1 | Un proveedor con todos los datos obligatorios | Se guarda | Queda en el catálogo con sus condiciones de pago |
| CA-002-2 | Una orden de compra emitida con un producto a 120 | Se consulta el histórico de precios del proveedor | Aparece un registro con fecha, precio 120 y referencia a la orden |
| CA-002-3 | Un identificador fiscal ya registrado | Se captura en otro proveedor | El sistema rechaza el duplicado |
| CA-003-1 | Un cliente con límite de crédito negativo | Se intenta guardar | El sistema lo rechaza |
| CA-005-1 | Un código de almacén ya existente | Se intenta repetir | El sistema lo rechaza |
| CA-007-1 | Un producto asignado a una subfamilia | Se filtran los productos por esa subfamilia | El producto aparece en el resultado |
| CA-007-2 | Un producto con proveedor principal | Se filtran los productos por ese proveedor | El producto aparece en el resultado |

### 4.2 Módulo de Compras

![Figura 2. Casos de uso de Compras](../../diagrams/rendered/casos-uso/compras.png)

*Figura 2. Casos de uso de Compras (`diagrams/plantuml/casos-uso/compras.puml`).*

#### 4.2.1 Estados

| Entidad | Estados | Origen |
|---|---|---|
| Requisición | PENDIENTE, APROBADA, RECHAZADA, CONVERTIDA | Derivado (DA-16) |
| Orden de compra | BORRADOR, EMITIDA, PARCIALMENTE_RECIBIDA, RECIBIDA, CANCELADA | Derivado (DA-17) |
| Línea recibida | ACEPTADA, RECHAZADA, EN_INSPECCION | Definición de calidad, sección 1.3 |

#### 4.2.2 Requisitos

| ID | Requisito | Pri. | Origen | Dependencias | Componentes |
|---|---|---|---|---|---|
| RF-008 | El sistema generará automáticamente una requisición cuando la existencia total de un producto baje al umbral mínimo o por debajo | Must | Explícito [P1] | RF-014, RF-017 | NOT, AUD |
| RF-008.1 | El gerente de compras podrá revisar las requisiciones pendientes y aprobarlas o rechazarlas con motivo | Must | Derivado | RF-008 | BUS, AUD, VAL |
| RF-009 | El sistema generará órdenes de compra a partir de requisiciones aprobadas, proponiendo el proveedor principal del producto y el último precio histórico, con trazabilidad hasta la requisición de origen | Must | Explícito [P1] | RF-002, RF-008.1 | CRUD, VAL, AUD, REP, NOT |
| RF-009.1 | El gerente de compras podrá crear una orden de compra manual, sin requisición previa | Should | Derivado | RF-009 | CRUD, VAL |
| RF-010 | El sistema registrará la recepción de bienes contra una orden de compra, verificando cantidad, calidad y precio por línea | Must | Explícito [P1] | RF-009, RF-014 | VAL, AUD, BUS |
| RF-011 | El sistema permitirá devolver al proveedor mercancía de una recepción confirmada, con su salida de inventario y su asiento contable | Should | Explícito [MOD], detalle derivado | RF-010, RF-013 | VAL, AUD |
| RF-013 | El sistema registrará una cuenta por pagar por cada recepción aceptada y generará el asiento contable correspondiente | Must | Explícito [P1] | RF-010, RF-029 | AUD, REP |

#### 4.2.3 Reglas específicas

| ID | Regla | Origen |
|---|---|---|
| RN-C01 | El umbral mínimo se evalúa sobre la existencia total del producto, sumando todos los almacenes | Derivado (DA-21) |
| RN-C02 | No se genera una nueva requisición para un producto que ya tiene una requisición PENDIENTE o APROBADA sin convertir | Derivado |
| RN-C03 | El número de orden de compra es consecutivo y único | Derivado de [BD] `ordenes_compra.número` |
| RN-C04 | El total de la orden es Σ(cantidad × precio unitario) más impuestos según tasa configurable (por defecto, 16 %) | Derivado |
| RN-C05 | Una orden EMITIDA no se edita; solo se cancela o se recibe | Derivado |
| RN-C06 | La cantidad recibida de una línea no puede exceder la pendiente más la tolerancia (por defecto, 0 %) | Derivado de definición de calidad, sección 1.3 |
| RN-C07 | Una diferencia entre el precio recibido y el precio de la orden deja la recepción EN_REVISION hasta que la autorice otro usuario de Compras | Derivado (DA-18) |
| RN-C08 | El vencimiento de la cuenta por pagar se calcula con las condiciones de pago del proveedor | Derivado de [BD] `proveedores.condiciones de pago` |

#### 4.2.4 Criterios de aceptación

| ID | Dado | Cuando | Entonces |
|---|---|---|---|
| CA-008-1 | Un producto con umbral 20 y existencia total 25, sin requisición abierta | Una salida deja la existencia en 18 | Se crea una requisición PENDIENTE con la cantidad de reorden configurada, en la misma transacción de la salida |
| CA-008-2 | El mismo producto con una requisición PENDIENTE | Una nueva salida deja la existencia en 12 | No se crea una segunda requisición |
| CA-008-3 | Una requisición generada | Se genera | El rol de Compras recibe una notificación en la aplicación |
| CA-008.1-1 | Una requisición PENDIENTE | El gerente la aprueba | Pasa a APROBADA y queda registrado usuario y fecha en auditoría |
| CA-008.1-2 | Una requisición PENDIENTE | El gerente la rechaza sin motivo | El sistema rechaza la acción y exige un motivo |
| CA-009-1 | Una requisición APROBADA de un producto con proveedor principal | El gerente genera la orden | Se crea una orden en BORRADOR con el proveedor principal, el último precio histórico y referencia a la requisición, que pasa a CONVERTIDA |
| CA-009-2 | Una orden en BORRADOR | El gerente la emite | Pasa a EMITIDA, se envía el correo al proveedor y su PDF queda disponible |
| CA-009-3 | Una orden EMITIDA | Se intenta modificar una línea | El sistema lo impide y muestra el motivo |
| CA-009.1-1 | Un proveedor y un producto válidos | El gerente crea una orden manual | La orden queda en BORRADOR sin requisición asociada |
| CA-010-1 | Una orden EMITIDA con 100 unidades pendientes | Se reciben 60 unidades aceptadas al precio de la orden | La línea queda con 40 pendientes, la orden pasa a PARCIALMENTE_RECIBIDA y se registra una entrada de 60 en inventario |
| CA-010-2 | La misma orden | Se reciben 41 unidades con tolerancia 0 % | El sistema rechaza el registro por exceder lo pendiente |
| CA-010-3 | Una línea con precio de recepción distinto del de la orden | Se registra la recepción | La recepción queda EN_REVISION y no se aplica hasta que otro usuario de Compras la autorice |
| CA-010-4 | Unidades marcadas RECHAZADA | Se confirma la recepción | Esas unidades no generan entrada de inventario y requieren motivo |
| CA-010-5 | La última línea pendiente se completa | Se confirma la recepción | La orden pasa a RECIBIDA |
| CA-011-1 | Unidades aceptadas de una recepción ya confirmada | Se registra la devolución | Se genera una salida de inventario por devolución y un asiento con cargo a Proveedores y abono a Inventarios e IVA acreditable |
| CA-013-1 | Una recepción aceptada por 10 000 más IVA | Se confirma | Se crea una cuenta por pagar con vencimiento según las condiciones del proveedor y un asiento con la trazabilidad hacia la recepción |
| CA-013-2 | Una cuenta por pagar creada | Se consulta el asiento | Se puede navegar de la recepción a la orden de compra, la requisición y el asiento |

### 4.3 Módulo de Inventario

![Figura 3. Casos de uso de Inventario](../../diagrams/rendered/casos-uso/inventario.png)

*Figura 3. Casos de uso de Inventario (`diagrams/plantuml/casos-uso/inventario.puml`).*

#### 4.3.1 Tipos de movimiento

El enunciado menciona entradas, salidas y ajustes [P2], pero el esquema conceptual solo define tipo "entrada/salida" [BD]. Para resolverlo, cada movimiento tiene un **tipo** (ENTRADA o SALIDA) y un **motivo**:

| Motivo | Tipo | Origen |
|---|---|---|
| COMPRA (recepción) | ENTRADA | Explícito |
| VENTA (remisión) | SALIDA | Explícito |
| AJUSTE_POSITIVO | ENTRADA | Explícito |
| AJUSTE_NEGATIVO | SALIDA | Explícito |
| DEVOLUCION_COMPRA | SALIDA | Derivado |

#### 4.3.2 Requisitos

| ID | Requisito | Pri. | Origen | Dependencias | Componentes |
|---|---|---|---|---|---|
| RF-014 | El sistema registrará cada entrada, salida y ajuste de inventario en tiempo real, con producto, almacén, tipo, motivo, cantidad, fecha, usuario y documento de origen | Must | Explícito [P2] | RF-001, RF-005 | VAL, AUD, CRUD |
| RF-014.1 | El sistema permitirá consultar la existencia por producto y almacén, y el historial de movimientos de un producto (kardex) | Must | Derivado de "trazabilidad de movimientos" [P2] | RF-014 | BUS, REP |
| RF-014.2 | El sistema calculará la existencia disponible como existencia física menos existencia reservada | Must | Derivado (DA-19) | RF-014, RF-021 | VAL |
| RF-015 | El sistema permitirá registrar ajustes de inventario con motivo obligatorio | Must | Explícito [MOD, P2] | RF-014 | VAL, AUD |
| RF-016 | El sistema permitirá crear y capturar conteos cíclicos por almacén y clase ABC, comparar contra la existencia del sistema y generar ajustes por las diferencias | Should | Explícito [MOD] | RF-014, RF-015, RF-018 | BUS, AUD, VAL |
| RF-017 | El sistema generará alertas de stock bajo y de stock obsoleto | Must | Explícito [P2, MOD] | RF-014 | NOT, BUS |
| RF-018 | El sistema calculará la rotación de inventario y la clasificación ABC según las definiciones de la sección 1.3 | Should | Explícito [P2, MOD] | RF-014 | REP, BUS |
| RF-019 | El sistema permitirá identificar los productos por su SKU leído con un lector de código de barras tipo teclado, y generará etiquetas Code128 imprimibles en PDF | Should | Explícito [P2] | RF-001 | VAL |

**Relación con RF-041.** El enunciado menciona el análisis ABC dos veces (Inventario y Reportería). RF-018 es el cálculo y RF-041 es su presentación en Reportería sobre el mismo servicio. No se implementan dos veces.

#### 4.3.3 Reglas específicas

| ID | Regla | Origen |
|---|---|---|
| RN-I01 | La existencia se controla por producto y almacén | Derivado (DA-21) |
| RN-I02 | No se permite una salida que deje la existencia en negativo | Derivado (DA-20) |
| RN-I03 | Los movimientos son inmutables: no se editan ni se eliminan; una corrección se hace con un movimiento contrario | Derivado (DA-20), coherente con RN-001 [OBJ] |
| RN-I04 | Existencia disponible = existencia física − existencia reservada | Derivado (DA-19) |
| RN-I05 | La reserva se crea al confirmar una orden de venta; la salida se registra al emitir la remisión | Derivado (DA-19) |
| RN-I06 | Un ajuste exige motivo; si su valor supera un monto configurable (por defecto, 5 000), queda pendiente hasta que lo autorice otro usuario con rol autorizador | Derivado |
| RN-I07 | Una alerta de stock bajo se genera una sola vez y permanece activa hasta que la existencia se recupere | Derivado |
| RN-I08 | Un producto es obsoleto si no tiene salidas en el plazo configurado (por defecto, 180 días) | Definición, sección 1.3 |
| RN-I09 | Frecuencia sugerida de conteo cíclico: clase A cada 30 días, B cada 90 y C cada 180; configurable | Derivado de práctica común |
| RN-I10 | Los movimientos concurrentes sobre el mismo producto y almacén se serializan con bloqueo pesimista de la fila de existencia, además de bloqueo optimista por versión | Derivado |

#### 4.3.4 Criterios de aceptación

| ID | Dado | Cuando | Entonces |
|---|---|---|---|
| CA-014-1 | Un producto con existencia 50 en el almacén A | Se registra una salida de 10 por venta | La existencia queda en 40 y el movimiento guarda producto, almacén, tipo, motivo, cantidad, fecha, usuario y documento origen |
| CA-014-2 | Existencia 5 | Se intenta una salida de 8 | El sistema rechaza la operación y la existencia no cambia |
| CA-014-3 | Un movimiento ya registrado | Se intenta editarlo o borrarlo | El sistema lo impide; solo es posible un movimiento contrario |
| CA-014-4 | Dos salidas simultáneas de 30 sobre existencia 50 | Se procesan al mismo tiempo | Solo una se confirma; la otra se rechaza por existencia insuficiente |
| CA-014.1-1 | Un producto con movimientos en dos almacenes | Se consulta su kardex | Se listan todos los movimientos en orden cronológico, con saldo acumulado y su documento origen |
| CA-014.2-1 | Existencia física 40 y reserva de 15 | Se consulta la disponibilidad | Muestra existencia disponible 25 |
| CA-014.2-2 | Disponible 25 | Se intenta confirmar una orden de venta por 30 | El sistema rechaza la confirmación por disponibilidad insuficiente |
| CA-015-1 | Un ajuste sin motivo | Se intenta guardar | El sistema exige el motivo |
| CA-015-2 | Un ajuste negativo válido | Se confirma | Se registra una salida con motivo AJUSTE_NEGATIVO y se genera el asiento correspondiente |
| CA-015-3 | Un ajuste que supera el monto configurado | Lo registra un almacenista | Queda pendiente hasta que un rol superior lo autorice |
| CA-016-1 | Un almacén con existencias | Se crea un conteo de clase A | El conteo incluye los productos indicados con la existencia del sistema de cada uno |
| CA-016-2 | Un conteo capturado con diferencia | Se cierra | Se genera un ajuste por cada diferencia, que no se aplica hasta ser autorizado |
| CA-017-1 | Un producto con umbral 20 | La existencia llega a 20 | Se genera una alerta de stock bajo y una notificación en la aplicación |
| CA-017-2 | La alerta activa | Baja a 15 | No se genera una segunda alerta |
| CA-017-3 | Un producto sin salidas hace 181 días | Corre la evaluación de obsolescencia | El producto aparece en la lista de stock obsoleto |
| CA-018-1 | Un conjunto de productos con consumo anual conocido | Se calcula la clasificación | A acumula 80 % del valor, B el siguiente 15 % y C el 5 % restante |
| CA-018-2 | Costo de ventas de 120 000 e inventario promedio de 30 000 | Se calcula la rotación | El resultado es 4 y 91.25 días de inventario |
| CA-019-1 | Un lector de códigos de barras tipo teclado | Se escanea un SKU en la búsqueda de productos | El producto se identifica por su SKU |
| CA-019-2 | Un producto existente | Se solicita su etiqueta | Se genera un PDF imprimible con el código de barras Code128 del SKU |

---

### 4.4 Módulo de Ventas

![Figura 4. Casos de uso de Ventas](../../diagrams/rendered/casos-uso/ventas.png)

*Figura 4. Casos de uso de Ventas (`diagrams/plantuml/casos-uso/ventas.puml`).*

#### 4.4.1 Estados

| Entidad | Estados | Origen |
|---|---|---|
| Cotización | BORRADOR, VIGENTE, ACEPTADA, VENCIDA, CANCELADA | Derivado |
| Orden de venta | BORRADOR, CONFIRMADA, REMITIDA, FACTURADA, CANCELADA | Derivado |
| Factura | EMITIDA, PARCIAL, PAGADA (VENCIDA se calcula por fecha) | Derivado |

#### 4.4.2 Requisitos

| ID | Requisito | Pri. | Origen | Dependencias | Componentes |
|---|---|---|---|---|---|
| RF-020 | El sistema permitirá crear cotizaciones con fecha de vigencia, hacerlas vigentes, cancelarlas o vencerlas, y convertirlas en órdenes de venta | Should | Explícito [MOD], detalle derivado | RF-003, RF-022 | CRUD, VAL, BUS, REP |
| RF-021 | El sistema creará órdenes de venta a partir de una cotización vigente y permitirá confirmarlas, con trazabilidad hacia la cotización de origen, el canal y el vendedor | Must | Explícito [MOD, BD] | RF-003, RF-022, RF-025 | CRUD, VAL, BUS, AUD, REP |
| RF-022 | El sistema verificará en tiempo real la disponibilidad de cada línea al confirmar la orden y conservará el precio cotizado | Must | Explícito [P3] | RF-001, RF-014.2 | VAL |
| RF-023 | El sistema generará la remisión de una orden confirmada y, con ella, la factura de forma automática, como documentos internos con numeración consecutiva por tipo | Must | Explícito [P3] | RF-021, RF-014 | REP, AUD |
| RF-024 | El sistema calculará automáticamente impuestos y descuentos por línea y los totales del documento | Must | Explícito [P3] | RF-021 | VAL |
| RF-025 | El sistema controlará el crédito de cada cliente: calculará el crédito disponible y rechazará la confirmación de órdenes que lo excedan | Must | Explícito [MOD, P3] | RF-003, RF-025.1 | VAL, AUD, NOT |
| RF-025.1 | El sistema registrará los pagos de clientes (total o parcial) con medio y fecha, los aplicará a facturas y generará el asiento correspondiente | Must | Explícito [BD, P3] | RF-023, RF-029 | VAL, AUD, REP |

#### 4.4.3 Reglas específicas

| ID | Regla | Origen |
|---|---|---|
| RN-V01 | El precio de una línea se fija al capturar la cotización, se conserva en la orden y no cambia después | Derivado |
| RN-V02 | No se confirma una línea si la existencia disponible es menor que la cantidad pedida; no hay entregas parciales ni pendientes | DA-23 |
| RN-V03 | La confirmación de la orden reserva la existencia; la remisión registra la salida de inventario | DA-19 |
| RN-V04 | Cálculo por línea: subtotal = cantidad × precio; descuento = subtotal × porcentaje; base = subtotal − descuento; IVA = base × tasa del producto; total = base + IVA | Derivado, DA-25 |
| RN-V05 | El descuento se captura por línea como porcentaje | Derivado |
| RN-V06 | Crédito disponible = límite − saldo pendiente (facturas no pagadas y órdenes confirmadas sin facturar). Si el total de la orden lo excede o el cliente está inactivo, no se confirma | Definición, sección 1.3 |
| RN-V08 | La remisión la emite Almacén o Ventas; la factura se genera automáticamente al emitir la remisión, una factura por remisión. Finanzas puede generarla desde la remisión si aún no existe | Derivado |
| RN-V10 | Las facturas y los pagos registrados no se editan ni eliminan | DA-24 |
| RN-V11 | Fecha de vencimiento de la factura = fecha de emisión + plazo de crédito del cliente | Derivado |

#### 4.4.4 Criterios de aceptación

| ID | Dado | Cuando | Entonces |
|---|---|---|---|
| CA-020-1 | Una cotización vigente | El ejecutivo la convierte | Se crea una orden de venta en BORRADOR con las mismas líneas y la cotización pasa a ACEPTADA |
| CA-020-2 | Una cotización cuya fecha de vigencia ya pasó | Se intenta convertir | El sistema lo rechaza; la cotización puede marcarse VENCIDA |
| CA-021-1 | Una orden en BORRADOR con disponibilidad y crédito suficientes | Se confirma | Pasa a CONFIRMADA y reserva las existencias |
| CA-021-2 | Una orden CONFIRMADA | Se registra su remisión | Pasa a REMITIDA y se registra la salida de inventario |
| CA-021-3 | Una orden confirmada | Se consulta | Muestra la cotización de origen, el canal y el vendedor |
| CA-022-1 | Un producto con disponible 25 | Se confirma una orden con una línea de 30 | El sistema rechaza la confirmación por disponibilidad insuficiente |
| CA-022-2 | Un producto cuyo precio cambia después de confirmar el pedido | Se consulta el pedido | El precio de la línea no cambia |
| CA-023-1 | Una orden CONFIRMADA | Se emite la remisión | Se genera automáticamente una factura con numeración consecutiva, una por remisión |
| CA-023-2 | Dos facturas generadas seguidas | Se comparan sus números | Son consecutivos y no se repiten |
| CA-024-1 | 10 piezas a 100 con IVA 16 % | Se calcula la línea | Subtotal 1 000, IVA 160, total 1 160 |
| CA-024-2 | La misma línea con 5 % de descuento | Se calcula | Base 950, IVA 152, total 1 102 |
| CA-025-1 | Un cliente con límite 50 000 y saldo 40 000 | Se intenta confirmar una orden de 12 000 | El sistema rechaza la confirmación por exceder el crédito |
| CA-025-2 | El mismo cliente | Se confirma una orden de 9 000 | Se confirma y el crédito disponible queda en 1 000 |
| CA-025.1-1 | Una factura de 11 600 | Se registra un pago de 5 000 por transferencia | La factura pasa a PARCIAL con saldo 6 600 y se genera el asiento del cobro |
| CA-025.1-2 | La misma factura con saldo 6 600 | Se registra un pago de 7 000 | El sistema rechaza el pago por exceder el saldo |

#### 4.4.5 Eventos que Ventas publica

| Evento | Consumidores | Efecto |
|---|---|---|
| OrdenConfirmada | Inventario | Aviso de la confirmación; la reserva se hace en la misma operación con una llamada a Inventario |
| RemisionEmitida | Ventas, Contabilidad | Generación de la factura y asiento de costo de ventas; la salida se registra en la misma operación con una llamada a Inventario |
| FacturaEmitida | Contabilidad | Asiento de venta |
| PagoRegistrado | Contabilidad | Asiento de cobro |

### 4.5 Módulo de Contabilidad

![Figura 5. Casos de uso de Contabilidad](../../diagrams/rendered/casos-uso/contabilidad.png)

*Figura 5. Casos de uso de Contabilidad (`diagrams/plantuml/casos-uso/contabilidad.puml`).*

#### 4.5.1 Catálogo mínimo de cuentas

El catálogo se precarga con las migraciones de la base de datos. Contabilidad y Finanzas pueden ampliarlo desde RF-028.

| Código | Cuenta | Tipo | Naturaleza |
|---|---|---|---|
| 1101 | Bancos y caja | Activo | Deudora |
| 1102 | Clientes | Activo | Deudora |
| 1103 | Inventarios | Activo | Deudora |
| 1104 | IVA acreditable | Activo | Deudora |
| 2101 | Proveedores | Pasivo | Acreedora |
| 2102 | IVA trasladado | Pasivo | Acreedora |
| 2103 | Retenciones e impuestos por pagar | Pasivo | Acreedora |
| 2104 | Sueldos y salarios por pagar | Pasivo | Acreedora |
| 3101 | Capital Social | Capital | Acreedora |
| 3102 | Resultados de ejercicios anteriores | Capital | Acreedora |
| 3103 | Resultado del ejercicio | Capital | Acreedora |
| 4101 | Ventas | Ingresos | Acreedora |
| 5101 | Costo de ventas | Costos | Deudora |
| 5102 | Mermas y ajustes de inventario | Costos | Deudora |
| 6101 | Sueldos y prestaciones | Gastos | Deudora |
| 6102 | Gastos operativos | Gastos | Deudora |

El saldo inicial se registra con un asiento manual de apertura (por ejemplo, cargo a Bancos y caja y abono a Capital social).

#### 4.5.2 Asientos automáticos

El enunciado define la tabla `asientos_contables` con una cuenta, un debe y un haber por registro. El equipo lo modela con **encabezado y partidas** para garantizar la partida doble (DA-26).

| Evento | Cargo (debe) | Abono (haber) | Origen |
|---|---|---|---|
| Recepción de compra aceptada | Inventarios; IVA acreditable | Proveedores | RF-013 |
| Devolución a proveedor | Proveedores | Inventarios; IVA acreditable | RF-011 |
| Remisión de venta (costo) | Costo de ventas | Inventarios | RF-023 |
| Factura de venta | Clientes | Ventas; IVA trasladado | RF-023 |
| Pago de cliente | Bancos y caja | Clientes | RF-025.1 |
| Ajuste negativo de inventario | Mermas y ajustes de inventario | Inventarios | RF-015 |
| Ajuste positivo de inventario | Inventarios | Mermas y ajustes de inventario | RF-015 |

#### 4.5.3 Requisitos

| ID | Requisito | Pri. | Origen | Dependencias | Componentes |
|---|---|---|---|---|---|
| RF-028 | El sistema mantendrá el plan de cuentas jerárquico, con código, nombre, tipo, naturaleza y nivel; solo las cuentas de detalle reciben movimientos | Must | Explícito [MOD] | — | CRUD, VAL, BUS, AUD |
| RF-029 | El sistema generará automáticamente los asientos de las transacciones operativas, según la tabla 4.5.2, dentro de la misma transacción que las origina | Must | Explícito [P4] | RF-028, RF-013, RF-023 | VAL, AUD |
| RF-029.1 | El sistema permitirá registrar asientos manuales balanceados con descripción obligatoria | Should | Derivado | RF-028 | VAL, AUD |
| RF-029.2 | El sistema gestionará periodos contables mensuales, con cierre y reapertura; un periodo cerrado no admite asientos | Must | Derivado | RF-029 | VAL, AUD |
| RF-029.3 | El sistema valuará el inventario y el costo de ventas con costo promedio ponderado, recalculado en cada entrada | Must | Derivado (DA-26) | RF-014, RF-029 | VAL |
| RF-030 | El sistema ofrecerá el mayor general: movimientos y saldo por cuenta, con filtro por periodo | Must | Explícito [MOD] | RF-029 | BUS, REP |
| RF-031 | El sistema ofrecerá el balance de prueba en tiempo real | Must | Explícito [P4, MOD] | RF-029 | REP |
| RF-032 | El sistema generará automáticamente el Estado de Resultados, el Balance General y el Flujo de Caja | Must | Explícito [P4] | RF-030 | REP |
| RF-034 | El sistema permitirá navegar del documento fuente al asiento y del asiento al documento fuente | Must | Explícito [P4] | RF-029 | BUS, AUD |

#### 4.5.4 Reglas específicas

| ID | Regla | Origen |
|---|---|---|
| RN-F01 | Todo asiento cumple Σ debe = Σ haber; un asiento desbalanceado se rechaza | Derivado, DA-26 |
| RN-F02 | El asiento automático se registra en la misma transacción que el documento origen; si falla uno, fallan ambos | Derivado de RN-005 |
| RN-F03 | Los asientos no se editan ni eliminan; una corrección se hace con un contraasiento | Derivado de RN-001 |
| RN-F04 | Cada asiento guarda la referencia al documento origen (tipo, número e identificador) | Derivado de [BD] `referencia` y RN-001 |
| RN-F05 | Los asientos tienen numeración consecutiva | Derivado de [BD] `número` |
| RN-F06 | Un periodo cerrado no admite asientos; Finanzas lo cierra y Dirección lo reabre con motivo registrado en auditoría (el Administrador puede hacer ambas cosas) | Derivado, DA-28 |
| RN-F07 | Costo promedio nuevo = (existencia × costo actual + cantidad recibida × costo de recepción) ÷ (existencia + cantidad recibida) | DA-26 |
| RN-F08 | El Flujo de Caja usa el método directo: se clasifican los movimientos de Bancos y caja en cobros a clientes, pagos a proveedores, pagos de nómina y otros | Definición del equipo |
| RN-F09 | Balance General: Activo = Pasivo + Capital, incluido el resultado del ejercicio | Estándar contable |
| RN-F13 | Solo Finanzas (y el Administrador) registra asientos manuales y contraasientos | Derivado, DA-28 |

#### 4.5.5 Criterios de aceptación

| ID | Dado | Cuando | Entonces |
|---|---|---|---|
| CA-028-1 | Un código de cuenta ya existente | Se intenta repetir | El sistema lo rechaza |
| CA-028-2 | Una cuenta de nivel superior (no de detalle) | Se intenta registrar un movimiento | El sistema lo rechaza |
| CA-028-3 | Una cuenta activa | Se da de baja | Queda inactiva y deja de aceptar movimientos |
| CA-029-1 | Una recepción aceptada de 10 000 más IVA de 1 600 | Se confirma | Asiento con cargo a Inventarios 10 000 e IVA acreditable 1 600, y abono a Proveedores 11 600 |
| CA-029-2 | Una factura de 1 160 (base 1 000, IVA 160) | Se emite | Asiento con cargo a Clientes 1 160, y abono a Ventas 1 000 e IVA trasladado 160 |
| CA-029-3 | Una remisión cuyo costo es 700 | Se emite | Asiento con cargo a Costo de ventas 700 y abono a Inventarios 700 |
| CA-029-4 | Un pago de cliente de 5 000 | Se registra | Asiento con cargo a Bancos y caja 5 000 y abono a Clientes 5 000 |
| CA-029-5 | Un fallo al generar el asiento de una recepción | Se confirma la recepción | Ni la recepción ni la entrada de inventario quedan registradas |
| CA-029-6 | Un asiento cuyo debe y haber no coinciden | Se intenta guardar | El sistema lo rechaza |
| CA-029.1-1 | Un asiento manual sin descripción | Se intenta guardar | El sistema exige la descripción |
| CA-029.1-2 | Un usuario sin el rol de Finanzas | Intenta registrar un asiento manual | El sistema responde con acceso denegado |
| CA-029.2-1 | Un periodo cerrado | Se intenta registrar un asiento con fecha en ese periodo | El sistema lo rechaza |
| CA-029.2-2 | Un periodo cerrado | Dirección lo reabre con motivo | El periodo vuelve a estar abierto y la reapertura queda en auditoría |
| CA-029.3-1 | Existencia de 10 a costo 100 | Se recibe una entrada de 10 a 120 | El costo promedio queda en 110 |
| CA-029.3-2 | Costo promedio 110 | Se remiten 5 piezas | El costo de ventas es 550 |
| CA-030-1 | Una cuenta con movimientos en dos periodos | Se consulta el mayor del segundo periodo | Muestra saldo inicial, movimientos y saldo final del periodo |
| CA-031-1 | Asientos registrados | Se consulta el balance de prueba | La suma de saldos deudores es igual a la de saldos acreedores |
| CA-031-2 | Un asiento recién generado | Se consulta el balance de prueba | El asiento ya está reflejado en menos de 2 segundos |
| CA-032-1 | Ventas 100 000, costo de ventas 70 000 y gastos 10 000 | Se genera el Estado de Resultados | Utilidad del periodo de 20 000 |
| CA-032-2 | Un ejercicio con asientos registrados | Se genera el Balance General | Activo = Pasivo + Capital |
| CA-032-3 | Cobros de 60 000 y pagos de 25 000 en el periodo | Se genera el Flujo de Caja | La variación neta es de 35 000 y coincide con el cambio del saldo de Bancos y caja |
| CA-034-1 | Una factura con asiento | Se consulta el asiento desde la factura y viceversa | Se navega en ambos sentidos |
| CA-034-2 | Cualquier asiento automático | Se consulta | Muestra su referencia al documento origen |

### 4.6 Submódulo Nómina y RR. HH.

#### 4.6.1 Requisitos

| ID | Requisito | Pri. | Origen | Dependencias | Componentes |
|---|---|---|---|---|---|
| RF-038 | El sistema generará el reporte de costos de personal por departamento y periodo (REP-15) | Could | Explícito [P5] | RF-040 | REP |

#### 4.6.2 Reglas específicas

| ID | Regla | Origen |
|---|---|---|
| RN-H08 | Costo de personal por departamento = percepciones, deducciones y neto de los recibos de nómina del periodo | Definición del equipo |

#### 4.6.3 Criterios de aceptación

| ID | Dado | Cuando | Entonces |
|---|---|---|---|
| CA-038-1 | Recibos de nómina de dos departamentos en el periodo | Se consulta el reporte REP-15 | Muestra el costo de cada departamento |

### 4.7 Módulo de Reportería

![Figura 6. Casos de uso de Reportería](../../diagrams/rendered/casos-uso/reporteria.png)

*Figura 6. Casos de uso de Reportería (`diagrams/plantuml/casos-uso/reporteria.puml`).*

#### 4.7.1 Requisitos

| ID | Requisito | Pri. | Origen | Dependencias | Componentes |
|---|---|---|---|---|---|
| RF-039 | El sistema ofrecerá dashboards por rol con los indicadores de la tabla 4.7.3, filtrables por periodo | Must | Explícito [MOD, OBJ] | Todos los módulos | REP, AUT |
| RF-040 | El sistema ofrecerá un generador de reportes parametrizables, con los reportes de la tabla 4.7.2, exportables a PDF y CSV | Must | Explícito [MOD] | Todos los módulos | REP, BUS, AUT |
| RF-041 | El sistema presentará el análisis ABC con la misma lógica de cálculo de RF-018 | Should | Explícito [MOD] | RF-018 | REP |
| RF-042 | El sistema calculará la rentabilidad por cliente | Should | Explícito [MOD] | RF-021, RF-023 | REP |
| RF-043 | El sistema calculará el margen operativo por periodo | Should | Explícito [MOD] | RF-032 | REP |

#### 4.7.2 Catálogo de reportes

Todos los reportes reciben un rango de fechas (desde y hasta) y se exportan a PDF y CSV.

| ID | Reporte | Contenido | Roles con acceso | Requisito de origen |
|---|---|---|---|---|
| REP-01 | Ventas por cliente | Facturación, cobranza y saldo pendiente por cliente | ADMIN, DIRECCIÓN, VENTAS, FINANZAS, AUDITOR | RF-021, RF-025.1 |
| REP-02 | Antigüedad de saldos por cobrar | Cartera vencida por tramos de antigüedad | ADMIN, DIRECCIÓN, FINANZAS, CONTABILIDAD, VENTAS, AUDITOR | RF-025.1 |
| REP-03 | Rotación de inventario | Existencia, unidades desplazadas, valorización e índice de rotación | ADMIN, DIRECCIÓN, ALMACÉN, LOGÍSTICA, COMPRAS, FINANZAS, AUDITOR | RF-018 |
| REP-04 | Balance de prueba | Saldos iniciales, cargos, abonos y saldos finales por cuenta | ADMIN, DIRECCIÓN, FINANZAS, CONTABILIDAD, AUDITOR | RF-031 |
| REP-05 | Estado de resultados | Ingresos, costos y gastos del periodo | ADMIN, DIRECCIÓN, FINANZAS, CONTABILIDAD, AUDITOR | RF-032, RF-043 |
| REP-06 | Balance general | Activos, pasivos y capital a la fecha de corte | ADMIN, DIRECCIÓN, FINANZAS, CONTABILIDAD, AUDITOR | RF-032 |
| REP-07 | Flujo de caja (método directo) | Entradas y salidas de efectivo por categoría | ADMIN, DIRECCIÓN, FINANZAS, CONTABILIDAD, AUDITOR | RF-032 |
| REP-08 | Antigüedad de cuentas por pagar | Obligaciones con proveedores por vencimiento | ADMIN, DIRECCIÓN, FINANZAS, CONTABILIDAD, COMPRAS, AUDITOR | RF-013 |
| REP-09 | Compras por proveedor | Órdenes de compra emitidas y monto acumulado por proveedor | ADMIN, DIRECCIÓN, COMPRAS, FINANZAS, AUDITOR | RF-009 |
| REP-10 | Órdenes de venta del periodo | Pedidos de venta por canal y estado | ADMIN, DIRECCIÓN, VENTAS, ALMACÉN, FINANZAS, AUDITOR | RF-021 |
| REP-11 | Cotizaciones por estado | Cotizaciones emitidas y convertidas | ADMIN, DIRECCIÓN, VENTAS, AUDITOR | RF-020 |
| REP-12 | Existencias valorizadas por almacén | Existencia física, reservada, costo promedio y valor por almacén | ADMIN, DIRECCIÓN, ALMACÉN, LOGÍSTICA, FINANZAS, CONTABILIDAD, AUDITOR | RF-014.1, RF-029.3 |
| REP-13 | Alertas activas de inventario | Productos con alertas activas | ADMIN, DIRECCIÓN, ALMACÉN, LOGÍSTICA, COMPRAS, AUDITOR | RF-017 |
| REP-14 | Movimientos de inventario del periodo | Entradas, salidas y ajustes | ADMIN, DIRECCIÓN, ALMACÉN, LOGÍSTICA, AUDITOR | RF-014 |
| REP-15 | Nómina por departamento | Percepciones, deducciones y neto por departamento | DIRECCIÓN, RR. HH. | RF-038 |
| REP-16 | Bitácora de auditoría del periodo | Eventos auditados por entidad y tipo de acción | ADMIN, DIRECCIÓN, AUDITOR | RF-045 |

#### 4.7.3 Indicadores de los dashboards

Cada usuario ve el dashboard de su rol, filtrado por periodo.

| Roles | Indicadores |
|---|---|
| Administrador, Dirección | Ventas netas del periodo (sin IVA), total facturado (con IVA), cobranza del periodo, utilidad neta contable, cartera vencida por cobrar, cuentas por pagar pendientes, valor total del inventario y órdenes de compra activas |
| Finanzas, Contabilidad | Efectivo en bancos y caja, ventas netas, total facturado, saldo por cobrar a clientes, cartera vencida, cuentas por pagar pendientes, resultado neto del periodo y asientos registrados |
| Ventas | Ventas netas, total facturado, facturas emitidas, cobranza del periodo, saldo pendiente por cobrar, órdenes de venta activas y cotizaciones en seguimiento |
| Compras | Monto en órdenes de compra, órdenes de compra activas, requisiciones pendientes, recepciones confirmadas y cuentas por pagar pendientes |
| Almacén, Logística | Valor total del inventario, unidades disponibles, alertas activas de stock y movimientos del periodo |
| RR. HH. | Empleados activos y nómina neta del periodo |
| Auditor | Eventos registrados en auditoría, asientos del periodo, ventas netas conciliadas y alertas operativas activas |

#### 4.7.4 Reglas específicas

| ID | Regla | Origen |
|---|---|---|
| RN-R01 | Todo dashboard o reporte respeta los permisos del rol (tabla 4.8.1) | Derivado de RF-044 |
| RN-R02 | Las cifras de un reporte deben coincidir con las de su módulo fuente (conciliación) | Derivado de OE-04 |
| RN-R03 | Los datos de un dashboard se calculan al consultarlos, con caché de hasta 60 segundos | Definición de "tiempo real", sección 1.3 |
| RN-R04 | Rentabilidad por cliente = Σ (ingreso neto − costo de ventas) de sus facturas; margen del cliente = rentabilidad ÷ ingreso neto | Definición, sección 1.3 |
| RN-R05 | Todo reporte puede exportarse a PDF y CSV y lleva fecha de generación, parámetros y usuario solicitante | Derivado |

#### 4.7.5 Criterios de aceptación

| ID | Dado | Cuando | Entonces |
|---|---|---|---|
| CA-039-1 | Un usuario con rol de Compras | Abre su dashboard | Ve los indicadores de Compras y no los de Contabilidad |
| CA-039-2 | Facturas emitidas en el periodo | Se compara la cifra de ventas netas del dashboard con la suma de facturas | Coinciden |
| CA-039-3 | Un dashboard con datos de un mes | Se carga | Responde en menos de 5 segundos |
| CA-040-1 | Un reporte con rango de fechas inválido (fin anterior al inicio) | Se intenta generar | El sistema lo rechaza con un mensaje claro |
| CA-040-2 | Un reporte generado | Se exporta | Se descarga en PDF y en CSV con las mismas cifras |
| CA-040-3 | Un usuario sin permiso sobre un reporte | Intenta generarlo | El sistema responde con acceso denegado |
| CA-040-4 | Un reporte con parámetros | Se genera | Incluye fecha, parámetros y usuario |
| CA-041-1 | Los mismos datos que en RF-018 | Se consulta el ABC en Reportería | La clasificación coincide con la de Inventario |
| CA-042-1 | Un cliente con ingreso neto de 100 000 y costo de ventas de 80 000 | Se consulta su rentabilidad | Rentabilidad de 20 000 y margen de 20 % |
| CA-043-1 | Ventas netas de 100 000 y utilidad operativa de 15 000 | Se consulta el margen operativo | El resultado es 15 % |

### 4.8 Módulo de Seguridad

![Figura 7. Casos de uso de Seguridad](../../diagrams/rendered/casos-uso/seguridad.png)

*Figura 7. Casos de uso de Seguridad (`diagrams/plantuml/casos-uso/seguridad.puml`).*

#### 4.8.1 Roles y matriz de permisos

Claves: **C** consulta, **E** captura y edita, **A** autoriza, **—** sin acceso. La matriz refleja las anotaciones `@PreAuthorize` de cada endpoint; una consulta sin anotación está disponible para todo usuario autenticado.

| Área | ADMIN | DIRECCIÓN | COMPRAS | LOGÍSTICA | ALMACÉN | VENTAS | CONTABILIDAD | FINANZAS | RR. HH. | AUDITOR |
|---|---|---|---|---|---|---|---|---|---|---|
| Productos, líneas, proveedores y almacenes | E | C | E | C | C | C | C | C | C | C |
| Clientes | E | C | C | C | C | E | C | C | C | C |
| Requisiciones | E·A | C | E·A | C | E | C | C | C | C | C |
| Órdenes de compra | E | C | E | C | C | C | C | C | C | C |
| Recepciones y devoluciones | E·A | C | E·A (diferencia de precio) | C | E | C | C | C | C | C |
| Existencias, kardex y movimientos | C | C | C | C | C | C | — | C | — | C |
| Ajustes de inventario | E·A | C·A | E·A | E | E | — | — | C·A | — | C |
| Alertas y conteos cíclicos | E | C | E (alertas) | E | E | — | — | — | — | C |
| Etiquetas de productos | E | — | E | E | E | — | — | — | — | — |
| Cotizaciones y órdenes de venta | E | C | C | C | C | E | C | C | C | C |
| Remisiones | E | C | C | C | E | E | C | C | C | C |
| Facturas y pagos de clientes | E | C | — | — | — | C | — | E | — | C |
| Plan de cuentas | E | C | — | — | — | — | E | E | — | C |
| Asientos, consultas y estados financieros | E | C | — | — | — | — | C | E | — | C |
| Periodos contables | E·A | C·A (reabrir) | — | — | — | — | C | E (cerrar) | — | C |
| Análisis ABC, rotación, rentabilidad y margen | C | C | C (ABC y rotación) | — | C (ABC y rotación) | C (rentabilidad) | — | C | — | C |
| Dashboards y reportes | C (todo) | C (todo) | C (su rol) | C (su rol) | C (su rol) | C (su rol) | C (su rol) | C (su rol) | C (su rol) | C (su rol) |
| Bitácora de auditoría | C | — | — | — | — | — | — | — | — | C |

#### 4.8.2 Requisitos

| ID | Requisito | Pri. | Origen | Dependencias | Componentes |
|---|---|---|---|---|---|
| RF-044 | El sistema controlará el acceso mediante roles y permisos según la matriz 4.8.1, verificándolos siempre en el servidor | Must | Explícito [MOD] | RF-046.1 | AUT |
| RF-044.1 | El sistema exigirá que quien captura una operación sujeta a autorización no pueda autorizarla (tabla 4.8.3) | Must | Derivado (DA-28) | RF-044 | AUT, VAL, AUD |
| RF-045 | El sistema registrará una bitácora de auditoría de las operaciones, con valores anteriores y nuevos, consultable por los roles Auditor y Administrador | Must | Explícito [MOD, BD] | RF-044 | AUD, BUS, REP |
| RF-046.1 | El sistema ofrecerá inicio de sesión, renovación y cierre de sesión con tokens JWT | Must | Explícito [F2, RNF] | — | AUT |

#### 4.8.3 Autorizaciones

El Administrador puede ejecutar todas las acciones de esta tabla.

| Acción | Captura | Autoriza | Regla relacionada |
|---|---|---|---|
| Aprobar o rechazar una requisición | Sistema, COMPRAS o ALMACÉN | COMPRAS | DA-16 |
| Diferencia de precio en una recepción | ALMACÉN o COMPRAS | Otro usuario de COMPRAS | RN-C07, RN-S11 |
| Ajuste de inventario sobre el monto configurado | ALMACÉN, LOGÍSTICA o COMPRAS | Otro usuario de FINANZAS, DIRECCIÓN o COMPRAS | RN-I06, RN-S11 |
| Ajuste derivado de un conteo cíclico | ALMACÉN o LOGÍSTICA | FINANZAS, DIRECCIÓN o COMPRAS | RF-016 |
| Cierre de periodo | — | FINANZAS (ejecuta) | RN-F06 |
| Reapertura de periodo | — | DIRECCIÓN, con motivo | RN-F06 |

#### 4.8.4 Reglas específicas

| ID | Regla | Origen |
|---|---|---|
| RN-S01 | La contraseña se almacena con BCrypt; nunca en texto plano | Definición de "autenticación robusta", sección 1.3 |
| RN-S02 | El token de acceso dura 15 minutos; el de renovación dura 7 días, rota en cada uso y se revoca al cerrar sesión | Ídem |
| RN-S03 | Tras 5 intentos fallidos de inicio de sesión, la cuenta se bloquea durante 15 minutos | Ídem |
| RN-S05 | El servidor verifica los permisos en cada petición, aunque la interfaz oculte la opción | Derivado de RF-044 |
| RN-S06 | La bitácora es de solo escritura: la aplicación solo inserta registros y no ofrece modificarlos ni eliminarlos | Derivado de RN-001 |
| RN-S07 | Se audita: alta, modificación y baja lógica de registros, autorizaciones, inicios de sesión exitosos y fallidos, y cierre o reapertura de periodos | Derivado de [BD] `auditoria` |
| RN-S08 | La bitácora nunca guarda contraseñas ni tokens | Derivado |
| RN-S10 | Cada usuario se vincula a un empleado o a un cliente según su tipo | Derivado |
| RN-S11 | Quien captura una operación no la autoriza | DA-28 |

#### 4.8.5 Criterios de aceptación

| ID | Dado | Cuando | Entonces |
|---|---|---|---|
| CA-044-1 | Un usuario con rol de Ventas | Llama directamente al servicio de asientos manuales | El servidor responde con acceso denegado |
| CA-044-2 | Un usuario con rol de Almacén | Abre el menú | No ve las opciones de Contabilidad |
| CA-044.1-1 | Un almacenista que capturó un ajuste sobre el monto configurado | Intenta autorizarlo | El sistema lo impide |
| CA-044.1-2 | Un ajuste capturado por un almacenista | Lo autoriza Finanzas | Se aplica, queda registrado quién lo autorizó y se genera su asiento |
| CA-045-1 | Un cliente con límite de crédito 50 000 | Ventas lo cambia a 60 000 | La bitácora guarda usuario, fecha, acción, valor anterior 50 000 y valor nuevo 60 000 |
| CA-045-2 | La bitácora | Se busca una operación para modificar o borrar un registro | La API no la ofrece; solo hay consulta |
| CA-045-3 | Un inicio de sesión fallido | Ocurre | Queda registrado con usuario y fecha |
| CA-045-4 | El rol Auditor | Filtra la bitácora por usuario y periodo | Obtiene los registros que coinciden |
| CA-046.1-1 | Credenciales válidas | El usuario inicia sesión | Recibe un token de acceso de 15 minutos y uno de renovación |
| CA-046.1-2 | Cinco intentos fallidos consecutivos | Se hace un sexto intento correcto | La cuenta está bloqueada y el intento se rechaza |
| CA-046.1-3 | Un token de acceso vencido | Se llama a un servicio | El servidor responde sin autorización |
| CA-046.1-4 | Un token de renovación | Se usa para renovar la sesión | Se emite un token nuevo y el anterior queda inválido |
| CA-046.1-5 | Una sesión activa | El usuario cierra sesión | El token de renovación se revoca |
| CA-046.1-6 | Un usuario desactivado | Intenta iniciar sesión | El sistema lo rechaza |

---

## 5. Requisitos no funcionales

Los RNF-001 a RNF-011 provienen del enunciado. Los RNF-013 a RNF-015 los añade el equipo para hacer verificables los anteriores. Cada uno indica su métrica y su método de verificación.

| ID | Requisito | Métrica o criterio | Verificación | Origen |
|---|---|---|---|---|
| RNF-001 | Disponibilidad | SLO de 99.5 % mensual (hasta 3.6 h de caída), con mantenimiento planificado de hasta 1 h incluido (DA-13) | Endpoint de salud del backend (`/actuator/health`) y verificación de salud de la base en Docker Compose | [Enunciado] |
| RNF-002 | Tiempo de respuesta de consultas | p95 < 2 s con 200 usuarios simultáneos | Prueba de carga con k6 | [Enunciado] |
| RNF-003 | Tiempo de respuesta de reportes | p95 < 5 s con 200 usuarios simultáneos | Prueba de carga con k6 | [Enunciado] |
| RNF-004 | Autenticación robusta | Cumple RN-S01 a RN-S03 | Pruebas de CA-046.1 | [Enunciado] |
| RNF-005 | Cifrado de datos sensibles | El salario se cifra en la aplicación con AES-GCM antes de guardarse; la clave se recibe por la variable de entorno `SALARIO_CIFRADO_KEY`. Las contraseñas se guardan como hash BCrypt y los tokens de renovación como hash | Revisión de configuración y prueba de que el campo sensible no es legible en la base | [Enunciado] |
| RNF-006 | Cumplimiento de regulaciones fiscales | Dentro del alcance (DA-09): registros inmutables y cálculo de IVA por línea; sin timbrado ni validez fiscal | Revisión de reglas RN-V04 y RN-V10 | [Enunciado], alcance del equipo |
| RNF-007 | Escalabilidad en usuarios | 200 usuarios simultáneos con tasa de errores < 1 % | Prueba de carga con k6 | [Enunciado] |
| RNF-008 | Mantenibilidad | Código documentado, componentes reutilizables, extensión sin modificar el núcleo; cumplimiento de reglas de capas | Revisión de código, pruebas de ArchUnit y matriz de componentes | [Enunciado] |
| RNF-009 | Extensibilidad de la arquitectura | Agregar un módulo no requiere cambiar los existentes, solo registrar sus eventos y permisos | Demostración con un módulo de ejemplo y revisión del SAD | [Enunciado] |
| RNF-010 | Reducción de errores humanos en 85 % | Todos los tipos de error enumerados en la tabla 5.1 tienen un control automático | Revisión de la tabla 5.1 con sus casos de prueba | [Enunciado], métrica del equipo |
| RNF-011 | Trazabilidad y auditoría de toda transacción | Cumple RF-045 y RN-S06 a RN-S08 | Pruebas de CA-045 | [Enunciado] |
| RNF-013 | Compatibilidad de navegadores | Últimas dos versiones de Chrome, Firefox y Edge | Prueba manual documentada | Derivado |
| RNF-014 | Localización | Interfaz y documentos en español; moneda MXN | Revisión de interfaz | Derivado, DA-25 |
| RNF-015 | Observabilidad | Registros de la aplicación y endpoints de salud accesibles | Revisión de configuración | Derivado de RNF-001 |

**Definiciones de medición.**
- *Consultas*: peticiones de lectura de listados y detalle. *Reportes*: generación de los reportes de la tabla 4.7.2.
- El entorno de medición es el de Docker Compose descrito en el SAD, con la base de datos precargada con un volumen de datos representativo.

### 5.1 Control de errores humanos (RNF-010)

El enunciado no da una línea base de errores. Por eso se mide la cobertura de controles sobre los tipos de error que el propio enunciado menciona.

| Tipo de error del enunciado | Control automático | Requisito | Prueba |
|---|---|---|---|
| Registros duplicados | SKU único y asignado por el sistema; identificador fiscal único | RF-001, RN-M01, RN-M08 | CA-001-1, CA-002-3 |
| Errores de captura | Validaciones en frontend y backend | Componente de Validación | CA-001-3, CA-040-1 |
| Desajustes de inventario | Movimientos inmutables y transaccionales; conteos cíclicos | RF-014, RF-016 | CA-014-3, CA-016-2 |
| Disponibilidad incorrecta al vender | Verificación en tiempo real con reservas | RF-022, RF-014.2 | CA-022-1, CA-014.2-2 |
| Recepción que no coincide con la orden | Verificación de cantidad, calidad y precio | RF-010 | CA-010-2, CA-010-3 |
| Desajuste entre ventas, inventario y finanzas | Asientos automáticos en la misma transacción | RF-029 | CA-029-1, CA-029-5 |
| Conciliación manual | Trazabilidad entre documento y asiento | RF-034 | CA-034-1 |

---

## 6. Reglas de negocio

### 6.1 Reglas del enunciado

| ID | Regla | Fuente | Módulos | Detalle en |
|---|---|---|---|---|
| RN-001 | Toda transacción debe quedar registrada, ser verificable y auditable | [OBJ] | Todos | RN-I03, RN-F03, RN-S06 |
| RN-002 | Cada producto tiene un código único (SKU) | [P2] | Gestión Maestra, Inventario | RN-M01 |
| RN-003 | La recepción se verifica contra la orden de compra en cantidad, calidad y precio | [P1] | Compras | RN-C06, RN-C07 |
| RN-004 | Se genera una requisición cuando el inventario baja del umbral mínimo | [P1] | Compras, Inventario | RN-C01, RN-C02, RF-001.2 |
| RN-005 | Los asientos contables se generan a partir de las transacciones operativas | [P4] | Contabilidad | RN-F01 a RN-F05 |
| RN-006 | Cada cliente tiene un límite de crédito y se conoce el crédito disponible | [BD, P3] | Ventas, Gestión Maestra | RN-V06 |
| RN-007 | La disponibilidad y el precio se verifican antes de confirmar un pedido | [P3] | Ventas, Inventario | RN-V01 a RN-V03 |

### 6.2 Reglas por módulo

| Prefijo | Módulo | Sección |
|---|---|---|
| RN-M | Gestión Maestra | 4.1.3 |
| RN-C | Compras | 4.2.3 |
| RN-I | Inventario | 4.3.3 |
| RN-V | Ventas | 4.4.3 |
| RN-F | Contabilidad | 4.5.4 |
| RN-H | Nómina y RR. HH. | 4.6.2 |
| RN-R | Reportería | 4.7.4 |
| RN-S | Seguridad | 4.8.4 |

### 6.3 Eventos de integración entre módulos

Los módulos publican eventos de dominio (patrón Observer) que otros módulos consumen sin que el productor los conozca (RNF-009). Las operaciones de inventario que acompañan a un documento (entrada por recepción, reserva al confirmar, salida por remisión o devolución) se hacen con llamadas directas a la fachada de Inventario, dentro de la misma transacción.

| Evento | Productor | Consumidores | Efecto |
|---|---|---|---|
| StockBajoDetectado | Inventario | Compras, Notificaciones | Requisición automática y notificación |
| OrdenCompraEmitida | Compras | — | Registro de la emisión |
| RecepcionConfirmada | Compras | Contabilidad, Notificaciones | Asiento de compra y notificación |
| DevolucionRegistrada | Compras | Contabilidad | Asiento de devolución |
| OrdenConfirmada | Ventas | Inventario | Aviso de la confirmación |
| RemisionEmitida | Ventas | Ventas, Contabilidad | Factura automática y asiento de costo de ventas |
| FacturaEmitida | Ventas | Contabilidad | Asiento de venta |
| PagoRegistrado | Ventas | Contabilidad | Asiento de cobro |
| AjusteAutorizado | Inventario | Contabilidad | Asiento de ajuste |
| PeriodoCerrado | Contabilidad | — | Registro del cierre |

Cuando un evento produce un asiento, ambos se confirman en la misma transacción (RN-F02). La bitácora de auditoría se registra de forma explícita en cada servicio.

---

## 7. Requisitos de datos (nivel conceptual)

Esta sección da el modelo conceptual. El modelo entidad-relación detallado y normalizado a 3FN está en `docs/database/modelo-er.md`, y los scripts de creación se versionan con Flyway.

### 7.1 Entidades

Origen: **E** = definida en el esquema conceptual del enunciado; **A** = agregada por el equipo para cubrir requisitos que el esquema no soporta.

| Entidad | Origen | Atributos clave (conceptuales) | Módulo |
|---|---|---|---|
| productos | E | SKU, descripción, precio, línea, proveedor principal, umbral mínimo, cantidad de reorden, stock de seguridad, tasa de IVA, estado | Gestión Maestra |
| lineas_producto | A | Código, nombre, nivel, línea padre | Gestión Maestra |
| proveedores | E | Nombre, contacto, dirección, condiciones de pago, estado | Gestión Maestra |
| historial_precios_proveedor | A | Proveedor, producto, precio, fecha, orden de origen | Gestión Maestra |
| clientes | E | Nombre, contacto, dirección, límite de crédito, plazo de crédito, zona de entrega, ejecutivo asignado, estado | Gestión Maestra |
| empleados | E | Datos personales, puesto, departamento, salario, fecha de ingreso, estado | Gestión Maestra |
| historial_empleado | A | Empleado, puesto, salario, vigencia | Gestión Maestra |
| almacenes | E | Código, ubicación, capacidad, estado | Gestión Maestra |
| rutas_entrega, zonas_entrega | A | Código, nombre, zonas, transportista | Gestión Maestra |
| requisiciones, detalles_requisicion | A | Número, producto, cantidad, estado, motivo | Compras |
| ordenes_compra | E | Número, proveedor, fecha, estado, total, requisición origen | Compras |
| detalles_oc | E | Orden, producto, cantidad, precio unitario | Compras |
| recepciones, detalles_recepcion | A | Número, orden, producto, cantidad, precio, estado de calidad | Compras |
| devoluciones_proveedor | A | Recepción, producto, cantidad, motivo | Compras |
| cuentas_por_pagar | A | Proveedor, recepción, monto, saldo, vencimiento, estado | Compras |
| pagos_proveedor | A | Cuenta por pagar, monto, fecha, medio | Compras |
| existencias | A | Producto, almacén, cantidad física, cantidad reservada, costo promedio | Inventario |
| movimientos_inventario | E | Almacén, producto, tipo, motivo, cantidad, fecha, usuario, documento origen | Inventario |
| conteos, detalles_conteo | A | Almacén, fecha, producto, cantidad contada, diferencia | Inventario |
| alertas | A | Tipo, producto, estado, fecha | Inventario |
| cotizaciones, detalles_cotizacion | A | Número, cliente, vigencia, estado | Ventas |
| ordenes_venta | E | Número, cliente, fecha, estado, total, canal, vendedor, cotización origen | Ventas |
| detalles_ov | E | Orden, producto, cantidad, precio unitario, descuento | Ventas |
| remisiones, detalles_remision | A | Número, orden, almacén, fecha | Ventas |
| facturas | E | Número, orden de venta, remisión, fecha, monto, impuestos, vencimiento, estado | Ventas |
| pagos | E | Cliente, factura, monto, fecha, medio | Ventas |
| envios | A | Orden, ruta, estado, fechas de estado | Ventas |
| cuentas_contables | A | Código, nombre, tipo, naturaleza, nivel, cuenta padre | Contabilidad |
| periodos_contables | A | Año, mes, estado | Contabilidad |
| asientos_contables | E | Número, fecha, descripción, referencia al documento origen, periodo | Contabilidad |
| partidas_asiento | A | Asiento, cuenta, debe, haber | Contabilidad |
| presupuestos | A | Departamento, mes, cuenta, monto | Contabilidad |
| periodos_nomina, recibos_nomina | A | Periodo, empleado, percepciones, descuentos, retención, neto, estado | Nómina |
| asistencias, vacaciones | A | Empleado, fecha, tipo, días | Nómina |
| usuarios, roles, permisos | A | Usuario, rol, vínculo con empleado o cliente, estado, intentos fallidos | Seguridad |
| tokens_renovacion | A | Usuario, token, vencimiento, estado | Seguridad |
| auditoria | E | Tabla de origen, registro, usuario, acción, fecha, valores anteriores, valores nuevos | Seguridad |
| notificaciones | A | Destinatario, canal, asunto, estado, fecha | Transversal |
| parametros_configuracion | A | Clave, valor, ámbito | Transversal |
| secuencias | A | Tipo de documento, siguiente número | Transversal |

### 7.2 Relaciones principales

- Un producto tiene un proveedor principal; un proveedor tiene muchos productos y un histórico de precios.
- Una orden de compra tiene muchas líneas y una o varias recepciones; puede originarse en una requisición.
- Una recepción genera movimientos de inventario, una cuenta por pagar y un asiento.
- Una existencia se identifica por producto y almacén; un movimiento actualiza una existencia.
- Una orden de venta pertenece a un cliente, tiene líneas, puede originarse en una cotización y genera remisiones; cada remisión genera una factura.
- Una factura tiene muchos pagos.
- Un asiento tiene dos o más partidas y referencia a su documento origen.
- Un usuario pertenece a uno o varios roles y se vincula a un empleado o a un cliente.
- Cada operación auditada genera un registro en la bitácora.

### 7.3 Reglas de datos

| ID | Regla |
|---|---|
| DAT-01 | Todas las tablas tienen clave primaria y las relaciones se protegen con claves foráneas |
| DAT-02 | El modelo cumple la tercera forma normal; cualquier excepción se justifica en el modelo ER (sección 8.2) |
| DAT-03 | Los importes monetarios usan tipos decimales exactos (nunca de punto flotante) |
| DAT-04 | Los registros maestros y transaccionales no se eliminan físicamente (RN-M02, RN-I03, RN-F03) |
| DAT-05 | Las restricciones de negocio básicas (valores no negativos, estados válidos, unicidad) se declaran también en la base de datos |
| DAT-06 | Las operaciones que involucran varias tablas son transaccionales |
| DAT-07 | Los scripts de creación e inicialización se versionan y reproducen la base desde cero (catálogo de cuentas, roles y parámetros) |
| DAT-08 | Las fechas se almacenan con zona horaria |

### 7.4 Refinamientos del modelo de datos

Al normalizar el modelo (`docs/database/modelo-er.md`) se hicieron los siguientes refinamientos sobre la sección 7.1. No agregan funcionalidades: dan soporte a requisitos que ya existen o evitan atributos derivados.

**Entidades agregadas**

| Tabla | Motivo | Requisito |
|---|---|---|
| `departamentos` | Catálogo para el "departamento" de empleados, presupuestos y costos de personal | RF-038 |
| `ajustes_inventario` | Un ajuste puede quedar pendiente de autorización antes de generar el movimiento | RF-015, RN-I06, CA-015-3 |
| `historial_estados_envio` | Fechas de cada estado del envío (grupo repetido) | — |
| `comisiones_vendedor` | Porcentaje de comisión configurable por vendedor | — |
| `dias_vacaciones_antiguedad` | Tabla configurable de días por antigüedad | — |
| `usuarios_roles`, `roles_permisos` | Tablas intermedias de relaciones muchos a muchos | RF-044 |
| `tokens_recuperacion` | Hash del enlace temporal de recuperación de contraseña | — |
| `autorizaciones` | Registro de quién solicita y quién autoriza una operación, con la restricción de que sean distintos | RN-S11 |

**Atributos que cambian de lugar o se derivan**

| Atributo de la sección 7.1 | Tratamiento |
|---|---|
| `empleados`: puesto, departamento y salario | Se guardan en `historial_empleado`, con su vigencia |
| `facturas`: orden de venta y estado | Se derivan de la remisión y de los pagos |
| `pagos`: cliente | Se deriva de la factura |
| `cuentas_por_pagar`: proveedor y saldo | Se derivan de la recepción, los pagos y las devoluciones; el estado se almacena |
| `envios`: fechas de estado | Pasan a `historial_estados_envio` |
| `asientos_contables`: cuenta, debe y haber | Pasan a `partidas_asiento` (DA-26) |
| `movimientos_inventario`: documento origen | Cuatro claves foráneas, de las que una es obligatoria |

---

## 8. Interfaces externas

### 8.1 Interfaces de usuario

| ID | Interfaz | Descripción |
|---|---|---|
| IU-01 | Aplicación web interna | Aplicación Angular para empleados, con menú según el rol, listados con búsqueda, filtros, paginación y ordenamiento, formularios con validación y dashboards |
| IU-03 | Documentación de la API | Swagger UI con la especificación OpenAPI 3 |

Requisitos comunes: interfaz en español (RNF-014), mensajes de error claros indicando el campo y el motivo, y compatibilidad con los navegadores de RNF-013.

### 8.2 Interfaces de hardware

| ID | Interfaz | Tratamiento |
|---|---|---|
| IH-01 | Lector de códigos de barras | Dispositivo USB que se comporta como teclado; la aplicación lo recibe en un campo de captura (DA-08) |
| IH-02 | Impresión de etiquetas y documentos | El sistema genera PDF imprimibles; no se maneja la impresora directamente |

### 8.3 Interfaces de software y comunicación

| ID | Interfaz | Tipo | Descripción | Tratamiento | Requisitos |
|---|---|---|---|---|---|
| IS-01 | API REST | Interna | Contrato entre frontend y backend; JSON sobre HTTP; autenticación con JWT en la cabecera Authorization | Real | RNF-004 |
| IS-02 | PostgreSQL | Interna | Persistencia vía JPA/Hibernate; migraciones con Flyway | Real | DAT-01 a DAT-08 |
| IS-03 | Servidor de correo (SMTP) | Externa | Correo al proveedor al emitir una orden de compra | Adaptador simulado; Docker Compose incluye un servidor de pruebas (Mailpit) | RF-009 |
| IS-04 | Pasarela de SMS | Externa | Notificaciones por SMS | Simulada con un adaptador que registra el mensaje | Componente de Notificaciones |

### 8.4 Contratos de los adaptadores

Cada integración simulada se declara como una interfaz (patrón Adapter) para poder reemplazar la simulación por una implementación real sin modificar la lógica de negocio.

| Adaptador | Operaciones |
|---|---|
| NotificadorEmail | Enviar mensaje (destinatario, asunto, cuerpo) |
| NotificadorSms | Enviar mensaje (teléfono, texto) |
| NotificadorApp | Publicar una notificación para un destino (usuario o rol) |

### 8.5 Convenciones de la API

- Recursos en plural y en español, versionados bajo `/api/v1`.
- Respuestas de error con estructura uniforme: fecha, código HTTP, error, mensaje, ruta y detalle por campo.
- Paginación, filtro y ordenamiento estandarizados mediante el componente de Búsqueda avanzada.

---

## 9. Documentación y entregables

### 9.1 Entregables

| ID | Entregable | Contenido mínimo | Fecha objetivo | Formato | Criterio de rúbrica |
|---|---|---|---|---|---|
| RD-001 | Código fuente | Repositorio de GitHub con `main` estable, README, historial claro; liga y entrega final en Eminus | 14 dic (congelamiento); entrega 17 dic | Repositorio | Control de versiones, calidad de código |
| RD-002 | Base de datos | Scripts SQL de creación e inicialización (migraciones Flyway) | Incremental; final 14 dic | SQL | Integridad de datos |
| RD-003 | SRS | Este documento | 8 oct (v1) | PDF | Especificación de requisitos |
| RD-004 | SAD | Descripción de las vistas 4+1, decisiones arquitectónicas justificadas, diagrama de cinco capas y tabla de patrones | 8 oct (v1) | PDF | Arquitectura y diseño, documentación arquitectónica |
| RD-005 | Diagramas UML | Casos de uso, clases (por módulo y visión global), secuencia, actividad, componentes y despliegue en `diagrams/plantuml/` (carpetas `casos-uso`, `clases`, `secuencia`, `actividad` y `arquitectura`), además del modelo ER en `docs/database/` | 8 oct (v1) | PlantUML y PDF | Arquitectura y diseño |
| RD-006 | Matriz de componentes reutilizables | Los 7 componentes, su interfaz, su alcance y los módulos que los usan | 15 oct | PDF | Componentes reutilizables |
| RD-007 | Manual técnico | Instalación y configuración, variables de entorno, despliegue en desarrollo y producción, API en Swagger, guía de mantenimiento y extensión | Avance progresivo; final 17 dic | PDF | Manual técnico |
| RD-008 | Manual de usuario | Guía paso a paso por módulo, capturas anotadas, procedimientos de casos de uso, glosario y resolución de problemas | Avance progresivo; final 17 dic | PDF | Manual de usuario |
| RD-009 | Pruebas y validación | Plan de pruebas, casos documentados, reportes de ejecución con defectos y soluciones, matriz de trazabilidad, resultados de rendimiento y carga | Plan 28 oct; reportes 14 al 17 dic | PDF | Plan y ejecución de pruebas |
| RD-010 | Presentación final | Demostración en vivo, justificación arquitectónica, lecciones aprendidas y mejoras | Día de la presentación | Diapositivas | Presentación final |
| RD-011 | Presentación ejecutiva | Resumen del proyecto para dirección | Con RD-010 | PDF | Documentación |
| RD-012 | Matriz de trazabilidad | Sección 11 y resultados de las pruebas (RD-009) | Final 14 dic | PDF | Documentación, SRS |
| RD-013 | Evidencia de participación | Registros de GitHub y `CONTRIBUCIONES.md` por sprint | Continuo | Repositorio | Participación equitativa |
| RD-014 | Entrevistas simuladas | Anexo A de este documento | 8 oct | PDF | Fase 1 |

### 9.2 Calendario y asignación de requisitos a sprints

Fechas basadas en el cierre de la actividad (17 de diciembre de 2026).

| Periodo | Fases / sprint | Contenido | Requisitos |
|---|---|---|---|
| Hasta 8 oct | Fase 1 | SRS, SAD (4+1), UML, ER, entrevistas | RD-003, RD-004, RD-005, RD-014 |
| 9 al 15 oct | Fase 2 | Componentes reutilizables | RD-006 |
| 16 al 18 oct | Preparación | Repositorio, estructura del proyecto, Docker, CI, esqueleto de los 7 componentes | — |
| 19 al 30 oct | Sprint 1 | Seguridad y Gestión Maestra | RF-001, 001.1, 001.2, 002, 003, 005, 007, 044, 044.1, 045, 046.1 |
| 2 al 13 nov | Sprint 2 | Compras, Inventario y motor contable | RF-008, 008.1, 009, 010, 013, 014, 014.1, 014.2, 015, 017, 028, 029, 029.2, 029.3 |
| 16 al 27 nov | Sprint 3 | Ventas, crédito y cobros | RF-020, 021, 022, 023, 024, 025, 025.1 |
| 30 nov al 11 dic | Sprint 4 | Contabilidad, Reportería y pendientes de Inventario y Compras | RF-009.1, 011, 016, 018, 019, 029.1, 030, 031, 032, 034, 038, 039, 040, 041, 042, 043 |
| 14 al 17 dic | Semana final | Pruebas de extremo a extremo y de carga, congelamiento del código, manuales y presentación | — |

### 9.3 Riesgos del plan y orden de recorte

- **Riesgo de sobrecarga en los sprints 3 y 4.** Ventas, Contabilidad y Reportería se concentran al final. Si hay retraso, se recortan primero los requisitos *Could* y después los *Should*.
- **No se recortan:** los flujos A y B completos de la sección 3.6, la seguridad, la auditoría y el motor contable.
- **Mitigación:** integración continua desde la preparación, revisión cruzada de pull requests y documentación progresiva en `/docs`.

### 9.4 Formato y proceso de documentación

- Los documentos se redactan en Markdown con diagramas en PlantUML, versionados en `/docs` mediante pull requests.
- La conversión a PDF en español se hace con Pandoc a partir del repositorio, de modo que cada versión entregada se genere desde el Markdown versionado.
- Cada documento incluye portada, control de versiones y tabla de contenido.

---

## 10. Criterios de aceptación y verificación

### 10.1 Estrategia de verificación

| Nivel | Qué verifica | Herramientas | Responsable |
|---|---|---|---|
| Unitarias | Servicios, reglas, escuchas de eventos, componentes y controladores con dependencias simuladas; casos positivos y negativos | JUnit 5, Mockito | Autor de cada módulo |
| Arquitectura | Separación de las cinco capas y dependencias entre módulos | ArchUnit | Equipo |
| Extremo a extremo | Los flujos A y B de la sección 3.6 contra el sistema desplegado con Docker Compose (API y base PostgreSQL) | Script `scripts/e2e-flujos.sh` y guion de demostración | Equipo |
| Carga y rendimiento | RNF-002, RNF-003 y RNF-007 | k6 | Equipo |
| Seguridad | Permisos por rol (CA-044) y sesiones (CA-046.1) | Pruebas unitarias de las anotaciones de autorización y del componente de autenticación | Autor del módulo de seguridad |
| Frontend | Servicios HTTP de la interfaz | Pruebas unitarias de Angular | Autor de cada módulo |
| Calidad estática | Cobertura | JaCoCo en CI | CI |

Cada criterio de aceptación (CA) de la sección 4 debe tener al menos una prueba automatizada, identificada con el ID del criterio en su nombre o etiqueta, para alimentar la matriz de la sección 11.

### 10.2 Criterios de aceptación globales

| Criterio | Umbral | Cómo se mide | Fuente |
|---|---|---|---|
| Cobertura de pruebas | ≥ 70 % de líneas | Informe de JaCoCo en CI, con la compilación fallando por debajo del umbral | [Enunciado] |
| Cobertura funcional | ≥ 90 % de los requisitos funcionales con todos sus criterios de aceptación aprobados | Tabla 10.6 y matriz de la sección 11 | [Enunciado] 80 %, meta DA-06 |
| Componentes reutilizables | ≥ 7 implementados, cada uno usado en ≥ 3 contextos | Columna "Componentes" de la sección 4 y matriz RD-006 | [Enunciado] 5, meta DA-06 |
| Normalización | 3FN | Revisión del modelo en `docs/database/modelo-er.md` | [Rúbrica] |
| Integración continua | Compilación, pruebas y cobertura en cada pull request | GitHub Actions | [Rúbrica] |
| Patrones de diseño | MVC, DAO/Repository y Factory como mínimo, más los de DA-07 | Tabla de patrones del SAD y revisión de código | [Rúbrica] |
| Rendimiento | Consultas p95 < 2 s, reportes p95 < 5 s | k6 | RNF-002, RNF-003 |
| Carga | 200 usuarios simultáneos con errores < 1 % | k6 | RNF-007 |
| Documentos | Todos los de la sección 9.1 completos y en PDF | Revisión final | [Enunciado] |
| Participación | Cada integrante con commits, pull requests revisados y partes presentadas | GitHub y `CONTRIBUCIONES.md` | [Enunciado], DA-15 |

### 10.3 Definición de hecho de un requisito

Un requisito se considera terminado cuando:

1. Su código está en `main` mediante un pull request revisado por otro integrante.
2. Todos sus criterios de aceptación tienen pruebas automatizadas que pasan.
3. Sus endpoints están documentados en OpenAPI.
4. Valida entradas en frontend y backend, con mensajes claros.
5. Las operaciones relevantes quedan en la bitácora de auditoría.
6. Todos los criterios de aceptación del requisito (sección 11) están verificados.

### 10.4 Escenarios de extremo a extremo

| ID | Escenario | Resultado esperado |
|---|---|---|
| E2E-01 | Flujo A: una salida lleva un producto al umbral mínimo; se aprueba la requisición, se emite la orden, se recibe con una diferencia de precio autorizada y se confirma | Existen requisición, orden, recepción, entrada con nuevo costo promedio, cuenta por pagar y asiento balanceado; la trazabilidad se puede recorrer en ambos sentidos |
| E2E-02 | Flujo B: cotización, orden de venta con descuento, confirmación con reserva, remisión, factura, pago parcial | Existen reserva y salida, factura con IVA correcto, asientos de costo, venta y cobro, y el saldo y el crédito disponible son correctos |
| E2E-05 | Auditoría: un auditor recorre desde un asiento hasta el documento origen y consulta la bitácora de los cambios del cliente | Se recorre la cadena completa y se ven valores anteriores y nuevos |

### 10.5 Prueba de carga

| Elemento | Valor |
|---|---|
| Usuarios virtuales | Rampa hasta 200: 30 s hasta 50, 1 min hasta 120, 1 min hasta 200 y 30 s de descenso (`scripts/carga-k6.js`) |
| Mezcla | Consultas (`/productos`, `/inventario/existencias`) y reportes (`/contabilidad/balance-prueba`, `/reporteria/dashboard`) |
| Umbrales | p95 de consultas < 2 s; p95 de reportes < 5 s; errores < 1 % |
| Datos | Base precargada con productos, clientes y movimientos de volumen representativo |
| Entorno | Docker Compose, el mismo que se documenta en el manual técnico |

### 10.6 Resumen de requisitos funcionales

| Módulo | Requisitos | Must | Should | Could |
|---|---|---|---|---|
| Gestión Maestra | 7 | 7 | 0 | 0 |
| Compras | 7 | 5 | 2 | 0 |
| Inventario | 8 | 5 | 3 | 0 |
| Ventas | 7 | 6 | 1 | 0 |
| Contabilidad | 9 | 8 | 1 | 0 |
| Nómina y RR. HH. | 1 | 0 | 0 | 1 |
| Reportería | 5 | 2 | 3 | 0 |
| Seguridad | 4 | 4 | 0 | 0 |
| **Total** | **48** | **37** | **10** | **1** |

El documento define **113 criterios de aceptación**.

---

## 11. Matriz de trazabilidad

### 11.1 Convenciones

Es la **matriz maestra única** (DA-14). Cada fila vincula un requisito con los objetivos (OE), el proceso, el sprint, el caso de uso y los criterios de aceptación (CA) que lo verifican. Cada CA es un caso de prueba del requisito (sección 10.1).

Los requisitos no funcionales se trazan a su método de verificación en la sección 5. Las reglas de negocio se trazan a su requisito en la columna "Origen" de la sección 4.

### 11.2 Catálogo de casos de uso

Los diagramas de casos de uso, uno por módulo, están en `diagrams/plantuml/casos-uso/` y se describen en el SAD (vista de casos de uso).

| ID | Caso de uso | Actores | Requisitos |
|---|---|---|---|
| CU-01 | Gestionar productos y clasificación | Gerente de compras | RF-001, RF-001.1, RF-001.2, RF-007 |
| CU-02 | Gestionar proveedores | Gerente de compras | RF-002 |
| CU-03 | Gestionar clientes | Ejecutivo de ventas | RF-003 |
| CU-05 | Gestionar almacenes | Gerente de compras | RF-005 |
| CU-06 | Revisar requisiciones | Gerente de compras, Almacenista, Sistema | RF-008, RF-008.1 |
| CU-07 | Gestionar órdenes de compra | Gerente de compras | RF-009, RF-009.1 |
| CU-08 | Recibir mercancía | Almacenista, Gerente de compras | RF-010 |
| CU-09 | Devolver mercancía al proveedor | Almacenista, Gerente de compras | RF-011 |
| CU-11 | Consultar cuentas por pagar | Finanzas, Gerente de compras | RF-013 |
| CU-12 | Consultar existencias y kardex | Almacenista, Logística, Gerente de compras, Ejecutivo de ventas | RF-014.1, RF-014.2 |
| CU-13 | Registrar movimientos de inventario | Almacenista, Sistema | RF-014 |
| CU-14 | Ajustar inventario | Almacenista, Logística, Finanzas, Dirección | RF-015 |
| CU-15 | Realizar conteo cíclico | Almacenista, Logística | RF-016 |
| CU-16 | Atender alertas de inventario | Almacenista, Logística, Gerente de compras | RF-017 |
| CU-17 | Analizar rotación y clasificación ABC | Dirección, Gerente de compras, Finanzas | RF-018, RF-041 |
| CU-18 | Capturar con código de barras e imprimir etiquetas | Almacenista, Logística | RF-019 |
| CU-19 | Gestionar cotizaciones | Ejecutivo de ventas | RF-020 |
| CU-20 | Gestionar órdenes de venta | Ejecutivo de ventas | RF-021, RF-022, RF-024 |
| CU-21 | Emitir remisión y factura | Almacenista, Ejecutivo de ventas, Finanzas, Sistema | RF-023 |
| CU-22 | Controlar el crédito de clientes | Ejecutivo de ventas, Sistema | RF-025 |
| CU-23 | Registrar pagos de clientes | Finanzas | RF-025.1 |
| CU-29 | Administrar plan de cuentas y periodos | Contabilidad, Finanzas, Dirección | RF-028, RF-029.2 |
| CU-30 | Contabilizar operaciones | Sistema | RF-029, RF-029.3, RF-034 |
| CU-31 | Registrar asientos manuales | Finanzas | RF-029.1 |
| CU-32 | Consultar mayor y balance de prueba | Finanzas, Contabilidad, Auditor | RF-030, RF-031 |
| CU-33 | Emitir estados financieros | Finanzas, Contabilidad, Dirección | RF-032, RF-043 |
| CU-39 | Consultar dashboards | Todos los roles internos | RF-039 |
| CU-40 | Generar reportes | Todos los roles internos | RF-038, RF-040, RF-042 |
| CU-42 | Autorizar operaciones | Gerente de compras, Finanzas, Dirección | RF-044.1 |
| CU-43 | Iniciar sesión | Todos los usuarios | RF-044, RF-046.1 |
| CU-44 | Consultar auditoría | Auditor, Administrador | RF-045 |

Los identificadores conservan su numeración original; los huecos corresponden a casos de uso fuera del alcance (sección 1.2).

### 11.3 Matriz de requisitos

#### 11.3.1 Gestión Maestra

| Requisito | Pri. | Objetivos | Proceso | Sprint | Caso de uso | Criterios de aceptación |
|---|---|---|---|---|---|---|
| RF-001 | Must | OE-01, OT-04 | Transversal | Sprint 1 | CU-01 | CA-001-1 a -3 |
| RF-001.1 | Must | OE-01, OT-04 | Transversal | Sprint 1 | CU-01 | CA-001.1-1, CA-001.1-2 |
| RF-001.2 | Must | OE-01, OT-04 | Transversal | Sprint 1 | CU-01 | CA-001.2-1, CA-001.2-2 |
| RF-002 | Must | OE-01, OT-04 | Transversal | Sprint 1 | CU-02 | CA-002-1 a -3 |
| RF-003 | Must | OE-01, OT-04 | Transversal | Sprint 1 | CU-03 | CA-003-1 |
| RF-005 | Must | OE-01, OT-04 | Transversal | Sprint 1 | CU-05 | CA-005-1 |
| RF-007 | Must | OE-01, OT-04 | Transversal | Sprint 1 | CU-01 | CA-007-1, CA-007-2 |

#### 11.3.2 Compras

| Requisito | Pri. | Objetivos | Proceso | Sprint | Caso de uso | Criterios de aceptación |
|---|---|---|---|---|---|---|
| RF-008 | Must | OE-01, OE-02, OE-03 | P1 | Sprint 2 | CU-06 | CA-008-1 a -3 |
| RF-008.1 | Must | OE-01, OE-02, OE-03 | P1 | Sprint 2 | CU-06 | CA-008.1-1, CA-008.1-2 |
| RF-009 | Must | OE-01, OE-02, OE-03 | P1 | Sprint 2 | CU-07 | CA-009-1 a -3 |
| RF-009.1 | Should | OE-01, OE-02, OE-03 | P1 | Sprint 4 | CU-07 | CA-009.1-1 |
| RF-010 | Must | OE-01, OE-02, OE-03 | P1 | Sprint 2 | CU-08 | CA-010-1 a -5 |
| RF-011 | Should | OE-01, OE-02, OE-03 | P1 | Sprint 4 | CU-09 | CA-011-1 |
| RF-013 | Must | OE-01, OE-02, OE-03 | P1 | Sprint 2 | CU-11 | CA-013-1, CA-013-2 |

#### 11.3.3 Inventario

| Requisito | Pri. | Objetivos | Proceso | Sprint | Caso de uso | Criterios de aceptación |
|---|---|---|---|---|---|---|
| RF-014 | Must | OE-01, OE-02, OE-03 | P2 | Sprint 2 | CU-13 | CA-014-1 a -4 |
| RF-014.1 | Must | OE-01, OE-02, OE-03 | P2 | Sprint 2 | CU-12 | CA-014.1-1 |
| RF-014.2 | Must | OE-01, OE-02, OE-03 | P2 | Sprint 2 | CU-12 | CA-014.2-1, CA-014.2-2 |
| RF-015 | Must | OE-01, OE-02, OE-03 | P2 | Sprint 2 | CU-14 | CA-015-1 a -3 |
| RF-016 | Should | OE-01, OE-02, OE-03 | P2 | Sprint 4 | CU-15 | CA-016-1, CA-016-2 |
| RF-017 | Must | OE-01, OE-02, OE-03 | P2 | Sprint 2 | CU-16 | CA-017-1 a -3 |
| RF-018 | Should | OE-02, OE-04 | P2 | Sprint 4 | CU-17 | CA-018-1, CA-018-2 |
| RF-019 | Should | OE-01, OE-02, OE-03 | P2 | Sprint 4 | CU-18 | CA-019-1, CA-019-2 |

#### 11.3.4 Ventas

| Requisito | Pri. | Objetivos | Proceso | Sprint | Caso de uso | Criterios de aceptación |
|---|---|---|---|---|---|---|
| RF-020 | Should | OE-01, OE-02 | P3 | Sprint 3 | CU-19 | CA-020-1, CA-020-2 |
| RF-021 | Must | OE-01, OE-02 | P3 | Sprint 3 | CU-20 | CA-021-1 a -3 |
| RF-022 | Must | OE-01, OE-02 | P3 | Sprint 3 | CU-20 | CA-022-1, CA-022-2 |
| RF-023 | Must | OE-01, OE-02 | P3 | Sprint 3 | CU-21 | CA-023-1, CA-023-2 |
| RF-024 | Must | OE-01, OE-02 | P3 | Sprint 3 | CU-20 | CA-024-1, CA-024-2 |
| RF-025 | Must | OE-01, OE-02 | P3 | Sprint 3 | CU-22 | CA-025-1, CA-025-2 |
| RF-025.1 | Must | OE-01, OE-03 | P3 | Sprint 3 | CU-23 | CA-025.1-1, CA-025.1-2 |

#### 11.3.5 Contabilidad

| Requisito | Pri. | Objetivos | Proceso | Sprint | Caso de uso | Criterios de aceptación |
|---|---|---|---|---|---|---|
| RF-028 | Must | OE-01, OE-02, OE-03 | P4 | Sprint 2 | CU-29 | CA-028-1 a -3 |
| RF-029 | Must | OE-01, OE-02, OE-03 | P4 | Sprint 2 | CU-30 | CA-029-1 a -6 |
| RF-029.1 | Should | OE-01, OE-02, OE-03 | P4 | Sprint 4 | CU-31 | CA-029.1-1, CA-029.1-2 |
| RF-029.2 | Must | OE-01, OE-02, OE-03 | P4 | Sprint 2 | CU-29 | CA-029.2-1, CA-029.2-2 |
| RF-029.3 | Must | OE-01, OE-02, OE-03 | P4 | Sprint 2 | CU-30 | CA-029.3-1, CA-029.3-2 |
| RF-030 | Must | OE-01, OE-02, OE-03 | P4 | Sprint 4 | CU-32 | CA-030-1 |
| RF-031 | Must | OE-01, OE-02, OE-03 | P4 | Sprint 4 | CU-32 | CA-031-1, CA-031-2 |
| RF-032 | Must | OE-01, OE-02, OE-03 | P4 | Sprint 4 | CU-33 | CA-032-1 a -3 |
| RF-034 | Must | OE-03, OE-04 | P4 | Sprint 4 | CU-30 | CA-034-1, CA-034-2 |

#### 11.3.6 Nómina y RR. HH.

| Requisito | Pri. | Objetivos | Proceso | Sprint | Caso de uso | Criterios de aceptación |
|---|---|---|---|---|---|---|
| RF-038 | Could | OE-01 | — | Sprint 4 | CU-40 | CA-038-1 |

#### 11.3.7 Reportería

| Requisito | Pri. | Objetivos | Proceso | Sprint | Caso de uso | Criterios de aceptación |
|---|---|---|---|---|---|---|
| RF-039 | Must | OE-04 | P2 a P4 | Sprint 4 | CU-39 | CA-039-1 a -3 |
| RF-040 | Must | OE-04 | P2 a P4 | Sprint 4 | CU-40 | CA-040-1 a -4 |
| RF-041 | Should | OE-04 | P2 a P4 | Sprint 4 | CU-17 | CA-041-1 |
| RF-042 | Should | OE-04 | P2 a P4 | Sprint 4 | CU-40 | CA-042-1 |
| RF-043 | Should | OE-04 | P2 a P4 | Sprint 4 | CU-33 | CA-043-1 |

#### 11.3.8 Seguridad

| Requisito | Pri. | Objetivos | Proceso | Sprint | Caso de uso | Criterios de aceptación |
|---|---|---|---|---|---|---|
| RF-044 | Must | OE-03 | Transversal | Sprint 1 | CU-43 | CA-044-1, CA-044-2 |
| RF-044.1 | Must | OE-03 | Transversal | Sprint 1 | CU-42 | CA-044.1-1, CA-044.1-2 |
| RF-045 | Must | OE-03 | Transversal | Sprint 1 | CU-44 | CA-045-1 a -4 |
| RF-046.1 | Must | OE-03 | Transversal | Sprint 1 | CU-43 | CA-046.1-1 a -6 |

### 11.4 Trazabilidad de objetivos

| Objetivo | Evidencia |
|---|---|
| OE-01 Integración operacional | Flujos A y B (3.6); eventos de integración (6.3); E2E-01 y E2E-02 |
| OE-02 Automatización y reducción de errores | Tabla 5.1; RF-008, RF-022, RF-029 |
| OE-03 Trazabilidad | RF-034, RF-045; E2E-05 |
| OE-04 Inteligencia de negocio | RF-039 a RF-043; tablas 4.7.2 y 4.7.3 |
| OE-05 Escalabilidad | RNF-007, RNF-009; componentes reutilizables (RD-006) |
| OT-01 Modelo 4+1 | RD-004 y RD-005 |
| OT-02 Componentes reutilizables | Columna "Componentes" de la sección 4; RD-006 |
| OT-03 Separación de capas | RT-003, RT-005; pruebas de ArchUnit (10.1) |
| OT-04 Base de datos normalizada | Sección 7; DAT-01 a DAT-08 |

---

## 12. Apéndices

## Anexo A. Entrevistas simuladas con los interesados

### A.1 Naturaleza y método

Las sesiones de este anexo son **entrevistas simuladas**: el equipo de proyecto representó a los interesados de TechSupply Solutions, empresa ficticia, para levantar y validar requisitos en la Fase 1. Cada sesión se condujo con un guion de preguntas abiertas y se documentó en un acta.

Las respuestas de cada entrevistado se elaboraron a partir del enunciado de la actividad y no lo contradicen. Cuando una respuesta precisa un punto que el enunciado deja abierto, esa precisión se formalizó como decisión de alcance en la sección 2.6.

Roles en cada sesión:
- **Entrevistador:** conduce la sesión y formula las preguntas.
- **Entrevistado:** representa al interesado.
- **Secretario:** levanta el acta.
- **Observador:** verifica que las respuestas sean coherentes con el enunciado.

Participaron los cuatro integrantes del equipo: Víctor Eduardo Córdoba Bravo, Andrés Marcelino Escobar, Verónica Hernández Francisco y Alejandro Serrano. Los roles rotaron, de modo que cada integrante fue entrevistador, entrevistado y secretario al menos una vez.

### A.2 Resumen de las sesiones

| Acta | Fecha | Interesado representado | Proceso | Entrevistador | Entrevistado | Secretario | Observador | Duración |
|---|---|---|---|---|---|---|---|---|
| ENT-01 | 28 de septiembre de 2026 | Gerente de compras | P1 Compras | Alejandro Serrano | Víctor Eduardo Córdoba Bravo | Verónica Hernández Francisco | Andrés Marcelino Escobar | 40 min |
| ENT-02 | 29 de septiembre de 2026 | Jefe de almacén | P2 Inventario | Víctor Eduardo Córdoba Bravo | Andrés Marcelino Escobar | Alejandro Serrano | Verónica Hernández Francisco | 40 min |
| ENT-03 | 30 de septiembre de 2026 | Gerente comercial | P3 Ventas y pedidos | Verónica Hernández Francisco | Alejandro Serrano | Andrés Marcelino Escobar | Víctor Eduardo Córdoba Bravo | 45 min |
| ENT-04 | 1 de octubre de 2026 | Contador | P4 Contabilidad y finanzas | Andrés Marcelino Escobar | Verónica Hernández Francisco | Víctor Eduardo Córdoba Bravo | Alejandro Serrano | 45 min |
| ENT-05 | 2 de octubre de 2026 | Responsable de RR. HH. | P5 Recursos humanos | Alejandro Serrano | Andrés Marcelino Escobar | Víctor Eduardo Córdoba Bravo | Verónica Hernández Francisco | 30 min |
| ENT-06 | 2 de octubre de 2026 | Director general | Transversal | Víctor Eduardo Córdoba Bravo | Verónica Hernández Francisco | Andrés Marcelino Escobar | Alejandro Serrano | 30 min |

### A.3 Acta ENT-01: Gerente de compras (P1 Compras)

| Dato | Valor |
|---|---|
| Fecha | 28 de septiembre de 2026 |
| Interesado representado | Gerente de compras |
| Proceso | P1 Compras |
| Entrevistador | Alejandro Serrano |
| Entrevistado | Víctor Eduardo Córdoba Bravo |
| Secretario | Verónica Hernández Francisco |
| Observador | Andrés Marcelino Escobar |
| Duración | 40 min |

**Objetivo.** Entender cómo se generan hoy las compras y qué controles requiere el proceso deseado.

| N.º | Pregunta | Respuesta del entrevistado | Requisitos y decisiones relacionados |
|---|---|---|---|
| 1 | ¿Cómo se decide hoy cuándo comprar? | Las solicitudes llegan por correo electrónico o en papel y yo verifico a los proveedores con búsquedas manuales en archivos. Necesitamos que el sistema avise cuando el stock de un producto baje de su mínimo. | RF-008, RF-001.2 |
| 2 | ¿Quién debe aprobar una compra generada automáticamente? | Yo la reviso antes de emitir la orden, para evitar compras duplicadas o innecesarias. | RF-008.1, DA-16 |
| 3 | ¿Cómo se elige el proveedor y el precio? | Normalmente es el proveedor principal del producto con el último precio pagado. Debo poder cambiarlos mientras la orden esté en borrador. | RF-009, RF-009.1, RN-C05 |
| 4 | ¿Qué ocurre si llega menos mercancía o con otro precio? | Se recibe lo entregado y la orden queda parcialmente recibida. Si el precio es distinto al de la orden, yo lo autorizo antes de confirmar la recepción. | RF-010, RN-C07, DA-18 |
| 5 | ¿Qué información necesita para evaluar a un proveedor? | Entregas a tiempo, cumplimiento de cantidad, tasa de rechazo y variación de precio. | RF-012 |

**Conclusiones.**
- La requisición se genera por umbral mínimo y requiere revisión del gerente de compras antes de convertirse en orden.
- La recepción admite entregas parciales y exige autorización cuando el precio difiere del de la orden.
- El rendimiento del proveedor se calcula con cuatro indicadores.

### A.4 Acta ENT-02: Jefe de almacén (P2 Inventario)

| Dato | Valor |
|---|---|
| Fecha | 29 de septiembre de 2026 |
| Interesado representado | Jefe de almacén |
| Proceso | P2 Inventario |
| Entrevistador | Víctor Eduardo Córdoba Bravo |
| Entrevistado | Andrés Marcelino Escobar |
| Secretario | Alejandro Serrano |
| Observador | Verónica Hernández Francisco |
| Duración | 40 min |

**Objetivo.** Conocer los problemas de control de existencias y definir las reglas de movimientos, conteos y alertas.

| N.º | Pregunta | Respuesta del entrevistado | Requisitos y decisiones relacionados |
|---|---|---|---|
| 1 | ¿Qué problemas hay con los conteos? | Son irregulares y generan desajustes. Preferimos conteos cíclicos, más frecuentes para los productos más valiosos. | RF-016, RN-I09 |
| 2 | ¿Cómo se identifican hoy los productos? | Con varios códigos distintos, lo que genera confusión. Queremos un único código por producto y captura con código de barras. | RF-001, RF-019, RN-M01 |
| 3 | ¿Se pueden corregir los movimientos? | No deben borrarse. Una corrección se hace con un movimiento contrario y un motivo. | RF-015, RN-I03 |
| 4 | ¿Qué es un producto obsoleto? | El que no tiene salidas en seis meses. El plazo debe poder ajustarse por categoría. | RF-017, RN-I08 |
| 5 | ¿Qué alertas necesita? | Aviso de stock bajo cuando se llega al mínimo y listado de productos obsoletos. | RF-017 |

**Conclusiones.**
- Los movimientos de inventario son inmutables y se corrigen con un movimiento contrario.
- Se adopta un solo código de producto (SKU) con captura por código de barras.
- Los conteos cíclicos se programan con mayor frecuencia para los productos de mayor valor.

### A.5 Acta ENT-03: Gerente comercial (P3 Ventas y pedidos)

| Dato | Valor |
|---|---|
| Fecha | 30 de septiembre de 2026 |
| Interesado representado | Gerente comercial |
| Proceso | P3 Ventas y pedidos |
| Entrevistador | Verónica Hernández Francisco |
| Entrevistado | Alejandro Serrano |
| Secretario | Andrés Marcelino Escobar |
| Observador | Víctor Eduardo Córdoba Bravo |
| Duración | 45 min |

**Objetivo.** Definir las reglas de pedido, descuento, crédito y entrega, y el alcance del portal de clientes.

| N.º | Pregunta | Respuesta del entrevistado | Requisitos y decisiones relacionados |
|---|---|---|---|
| 1 | ¿Qué errores ocurren al vender? | Se promete mercancía que ya no hay. Queremos que el sistema reserve la existencia al confirmar el pedido. | RF-022, RF-014.2, DA-19 |
| 2 | ¿Cómo se manejan los descuentos? | Los ejecutivos pueden otorgar hasta 5 %. Un descuento mayor requiere autorización de Dirección. | RF-024, RN-V05 |
| 3 | ¿Qué debe hacer el portal de clientes? | Que el cliente consulte el catálogo, haga pedidos y consulte sus facturas y su saldo. Los accesos los damos nosotros. | RF-027, DA-02 |
| 4 | ¿Se manejan entregas parciales? | No. Si falta existencia en una línea, el pedido se rechaza. | RN-V02, DA-23 |
| 5 | ¿Cómo se controla el crédito? | El crédito disponible es el límite menos lo que debe el cliente. Si el pedido lo excede, solo Finanzas puede autorizarlo. | RF-025, RN-V06 |

**Conclusiones.**
- La confirmación del pedido reserva la existencia.
- El portal es un canal de Ventas con acceso creado por la empresa; no hay autorregistro.
- No hay entregas parciales ni pedidos pendientes.

### A.6 Acta ENT-04: Contador (P4 Contabilidad y finanzas)

| Dato | Valor |
|---|---|
| Fecha | 1 de octubre de 2026 |
| Interesado representado | Contador |
| Proceso | P4 Contabilidad y finanzas |
| Entrevistador | Andrés Marcelino Escobar |
| Entrevistado | Verónica Hernández Francisco |
| Secretario | Víctor Eduardo Córdoba Bravo |
| Observador | Alejandro Serrano |
| Duración | 45 min |

**Objetivo.** Definir las reglas de contabilización, costeo, periodos y reportes fiscales.

| N.º | Pregunta | Respuesta del entrevistado | Requisitos y decisiones relacionados |
|---|---|---|---|
| 1 | ¿Cómo se concilia hoy? | A mano, entre ventas, compras e inventario. Queremos asientos automáticos con referencia al documento que los originó. | RF-029, RF-034 |
| 2 | ¿Qué método de costeo se usa? | Costo promedio ponderado. | RF-029.3 |
| 3 | ¿Las facturas deben tener validez fiscal? | No en este sistema. Serán documentos internos; el timbrado se haría fuera de él. | RF-023, DA-09, DA-24 |
| 4 | ¿Cómo se cierran los periodos? | Cada mes. Finanzas cierra y solo Dirección puede reabrir, con motivo. | RF-029.2, RN-F06 |
| 5 | ¿Qué reportes fiscales se necesitan? | IVA a cargo o a favor y retenciones del periodo, como documentos internos. | RF-035, RN-F11 |

**Conclusiones.**
- Todo asiento automático se registra con su documento origen y en la misma transacción que la operación.
- Las facturas y los reportes fiscales son documentos internos.
- Los periodos son mensuales; Finanzas los cierra y Dirección los reabre.

### A.7 Acta ENT-05: Responsable de RR. HH. (P5 Recursos humanos)

| Dato | Valor |
|---|---|
| Fecha | 2 de octubre de 2026 |
| Interesado representado | Responsable de RR. HH. |
| Proceso | P5 Recursos humanos |
| Entrevistador | Alejandro Serrano |
| Entrevistado | Andrés Marcelino Escobar |
| Secretario | Víctor Eduardo Córdoba Bravo |
| Observador | Verónica Hernández Francisco |
| Duración | 30 min |

**Objetivo.** Delimitar las necesidades básicas de RR. HH. y su integración con Contabilidad.

| N.º | Pregunta | Respuesta del entrevistado | Requisitos y decisiones relacionados |
|---|---|---|---|
| 1 | ¿Qué es lo mínimo necesario? | Historial de empleados, asistencia, vacaciones y una nómina que alimente a Contabilidad. | RF-004, RF-036, RF-037 |
| 2 | ¿Cada cuánto se paga? | Cada quincena. | RF-036, DA-27 |
| 3 | ¿Quién aprueba la nómina? | Yo la calculo y Finanzas la aprueba. | RN-H09, DA-28 |
| 4 | ¿Quién puede ver los salarios? | Solo RR. HH., Dirección y Auditoría. | RN-M06 |
| 5 | ¿Cómo se tratan las faltas? | Cada falta injustificada descuenta un día de salario. | RN-H02 |

**Conclusiones.**
- La nómina es quincenal y simplificada, sin cálculo fiscal real.
- Quien calcula la nómina no la aprueba.
- El salario es un dato restringido.

### A.8 Acta ENT-06: Director general (Transversal)

| Dato | Valor |
|---|---|
| Fecha | 2 de octubre de 2026 |
| Interesado representado | Director general |
| Proceso | Transversal |
| Entrevistador | Víctor Eduardo Córdoba Bravo |
| Entrevistado | Verónica Hernández Francisco |
| Secretario | Andrés Marcelino Escobar |
| Observador | Alejandro Serrano |
| Duración | 30 min |

**Objetivo.** Conocer las expectativas de la dirección sobre información, prioridades, auditoría y crecimiento del sistema.

| N.º | Pregunta | Respuesta del entrevistado | Requisitos y decisiones relacionados |
|---|---|---|---|
| 1 | ¿Qué quiere ver de un vistazo? | Ventas, márgenes, cuentas por cobrar y por pagar, y rotación de inventario. | RF-039 |
| 2 | ¿Qué es lo prioritario? | Que las compras y las ventas funcionen completas, de principio a fin. | Sección 3.6 |
| 3 | ¿Qué se espera de la auditoría? | Que cualquier cambio sea trazable a quien lo hizo. | RF-045 |
| 4 | ¿Cómo debe crecer el sistema? | Agregando módulos sin afectar lo que ya funciona. | RNF-009 |

**Conclusiones.**
- Los dashboards muestran ventas, márgenes, cuentas por cobrar y por pagar, y rotación.
- Los flujos de compra a pago y de pedido a cobro tienen prioridad.
- La trazabilidad de cambios es un requisito de la dirección.

### A.9 Decisiones de alcance originadas en las entrevistas

| Decisión | Contenido | Acta |
|---|---|---|
| DA-09 | Facturación como documento interno | ENT-04 |
| DA-16 | Las requisiciones las revisa el gerente de compras | ENT-01 |
| DA-18 | Recepciones parciales y autorización de diferencias de precio | ENT-01 |
| DA-19 | La confirmación reserva y la remisión descuenta la existencia | ENT-03 |
| DA-23 | Sin entregas parciales ni pedidos pendientes en ventas | ENT-03 |
| DA-24 | Facturas inmutables y sin notas de crédito | ENT-04 |
| DA-28 | Segregación de funciones | ENT-01 y ENT-03 |
