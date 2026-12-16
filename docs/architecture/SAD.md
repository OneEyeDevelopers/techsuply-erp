# Documento de Arquitectura de Software (SAD)
## TechSupply ERP

| Campo | Valor |
|---|---|
| Versión | 1.3 |
| Fecha | 15 de diciembre de 2026 |
| Entrega | Fase 1, 8 de octubre de 2026 |
| Materia | Diseño de Software |
| Profesor | Pulido Prieto Oscar |
| Autor | Alejandro Serrano |
| Repositorio | https://github.com/ALEJANDRO-SERRANO-S/techsupply-erp.git |
| Fuente de verdad | `docs/requirements/SRS.md` (SRS versión 1.4) |
| Diagramas | `diagrams/plantuml/`, organizados por tipo en `casos-uso/`, `clases/`, `secuencia/`, `actividad/` y `arquitectura/`; imágenes en `diagrams/rendered/` |
| Modelo de datos | `docs/database/modelo-er.md` y `docs/database/modelo-er.dbml` |
| Equipo de proyecto | Víctor Eduardo Córdoba Bravo, Andrés Marcelino Escobar, Verónica Hernández Francisco, Alejandro Serrano |

### Historial de cambios

| Versión | Fecha | Cambio |
|---|---|---|
| 1.0 | 2026-10-03 | Primera versión completa del SAD con las vistas 4+1 |
| 1.1 | 2026-10-05 | Casos de uso divididos por módulo; diagrama de clases del dominio (reemplaza a la vista de módulos); diagramas de actividad y de secuencia de Contabilidad; modelo entidad-relación; secuencias de Compras y Ventas renombradas; la secuencia de nómina se integra en la de Contabilidad |
| 1.2 | 2026-10-06 | Versión de entrega de la Fase 1: portada completa, decisiones de diseño de detalle incorporadas como decisiones arquitectónicas (AD-21 a AD-35) y sección de riesgos sin elementos abiertos |
| 1.3 | 2026-12-15 | Alineación con el sistema implementado: decisiones, vistas, seguridad, patrones e integraciones describen el backend construido; se eliminan el portal de clientes, el flujo de nómina, los roles de base de datos y la recuperación de contraseña; se agregan los diagramas de requisiciones, devoluciones y adaptadores |

**Convención de este documento.**
- **[SRS x.y]** indica que la decisión o el dato proviene de la sección x.y del SRS.
- **[AD-nn]** es una decisión arquitectónica (secciones 2.2 y 2.5). Los identificadores conservan su numeración original; los huecos corresponden a decisiones retiradas.
- **[DA-nn]** es una decisión de alcance del proyecto, formalizada en la sección 2.6 del SRS.

---

## 1. Introducción

### 1.1 Propósito

Este documento describe la arquitectura de **TechSupply ERP**, el sistema de gestión empresarial de la empresa ficticia TechSupply Solutions. Sirve como base para el modelo de datos, la especificación OpenAPI y la implementación, y como evidencia de arquitectura para la evaluación académica (modelo 4+1, cinco capas, componentes reutilizables y patrones de diseño) [SRS 2.5, RT-001 a RT-005, RT-009].

### 1.2 Alcance

El SAD cubre:
- El estilo arquitectónico y sus decisiones principales.
- Las cinco vistas del modelo 4+1 y su relación con la arquitectura de cinco capas.
- La seguridad, los patrones de diseño, las integraciones externas y el submódulo Nómina y RR. HH.
- La respuesta de la arquitectura a los requisitos no funcionales.

Quedan fuera del SAD:
- Scripts SQL ni migraciones. El modelo entidad-relación está en `docs/database/modelo-er.md`.
- La especificación OpenAPI, que el backend publica en Swagger UI (solo la posición y las responsabilidades de la API REST).
- Código del backend, del frontend ni de la base de datos.

### 1.3 Objetivos de la arquitectura

| ID | Objetivo | Origen |
|---|---|---|
| OA-01 | Integrar compras, ventas, inventario y contabilidad sobre una sola plataforma, de modo que los flujos de punta a punta sean consistentes | OE-01 [SRS 1.2] |
| OA-02 | Garantizar que cada transacción sea trazable y auditable | OE-03, RN-001 |
| OA-03 | Separar presentación, servicios, lógica de negocio, acceso a datos y persistencia | OT-03, RT-005 |
| OA-04 | Permitir agregar funcionalidades sin modificar el núcleo | OE-05, RNF-009 |
| OA-05 | Maximizar la reutilización mediante los siete componentes reutilizables | OT-02, RT-002, RT-011 |
| OA-06 | Cumplir los atributos de calidad de rendimiento, disponibilidad, seguridad y mantenibilidad | RNF-001 a RNF-015 |
| OA-07 | Mantener una arquitectura que un equipo de cuatro personas pueda construir y mantener en nueve semanas | SRS 9.2 |

### 1.4 Referencias

| Referencia | Uso |
|---|---|
| SRS de TechSupply ERP, versión 1.4 (`docs/requirements/SRS.md`) | Fuente principal de requisitos, restricciones y decisiones de alcance |
| Modelo entidad-relación (`docs/database/modelo-er.md`) | Modelo de datos normalizado y su correspondencia con las clases de dominio |
| Kruchten, P. (1995). *The 4+1 View Model of Architecture*. IEEE Software | Modelo de vistas |
| ISO/IEC/IEEE 42010 | Guía de descripción de arquitecturas (vistas y puntos de vista) |
| Enunciado y rúbrica del proyecto final | Criterios de evaluación |

Secciones del SRS que este documento usa con más frecuencia: 2.1 (perspectiva), 2.5 (restricciones), 3.6 (flujos de punta a punta), 4 (requisitos por módulo), 5 (requisitos no funcionales), 6.3 (eventos de integración), 7 (datos), 8 (interfaces) y 9 (entregables).

### 1.5 Términos

| Término | Significado en este documento |
|---|---|
| Módulo | Partición vertical por dominio de negocio: Gestión Maestra, Compras, Inventario, Ventas, Contabilidad, Reportería y Seguridad. Nómina y RR. HH. es un submódulo |
| Capa | Partición horizontal por responsabilidad técnica: Presentación, Servicios REST, Lógica de negocio, Acceso a datos y Persistencia |
| Componente reutilizable | Uno de los siete componentes transversales: Autenticación, Búsqueda avanzada, Generador de reportes, Auditoría, Notificaciones, Validación y CRUD. El "Componente de Reportería" del SRS se llama aquí *Generador de reportes* para no confundirlo con el módulo Reportería |
| Fachada pública | Interfaz `*Api` que un módulo expone a otros módulos en su paquete `api` |
| Evento de dominio | Hecho de negocio publicado por un módulo y escuchado por otros (patrón Observer) |
| Escucha de integración | Clase del paquete `integracion.eventos` que recibe un evento y llama a las fachadas de los módulos afectados |

---

## 2. Principios y decisiones arquitectónicas

### 2.1 Fuerzas que condicionan la arquitectura

| Fuerza | Detalle | Fuente |
|---|---|---|
| Integración transaccional | Un documento operativo y su asiento contable deben confirmarse o fallar juntos | RN-005, RN-F02, CA-029-5 |
| Trazabilidad total | Toda operación queda registrada con usuario, fecha y valores anteriores y nuevos | RN-001, RF-045, RN-S06 |
| Estructura obligatoria | Cinco capas y modelo 4+1 | RT-001, RT-005 |
| Reutilización | Siete componentes reutilizables usados en tres o más contextos | RT-002, RT-011, SRS 10.2 |
| Rendimiento y carga | Consultas p95 < 2 s, reportes p95 < 5 s, 200 usuarios simultáneos | RNF-002, RNF-003, RNF-007 |
| Equipo y plazo | Cuatro personas, cuatro sprints más una semana final | DA-03, DA-05 |
| Alcance simulado | Transportista, correo y SMS con adaptadores simulados; sin conexión con el SAT | DA-08, DA-09 |
| Concurrencia en inventario | Dos salidas simultáneas no pueden dejar existencia negativa | RN-I02, RN-I10, CA-014-4 |

### 2.2 Decisiones arquitectónicas

| ID | Decisión | Justificación | Alternativa descartada | Requisitos |
|---|---|---|---|---|
| AD-01 | **Monolito modular**: un solo artefacto desplegable organizado en módulos de negocio | Las transacciones entre módulos son locales y simples; un equipo pequeño no justifica la complejidad operativa de los microservicios | Microservicios: transacciones distribuidas, más infraestructura y más pruebas de integración | OE-01, RN-F02, RNF-009 |
| AD-02 | **Cada módulo atraviesa las cinco capas** (corte vertical); las cinco capas organizan el código de cada módulo | Evita tratar capas y módulos como estructuras distintas: los módulos particionan por dominio y las capas por responsabilidad | Capas globales sin módulos: acoplamiento entre dominios | RT-003, RT-005, DA-12 |
| AD-03 | Cada módulo publica un paquete `api` con su fachada (`*Api`) y sus DTO; Gestión Maestra, Compras e Inventario solo usan el `api` de los demás módulos (regla AR-04) | Aísla los módulos que intercambian operaciones y permite cambiar su interior sin afectar a los demás | Acceso libre a repositorios ajenos | RNF-008, RNF-009 |
| AD-04 | La comunicación entre módulos combina **fachadas síncronas** (consultas y movimientos de inventario) y **eventos de dominio** (asientos, requisiciones, factura automática y avisos) | Las consultas y los movimientos necesitan respuesta inmediata; los efectos desacoplan al productor de los consumidores | Solo eventos: complica las consultas; solo llamadas directas: acopla los módulos | SRS 6.3 |
| AD-05 | Las operaciones de inventario de un documento (entrada por recepción, reserva al confirmar, salida por remisión o devolución) se hacen con **llamadas síncronas a `InventarioApi`** dentro de la transacción del documento. Los eventos que deben ser atómicos (asientos, requisición automática, factura automática) se procesan **de forma síncrona en la misma transacción**; los avisos se procesan **tras el commit** | Cumple RN-F02 y la consistencia de existencias sin enviar avisos de operaciones que luego se revierten | Todo asíncrono: pierde atomicidad; todo síncrono: acopla los avisos con la transacción | RN-F02, RN-005, CA-029-5 |
| AD-06 | Los contratos de eventos viven en el **núcleo compartido** (`comun.eventos`) y los escuchas entre módulos en el paquete **`integracion.eventos`** | Evita dependencias circulares entre módulos que reaccionan a hechos de otros | Cada evento y su escucha dentro de los módulos: ciclos entre Compras, Inventario y Contabilidad | RNF-009 |
| AD-07 | Compras e Inventario referencian las entidades de otros módulos **por identificador**; Ventas, Contabilidad y Seguridad usan **asociaciones JPA** a entidades de Gestión Maestra y Seguridad (cliente, empleado, almacén, departamento, usuario). La base conserva todas las claves foráneas | Los flujos de compra e inventario cruzan módulos por fachada; los documentos de venta y contables navegan datos maestros que solo leen | Referencias por identificador en todos los módulos: más consultas para armar cada documento | RNF-008, OT-04 |
| AD-08 | API REST versionada (`/api/v1`), con DTO propios de cada módulo y contrato OpenAPI generado por springdoc | Contrato estable y exposición mínima de datos internos | Exponer las entidades: filtra campos internos y acopla el contrato al esquema | RT-008 |
| AD-09 | Seguridad **sin estado**: JWT de acceso corto, token de renovación rotativo y verificación de permisos siempre en el servidor | Escala sin sesiones compartidas; el servidor es la autoridad | Sesiones en servidor: estado compartido | RNF-004, RN-S01 a RN-S03 |
| AD-10 | La **segregación de funciones** se aplica en la capa de negocio: el servicio compara al usuario que capturó la operación con el que intenta autorizarla | Una regla de negocio no puede depender de la interfaz | Solo ocultar botones en Angular | RF-044.1, RN-S11 |
| AD-11 | La **auditoría** se registra de forma explícita desde cada servicio con `ServicioAuditoria`, en la misma transacción; la API solo ofrece la consulta de la bitácora | Garantiza que no haya cambios sin registro ni registros modificables desde la aplicación | Auditoría asíncrona: puede perder registros | RF-045, RN-S06 |
| AD-13 | **Bloqueo pesimista** en existencias y secuencias, más **bloqueo optimista** (`@Version`) en existencias | Evita existencias negativas y huecos en la numeración con transacciones cortas | Solo optimista: reintentos frecuentes en inventario | RN-I02, RN-I10, RN-F05 |
| AD-14 | Numeración consecutiva mediante una **tabla de secuencias** bloqueada dentro de la transacción (`GeneradorSecuenciasService`) | Las secuencias nativas dejan huecos al revertir | Secuencias de PostgreSQL | RN-C03, RN-F05, CA-023-2 |
| AD-15 | **Caché en memoria** del proceso para los indicadores de dashboard, con vigencia de 60 s | Cumple la definición de "tiempo real" sin infraestructura adicional | Redis: más infraestructura sin necesidad con una sola instancia | RN-R03, RNF-003 |
| AD-16 | Una sola aplicación **Angular** para los usuarios internos, separada del backend; en desarrollo se sirve con `ng serve` y un proxy reenvía `/api` al backend | Frontend y backend evolucionan y se prueban por separado; el proxy evita configurar orígenes en desarrollo | Servir Angular desde el JAR del backend | SRS 2.4 |
| AD-17 | Despliegue con **Docker Compose** de tres servicios (`db`, `mailpit` y `backend`) | Entorno reproducible para desarrollo, pruebas de carga y demostración | Instalación manual | SRS 2.4, RNF-001 |
| AD-18 | **Un solo módulo Maven** con módulos como paquetes, y reglas de arquitectura verificadas con ArchUnit | Menor costo de construcción que un Maven multimódulo, con verificación automática de las reglas | Multimódulo Maven: más configuración para un equipo pequeño | RNF-008, DA-12 |
| AD-19 | Los documentos PDF (orden de compra, etiquetas de producto y reportes) se generan a través del puerto **GeneradorPdf** | Aísla la librería de PDF y permite cambiarla | Llamar a la librería desde los módulos | RF-009, RF-019, RF-040 |
| AD-20 | El salario se cifra en la aplicación con **AES-GCM** mediante un convertidor JPA antes de guardarse en una columna `bytea` | Cumple RNF-005 sin depender de extensiones de la base | Cifrado en la base con pgcrypto | RNF-005 |

### 2.3 Restricciones

| ID | Restricción | Fuente |
|---|---|---|
| RT-001 | Arquitectura documentada con el modelo 4+1 | SRS 2.5 |
| RT-002 | Componentes reutilizables (mínimo 5; meta 7) | SRS 2.5 |
| RT-003 | Separación entre presentación, lógica de negocio y datos | SRS 2.5 |
| RT-004 | Base relacional normalizada con integridad referencial | SRS 2.5 |
| RT-005 | Cinco capas obligatorias | SRS 2.5, DA-12 |
| RT-007 | Git con `main` estable | SRS 2.5 |
| RT-008 | API documentada con OpenAPI | SRS 2.5 |
| RT-009 | Patrones MVC, DAO/Repository y Factory como mínimo | SRS 2.5, DA-07 |
| RT-010 | Cobertura mínima de pruebas de 70 % | SRS 2.5, DA-06 |
| — | Stack: Angular + TypeScript, Java 21 + Spring Boot 3, Spring Security + JWT, Spring Data JPA, PostgreSQL 16, Flyway, OpenAPI 3, JUnit + Mockito, Maven, Docker, PlantUML | SRS 2.4 y decisión del proyecto |
| — | Monolito modular, no microservicios | Decisión del proyecto |

### 2.4 Trade-offs importantes

1. **Atomicidad frente a acoplamiento.** Procesar los eventos contables dentro de la transacción del documento garantiza consistencia (RN-F02), pero hace que un fallo contable revierta la operación operativa y alarga la transacción. Se acepta porque la consistencia es el objetivo de negocio y las transacciones son cortas.
2. **Rendimiento de reportes frente a aislamiento.** Reportería consulta con SQL nativo de solo lectura las tablas de los demás módulos. Los agregados se calculan en la base con una sola consulta por reporte, a cambio de que un cambio de esquema pueda afectar los reportes; las pruebas de Reportería y las migraciones versionadas lo controlan.
3. **Asociaciones JPA solo donde se leen datos maestros.** Ventas, Contabilidad y Seguridad navegan entidades de Gestión Maestra y Seguridad; Compras e Inventario las referencian por identificador. Se gana sencillez en los documentos que solo leen catálogos y se mantiene el aislamiento en los flujos que los modifican.
4. **Monolito frente a escalabilidad independiente.** No se podrá escalar un módulo por separado. Dentro del alcance (200 usuarios simultáneos, una sola instancia) no es necesario, y los límites de módulo permiten extraer uno si algún día hiciera falta.
5. **Bloqueo pesimista en existencias.** Serializa los movimientos del mismo producto y almacén. Como las transacciones son breves y el conflicto real es poco frecuente, el costo de rendimiento es bajo frente a la garantía de no sobrevender.

### 2.5 Decisiones de diseño de detalle

Complementan la tabla 2.2 en puntos que el SRS no fija.

| ID | Decisión | Alternativa descartada |
|---|---|---|
| AD-21 | Paquete base del backend: `com.techsupply.erp` | Cualquier otro nombre; no afecta la arquitectura |
| AD-22 | **Nómina y RR. HH.** se agrupa lógicamente bajo Contabilidad y se implementa como paquete propio (`contabilidad.nomina`) con la estructura de capas de un módulo. El núcleo contable no depende de él | Tratarlo como submódulo de Gestión Maestra |
| AD-23 | Las migraciones Flyway viven en `backend/src/main/resources/db/migration` (V1 a V8), viajan dentro del JAR y se aplican al arrancar | Mantenerlas en una carpeta `database/` fuera del backend |
| AD-24 | JWT firmado con HMAC y secreto tomado de la variable de entorno `SECURITY_JWT_SECRET` (al menos 32 caracteres); token de renovación opaco, guardado con hash y enviado en el cuerpo JSON de las peticiones de renovación y cierre de sesión | RS256 con par de claves; token de renovación en una cookie |
| AD-26 | Motor de PDF: plantillas Thymeleaf (`resources/templates/`) convertidas a PDF con OpenHTMLtoPDF detrás de `GeneradorPdf`; códigos de barras Code128 con ZXing | JasperReports, sugerido por el enunciado |
| AD-28 | Caché propia en memoria (`DashboardCache`) con vigencia de 60 s | Caffeine o Redis |
| AD-29 | La clave de cifrado del salario se recibe por la variable de entorno `SALARIO_CIFRADO_KEY` | Gestor de secretos externo |
| AD-30 | Swagger UI y la especificación OpenAPI son públicos (no exigen token) para facilitar las pruebas y la revisión de la API | Restringirlos al rol Administrador |
| AD-31 | Pool de conexiones HikariCP con un máximo de 10 y un mínimo de 2 conexiones inactivas, configurable con `DB_POOL_MAX_SIZE` y `DB_POOL_MIN_IDLE` | Otro valor fijo |
| AD-32 | Los escuchas síncronos usan `@EventListener`; los de avisos usan `@TransactionalEventListener(AFTER_COMMIT)`, y el envío de notificaciones se ejecuta con `@Async` | Bus de mensajes externo |
| AD-33 | Las transiciones de estado (requisición, orden de compra, recepción, cotización, orden de venta, periodo) se validan con enumeraciones y reglas en la capa de negocio, sin un motor de estados | Biblioteca de máquinas de estado |
| AD-34 | Las tareas programadas usan el planificador de Spring en una sola instancia: evaluación de productos obsoletos y barrido de stock bajo, ambas diarias a las 06:00 con expresión cron configurable | Planificador externo |
| AD-35 | Perfiles de Spring: `dev` (predeterminado), `test`, `prod`, `postgres` (Docker Compose e integración continua) y `cli` (menú de administración en terminal). Difieren solo en configuración y secretos | — |

---

## 3. Arquitectura general

### 3.1 Descripción general

TechSupply ERP es una aplicación web. Los empleados usan una aplicación Angular que consume una API REST implementada con Spring Boot, que persiste en PostgreSQL. El backend, la base de datos y un servidor de correo de pruebas se ejecutan en tres contenedores Docker (sección 8).

El backend es un **monolito modular**: un solo artefacto que contiene siete módulos de negocio, un submódulo (Nómina y RR. HH.), siete componentes reutilizables, un paquete de escuchas de integración y un núcleo compartido de contratos de eventos y utilidades.

### 3.2 Estilo arquitectónico: monolito modular

| Característica | Cómo se aplica |
|---|---|
| Un solo despliegue | Un JAR de Spring Boot en un contenedor |
| Módulos con límites claros | Un paquete por módulo, con fachada pública en `api` [AD-03] |
| Dependencias acíclicas | Sin ciclos entre los paquetes de primer nivel, verificado con ArchUnit (AR-05) [AD-18] |
| Transacciones locales | Una sola base de datos y una sola transacción por operación de negocio [AD-05] |
| Desacoplamiento por eventos | Eventos de dominio para los efectos entre módulos [AD-04, AD-06] |
| Evolución | Cada módulo podría extraerse como servicio a partir de su fachada y sus eventos |

No es un "monolito en capas sin módulos": las capas existen **dentro de cada módulo**.

### 3.3 Arquitectura de cinco capas

Vista gráfica: `diagrams/plantuml/arquitectura/capas.puml`.

![Figura 1. Arquitectura de cinco capas](../../diagrams/rendered/arquitectura/capas.png)

*Figura 1. Arquitectura de cinco capas (`diagrams/plantuml/arquitectura/capas.puml`).*

| Capa | Responsabilidades | Tecnología | Ubicación | No debe |
|---|---|---|---|---|
| 1. Presentación | Interfaz de los empleados; validación de entrada para el usuario; control de menús por rol; manejo del token y de errores | Angular, TypeScript | `frontend/` | Contener reglas de negocio; confiar en sus propios permisos |
| 2. Servicios REST | Exponer la API; autorizar cada endpoint por rol; validar y convertir DTO; publicar el contrato OpenAPI | Spring Web, Spring Security, springdoc | `backend/…/<módulo>/rest` | Acceder a repositorios ni a entidades; contener reglas de negocio |
| 3. Lógica de negocio | Reglas de negocio, cálculos, transiciones de estado, orquestación, segregación de funciones, auditoría y publicación de eventos | Servicios de Spring, eventos de Spring | `backend/…/<módulo>/negocio`, `componentes/` e `integracion/eventos` | Conocer HTTP |
| 4. Acceso a datos | Repositorios, consultas, especificaciones, paginación, bloqueos y consultas nativas de reportes | Spring Data JPA, Hibernate | `backend/…/<módulo>/datos` | Contener reglas de negocio |
| 5. Persistencia | Esquema relacional normalizado, claves foráneas, restricciones y migraciones | PostgreSQL 16, Flyway | `backend/src/main/resources/db/migration` | Depender de la aplicación |

El modelo de dominio (entidades y enumeraciones) vive en `<módulo>/dominio` y es compartido por las capas 3 y 4 de ese módulo [AD-33 limita las transiciones a la capa 3].

### 3.4 Relación entre módulos, capas y vistas 4+1

Los módulos, las capas y las vistas no son tres arquitecturas distintas.

- **Capas**: dividen el sistema en responsabilidades técnicas.
- **Módulos**: dividen el sistema en dominios de negocio. Cada módulo contiene las capas 2 a 4 y usa las capas 1 y 5.
- **Vistas 4+1**: son seis formas de describir esa misma estructura (cinco vistas más los escenarios que las unen).

| Vista 4+1 | Qué muestra de la misma estructura | Capas que destaca | Diagrama | Sección |
|---|---|---|---|---|
| Casos de uso (+1) | Qué hacen los actores con cada módulo | Todas, desde la perspectiva del usuario | `casos-uso/*.puml` (siete diagramas, uno por módulo) | 4 |
| Lógica | Módulos, clases del dominio y modelo de datos | 3 y 4 | `clases/*.puml` (doce diagramas) y `docs/database/modelo-er.md` | 5 |
| Procesos | Cómo colaboran módulos y capas en tiempo de ejecución, y cómo fluye el trabajo entre responsables | Todas, en secuencia | `secuencia/*.puml` (seis) y `actividad/*.puml` (cuatro) | 6 |
| Implementación | Cómo se organiza el código en directorios, paquetes y componentes | Todas, por paquete | `arquitectura/componentes.puml`, `arquitectura/capas.puml` | 7 |
| Despliegue | En qué nodos se ejecuta | 1, 2 a 4 (backend) y 5 | `arquitectura/despliegue.puml` | 8 |

**Matriz módulo × capa**

| Módulo | 1 Presentación | 2 Servicios REST | 3 Lógica de negocio | 4 Acceso a datos | 5 Persistencia |
|---|---|---|---|---|---|
| Gestión Maestra | `features/maestra` | `maestra/rest` | `maestra/negocio` | `maestra/datos` | Tablas de maestros |
| Compras | `features/compras` | `compras/rest` | `compras/negocio` | `compras/datos` | Tablas de compras |
| Inventario | `features/inventario` | `inventario/rest` | `inventario/negocio` | `inventario/datos` | Existencias y movimientos |
| Ventas | `features/ventas` | `ventas/rest` | `ventas/negocio` | `ventas/datos` | Documentos de venta |
| Contabilidad | `features/contabilidad` | `contabilidad/rest` | `contabilidad/negocio` | `contabilidad/datos` | Plan de cuentas y asientos |
| Nómina y RR. HH. | — | — | `contabilidad/nomina/negocio` | — | Nómina, asistencia y vacaciones |
| Reportería | `features/reporteria` | `reporteria/rest` | `reporteria/negocio` | `reporteria/datos`: SQL nativo de solo lectura | Sin tablas propias de negocio |
| Seguridad | `features/login` y `core/` | `seguridad/rest` | `seguridad/negocio` | `seguridad/datos` | Usuarios, roles, bitácora |

### 3.5 Flujo general de una petición

1. El navegador envía la petición HTTP a `/api/v1`. En desarrollo pasa por el proxy del servidor de Angular, que la reenvía al `backend`.
2. En la capa de **Servicios REST**, el filtro JWT valida la firma y la vigencia del token y establece la identidad y los roles del usuario.
3. La anotación `@PreAuthorize` del endpoint comprueba el rol; el controlador valida el DTO de entrada (Bean Validation).
4. Se invoca el servicio de **Lógica de negocio**, que abre la transacción.
5. El servicio aplica las reglas y la segregación de funciones, y usa el componente de Validación.
6. Consulta o modifica datos mediante los repositorios de la capa de **Acceso a datos** (con bloqueos si corresponde) y, si cruza módulos, las fachadas `*Api`.
7. Registra la auditoría con `ServicioAuditoria` y publica los eventos de dominio. Los escuchas síncronos se procesan dentro de la misma transacción.
8. Al confirmar la transacción, se procesan los avisos posteriores al commit.
9. El servicio devuelve el resultado; el controlador lo convierte en DTO de salida.
10. Si ocurre una excepción, `GlobalExceptionHandler` la traduce a una respuesta uniforme (`ErrorResponse`: fecha, código HTTP, error, mensaje, ruta y detalle por campo) [SRS 8.5], y la transacción se revierte.

### 3.6 Reglas de dependencia

| Regla | Verificación |
|---|---|
| `rest` no accede a `datos` ni a `dominio`; `negocio` no depende de `rest`; `datos` no depende de `negocio` ni de `rest` | ArchUnit (AR-01 a AR-03) |
| Gestión Maestra, Compras e Inventario solo usan el paquete `api` de otro módulo | ArchUnit (AR-04) |
| Los paquetes de primer nivel no forman ciclos | ArchUnit (AR-05) |
| El núcleo contable no depende de `contabilidad.nomina` | ArchUnit (AR-06) |
| `comun` y `componentes` no dependen de los módulos | ArchUnit (AR-07) |
| Ninguna clase de `rest` usa repositorios | ArchUnit (AR-08) |
| El frontend solo se comunica con el backend mediante la API REST | Revisión de código |

---

## 4. Vista de casos de uso

Diagramas: `diagrams/plantuml/casos-uso/`, uno por módulo para mantenerlos legibles. El catálogo completo, con los requisitos que cubre cada caso de uso, está en SRS 11.2. Los identificadores conservan su numeración original.

| Archivo | Módulo | Casos de uso |
|---|---|---|
| `casos-uso/gestion-maestra.puml` | Gestión Maestra | CU-01, CU-02, CU-03 y CU-05 |
| `casos-uso/compras.puml` | Compras | CU-06 a CU-09 y CU-11 |
| `casos-uso/inventario.puml` | Inventario | CU-12 a CU-18 |
| `casos-uso/ventas.puml` | Ventas | CU-19 a CU-23 |
| `casos-uso/contabilidad.puml` | Contabilidad | CU-29 a CU-33 |
| `casos-uso/reporteria.puml` | Reportería | CU-39 y CU-40 |
| `casos-uso/seguridad.puml` | Seguridad | CU-42 a CU-44 |

Cuando un caso de uso incluye a uno de otro módulo, el diagrama lo muestra en un recuadro gris "Otros módulos (referencia)", sin repetir su definición.

### 4.1 Actores

Los actores humanos corresponden a los roles del sistema (SRS 4.8.1).

| Actor | Rol | Descripción | Fuente |
|---|---|---|---|
| Dirección | DIRECCION | Consulta dashboards, reportes y análisis; autoriza ajustes y reabre periodos | SRS 2.3, 4.8.3 |
| Gerente de compras | COMPRAS | Gestiona productos, proveedores, almacenes, requisiciones y órdenes de compra; autoriza recepciones con diferencia de precio | SRS 2.3 |
| Almacenista | ALMACEN | Recibe mercancía, registra movimientos, ajustes, conteos y remisiones; usa códigos de barras | SRS 2.3 |
| Logística | LOGISTICA | Consulta existencias, captura ajustes y conteos, y atiende alertas | SRS 2.3 |
| Ejecutivo de ventas | VENTAS | Gestiona clientes, cotizaciones y órdenes de venta | SRS 2.3 |
| Finanzas | FINANZAS | Registra asientos manuales, cierra periodos, emite facturas y registra pagos de clientes | SRS 2.3 |
| Contabilidad | CONTABILIDAD | Administra el plan de cuentas y consulta la información contable | SRS 2.3 |
| RR. HH. | RRHH | Consulta los costos de personal | SRS 2.3 |
| Administrador | ADMIN | Tiene acceso a todas las operaciones y consulta la bitácora | SRS 2.3 |
| Auditor | AUDITOR | Consulta la bitácora y la información de los módulos, sin escritura | SRS 2.3 |
| Sistema | No humano | Ejecuta eventos de dominio y tareas programadas | SRS 4.5.2 |
| Servidor de correo | Adaptador simulado | Recibe el aviso de emisión de la orden de compra | SRS 8.3, DA-08 |

En el diagrama, "Usuario interno" es un actor abstracto del que se generalizan los roles; se usa para los casos de uso que corresponden a todos (CU-39, CU-40 y CU-43).

### 4.2 Casos de uso por módulo

| Módulo | Casos de uso |
|---|---|
| Gestión Maestra | CU-01, CU-02, CU-03 y CU-05 |
| Compras | CU-06 a CU-09 y CU-11 |
| Inventario | CU-12 a CU-18 |
| Ventas | CU-19 a CU-23 |
| Contabilidad | CU-29 a CU-33 |
| Reportería | CU-39 y CU-40 (CU-40 incluye el reporte de costos de personal del submódulo Nómina y RR. HH.) |
| Seguridad | CU-42 a CU-44 |

### 4.3 Casos de uso que unifican las demás vistas

| Caso de uso o flujo | Vista lógica | Vista de procesos | Vista de despliegue |
|---|---|---|---|
| CU-06 a CU-09 y CU-11 (Flujo A) | Compras, Inventario, Gestión Maestra, Contabilidad | `secuencia/requisiciones.puml`, `secuencia/compras.puml`, `secuencia/devoluciones.puml`, `actividad/compras.puml` | Backend y base de datos; correo con adaptador simulado |
| CU-19 a CU-23 (Flujo B) | Ventas, Inventario, Gestión Maestra, Contabilidad | `secuencia/ventas.puml`, `actividad/ventas.puml` | Backend y base de datos |
| CU-29 a CU-33 (Contabilidad) | Contabilidad, Gestión Maestra | `secuencia/contabilidad.puml`, `actividad/contabilidad-*.puml` | Backend y base de datos |
| CU-43 | Seguridad, Autenticación | `secuencia/autenticacion.puml` | Backend y base de datos |

Las relaciones `<<include>>` reflejan los flujos del SRS 3.6 y la tabla de eventos de la sección 5.5: la recepción y la devolución registran un movimiento de inventario y se contabilizan; la remisión, los pagos de clientes y los ajustes se contabilizan; y gestionar una orden de venta incluye el control de crédito.

![Figura 2. Casos de uso de Compras](../../diagrams/rendered/casos-uso/compras.png)

*Figura 2. Casos de uso de Compras (`diagrams/plantuml/casos-uso/compras.puml`).*

![Figura 3. Casos de uso de Ventas](../../diagrams/rendered/casos-uso/ventas.png)

*Figura 3. Casos de uso de Ventas (`diagrams/plantuml/casos-uso/ventas.puml`).*

![Figura 4. Casos de uso de Contabilidad](../../diagrams/rendered/casos-uso/contabilidad.png)

*Figura 4. Casos de uso de Contabilidad (`diagrams/plantuml/casos-uso/contabilidad.puml`).*

---

## 5. Vista lógica

Diagramas: `diagrams/plantuml/clases/` (doce diagramas, uno por archivo) y `docs/database/modelo-er.md` (modelo entidad-relación). La vista de módulos y componentes está en `arquitectura/componentes.puml` (sección 7).

### 5.1 Módulos y responsabilidades

| Módulo | Responsabilidad | Requisitos del SRS | Qué posee (datos) |
|---|---|---|---|
| Gestión Maestra | Catálogos de productos, líneas, proveedores, clientes y almacenes; clasificación de productos; histórico de precios | RF-001 a RF-003, RF-005 y RF-007 | Productos, líneas, proveedores, histórico de precios, clientes, almacenes, departamentos y empleados |
| Compras | Requisiciones, órdenes de compra, recepciones, devoluciones y cuentas por pagar | RF-008 a RF-011 y RF-013 | Requisiciones, órdenes, recepciones, devoluciones, cuentas por pagar |
| Inventario | Existencias, movimientos inmutables, reservas, ajustes, conteos, alertas, rotación y ABC, etiquetas | RF-014 a RF-019 | Existencias, movimientos, ajustes, conteos, alertas |
| Ventas | Cotizaciones, órdenes de venta, remisiones, facturas internas, crédito y pagos de clientes | RF-020 a RF-025.1 | Cotizaciones, órdenes, remisiones, facturas, pagos |
| Contabilidad | Plan de cuentas, periodos, asientos automáticos y manuales, contraasientos, mayor, balance de prueba y estados financieros | RF-028 a RF-032 y RF-034 | Cuentas, periodos, asientos y partidas |
| Nómina y RR. HH. (submódulo) | Modelo de nómina, asistencia y vacaciones; sus recibos alimentan el reporte de costos de personal | RF-038 | Periodos y recibos de nómina, asistencias, vacaciones |
| Reportería | Dashboards por rol, catálogo de reportes exportables, ABC, rentabilidad por cliente y margen operativo | RF-039 a RF-043 | Sin datos propios de negocio |
| Seguridad | Usuarios, roles, permisos, sesiones y consulta de auditoría | RF-044 a RF-046.1 | Usuarios, roles, permisos, tokens de renovación, bitácora, notificaciones |

### 5.2 Componentes reutilizables

| Componente | Responsabilidad | Ubicación | Lo consumen |
|---|---|---|---|
| Autenticación | Inicio de sesión, emisión y validación de tokens, renovación, bloqueo por intentos, configuración de seguridad | `componentes/autenticacion` | Seguridad, y todos los módulos mediante el filtro JWT |
| Búsqueda avanzada | Filtros, ordenamiento y paginación estandarizados (`ConstructorEspecificaciones`, `ResultadoPaginado`) | `componentes/busqueda` | Maestra, Compras, Inventario, Ventas, Contabilidad, Seguridad |
| Generador de reportes | Puerto `GeneradorPdf` para documentos y reportes | `componentes/reporteria` | Compras (orden de compra), Inventario (etiquetas), Reportería |
| Auditoría | Registro de cambios con valores anteriores y nuevos, y de eventos de sesión | `componentes/auditoria` | Maestra, Compras, Inventario, Ventas, Contabilidad, Autenticación |
| Notificaciones | Avisos en la aplicación, correo y SMS mediante adaptadores | `componentes/notificaciones` | Compras, Seguridad, escuchas de integración |
| Validación | Reglas de negocio centralizadas y mensajes de error | `componentes/validacion` | Maestra, Ventas, Contabilidad, Reportería |
| CRUD | Operaciones base de alta, consulta, modificación y baja lógica (`AbstractCrudService`) | `componentes/crud` | Servicios de productos, líneas, proveedores, clientes y almacenes |

Los siete componentes cumplen la meta de la rúbrica (≥ 7) y cada uno se usa en tres o más contextos [SRS 2.5, 10.2].

### 5.3 Estructura interna de un módulo

| Paquete | Capa | Contenido | Visible para otros módulos |
|---|---|---|---|
| `api` | Contrato público | Fachada (`*Api`) y DTO de intercambio | Sí |
| `rest` | 2. Servicios REST | Controladores y mapeadores | No |
| `negocio` | 3. Lógica de negocio | Servicios, reglas, fábricas, estrategias | No |
| `datos` | 4. Acceso a datos | Repositorios, especificaciones, consultas nativas | No |
| `dominio` | Modelo compartido por las capas 3 y 4 | Entidades y enumeraciones | Según AD-07 |
| `integracion` | Adaptadores | Adaptadores de sistemas externos (Ventas y Reportería) | No |

### 5.4 Dependencias entre módulos

Dependencias síncronas: el módulo de la fila usa la fachada pública o las entidades del de la columna. El resto de la comunicación es por eventos.

| Módulo ↓ usa → | Gestión Maestra | Inventario | Seguridad |
|---|---|---|---|
| Compras | `GestionMaestraApi`: proveedores, productos, almacenes e histórico de precios | `InventarioApi`: entrada por recepción y salida por devolución | — |
| Inventario | `GestionMaestraApi`: productos y almacenes | — | — |
| Ventas | `GestionMaestraApi` y entidades: clientes, productos, almacenes, empleados | `InventarioApi`: disponibilidad, reserva y salida | Entidad Usuario |
| Contabilidad (y Nómina) | Entidades Departamento y Empleado | — | Entidad Usuario |
| Seguridad | Entidades Empleado y Cliente (vínculo del usuario) | — | — |
| Reportería | — | `InventarioApi`: análisis ABC | — |

Además:
- Reportería lee con SQL nativo las tablas de los demás módulos para dashboards y reportes.
- Los escuchas de `integracion.eventos` usan `ComprasApi`, `VentasApi`, `InventarioApi`, `ContabilidadApi` y `GestionMaestraApi`; para la requisición automática, `EscuchaCompras` usa el repositorio de requisiciones.
- Gestión Maestra no depende de ningún otro módulo. El grafo es acíclico (AR-05).

Las dependencias están ilustradas en `arquitectura/componentes.puml`.

### 5.5 Eventos de dominio

Los contratos de los eventos están en `comun.eventos` y los escuchas en `integracion.eventos` [AD-06]. La tabla amplía la de SRS 6.3 con el tipo de procesamiento [AD-05, AD-32].

| Evento | Productor | Consumidores y efecto | Procesamiento |
|---|---|---|---|
| StockBajoDetectado | Inventario | Compras: crea la requisición si no hay otra abierta. Notificaciones: aviso en la aplicación | Síncrono (requisición); tras el commit (aviso) |
| OrdenCompraEmitida | Compras | — (registro de la emisión) | — |
| RecepcionConfirmada | Compras | Contabilidad: asiento de compra. Notificaciones: aviso | Síncrono (asiento); tras el commit (aviso) |
| DevolucionRegistrada | Compras | Contabilidad: asiento de devolución | Síncrono |
| OrdenConfirmada | Ventas | Inventario: aviso de la confirmación (la reserva se hace por la fachada) | Síncrono |
| RemisionEmitida | Ventas | Ventas: genera la factura. Contabilidad: asiento de costo de ventas | Síncrono |
| FacturaEmitida | Ventas | Contabilidad: asiento de venta | Síncrono |
| PagoRegistrado | Ventas | Contabilidad: asiento de cobro | Síncrono |
| AjusteAutorizado | Inventario | Contabilidad: asiento de ajuste | Síncrono |
| NominaAprobada, NominaPagada | Nómina y RR. HH. | Contabilidad: escuchas de nómina | Síncrono |
| PeriodoCerrado | Contabilidad | — (registro del cierre) | — |

La bitácora de auditoría no usa eventos: cada servicio la registra de forma explícita en su transacción [AD-11].

Regla de diseño: la consulta de disponibilidad, la reserva al confirmar y la salida al remitir son llamadas a `InventarioApi` dentro de la transacción de Ventas. Si la reserva falla por disponibilidad o por concurrencia, se revierte la confirmación completa (CA-014-4).

### 5.6 Fachadas públicas

| Módulo | Fachada | Operaciones | Quién la usa |
|---|---|---|---|
| Gestión Maestra | `GestionMaestraApi` | Consulta de productos, proveedores, almacenes, clientes, empleados y departamentos; búsqueda de productos; registro de precios en el histórico | Compras, Inventario, Ventas, escuchas |
| Inventario | `InventarioApi` | Disponibilidad; reserva y liberación; entradas y salidas por compra, venta, devolución y ajuste; consulta de ajustes; análisis ABC | Compras, Ventas, Reportería, escuchas |
| Compras | `ComprasApi` | Orden desde requisición, emisión, y consulta de recepciones, devoluciones y órdenes para contabilizar | Escuchas |
| Ventas | `VentasApi` | Crédito disponible; consulta de remisiones, facturas y pagos para contabilizar; factura desde remisión | Escuchas |
| Contabilidad | `ContabilidadApi` | Registro de asientos; consulta de presupuesto | Escuchas |

### 5.7 Conceptos principales del dominio

Los conceptos se detallan en el diagrama de clases (sección 5.8) y en el modelo entidad-relación (sección 5.9). Esta tabla resume los principales por módulo [SRS 7.1, 7.4].

| Módulo | Conceptos principales |
|---|---|
| Gestión Maestra | Producto, Línea de producto, Proveedor, Histórico de precios, Cliente, Departamento, Empleado, Almacén, Ruta y zona de entrega |
| Compras | Requisición, Orden de compra, Recepción, Devolución, Cuenta por pagar, Pago a proveedor |
| Inventario | Existencia (producto y almacén), Movimiento de inventario, Ajuste, Conteo, Alerta |
| Ventas | Cotización, Orden de venta, Remisión, Factura, Pago, Envío, Comisión de vendedor |
| Contabilidad | Cuenta contable, Periodo contable, Asiento y partidas, Presupuesto |
| Nómina y RR. HH. | Periodo de nómina, Recibo de nómina, Asistencia, Vacaciones |
| Seguridad | Usuario, Rol, Permiso, Tokens, Autorización, Registro de auditoría, Notificación |
| Núcleo compartido | Parámetro de configuración, Secuencia de numeración |

Decisiones de modelado que afectan la arquitectura:
- Los asientos se modelan con encabezado y partidas para garantizar la partida doble [SRS 4.5.2, DA-26].
- Entre módulos, las referencias siguen AD-07: por identificador en Compras e Inventario y por asociación en Ventas, Contabilidad y Seguridad.
- El asiento guarda su documento origen como tipo, número e identificador [RN-F04].

### 5.8 Diagrama de clases

La carpeta `diagrams/plantuml/clases/` contiene doce diagramas, uno por archivo, cada uno pequeño y legible. Todos usan los mismos nombres de clase que el código y se corresponden con las tablas del modelo ER (tabla de la sección 11.3 de `modelo-er.md`).

![Figura 5. Diagrama de clases: visión general de los agregados principales](../../diagrams/rendered/clases/general.png)

*Figura 5. Diagrama de clases: visión general de los agregados principales (`diagrams/plantuml/clases/general.puml`).*

| Archivo (en `diagrams/plantuml/clases/`) | Contenido |
|---|---|
| `general.puml` | Visión general: los agregados principales de cada módulo y sus relaciones |
| `gestion-maestra.puml` | Producto, línea de producto, proveedor y su histórico de precios, cliente, departamento, empleado, almacén, rutas y zonas |
| `compras.puml` | Requisición, orden de compra, recepción, devolución, cuenta por pagar y pago a proveedor |
| `inventario.puml` | Existencia, movimiento, ajuste, conteo y alerta |
| `ventas.puml` | Cotización, orden de venta, remisión, factura, pago, envío y comisión |
| `contabilidad.puml` | Plan de cuentas, periodo, asiento con partidas y presupuesto |
| `nomina.puml` | Periodo y recibo de nómina, asistencia y vacaciones (submódulo) |
| `seguridad-nucleo.puml` | Usuario, rol, permiso, tokens, autorización, bitácora, notificación, parámetro y secuencia |
| `patrones-negocio.puml` | Factory y Strategy (sección 10) |
| `patrones-integracion.puml` | Observer: eventos de dominio y sus escuchas (sección 10) |
| `patrones-adaptadores.puml` | Adapter: puertos y adaptadores (sección 10) |
| `patrones-capas.puml` | MVC, DAO/Repository, fachada y DTO, con un ejemplo de Compras (sección 10) |

Convenciones:
- Los atributos son las columnas de la tabla en `camelCase`. Las claves foráneas se expresan como asociaciones, no como atributos.
- Los valores derivados (saldo de una factura, existencia disponible, neto de un recibo) aparecen como operaciones, porque no se almacenan [modelo ER, sección 8.3].
- Las clases de otros módulos se muestran como recuadros con el nombre del módulo y las referencias por identificador se dibujan punteadas [AD-07].
- Los estados y tipos son enumeraciones con los valores del código.
- Los diagramas del **dominio** no muestran controladores, servicios ni repositorios; estos aparecen solo en los diagramas de patrones, para no mezclar niveles.

### 5.9 Modelo entidad-relación

`docs/database/modelo-er.md` define 59 tablas, 413 columnas y 105 claves foráneas, con el diagrama publicado en dbdiagram.io (código DBML en `docs/database/modelo-er.dbml`), el diccionario de datos, las restricciones y el análisis de normalización.

| Aspecto | Resumen |
|---|---|
| Origen de las tablas | 14 del esquema conceptual del enunciado, 36 agregadas en el SRS 7.1 y 9 agregadas por el modelo (SRS 7.4) |
| Normalización | Tercera forma normal. Las excepciones controladas son: resumen de existencias, totales y costos instantáneos, e identificadores polimórficos en asientos, autorizaciones y auditoría |
| Referencias entre módulos | Claves foráneas en la base; en el código, por identificador o por asociación según AD-07 |
| Registros inmutables | Movimientos, asientos, partidas, facturas, pagos, bitácora y otros: la aplicación solo los inserta |
| Concurrencia y numeración | Bloqueo de fila en existencias y secuencias [AD-13, AD-14] |
| Cifrado | Salario cifrado por la aplicación con AES-GCM [AD-20] |
| Atributos derivados | No se almacenan; se obtienen con consultas [modelo ER, sección 8.3] |

---

## 6. Vista de procesos

Los **diagramas de secuencia** muestran la colaboración entre capas y módulos, y los **diagramas de actividad** muestran el flujo de trabajo entre los responsables de cada proceso (carriles). Los participantes se llaman igual que las clases del código.

### 6.1 Flujo A: compra a pago

Diagramas: `diagrams/plantuml/secuencia/requisiciones.puml`, `secuencia/compras.puml` y `secuencia/devoluciones.puml` (colaboración), y `diagrams/plantuml/actividad/compras.puml` (flujo con responsables). Cubren RF-008 a RF-011 y RF-013 [SRS 3.2, 3.6].

| Fase | Qué ocurre | Decisión arquitectónica |
|---|---|---|
| 1. Requisición | Una salida deja la existencia en el umbral; Inventario publica `StockBajoDetectado` y Compras crea la requisición si no hay otra abierta. También se captura de forma manual | Evento síncrono; la requisición se crea en la misma transacción de la salida (CA-008-1) |
| 2. Aprobación | Compras aprueba o rechaza con motivo | Validación en la capa de negocio (RF-008.1) |
| 3. Orden de compra | Se genera desde la requisición o se captura, y queda en BORRADOR. Al emitirla se numera (OC-n), se registra el histórico de precios y se envía el aviso por correo al proveedor; su PDF se descarga bajo demanda | Fachada de Gestión Maestra; adaptador de correo; `GeneradorPdf` |
| 4. Recepción | Se validan cantidad, calidad y precio; una diferencia de precio deja la recepción EN_REVISION hasta que otro usuario de Compras la autorice | Segregación de funciones en la capa de negocio [AD-10] |
| 5. Confirmación | Una sola transacción registra la entrada de las líneas aceptadas con costo promedio, la cuenta por pagar, el estado de la orden, el asiento y la bitácora | `InventarioApi` y evento síncrono `RecepcionConfirmada` [AD-05]; si algo falla, todo se revierte (CA-029-5) |
| 6. Devolución | Las unidades devueltas salen del inventario y se genera el asiento de devolución | `InventarioApi` y evento síncrono `DevolucionRegistrada` |

### 6.2 Flujo B: pedido a cobro

Diagramas: `diagrams/plantuml/secuencia/ventas.puml` y `diagrams/plantuml/actividad/ventas.puml`. Cubren RF-020 a RF-025.1 [SRS 3.4, 3.6].

| Fase | Qué ocurre | Decisión arquitectónica |
|---|---|---|
| 1. Cotización | Ventas captura la cotización con su vigencia y la hace vigente | Validación en la capa de negocio |
| 2. Orden de venta | La cotización vigente se convierte en orden de venta | Trazabilidad a la cotización de origen |
| 3. Confirmación | Se valida el crédito del cliente y se reservan las existencias de cada línea | `ValidadorCredito`; `InventarioApi` con bloqueo pesimista [AD-13] |
| 4. Remisión y factura | Una transacción registra la remisión, la salida, el asiento de costo, la factura automática y el asiento de venta | `InventarioApi`; eventos síncronos `RemisionEmitida` y `FacturaEmitida` |
| 5. Pago | Finanzas registra el pago y se genera el asiento de cobro | Evento síncrono `PagoRegistrado` |

### 6.3 Contabilidad

Diagramas: `diagrams/plantuml/secuencia/contabilidad.puml` y los diagramas de actividad `diagrams/plantuml/actividad/contabilidad-automatica.puml` (asiento automático) y `contabilidad-periodo.puml` (ciclo del periodo). Cubren RF-028 a RF-032 y RF-034 [SRS 3.5].

| Fase de la secuencia | Qué ocurre | Decisión arquitectónica |
|---|---|---|
| 1. Asiento automático | Un evento operativo llega a `EscuchaContabilidad`, que consulta el documento con la fachada del módulo origen y registra el asiento con `ContabilidadApi`: verifica periodo abierto, cuentas de detalle activas y balance, numera (AST-n), guarda y audita | Evento síncrono en la misma transacción; un fallo revierte la operación origen [AD-05] |
| 2. Asiento manual y contraasiento | Finanzas captura un asiento balanceado o revierte uno existente | Validación de rol y de partida doble |
| 3. Consultas | Mayor, balance de prueba, estados financieros y trazabilidad al documento origen | Agregación en SQL |
| 4. Periodos | Finanzas cierra el periodo; Dirección lo reabre con motivo registrado en la bitácora | Autorización por rol |

### 6.4 Autenticación y autorización

Diagrama: `diagrams/plantuml/secuencia/autenticacion.puml`. Detalle en la sección 9.

### 6.5 Otros procesos relevantes

**Tareas programadas** [AD-34]:
- Evaluación diaria de productos obsoletos (RN-I08).
- Barrido diario de productos con stock bajo, que publica `StockBajoDetectado` (RF-017).

**Generación de documentos.** La orden de compra, las etiquetas de producto y los reportes pasan por `GeneradorPdf` con plantillas Thymeleaf versionadas en el repositorio (`resources/templates/`).

**Consulta de dashboards y reportes.**
1. El controlador de Reportería verifica el rol del usuario (RN-R01).
2. El servicio obtiene del caché los indicadores vigentes (≤ 60 s) o los calcula con consultas SQL nativas.
3. Para reportes, el servicio valida los parámetros (rango de fechas) y exporta a PDF o CSV (RN-R05).

**Concurrencia en inventario (CA-014-4).** Dos salidas simultáneas de 30 sobre una existencia de 50:
1. La primera transacción bloquea la fila de existencia, descuenta 30 y confirma.
2. La segunda espera el bloqueo, lee 20 y rechaza la operación por existencia insuficiente (RN-I02).
3. El rechazo revierte la transacción completa de la operación que la invocó.

**Errores.**
- Una excepción de validación o de negocio revierte la transacción y devuelve una respuesta uniforme.
- Un fallo en un escucha síncrono revierte la operación completa.
- Un fallo en un aviso posterior al commit no revierte la operación: se registra en el log de la aplicación.

**Estados.** Los ciclos de vida de requisición, orden de compra, recepción, cotización, orden de venta y factura son los de SRS 4.2.1 y 4.4.1. Se validan en la capa de negocio [AD-33].

---

## 7. Vista de implementación

Diagramas: `diagrams/plantuml/arquitectura/componentes.puml` y `diagrams/plantuml/arquitectura/capas.puml`.

![Figura 6. Componentes del monolito modular](../../diagrams/rendered/arquitectura/componentes.png)

*Figura 6. Componentes del monolito modular (`diagrams/plantuml/arquitectura/componentes.puml`).*

### 7.1 Organización del repositorio

```text
techsupply-erp/
├── .github/workflows/  Integración continua (ci.yml)
├── backend/            Aplicación Spring Boot (monolito modular)
├── database/           Scripts SQL de creación y de datos de ejemplo
├── diagrams/
│   ├── plantuml/       Fuentes: un diagrama por archivo, agrupados por tipo
│   │   ├── casos-uso/      Siete diagramas, uno por módulo
│   │   ├── clases/         Doce diagramas (visión general, siete del dominio y cuatro de patrones)
│   │   ├── secuencia/      requisiciones, compras, devoluciones, ventas, contabilidad y autenticacion
│   │   ├── actividad/      compras, ventas y dos de contabilidad (automatica y periodo)
│   │   └── arquitectura/   capas, componentes y despliegue
│   └── rendered/       Imágenes generadas, con la misma estructura y nombres
├── docs/
│   ├── architecture/   SAD.md, diagramas.md y matriz-componentes.md
│   ├── database/       modelo-er.md y modelo-er.dbml
│   ├── requirements/   SRS.md
│   └── testing/        Plan de pruebas, trazabilidad, guion E2E y resultados de rendimiento
├── frontend/           Aplicación Angular
├── scripts/            Render de diagramas, pruebas E2E, carga con k6 y trazabilidad
├── docker-compose.yml
└── README.md
```

### 7.2 Backend

```text
backend/
├── pom.xml
├── Dockerfile
└── src/
    ├── main/
    │   ├── java/com/techsupply/erp/
    │   │   ├── comun/                       Núcleo compartido
    │   │   │   ├── eventos/                 Contratos de eventos y publicador
    │   │   │   ├── excepciones/             Excepciones y respuesta uniforme de error
    │   │   │   ├── configuracion/           Configuración de OpenAPI
    │   │   │   ├── seguridad/               Usuario actual de la petición
    │   │   │   └── tipos/                   Secuencias, parámetros y tipos comunes
    │   │   ├── componentes/                 Componentes reutilizables
    │   │   │   ├── autenticacion/           JWT, sesiones y cadena de seguridad
    │   │   │   ├── busqueda/
    │   │   │   ├── reporteria/              Puerto GeneradorPdf
    │   │   │   ├── auditoria/
    │   │   │   ├── notificaciones/          Notificadores de correo, SMS y en la aplicación
    │   │   │   ├── validacion/
    │   │   │   └── crud/
    │   │   ├── integracion/
    │   │   │   └── eventos/                 Escuchas de eventos entre módulos
    │   │   ├── maestra/                     Gestión Maestra
    │   │   ├── compras/
    │   │   ├── inventario/
    │   │   ├── ventas/
    │   │   │   └── integracion/             TransportistaGateway y su adaptador simulado
    │   │   ├── contabilidad/
    │   │   │   └── nomina/                  Submódulo Nómina y RR. HH.
    │   │   ├── reporteria/                  Módulo Reportería
    │   │   │   └── integracion/             Adaptador GeneradorPdfHtml
    │   │   ├── seguridad/
    │   │   └── TechSupplyErpApplication.java
    │   └── resources/
    │       ├── application.yml              Configuración común
    │       ├── application-dev.yml
    │       ├── application-test.yml
    │       ├── application-prod.yml
    │       ├── application-postgres.yml     Perfil de Docker Compose y CI
    │       ├── db/migration/                Migraciones Flyway V1 a V8
    │       └── templates/                   Plantillas Thymeleaf de los PDF
    └── test/java/com/techsupply/erp/
        ├── arquitectura/                    Pruebas de ArchUnit
        └── …                                Pruebas unitarias por módulo y componente
```

Cada módulo (`maestra`, `compras`, `inventario`, `ventas`, `contabilidad`, `reporteria`, `seguridad`) tiene la misma estructura interna [sección 5.3]. `contabilidad/nomina` reserva esa misma estructura; su lógica está en `negocio` y `dominio`.

```text
<módulo>/
├── api/        Fachada pública y DTO de intercambio
├── rest/       Controladores y mapeadores
├── negocio/    Servicios, reglas, fábricas, estrategias
├── datos/      Repositorios, especificaciones y consultas
└── dominio/    Entidades y enumeraciones
```

El paquete `comun` y los componentes no pertenecen a ningún módulo y no dependen de ellos. La dirección de las dependencias es: módulos → componentes → `comun`; `integracion.eventos` depende de las fachadas de los módulos y de `comun.eventos`.

### 7.3 Reglas de arquitectura verificadas con ArchUnit

| ID | Regla |
|---|---|
| AR-01 | `rest` no accede a `datos` ni a `dominio` (usa DTO y `negocio`) |
| AR-02 | `negocio` no depende de `rest` |
| AR-03 | `datos` no depende de `negocio` ni de `rest` |
| AR-04 | Gestión Maestra, Compras e Inventario solo acceden al paquete `api` de otro módulo |
| AR-05 | Los paquetes de primer nivel no tienen dependencias cíclicas |
| AR-06 | `contabilidad` (núcleo) no depende de `contabilidad.nomina` |
| AR-07 | `comun` y `componentes` no dependen de los módulos |
| AR-08 | Ninguna clase de `rest` usa repositorios |
| AR-09 | Los controladores de un paquete `portal` solo pueden ubicarse en `ventas/rest/portal` |

### 7.4 Frontend

```text
frontend/
├── angular.json
├── package.json
├── proxy.conf.json        Proxy de desarrollo: /api → backend (puerto 8080)
└── src/app/
    ├── core/              Autenticación, interceptor HTTP, guard, directiva por rol y layout
    ├── shared/            Componentes reutilizables: tabla, diálogo de confirmación y modelos
    ├── features/          Pantallas por módulo, con carga diferida: login, maestra, compras,
    │                      inventario, ventas, contabilidad y reporteria
    └── maestra/, compras/, ventas/, contabilidad/, reporteria/
                           Servicios HTTP de cada módulo
```

Responsabilidades:
- Cada pantalla se carga de forma diferida y se corresponde con un módulo del backend.
- El *guard* exige sesión y la directiva por rol oculta opciones, pero la autoridad es el servidor.
- El interceptor agrega el token de acceso y renueva la sesión; los tokens se guardan en el almacenamiento local del navegador.
- El frontend no contiene reglas de negocio; solo validación de entrada para el usuario.

### 7.5 Base de datos

```text
backend/src/main/resources/db/migration/
    V1 a V8   Esquema, catálogo de cuentas, roles, parámetros, usuarios iniciales y periodos
database/
    Scripts SQL de creación y de datos de ejemplo
```

Las migraciones son la única forma de modificar el esquema y Flyway las aplica al arrancar el backend [AD-23]. El modelo de datos normalizado a 3FN está en `docs/database/modelo-er.md`.

### 7.6 Compilación, pruebas e integración continua

| Aspecto | Decisión |
|---|---|
| Construcción | Maven, un solo módulo [AD-18]; imagen Docker en dos etapas |
| Pruebas unitarias | JUnit 5 y Mockito sobre servicios, reglas, escuchas, componentes y controladores |
| Pruebas de arquitectura | ArchUnit (reglas AR-01 a AR-09) |
| Pruebas de extremo a extremo | `scripts/e2e-flujos.sh` recorre los flujos A y B contra el sistema desplegado con Docker Compose |
| Pruebas de carga | k6 (`scripts/carga-k6.js`) |
| Cobertura | JaCoCo, con la compilación fallando por debajo de 70 % de líneas [SRS 10.2] |
| Integración continua | GitHub Actions (`ci.yml`): `mvn clean verify` en cada push y pull request, con PostgreSQL 16 como servicio |
| Documentación | Render de los `.puml` a `diagrams/rendered/` y conversión de los documentos a PDF desde el repositorio |

---

## 8. Vista de despliegue

Diagrama: `diagrams/plantuml/arquitectura/despliegue.puml`.

### 8.1 Topología

El backend, la base de datos y el servidor de correo de pruebas se despliegan con Docker Compose en un servidor. El usuario trabaja desde su estación con un navegador; la aplicación Angular se sirve con el servidor de desarrollo de Angular, cuyo proxy reenvía `/api` al backend. Un lector de códigos de barras USB conectado a la estación se comporta como un teclado.

![Figura 7. Despliegue con Docker Compose](../../diagrams/rendered/arquitectura/despliegue.png)

*Figura 7. Despliegue con Docker Compose (`diagrams/plantuml/arquitectura/despliegue.puml`).*

### 8.2 Nodos

| Nodo | Tecnología | Función | Exposición | Datos |
|---|---|---|---|---|
| Estación de trabajo | Navegador (Chrome, Firefox o Edge) | Ejecuta la aplicación Angular y Swagger UI | — | Tokens en el almacenamiento local |
| Servidor de desarrollo Angular | Node.js (`ng serve`) | Sirve la aplicación y reenvía `/api` al backend | HTTP 4200 | — |
| Lector de códigos de barras | USB (HID), tipo teclado | Captura del SKU en el campo de búsqueda | — | — |
| `backend` | `eclipse-temurin:21-jre-alpine` con el JAR de Spring Boot (perfil `postgres`) | Monolito modular: API REST, Swagger UI, migraciones, adaptadores simulados y tareas programadas | HTTP 8080 | Registros de la aplicación |
| `db` | `postgres:16-alpine` | Persistencia del ERP y de la bitácora | 5432 | Volumen `techsupply-postgres` |
| `mailpit` | `axllent/mailpit` | Servidor SMTP de pruebas | SMTP 1025; interfaz web 8025 | — |

### 8.3 Conexiones

| Origen | Destino | Protocolo | Observaciones |
|---|---|---|---|
| Navegador | Servidor de desarrollo Angular | HTTP 4200 | Aplicación |
| Servidor de desarrollo Angular | `backend` | HTTP 8080 | Proxy de `/api/v1`, con el token en la cabecera `Authorization` |
| Navegador | `backend` | HTTP 8080 | Swagger UI |
| Lector | Navegador | Teclado USB | Sin integración con el backend |
| `backend` | `db` | JDBC | Pool de conexiones [AD-31]; Flyway aplica las migraciones al arrancar |
| `backend` | `mailpit` | SMTP | Servidor de pruebas configurado con `SPRING_MAIL_HOST` |

El `backend` arranca cuando la verificación de salud de `db` (`pg_isready`) es satisfactoria.

### 8.4 Elementos reales y elementos simulados

| Elemento | Naturaleza | Detalle | Fuente |
|---|---|---|---|
| Aplicación Angular | Real | — | SRS 2.4 |
| Backend Spring Boot y PostgreSQL | Real | — | SRS 2.4 |
| Correo | **Simulado** | `NotificadorEmail` con un adaptador que registra el mensaje; `mailpit` disponible como servidor de pruebas | DA-08 |
| Transportista | **Simulado** | `TransportistaGateway` con adaptador simulado | DA-08 |
| Pasarela de SMS | **Simulada** | `NotificadorSms` con adaptador que registra el mensaje | DA-08 |
| SAT | **Sin conexión** | La factura es un documento interno | DA-09 |
| Lector de códigos de barras | Real, sin integración | Se comporta como teclado; el sistema ofrece búsqueda por SKU y etiquetas Code128 | DA-08 |

### 8.5 Configuración y secretos

| Elemento | Tratamiento |
|---|---|
| Secretos (`SECURITY_JWT_SECRET`, `SALARIO_CIFRADO_KEY`, credenciales de la base) | Variables de entorno; Docker Compose las toma de su entorno con valores de desarrollo por defecto |
| Perfiles de Spring | `dev`, `test`, `prod`, `postgres` y `cli` [AD-35] |
| Volumen de datos | Persistente (`techsupply-postgres`) |
| Salud | Verificación de salud de `db` en Docker Compose y endpoint `/actuator/health` del backend [RNF-001, RNF-015] |

---

## 9. Seguridad

Diagrama: `diagrams/plantuml/secuencia/autenticacion.puml`. Requisitos: RNF-004, RNF-005, RNF-011, RF-044 a RF-046.1 y RN-S01 a RN-S11.

### 9.1 Principios

- **Deny by default**: toda ruta exige autenticación, salvo `/api/v1/auth/**`, el endpoint de salud y la documentación OpenAPI.
- **El servidor es la autoridad**: la interfaz oculta opciones, pero cada endpoint se autoriza en el servidor [RN-S05].
- **Mínimo privilegio**: roles con los permisos estrictamente necesarios [SRS 4.8.1].
- **Defensa en profundidad**: filtro JWT, autorización por método, validación de datos, restricciones en la base y bitácora de solo inserción.

### 9.2 Autenticación

| Aspecto | Decisión | Requisito |
|---|---|---|
| Credenciales | Usuario y contraseña | RN-S01 |
| Almacenamiento | Hash BCrypt | RN-S01 |
| Token de acceso | JWT de 15 minutos firmado con HMAC y secreto de entorno; claims: usuario, roles, permisos, identificador del usuario, emisión y vencimiento [AD-24] | RN-S02 |
| Token de renovación | Cadena aleatoria opaca de 7 días, guardada en la base solo como hash; rota en cada uso y se revoca al cerrar sesión; viaja en el cuerpo JSON | RN-S02 |
| Bloqueo | 5 intentos fallidos bloquean la cuenta 15 minutos | RN-S03 |
| Cierre de sesión | Revoca el token de renovación | CA-046.1-5 |
| Almacenamiento en el cliente | La aplicación Angular guarda los tokens en el almacenamiento local del navegador | Decisión del equipo |

Los dos componentes que lo implementan son el componente reutilizable **Autenticación** (emisión, validación y renovación de tokens, bloqueo y cadena de seguridad) y el módulo **Seguridad** (usuarios, roles y permisos).

![Figura 8. Autenticación, sesión y autorización con JWT](../../diagrams/rendered/secuencia/autenticacion.png)

*Figura 8. Autenticación, sesión y autorización con JWT (`diagrams/plantuml/secuencia/autenticacion.puml`).*

### 9.3 Autorización

- **Modelo.** Un usuario tiene uno o varios roles; un rol agrupa permisos. La matriz de roles y áreas es la de SRS 4.8.1.
- **Dónde se verifica.** Con `@PreAuthorize` por rol en cada endpoint (`@EnableMethodSecurity`). El filtro JWT solo establece la identidad y los roles.
- **Segregación de funciones [AD-10].** El servicio compara al usuario que capturó una operación con el que intenta autorizarla y lo impide si coinciden (tabla SRS 4.8.3). Aplica a la recepción con diferencia de precio y al ajuste de inventario.
- **Roles en el token.** Los roles viajan en el token de 15 minutos; un cambio de rol surte efecto con el siguiente token emitido.

### 9.4 Protección de endpoints

| Mecanismo | Detalle |
|---|---|
| Cadena de seguridad | Una sola cadena, sin sesión en el servidor: rutas públicas (`/api/v1/auth/**`, salud, Swagger UI y OpenAPI) y el resto autenticado; una petición sin token recibe 401 |
| Validación de entrada | Bean Validation en los controladores y el componente de Validación en la capa de negocio |
| Inyección SQL | Consultas parametrizadas de JPA, especificaciones y consultas nativas con parámetros |
| Salida | Angular escapa el contenido; los DTO no exponen campos internos |
| Errores | Respuesta uniforme que no revela detalles internos ni diferencia entre usuario inexistente y contraseña incorrecta |
| CSRF | Deshabilitado: la API usa el token en la cabecera `Authorization` y no usa cookies |
| CORS | Orígenes permitidos `http://localhost:4200` y `http://localhost:8080`, con métodos y cabeceras limitados |
| Cabeceras | Cabeceras de seguridad predeterminadas de Spring Security (`X-Content-Type-Options`, `X-Frame-Options` y control de caché) |

### 9.5 Auditoría

| Aspecto | Decisión | Requisito |
|---|---|---|
| Qué se audita | Alta, modificación y baja lógica de registros; autorizaciones; inicios de sesión exitosos y fallidos; cierre y reapertura de periodos | RN-S07 |
| Cómo | Llamadas explícitas a `ServicioAuditoria` desde cada servicio, en la misma transacción: tabla, registro, usuario, acción, fecha, y valores anteriores y nuevos | RF-045, AD-11 |
| Inmutabilidad | La aplicación solo inserta registros en la bitácora y la API solo ofrece su consulta | RN-S06 |
| Contenido prohibido | Nunca se guardan contraseñas ni tokens | RN-S08 |
| Consulta | Roles Auditor y Administrador, con filtros por usuario, entidad y periodo | CA-045-4 |

### 9.6 Protección de datos

| Aspecto | Decisión | Requisito |
|---|---|---|
| Datos sensibles | El salario se cifra en la aplicación con AES-GCM antes de guardarse [AD-20, AD-29] | RNF-005 |
| Credenciales y tokens | Contraseñas con hash BCrypt; tokens de renovación guardados como hash | RN-S01, RN-S02 |
| Secretos | Fuera del código, en variables de entorno [sección 8.5] | — |

---

## 10. Patrones de diseño

Cada patrón se usa porque resuelve un problema concreto del SRS. Los tres exigidos por la rúbrica (MVC, DAO/Repository y Factory) y los demás del SRS (Strategy, Observer y Adapter) se resumen aquí [SRS RT-009, DA-07]. Los diagramas de clases están en `diagrams/plantuml/clases/`: `patrones-negocio.puml` (Factory y Strategy), `patrones-integracion.puml` (Observer), `patrones-adaptadores.puml` (Adapter) y `patrones-capas.puml` (MVC, DAO/Repository, fachada y DTO).

| Patrón | Ubicación | Módulos | Requisitos |
|---|---|---|---|
| MVC | Controladores (`rest`), modelo (`negocio` y `dominio`), vista (Angular) | Todos | RT-003, RT-009 |
| DAO / Repository | Capa 4, paquete `datos` | Todos | RT-009, OT-03 |
| Factory | `FabricaDocumentosVenta` y `FabricaAsientos` | Ventas, Contabilidad | RF-023, RF-029 |
| Strategy | `negocio` de Ventas, Contabilidad, Nómina y Reportería | Ventas, Contabilidad, Nómina, Reportería | RF-024, RF-029, RF-040 |
| Observer | Eventos de dominio (`comun.eventos`) y escuchas (`integracion.eventos`) | Todos | SRS 6.3, RNF-009 |
| Adapter | Puertos de notificación, auditoría, sesión, PDF y transportista | Componentes, Seguridad, Ventas, Reportería | DA-08 |

### 10.1 MVC

- **Ubicación.** El **Controlador** es el paquete `rest` de cada módulo. El **Modelo** es la lógica de negocio y el dominio (`negocio` y `dominio`). La **Vista** es la representación JSON (DTO) y la aplicación Angular que la presenta.
- **Problema.** Evitar que la entrada HTTP, las reglas de negocio y la presentación se mezclen.
- **Motivo.** En una API REST la vista queda del lado del cliente; el controlador solo valida, convierte y delega.
- **Módulos.** Todos.
- **Beneficio.** Reglas que se prueban sin HTTP, interfaz intercambiable y cumplimiento de la separación de responsabilidades.

![Figura 9. Patrones por capas: MVC, DAO/Repository, fachada y DTO (ejemplo de Compras)](../../diagrams/rendered/clases/patrones-capas.png)

*Figura 9. Patrones por capas: MVC, DAO/Repository, fachada y DTO (ejemplo de Compras) (`diagrams/plantuml/clases/patrones-capas.puml`).*

### 10.2 DAO / Repository

- **Ubicación.** Paquete `datos` (capa 4). Los repositorios son interfaces de Spring Data JPA; las consultas dinámicas se resuelven con especificaciones y las de reportes con SQL nativo.
- **Problema.** La lógica de negocio no debe conocer SQL ni detalles de Hibernate.
- **Motivo.** Spring Data implementa el DAO; las consultas complejas (kardex, antigüedad de saldos, indicadores) se aíslan en repositorios.
- **Módulos.** Todos los que tienen datos.
- **Beneficio.** Cambiar consultas sin tocar el negocio y probar los servicios con repositorios simulados.
- **Nota.** En Spring, "DAO" y "Repository" se materializan en el mismo artefacto; se documenta así para que la correspondencia con el patrón DAO sea explícita.

### 10.3 Factory

- **Fábrica de documentos de venta** (`FabricaDocumentosVenta`, `ventas/negocio`). Construye la remisión a partir de la orden, el almacén y el usuario, y la factura a partir de la remisión, con numeración consecutiva.
- **Fábrica de asientos** (`FabricaAsientos`, `contabilidad/negocio`). Construye el asiento de un evento contable con la regla contable que corresponde al evento.
- **Problema.** La construcción de estos objetos tiene invariantes que no deben repetirse ni olvidarse: numeración, balance, referencia al origen y periodo.
- **Motivo.** Concentra las invariantes en un solo punto; si falta una, el objeto no se crea.
- **Beneficio.** Documentos y asientos siempre válidos y una sola ubicación para cambiar la regla.

### 10.4 Strategy

| Estrategia (interfaz) | Implementaciones | Ubicación | Variabilidad que resuelve | Requisitos |
|---|---|---|---|---|
| `PoliticaDescuento` | `PoliticaDescuentoPorRol` | `ventas/negocio` | Cálculo del descuento de una línea | RN-V05 |
| `CalculadoraImpuestos` | `CalculadoraIva` | `ventas/negocio` | Tasa de impuesto aplicable | RN-V04, DA-25 |
| `CalculadoraComision` | `ComisionPorPorcentaje` | `ventas/negocio` | Comisión por vendedor | — |
| `ReglaContable` | `ReglaRecepcionCompra`, `ReglaFacturaVenta`, `ReglaCostoVenta`, `ReglaCobroCliente`, `ReglaNomina` | `contabilidad/negocio` | Cargos y abonos de cada tipo de evento (SRS 4.5.2) | RF-029 |
| `CalculoNomina` | `CalculoNominaQuincenal` | `contabilidad/nomina/negocio` | Periodicidad del cálculo de nómina | — |
| `ExportadorReporte` | `ExportadorPdf`, `ExportadorCsv` | `reporteria/negocio` | Formato de exportación de reportes | RN-R05 |

- **Motivo.** Una estrategia por regla permite cambiarla o agregar otra sin tocar el flujo que la usa.
- **No se usa Strategy** para el análisis ABC ni para el costo promedio, porque tienen un único algoritmo definido.

### 10.5 Observer

- **Ubicación.** Eventos de dominio de Spring. Los contratos y el `PublicadorEventos` están en `comun.eventos`; los servicios de cada módulo publican; los escuchas están en `integracion.eventos`.
- **Problema.** Compras, Inventario, Ventas y Contabilidad deben reaccionar a hechos de otros módulos sin depender entre sí [SRS 6.3].
- **Motivo.** Con eventos, agregar un consumidor no modifica al productor. Se usa en modo síncrono para asientos, requisiciones y factura automática, y tras el commit para los avisos [AD-05].
- **Módulos.** Todos; la tabla completa está en la sección 5.5.
- **Beneficio.** Desacoplamiento y cumplimiento de RNF-009 (agregar módulos sin afectar el núcleo).

### 10.6 Adapter

| Puerto | Adaptador | Naturaleza | Ubicación |
|---|---|---|---|
| `NotificadorEmail` | `NotificadorEmailSmtp`: registra el mensaje | Simulado | `componentes/notificaciones` |
| `NotificadorSms` | `NotificadorSmsSimulado`: registra el mensaje | Simulado | `componentes/notificaciones` |
| `NotificadorApp` | `NotificadorAppInterno`: guarda la notificación | Real | `componentes/notificaciones` |
| `NotificacionPort` | `NotificacionAdapter` | Real | `seguridad/datos` |
| `RegistroAuditoriaPort` | `RegistroAuditoriaAdapter` | Real | `seguridad/datos` |
| `UsuarioSesionPort` | `UsuarioSesionAdapter` | Real | `seguridad/datos` |
| `GeneradorPdf` | `GeneradorPdfHtml`: plantillas Thymeleaf a PDF | Real | `reporteria/integracion` |
| `TransportistaGateway` | `TransportistaGatewaySimulado` | Simulado | `ventas/integracion` |

- **Problema.** Los sistemas externos no existen o son inestables en el alcance académico, y los componentes reutilizables no deben depender de las tablas ni de las librerías concretas.
- **Motivo.** Cada puerto define lo que el negocio necesita; el adaptador decide cómo se cumple [SRS 8.4].
- **Beneficio.** Sustituir la simulación por una integración real, o una librería por otra, sin cambiar el negocio.

### 10.7 Patrones complementarios

| Patrón | Ubicación | Por qué |
|---|---|---|
| Fachada | Paquete `api` de cada módulo | Da a los demás módulos un único punto de acceso estable [AD-03] |
| DTO y mapeador | `api` y `rest` | Separa el contrato público de las entidades y protege datos internos |
| Specification | `datos` y componente Búsqueda avanzada | Construye filtros dinámicos reutilizables |

### 10.8 Patrones considerados y no adoptados

| Patrón o estilo | Motivo |
|---|---|
| Microservicios | Contradice la decisión del proyecto y añadiría transacciones distribuidas |
| CQRS y Event Sourcing | La bitácora y los movimientos inmutables ya dan trazabilidad; el costo no se justifica |
| Saga y Outbox | Son necesarios para consistencia entre servicios; aquí hay una sola transacción local |
| State | Los ciclos de vida son simples; enumeraciones con validación de transiciones bastan [AD-33] |

---

## 11. Integraciones externas

Las integraciones respetan las decisiones del SRS [SRS 8.3, 8.4, DA-08, DA-09]: cada una se declara como puerto y se implementa con un adaptador.

| Integración | Módulo propietario | Puerto | Implementación en el proyecto | Naturaleza | Requisitos |
|---|---|---|---|---|---|
| Correo | Notificaciones | `NotificadorEmail`: enviar mensaje (destinatario, asunto, cuerpo) | Adaptador que registra el mensaje; `mailpit` disponible en Docker Compose | Simulada | RF-009 |
| SMS | Notificaciones | `NotificadorSms`: enviar mensaje (teléfono, texto) | Adaptador que registra el mensaje | Simulada | Componente Notificaciones |
| Avisos en la aplicación | Notificaciones | `NotificadorApp`: publicar aviso para un destino (usuario o rol) | Tabla de notificaciones | Real | RF-008, RF-017 |
| Transportista | Ventas | `TransportistaGateway`: crear envío, consultar estado, cancelar envío | Adaptador simulado | Simulada | DA-08 |
| Generación de PDF y códigos de barras | Generador de reportes | `GeneradorPdf`: generar (plantilla, modelo) | Plantillas Thymeleaf a PDF con OpenHTMLtoPDF; Code128 con ZXing [AD-26] | Real | RF-009, RF-019, RF-040 |
| SAT | Ventas | Ninguno | Sin conexión: la factura es un documento interno | Sin integración | DA-09 |
| Lector de códigos de barras | Inventario | Ninguno | Dispositivo USB que se comporta como teclado; el sistema ofrece búsqueda por SKU | Real, sin integración | RF-019 |

**Criterios para sustituir una simulación por una integración real.** Basta con implementar el puerto con un nuevo adaptador y registrarlo como bean de Spring. Los módulos de negocio no cambian.

**Fuera de alcance.** Pasarela de pagos, timbrado de facturas, portal de clientes y cualquier otro servicio externo no listado [SRS 1.2].

---

## 12. Nómina y RR. HH.

### 12.1 Posición arquitectónica

**Nómina y RR. HH. es un submódulo, no un octavo módulo.** Se agrupa lógicamente bajo Contabilidad y se implementa como paquete propio (`contabilidad/nomina`) [AD-22]. Esto mantiene los siete módulos del SRS sin acoplar el código de nómina al núcleo contable (regla AR-06).

### 12.2 Relaciones

| Con | Relación | Mecanismo |
|---|---|---|
| Gestión Maestra | Los datos del empleado (puesto, departamento, salario y estado) viven en Gestión Maestra | Asociaciones JPA a `Empleado` y `Departamento` [AD-07] |
| Contabilidad (núcleo) | Eventos de nómina hacia Contabilidad | Eventos `NominaAprobada` y `NominaPagada`, con sus escuchas en `integracion.eventos`; el núcleo contable no conoce a Nómina |
| Reportería | Costos de personal por departamento (REP-15) e indicadores de RR. HH. | Consultas SQL nativas sobre los recibos de nómina |

### 12.3 Decisiones

| Aspecto | Decisión |
|---|---|
| Dirección de la dependencia | Nómina → Gestión Maestra y Nómina → eventos de `comun`; nunca el núcleo contable → Nómina (regla AR-06) |
| Cálculo | Estrategia `CalculoNomina`, con la implementación quincenal `CalculoNominaQuincenal`; no representa el cálculo fiscal real [SRS 1.2] |
| Salario | Cifrado por la aplicación con AES-GCM [AD-20] |
| Estados | BORRADOR, APROBADA y PAGADA, validados en la capa de negocio [AD-33] |

---

## 13. Requisitos no funcionales y arquitectura

### 13.1 Cómo responde la arquitectura

| Atributo | Requisito | Estrategia arquitectónica | Mecanismo | Verificación |
|---|---|---|---|---|
| Disponibilidad | RNF-001 (99.5 % mensual), RNF-015 | Despliegue reproducible; aplicación sin estado | Verificación de salud de la base en Docker Compose; endpoint `/actuator/health`; migraciones al arrancar | Arranque con Docker Compose y consulta del endpoint de salud |
| Rendimiento: consultas | RNF-002 (p95 < 2 s) | Consultas acotadas y eficientes | Paginación en listados; índices del modelo de datos; pool de conexiones [AD-31] | k6 con 200 usuarios |
| Rendimiento: reportes | RNF-003 (p95 < 5 s) | Agregación en la base y caché de indicadores | Consultas SQL nativas con agregados; caché de dashboard de 60 s [AD-15]; los PDF se generan bajo demanda a partir de datos persistidos | k6, escenario de reportes |
| Seguridad | RNF-004, RNF-005, RNF-011, RNF-006 | Seguridad sin estado, servidor como autoridad, bitácora de solo inserción | Sección 9 completa | Pruebas de CA-044, CA-045 y CA-046.1 |
| Mantenibilidad | RNF-008 | Módulos con fachadas, capas verificadas y componentes reutilizables | Reglas ArchUnit AR-01 a AR-09; siete componentes reutilizables; cobertura ≥ 70 % | CI en cada push y pull request |
| Extensibilidad | RNF-009 | Eventos de dominio y fachadas | Un módulo nuevo se integra escuchando eventos y publicando su fachada, sin modificar los existentes | Reglas ArchUnit AR-05 y AR-07 |
| Concurrencia | RN-I02, RN-I10, RN-F05, CA-014-4 | Bloqueos explícitos en los puntos críticos | Bloqueo pesimista en existencias y secuencias; `@Version` en existencias; transacciones cortas | Pruebas del servicio de inventario |
| Escalabilidad dentro del alcance | RNF-007 (200 usuarios simultáneos) | Escalado vertical de una instancia; aplicación sin estado | Pool de conexiones calibrado con las pruebas de carga | k6 |
| Consistencia | RN-F02, CA-029-5 | Eventos síncronos en la transacción del documento | Un fallo en cualquier escucha síncrono revierte todo | Pruebas de los servicios y de los escuchas |
| Control de errores humanos | RNF-010 | Validación en todas las capas y reglas automáticas | Tabla de controles de SRS 5.1 respaldada por Validación, reservas, asientos automáticos y trazabilidad | Revisión de la tabla con sus pruebas |
| Compatibilidad | RNF-013 | Estándares web | Angular compilado, sin dependencias de navegador específico | Prueba manual |
| Localización | RNF-014 | Configuración regional | Interfaz y documentos en español y moneda MXN; las fechas se guardan en UTC | Revisión |

### 13.2 Alcance de la escalabilidad

La arquitectura escala **verticalmente** una sola instancia hasta el objetivo de 200 usuarios simultáneos. No contempla varias instancias del backend: las tareas programadas y la caché de dashboards asumen una sola instancia [AD-28, AD-34]. Si el alcance creciera, habría que añadir un bloqueo de tareas programadas y un caché compartido; los límites de módulo permiten además extraer un módulo si algún día hiciera falta.

### 13.3 Límites de rendimiento conocidos

- Los eventos síncronos alargan la transacción de las operaciones que contabilizan. Se mitiga con transacciones cortas y con avisos posteriores al commit.
- Los reportes que cruzan módulos dependen de consultas agregadas sobre varias tablas; los índices se definen con el modelo de datos.

---

## 14. Trazabilidad arquitectónica

### 14.1 De requisitos clave a decisiones, secciones y diagramas

| Requisito | Decisión | Sección | Diagrama |
|---|---|---|---|
| RT-001 Modelo 4+1 | Cinco vistas descritas | 3.4 a 8 | Todos |
| RT-002, RT-011 Componentes reutilizables | Siete componentes en `componentes/` | 5.2, 7.2 | `arquitectura/componentes.puml` |
| RT-003 Separación de responsabilidades | AD-02, reglas AR-01 a AR-03 | 3.3, 7.3 | `arquitectura/capas.puml` |
| RT-005 Cinco capas | AD-02 | 3.3, 3.4 | `arquitectura/capas.puml` |
| RT-009 Patrones MVC, DAO, Factory | Sección 10 | 10 | `clases/patrones-*.puml` |
| RT-004 Base normalizada | Modelo ER en 3FN; persistencia y migraciones | 3.3, 5.9, 7.5 | `docs/database/modelo-er.md` |
| RT-007, RT-008 Git y OpenAPI | Estructura de repositorio y API [AD-08] | 7.1, 3.1 | — |
| OE-01 Integración operacional | AD-01, AD-04, AD-05 | 2.2, 5.5, 6 | `secuencia/requisiciones.puml`, `secuencia/compras.puml`, `secuencia/devoluciones.puml`, `secuencia/ventas.puml`, `secuencia/contabilidad.puml`, `actividad/*.puml` |
| OE-03, RN-001, RF-045 Trazabilidad | AD-11 | 9.5 | `secuencia/compras.puml` |
| RN-005, RN-F02 Asientos automáticos atómicos | AD-05, AD-06 | 5.5, 6.1 | `secuencia/compras.puml`, `secuencia/ventas.puml` |
| RN-I02, RN-I10 Existencia no negativa y concurrencia | AD-13 | 6.5, 13.1 | `secuencia/ventas.puml` |
| RN-C03, RN-F05 Numeración consecutiva | AD-14 | 2.2 | `clases/patrones-negocio.puml` |
| RN-S11, RF-044.1 Segregación de funciones | AD-10 | 9.3 | `secuencia/compras.puml` |
| RF-038 Costos de personal | AD-22 | 12 | `clases/nomina.puml` |
| RNF-004 Autenticación robusta | AD-09, AD-24 | 9.2 | `secuencia/autenticacion.puml` |
| RNF-005 Cifrado de datos sensibles | AD-20, AD-29 | 9.6 | — |
| RNF-002, RNF-003, RNF-007 Rendimiento y carga | AD-13, AD-15 | 13.1 | — |
| RNF-008, RNF-009 Mantenibilidad y extensibilidad | AD-03, AD-04, AD-06, AD-18 | 3.2, 7.3 | `arquitectura/componentes.puml` |
| RN-R03 Caché de dashboard | AD-15, AD-28 | 6.5 | — |
| DA-08, DA-09 Simulación e integración | Adapter | 8.4, 11 | `clases/patrones-adaptadores.puml`, `arquitectura/despliegue.puml` |

### 14.2 Cobertura de los módulos del SRS

| Módulo | Requisitos | Casos de uso | Dónde aparece |
|---|---|---|---|
| Gestión Maestra | RF-001 a RF-003, RF-005 y RF-007 | CU-01, CU-02, CU-03 y CU-05 | 5.1, 5.6 |
| Compras | RF-008 a RF-011 y RF-013 | CU-06 a CU-09 y CU-11 | 6.1 |
| Inventario | RF-014 a RF-019 | CU-12 a CU-18 | 5.5, 6.5 |
| Ventas | RF-020 a RF-025.1 | CU-19 a CU-23 | 6.2 |
| Contabilidad | RF-028 a RF-032 y RF-034 | CU-29 a CU-33 | 5.5, 6.3 |
| Nómina y RR. HH. | RF-038 | CU-40 | 12 |
| Reportería | RF-039 a RF-043 | CU-39 y CU-40 | 6.5 |
| Seguridad | RF-044 a RF-046.1 | CU-42 a CU-44 | 9 |

---

## 15. Riesgos arquitectónicos

| ID | Riesgo | Efecto | Mitigación |
|---|---|---|---|
| RIE-01 | Los eventos síncronos alargan las transacciones y propagan un fallo contable a la operación origen | Latencia y reversiones amplias | Transacciones cortas; avisos posteriores al commit; pruebas de carga con k6 |
| RIE-02 | Contención por bloqueos pesimistas en productos de alta rotación | Esperas en inventario | Transacciones breves; medir en las pruebas de carga |
| RIE-03 | Los reportes entre módulos no alcanzan los 5 s | Incumple RNF-003 | Agregados en SQL, índices y caché de indicadores |
| RIE-04 | Los límites de módulo se erosionan bajo presión de tiempo | Acoplamiento | Reglas ArchUnit ejecutadas en CI en cada push y pull request |
| RIE-05 | Los sprints 3 y 4 están sobrecargados | Retraso del plan | Orden de recorte de SRS 9.3 |
| RIE-06 | El cifrado del salario en la aplicación impide ordenar o filtrar por salario en SQL y exige gestionar la clave | Limita las consultas sobre salario | Los cálculos de personal usan los recibos de nómina; la clave se gestiona como variable de entorno (AD-29) |

---

## Anexo A. Índice de diagramas

Todos los archivos están en `diagrams/plantuml/`. Cada archivo contiene un diagrama y su imagen se genera en `diagrams/rendered/` con la misma ruta y el mismo nombre.

| Archivo | Vista 4+1 | Qué muestra | Sección |
|---|---|---|---|
| `casos-uso/gestion-maestra.puml` | Casos de uso | CU-01, CU-02, CU-03 y CU-05 | 4 |
| `casos-uso/compras.puml` | Casos de uso | CU-06 a CU-09 y CU-11 | 4 |
| `casos-uso/inventario.puml` | Casos de uso | CU-12 a CU-18 | 4 |
| `casos-uso/ventas.puml` | Casos de uso | CU-19 a CU-23 | 4 |
| `casos-uso/contabilidad.puml` | Casos de uso | CU-29 a CU-33 | 4 |
| `casos-uso/reporteria.puml` | Casos de uso | CU-39 y CU-40 | 4 |
| `casos-uso/seguridad.puml` | Casos de uso | CU-42 a CU-44 | 4 |
| `clases/general.puml` | Lógica | Visión general de los agregados principales | 5.8 |
| `clases/gestion-maestra.puml` | Lógica | Clases de Gestión Maestra | 5.8 |
| `clases/compras.puml` | Lógica | Clases de Compras | 5.8 |
| `clases/inventario.puml` | Lógica | Clases de Inventario | 5.8 |
| `clases/ventas.puml` | Lógica | Clases de Ventas | 5.8 |
| `clases/contabilidad.puml` | Lógica | Clases de Contabilidad | 5.8 |
| `clases/nomina.puml` | Lógica | Clases de Nómina y RR. HH. (submódulo) | 5.8, 12 |
| `clases/seguridad-nucleo.puml` | Lógica | Clases de Seguridad y del núcleo compartido | 5.8 |
| `clases/patrones-negocio.puml` | Lógica | Patrones Factory y Strategy | 5.8, 10 |
| `clases/patrones-integracion.puml` | Lógica | Patrón Observer | 5.8, 10 |
| `clases/patrones-adaptadores.puml` | Lógica | Patrón Adapter | 5.8, 10, 11 |
| `clases/patrones-capas.puml` | Lógica | Patrones MVC, DAO/Repository, fachada y DTO | 5.8, 10 |
| `secuencia/requisiciones.puml` | Procesos | Flujo A: requisiciones y conversión en orden de compra | 6.1 |
| `secuencia/compras.puml` | Procesos | Flujo A: orden de compra y recepción | 6.1 |
| `secuencia/devoluciones.puml` | Procesos | Flujo A: devolución a proveedor | 6.1 |
| `secuencia/ventas.puml` | Procesos | Flujo B: de la cotización al cobro | 6.2 |
| `secuencia/contabilidad.puml` | Procesos | Asientos automáticos y manuales, consultas y periodos | 6.3 |
| `secuencia/autenticacion.puml` | Procesos (seguridad) | Autenticación, sesión y autorización con JWT | 6.4, 9 |
| `actividad/compras.puml` | Procesos | Flujo de trabajo de Compras con responsables | 6.1 |
| `actividad/ventas.puml` | Procesos | Flujo de trabajo de Ventas con responsables | 6.2 |
| `actividad/contabilidad-automatica.puml` | Procesos | Asiento contable automático | 6.3 |
| `actividad/contabilidad-periodo.puml` | Procesos | Ciclo del periodo contable | 6.3 |
| `arquitectura/componentes.puml` | Implementación | Módulos, componentes reutilizables, núcleo compartido, escuchas y dependencias | 5, 7 |
| `arquitectura/capas.puml` | Implementación (estructura) | Las cinco capas con sus elementos; es obligatoria por SRS RT-005 | 3.3 |
| `arquitectura/despliegue.puml` | Despliegue | Contenedores, conexiones y elementos simulados | 8 |

El modelo entidad-relación está en `docs/database/modelo-er.md` y su código DBML en `docs/database/modelo-er.dbml` (sección 5.9).
