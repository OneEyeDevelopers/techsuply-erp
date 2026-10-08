# Documento de Arquitectura de Software (SAD)
## TechSupply ERP

| Campo | Valor |
|---|---|
| Versión | 1.2 |
| Fecha | 6 de octubre de 2026 |
| Entrega | Fase 1, 8 de octubre de 2026 |
| Materia | Diseño de Software |
| Profesor | Pulido Prieto Oscar |
| Autor | Alejandro Serrano |
| Repositorio | https://github.com/ALEJANDRO-SERRANO-S/techsupply-erp.git |
| Fuente de verdad | `docs/requirements/SRS.md` (SRS versión 1.2) |
| Diagramas | `diagrams/plantuml/`, organizados por tipo en `casos-uso/`, `clases/`, `secuencia/`, `actividad/` y `arquitectura/`; imágenes en `diagrams/rendered/` |
| Modelo de datos | `docs/database/modelo-er.md` y `docs/database/modelo-er.dbml` |
| Equipo de proyecto | Víctor Eduardo Córdoba Bravo, Andrés Marcelino Escobar, Verónica Hernández Francisco, Alejandro Serrano |

### Historial de cambios

| Versión | Fecha | Cambio |
|---|---|---|
| 1.0 | 2026-10-03 | Primera versión completa del SAD con las vistas 4+1 |
| 1.1 | 2026-10-05 | Casos de uso divididos por módulo; diagrama de clases del dominio (reemplaza a la vista de módulos); diagramas de actividad y de secuencia de Contabilidad; modelo entidad-relación; secuencias de Compras y Ventas renombradas; la secuencia de nómina se integra en la de Contabilidad |
| 1.2 | 2026-10-06 | Versión de entrega de la Fase 1: portada completa, decisiones de diseño de detalle incorporadas como decisiones arquitectónicas (AD-21 a AD-35) y sección de riesgos sin elementos abiertos |

**Convención de este documento.**
- **[SRS x.y]** indica que la decisión o el dato proviene de la sección x.y del SRS.
- **[AD-nn]** es una decisión arquitectónica (secciones 2.2 y 2.5).
- **[DA-nn]** es una decisión de alcance del proyecto, formalizada en la sección 2.6 del SRS.

---

## 1. Introducción

### 1.1 Propósito

Este documento describe la arquitectura de **TechSupply ERP**, el sistema de gestión empresarial de la empresa ficticia TechSupply Solutions. Sirve como base para el modelo de datos, la especificación OpenAPI y la implementación, y como evidencia de arquitectura para la evaluación académica (modelo 4+1, cinco capas, componentes reutilizables y patrones de diseño) [SRS 2.5, RT-001 a RT-005, RT-009].

### 1.2 Alcance

El SAD cubre:
- El estilo arquitectónico y sus decisiones principales.
- Las cinco vistas del modelo 4+1 y su relación con la arquitectura de cinco capas.
- La seguridad, los patrones de diseño, las integraciones externas, el portal de clientes y el submódulo Nómina y RR. HH.
- La respuesta de la arquitectura a los requisitos no funcionales.

Quedan fuera del SAD:
- Scripts SQL ni migraciones. El modelo entidad-relación está en `docs/database/modelo-er.md`.
- La especificación `openapi.yaml` (solo la posición y las responsabilidades de la API REST).
- Código del backend, del frontend ni de la base de datos.

### 1.3 Objetivos de la arquitectura

| ID | Objetivo | Origen |
|---|---|---|
| OA-01 | Integrar compras, ventas, inventario, contabilidad y nómina sobre una sola plataforma, de modo que los flujos de punta a punta sean consistentes | OE-01 [SRS 1.2] |
| OA-02 | Garantizar que cada transacción sea trazable y auditable | OE-03, RN-001 |
| OA-03 | Separar presentación, servicios, lógica de negocio, acceso a datos y persistencia | OT-03, RT-005 |
| OA-04 | Permitir agregar funcionalidades sin modificar el núcleo | OE-05, RNF-009 |
| OA-05 | Maximizar la reutilización mediante los siete componentes reutilizables | OT-02, RT-002, RT-011 |
| OA-06 | Cumplir los atributos de calidad de rendimiento, disponibilidad, seguridad y mantenibilidad | RNF-001 a RNF-015 |
| OA-07 | Mantener una arquitectura que un equipo de cuatro personas pueda construir y mantener en nueve semanas | SRS 9.2 |

### 1.4 Referencias

| Referencia | Uso |
|---|---|
| SRS de TechSupply ERP, versión 1.2 (`docs/requirements/SRS.md`) | Fuente principal de requisitos, restricciones y decisiones de alcance |
| Modelo entidad-relación (`docs/database/modelo-er.md`) | Modelo de datos normalizado y su correspondencia con las clases de dominio |
| Kruchten, P. (1995). *The 4+1 View Model of Architecture*. IEEE Software | Modelo de vistas |
| ISO/IEC/IEEE 42010 | Guía de descripción de arquitecturas (vistas y puntos de vista) |
| Enunciado y rúbrica del proyecto final | Criterios de evaluación |

Secciones del SRS que este documento usa con más frecuencia: 2.1 (perspectiva), 2.5 (restricciones), 3.7 (flujos de punta a punta), 4 (requisitos por módulo), 5 (requisitos no funcionales), 6.3 (eventos de integración), 7 (datos), 8 (interfaces) y 9 (entregables).

### 1.5 Términos

| Término | Significado en este documento |
|---|---|
| Módulo | Partición vertical por dominio de negocio: Gestión Maestra, Compras, Inventario, Ventas, Contabilidad, Reportería y Seguridad. Nómina y RR. HH. es un submódulo |
| Capa | Partición horizontal por responsabilidad técnica: Presentación, Servicios REST, Lógica de negocio, Acceso a datos y Persistencia |
| Componente reutilizable | Uno de los siete componentes transversales: Autenticación, Búsqueda avanzada, Generador de reportes, Auditoría, Notificaciones, Validación y CRUD. El "Componente de Reportería" del SRS se llama aquí *Generador de reportes* para no confundirlo con el módulo Reportería |
| Fachada pública | Interfaz que un módulo expone a otros módulos; es lo único que otro módulo puede invocar |
| Evento de dominio | Hecho de negocio publicado por un módulo y escuchado por otros (patrón Observer) |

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
| Alcance simulado | Transportista y SMS simulados; correo contra servidor de pruebas; sin conexión con el SAT | DA-08, DA-09 |
| Concurrencia en inventario | Dos salidas simultáneas no pueden dejar existencia negativa | RN-I02, RN-I10, CA-014-4 |

### 2.2 Decisiones arquitectónicas

| ID    | Decisión                                                                                                                                                                                                                           | Justificación                                                                                                                        | Alternativa descartada                                                                            | Requisitos               |
| ----- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------- | ------------------------ |
| AD-01 | **Monolito modular**: un solo artefacto desplegable organizado en módulos de negocio                                                                                                                                               | Las transacciones entre módulos son locales y simples; un equipo pequeño no justifica la complejidad operativa de los microservicios | Microservicios: transacciones distribuidas, más infraestructura y más pruebas de integración      | OE-01, RN-F02, RNF-009   |
| AD-02 | **Cada módulo atraviesa las cinco capas** (corte vertical); las cinco capas organizan el código de cada módulo                                                                                                                     | Evita tratar capas y módulos como estructuras distintas: los módulos particionan por dominio y las capas por responsabilidad         | Capas globales sin módulos: acoplamiento entre dominios                                           | RT-003, RT-005, DA-12    |
| AD-03 | Cada módulo tiene un paquete `api` (fachada pública) y paquetes internos privados; un módulo solo usa el `api` de otro                                                                                                             | Aísla los módulos y permite cambiar el interior sin afectar a los demás                                                              | Acceso libre a repositorios ajenos                                                                | RNF-008, RNF-009         |
| AD-04 | La comunicación entre módulos combina **fachadas síncronas acíclicas** (consultas) y **eventos de dominio** (efectos)                                                                                                              | Las consultas necesitan respuesta inmediata; los efectos desacoplan al productor de los consumidores                                 | Solo eventos: complica las consultas; solo llamadas directas: acopla los módulos                  | SRS 6.3                  |
| AD-05 | Los eventos que deben ser atómicos (inventario, asientos, requisiciones) se procesan **de forma síncrona dentro de la transacción** del publicador; los que no (correos, avisos) se procesan **de forma asíncrona tras el commit** | Cumple RN-F02 sin enviar correos de operaciones que luego se revierten                                                               | Todo asíncrono: pierde atomicidad; todo síncrono: acopla la entrega de correos con la transacción | RN-F02, RN-005, CA-029-5 |
| AD-06 | Los contratos de eventos viven en un **núcleo compartido** (`comun.eventos`)                                                                                                                                                       | Evita dependencias circulares entre módulos que se escuchan mutuamente                                                               | Cada evento en su módulo productor: ciclos entre Compras e Inventario                             | RNF-009                  |
| AD-07 | Entre módulos las entidades se referencian **por identificador**, sin asociaciones JPA; la base de datos conserva sus claves foráneas                                                                                              | Mantiene el aislamiento en el código sin perder integridad referencial                                                               | Asociaciones JPA entre módulos: grafo de entidades acoplado                                       | RNF-008, OT-04           |
| AD-08 | API REST versionada (`/api/v1`), con el portal bajo `/api/v1/portal` y DTO separados                                                                                                                                               | Contrato estable y exposición mínima de datos al cliente externo                                                                     | Compartir DTO entre canales: riesgo de filtrar datos internos                                     | RF-027, RN-V13           |
| AD-09 | Seguridad **sin estado**: JWT de acceso corto, token de renovación rotativo y verificación de permisos siempre en el servidor                                                                                                      | Escala sin sesiones compartidas; el servidor es la autoridad                                                                         | Sesiones en servidor: estado compartido                                                           | RNF-004, RN-S01 a RN-S05 |
| AD-10 | La **segregación de funciones** se aplica en la capa de negocio mediante una política de autorización, no solo en la interfaz                                                                                                      | Una regla de negocio no puede depender de la interfaz                                                                                | Solo ocultar botones en Angular                                                                   | RF-044.1, RN-S11         |
| AD-11 | La **auditoría** se registra en la misma transacción y la bitácora es de solo escritura para la cuenta de la aplicación                                                                                                            | Garantiza que no haya cambios sin registro ni registros alterables                                                                   | Auditoría asíncrona: puede perder registros                                                       | RF-045, RN-S06           |
| AD-12 | Dos roles de base de datos: **migrador** (esquema y datos iniciales) y **aplicación** (permisos mínimos)                                                                                                                           | Hace cumplir en la base la inmutabilidad de bitácora, movimientos y asientos                                                         | Un solo rol con todos los permisos                                                                | RN-I03, RN-F03, RN-S06   |
| AD-13 | **Bloqueo pesimista** en existencias y secuencias; **bloqueo optimista** (`@Version`) en el resto                                                                                                                                  | Evita existencias negativas y huecos en la numeración con transacciones cortas                                                       | Solo optimista: reintentos frecuentes en inventario                                               | RN-I02, RN-I10, RN-F05   |
| AD-14 | Numeración consecutiva mediante una **tabla de secuencias** bloqueada dentro de la transacción                                                                                                                                     | Las secuencias nativas dejan huecos al revertir                                                                                      | Secuencias de PostgreSQL                                                                          | RN-C03, RN-F05, CA-023-2 |
| AD-15 | **Caché en memoria** del proceso para indicadores de dashboard, con vigencia de hasta 60 s                                                                                                                                         | Cumple la definición de "tiempo real" sin infraestructura adicional                                                                  | Redis: más infraestructura sin necesidad con una sola instancia                                   | RN-R03, RNF-003          |
| AD-16 | Un solo frontend Angular con el portal como **módulo de carga diferida**, servido desde el mismo origen que la API                                                                                                                 | Reutiliza componentes de interfaz; el mismo origen simplifica cookies y CORS                                                         | Dos aplicaciones separadas: duplicación                                                           | RF-027, IU-02            |
| AD-17 | Despliegue con **Docker Compose** de cuatro servicios (`frontend`, `backend`, `db`, `mailpit`)                                                                                                                                     | Entorno reproducible para desarrollo, pruebas de carga y demostración                                                                | Instalación manual                                                                                | SRS 2.4, RNF-001         |
| AD-18 | **Un solo módulo Maven** con módulos como paquetes, y reglas de arquitectura verificadas con ArchUnit                                                                                                                              | Menor costo de construcción que un Maven multimódulo, con verificación automática de las reglas                                      | Multimódulo Maven: más configuración para un equipo pequeño                                       | RNF-008, DA-12           |
| AD-19 | Los reportes y los documentos PDF se generan a través del puerto **GeneradorPdf**                                                                                                                                                  | Aísla la librería de PDF y permite cambiarla                                                                                         | Llamar a la librería desde los módulos                                                            | RF-023, RF-040           |
| AD-20 | Los campos sensibles (salario) se cifran en reposo con **pgcrypto**                                                                                                                                                                | Cumple RNF-005 sin cifrar toda la base                                                                                               | Cifrado solo de disco                                                                             | RNF-005, RN-M06          |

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
| RT-010 | Cobertura mínima de pruebas de 70 % (meta 80 %) | SRS 2.5, DA-06 |
| — | Stack: Angular + TypeScript, Java + Spring Boot, Spring Security + JWT, Spring Data JPA, PostgreSQL, OpenAPI 3, JUnit + Mockito, Maven, Docker, PlantUML | SRS 2.4 y decisión del proyecto |
| — | Monolito modular, no microservicios | Decisión del proyecto |

### 2.4 Trade-offs importantes

1. **Atomicidad frente a acoplamiento.** Procesar los eventos contables dentro de la transacción del documento garantiza consistencia (RN-F02), pero hace que un fallo contable revierta la operación operativa y alarga la transacción. Se acepta porque la consistencia es el objetivo de negocio y las transacciones son cortas.
2. **Aislamiento frente a rendimiento de reportes.** Reportería no consulta directamente las tablas de otros módulos; usa los puertos de consulta de cada módulo. Eso cuesta algunas consultas agregadas adicionales, pero evita que un cambio de esquema rompa los reportes sin que el módulo dueño lo note.
3. **Entidades JPA sin asociaciones entre módulos.** Se pierde la navegación automática entre agregados de distintos módulos, y se gana independencia entre ellos.
4. **Monolito frente a escalabilidad independiente.** No se podrá escalar un módulo por separado. Dentro del alcance (200 usuarios simultáneos, una sola instancia) no es necesario, y los límites de módulo permiten extraer uno si algún día hiciera falta.
5. **Bloqueo pesimista en existencias.** Serializa los movimientos del mismo producto y almacén. Como las transacciones son breves y el conflicto real es poco frecuente, el costo de rendimiento es bajo frente a la garantía de no sobrevender.

### 2.5 Decisiones de diseño de detalle

Complementan la tabla 2.2 en puntos que el SRS no fija.

| ID | Decisión | Alternativa descartada |
|---|---|---|
| AD-21 | Paquete base del backend: `com.techsupply.erp` | Cualquier otro nombre; no afecta la arquitectura |
| AD-22 | **Nómina y RR. HH.** se agrupa lógicamente bajo Contabilidad y se implementa como paquete propio (`contabilidad.nomina`) con sus cinco capas. El núcleo contable no depende de él | Tratarlo como submódulo de Gestión Maestra |
| AD-23 | Las migraciones Flyway viven en `database/migrations/` y el backend las referencia en desarrollo; el contenedor las incluye en producción | Copiarlas dentro de `backend/` |
| AD-24 | JWT firmado con HS256 y secreto tomado de una variable de entorno; token de renovación opaco, guardado con hash y enviado en cookie `HttpOnly` | RS256 con par de claves |
| AD-25 | El enlace de recuperación de contraseña vence en 1 hora | Otro plazo |
| AD-26 | Motor de PDF: plantillas HTML convertidas a PDF (Thymeleaf y OpenHTMLtoPDF) detrás de `GeneradorPdf`; códigos de barras Code128 con ZXing | JasperReports, sugerido por el enunciado |
| AD-27 | Las notificaciones dentro de la aplicación se consultan periódicamente (cada 30 a 60 s); no se usa WebSocket | Server-Sent Events o WebSocket |
| AD-28 | Caché con Caffeine dentro del proceso | Redis |
| AD-29 | La clave de cifrado de campos sensibles se inyecta por variable de entorno o secreto de Docker | Gestor de secretos externo |
| AD-30 | Swagger UI está habilitado; en el perfil de producción solo accede el rol Administrador | Deshabilitarlo en producción |
| AD-31 | Tamaño inicial del pool de conexiones: 20 a 30, configurable por perfil | Otro valor |
| AD-32 | Los eventos síncronos usan `@EventListener` y los asíncronos `@TransactionalEventListener(AFTER_COMMIT)` con ejecución `@Async` | Bus de mensajes externo |
| AD-33 | Las transiciones de estado (requisición, orden, nómina, etc.) se validan con enumeraciones y reglas en la capa de negocio, sin un motor de estados | Biblioteca de máquinas de estado |
| AD-34 | Las tareas programadas (obsolescencia, vencimiento de cotizaciones, simulación de envíos) usan el planificador de Spring en una sola instancia | Planificador externo |
| AD-35 | Los perfiles de Spring `dev`, `test` y `prod` difieren solo en configuración y secretos, no en código | — |

---

## 3. Arquitectura general

### 3.1 Descripción general

TechSupply ERP es una aplicación web. Los empleados usan una aplicación Angular y los clientes usan el portal, que es un canal externo sobre las capacidades de Ventas. Ambos consumen una API REST implementada con Spring Boot, que persiste en PostgreSQL. Todo se ejecuta en cuatro contenedores Docker (sección 8).

El backend es un **monolito modular**: un solo artefacto que contiene siete módulos de negocio, un submódulo (Nómina y RR. HH.), siete componentes reutilizables y un núcleo compartido de contratos de eventos y utilidades.

### 3.2 Estilo arquitectónico: monolito modular

| Característica | Cómo se aplica |
|---|---|
| Un solo despliegue | Un JAR de Spring Boot en un contenedor |
| Módulos con límites claros | Un paquete por módulo, con `api` pública y paquetes internos privados [AD-03] |
| Dependencias acíclicas | Matriz de dependencias de la sección 5.4, verificada con ArchUnit [AD-18] |
| Transacciones locales | Una sola base de datos y una sola transacción por operación de negocio [AD-05] |
| Desacoplamiento por eventos | Eventos de dominio para los efectos entre módulos [AD-04, AD-06] |
| Evolución | Cada módulo podría extraerse como servicio sin cambiar sus contratos públicos |

No es un "monolito en capas sin módulos": las capas existen **dentro de cada módulo**.

### 3.3 Arquitectura de cinco capas

Vista gráfica: `diagrams/plantuml/arquitectura/capas.puml`.

![Figura 1. Arquitectura de cinco capas](../../diagrams/rendered/arquitectura/capas.png)

*Figura 1. Arquitectura de cinco capas (`diagrams/plantuml/arquitectura/capas.puml`).*

| Capa | Responsabilidades | Tecnología | Ubicación | No debe |
|---|---|---|---|---|
| 1. Presentación | Interfaz de empleados y portal; validación de entrada para el usuario; control de menús por rol; manejo del token y de errores | Angular, TypeScript | `frontend/` | Contener reglas de negocio; confiar en sus propios permisos |
| 2. Servicios REST | Exponer la API; autenticar y autorizar la petición; validar y convertir DTO; traducir excepciones a respuestas uniformes; publicar el contrato OpenAPI | Spring Web, Spring Security, springdoc | `backend/…/<módulo>/rest` | Acceder a repositorios; contener reglas de negocio |
| 3. Lógica de negocio | Reglas de negocio, cálculos, transiciones de estado, orquestación, autorizaciones de negocio, eventos de dominio, fábricas y estrategias | Servicios de Spring, eventos de Spring | `backend/…/<módulo>/negocio` y `componentes/` | Conocer HTTP; usar `EntityManager` directamente fuera de repositorios |
| 4. Acceso a datos | Repositorios, consultas, especificaciones, paginación, transacciones, bloqueos, caché | Spring Data JPA, Hibernate | `backend/…/<módulo>/datos` | Contener reglas de negocio |
| 5. Persistencia | Esquema relacional normalizado, claves foráneas, restricciones, roles de base de datos, migraciones | PostgreSQL, Flyway | `database/` | Depender de la aplicación |

El modelo de dominio (entidades y enumeraciones) vive en `<módulo>/dominio` y es compartido por las capas 3 y 4 de ese módulo [AD-33 limita las transiciones a la capa 3].

### 3.4 Relación entre módulos, capas y vistas 4+1

Los módulos, las capas y las vistas no son tres arquitecturas distintas.

- **Capas**: dividen el sistema en responsabilidades técnicas.
- **Módulos**: dividen el sistema en dominios de negocio. Cada módulo contiene las capas 2 a 4 y usa las capas 1 y 5.
- **Vistas 4+1**: son seis formas de describir esa misma estructura (cinco vistas más los escenarios que las unen).

| Vista 4+1 | Qué muestra de la misma estructura | Capas que destaca | Diagrama | Sección |
|---|---|---|---|---|
| Casos de uso (+1) | Qué hacen los actores con cada módulo | Todas, desde la perspectiva del usuario | `casos-uso/*.puml` (ocho diagramas, uno por módulo) | 4 |
| Lógica | Módulos, clases del dominio y modelo de datos | 3 y 4 | `clases/*.puml` (once diagramas) y `docs/database/modelo-er.md` | 5 |
| Procesos | Cómo colaboran módulos y capas en tiempo de ejecución, y cómo fluye el trabajo entre responsables | Todas, en secuencia | `secuencia/*.puml` y `actividad/*.puml` | 6 |
| Implementación | Cómo se organiza el código en directorios, paquetes y componentes | Todas, por paquete | `arquitectura/componentes.puml`, `arquitectura/capas.puml` | 7 |
| Despliegue | En qué nodos se ejecuta | 1, 2 a 4 (backend) y 5 | `arquitectura/despliegue.puml` | 8 |

**Matriz módulo × capa**

| Módulo | 1 Presentación | 2 Servicios REST | 3 Lógica de negocio | 4 Acceso a datos | 5 Persistencia |
|---|---|---|---|---|---|
| Gestión Maestra | Funcionalidad `maestra` | `maestra/rest` | `maestra/negocio` | `maestra/datos` | Tablas de maestros |
| Compras | `compras` | `compras/rest` | `compras/negocio` | `compras/datos` | Tablas de compras |
| Inventario | `inventario` | `inventario/rest` | `inventario/negocio` | `inventario/datos` | Existencias y movimientos |
| Ventas (y portal) | `ventas` y `/portal` | `ventas/rest` y `ventas/rest/portal` | `ventas/negocio` | `ventas/datos` | Documentos de venta |
| Contabilidad | `contabilidad` | `contabilidad/rest` | `contabilidad/negocio` | `contabilidad/datos` | Plan de cuentas y asientos |
| Nómina y RR. HH. | `nomina` | `contabilidad/nomina/rest` | `contabilidad/nomina/negocio` | `contabilidad/nomina/datos` | Nómina, asistencia y vacaciones |
| Reportería | `reporteria` | `reporteria/rest` | `reporteria/negocio` | Puertos de consulta de otros módulos | Sin tablas propias de negocio |
| Seguridad | `seguridad` | `seguridad/rest` | `seguridad/negocio` | `seguridad/datos` | Usuarios, roles, bitácora |

### 3.5 Flujo general de una petición

1. El navegador envía la petición por HTTPS al servicio `frontend` (Nginx), que la reenvía por la red interna al `backend`.
2. En la capa de **Servicios REST**, el filtro JWT valida la firma, la vigencia y los permisos del token.
3. El controlador valida el DTO de entrada (Bean Validation) y lo convierte al modelo de negocio.
4. Se invoca el servicio de **Lógica de negocio**, que abre la transacción.
5. El servicio aplica las reglas, la política de autorización y la segregación de funciones, y usa el Componente de Validación.
6. Consulta o modifica datos mediante los repositorios de la capa de **Acceso a datos** (con bloqueos si corresponde).
7. Publica los eventos de dominio. Los eventos síncronos se procesan dentro de la misma transacción; Auditoría registra los cambios.
8. Al confirmar la transacción, se procesan los eventos asíncronos (por ejemplo, el correo).
9. El servicio devuelve el resultado; el controlador lo convierte en DTO de salida.
10. Si ocurre una excepción de negocio o de validación, un manejador común la traduce a una respuesta uniforme (código, mensaje y detalle por campo) [SRS 8.5], y la transacción se revierte.

### 3.6 Reglas de dependencia

| Regla | Verificación |
|---|---|
| Rest → Negocio → Datos → Dominio; ninguna capa salta a otra | ArchUnit |
| Un módulo solo usa el paquete `api` de otro módulo | ArchUnit |
| Las dependencias entre módulos siguen la matriz 5.4 y no forman ciclos | ArchUnit |
| El núcleo contable no depende de `contabilidad.nomina` | ArchUnit |
| Los módulos no acceden a los repositorios de otros módulos | ArchUnit |
| El frontend solo se comunica con el backend mediante la API REST | Revisión de código |

---

## 4. Vista de casos de uso

Diagramas: `diagrams/plantuml/casos-uso/`, uno por módulo para mantenerlos legibles. El catálogo completo, con los requisitos que cubre cada caso de uso, está en SRS 11.2.

| Archivo | Módulo | Casos de uso |
|---|---|---|
| `casos-uso/gestion-maestra.puml` | Gestión Maestra | CU-01 a CU-05 |
| `casos-uso/compras.puml` | Compras | CU-06 a CU-11 |
| `casos-uso/inventario.puml` | Inventario | CU-12 a CU-18 |
| `casos-uso/ventas.puml` | Ventas y portal de clientes | CU-19 a CU-28 |
| `casos-uso/contabilidad.puml` | Contabilidad | CU-29 a CU-35 |
| `casos-uso/nomina-rrhh.puml` | Nómina y RR. HH. (submódulo) | CU-36 a CU-38 |
| `casos-uso/reporteria.puml` | Reportería | CU-39 y CU-40 |
| `casos-uso/seguridad.puml` | Seguridad | CU-41 a CU-44 |

Cuando un caso de uso incluye a uno de otro módulo, el diagrama lo muestra en un recuadro gris "Otros módulos (referencia)", sin repetir su definición.

### 4.1 Actores

| Actor | Tipo | Descripción | Fuente |
|---|---|---|---|
| Dirección | Humano, interno | Consume dashboards y reportes; autoriza descuentos y la reapertura de periodos | SRS 2.3, 4.8.3 |
| Gerente de compras | Humano, interno | Gestiona proveedores, requisiciones y órdenes de compra | SRS 2.3 |
| Almacenista | Humano, interno | Recibe mercancía, registra movimientos, conteos y remisiones; usa códigos de barras | SRS 2.3 |
| Ejecutivo de ventas | Humano, interno | Gestiona clientes, cotizaciones y pedidos | SRS 2.3 |
| Finanzas | Humano, interno | Opera contabilidad, cobros, crédito y aprobación de nómina | SRS 2.3 |
| RR. HH. | Humano, interno | Gestiona empleados, asistencia y nómina | SRS 2.3 |
| Administrador | Humano, interno | Gestiona usuarios y roles | SRS 2.3 |
| Auditor | Humano, interno | Consulta la bitácora y todos los módulos, sin escritura | SRS 2.3 |
| Cliente (portal) | Humano, externo | Consulta catálogo, hace pedidos y consulta su cuenta | SRS 2.3, DA-02 |
| Sistema | No humano | Ejecuta eventos de dominio y tareas programadas | SRS 4.5.2 |
| Transportista (simulado) | Externo, simulado | Estado de envíos mediante adaptador | SRS 8.3, DA-08 |
| Servidor de correo (SMTP) | Externo | Recibe correos de notificación | SRS 8.3 |

En el diagrama, "Usuario interno" es un actor abstracto del que se generalizan los roles internos; se usa para los casos de uso que corresponden a todos (CU-39, CU-40 y CU-43).

### 4.2 Casos de uso por módulo

| Módulo | Casos de uso |
|---|---|
| Gestión Maestra | CU-01 a CU-05 |
| Compras | CU-06 a CU-11 |
| Inventario | CU-12 a CU-18 |
| Ventas | CU-19 a CU-25 |
| Ventas, canal Portal de clientes | CU-26 a CU-28 |
| Contabilidad | CU-29 a CU-35 |
| Nómina y RR. HH. (submódulo) | CU-36 a CU-38 |
| Reportería | CU-39 y CU-40 |
| Seguridad | CU-41 a CU-44 |

Los casos de uso del portal (CU-26 a CU-28) pertenecen a Ventas: el portal no es un módulo independiente (sección 12).

### 4.3 Casos de uso que unifican las demás vistas

| Caso de uso o flujo                         | Vista lógica                                       | Vista de procesos                                              | Vista de despliegue                             |
| ------------------------------------------- | -------------------------------------------------- | -------------------------------------------------------------- | ----------------------------------------------- |
| CU-06, CU-07, CU-08, CU-11 (Flujo A)        | Compras, Inventario, Gestión Maestra, Contabilidad | `secuencia/compras.puml`, `actividad/compras.puml`             | Backend y base de datos; correo hacia `mailpit` |
| CU-20, CU-21, CU-23, CU-25, CU-27 (Flujo B) | Ventas, Inventario, Gestión Maestra, Contabilidad  | `secuencia/ventas.puml`, `actividad/ventas.puml`               | Backend; adaptador de transportista simulado    |
| CU-29 a CU-36 (Contabilidad y Flujo C)      | Contabilidad, Nómina y RR. HH., Gestión Maestra    | `secuencia/contabilidad.puml`, `actividad/contabilidad-*.puml` | Backend y base de datos                         |
| CU-43                                       | Seguridad, Autenticación                           | `secuencia/autenticacion.puml`                                 | Backend y base de datos                         |

Las relaciones `<<include>>` reflejan los flujos del SRS 3.7 y las tablas de eventos de la sección 5.5: la recepción registra un movimiento de inventario y se contabiliza; la remisión, los pagos de clientes, los ajustes y la nómina se contabilizan; crear un pedido incluye el control de crédito; y el pedido del portal incluye la gestión de órdenes de venta.

![Figura 2. Casos de uso de Compras](../../diagrams/rendered/casos-uso/compras.png)

*Figura 2. Casos de uso de Compras (`diagrams/plantuml/casos-uso/compras.puml`).*

![Figura 3. Casos de uso de Ventas y portal de clientes](../../diagrams/rendered/casos-uso/ventas.png)

*Figura 3. Casos de uso de Ventas y portal de clientes (`diagrams/plantuml/casos-uso/ventas.puml`).*

![Figura 4. Casos de uso de Contabilidad](../../diagrams/rendered/casos-uso/contabilidad.png)

*Figura 4. Casos de uso de Contabilidad (`diagrams/plantuml/casos-uso/contabilidad.puml`).*

---

## 5. Vista lógica

Diagramas: `diagrams/plantuml/clases/` (diagrama de clases del dominio, once diagramas, uno por archivo) y `docs/database/modelo-er.md` (modelo entidad-relación). La vista de módulos y componentes está en `arquitectura/componentes.puml` (sección 7).

### 5.1 Módulos y responsabilidades

| Módulo | Responsabilidad | Requisitos del SRS | Qué posee (datos) |
|---|---|---|---|
| Gestión Maestra | Catálogos de productos, proveedores, clientes, empleados, almacenes y rutas; clasificación de productos; histórico de precios | RF-001 a RF-007 | Productos, líneas, proveedores, clientes, empleados, almacenes, rutas |
| Compras | Requisiciones, órdenes de compra, recepciones, devoluciones y cuentas por pagar; rendimiento de proveedores | RF-008 a RF-013.1 | Requisiciones, órdenes, recepciones, devoluciones, cuentas por pagar |
| Inventario | Existencias, movimientos inmutables, reservas, ajustes, conteos, alertas, rotación y ABC, códigos de barras | RF-014 a RF-019 | Existencias, movimientos, conteos, alertas |
| Ventas | Cotizaciones, órdenes de venta, remisiones, facturas internas, crédito, pagos, comisiones, envíos y el canal del portal | RF-020 a RF-027.4 | Cotizaciones, órdenes, remisiones, facturas, pagos, envíos |
| Contabilidad | Plan de cuentas, periodos, asientos automáticos y manuales, mayor, balance, estados financieros, presupuesto y reportes fiscales internos | RF-028 a RF-035 | Cuentas, periodos, asientos y partidas, presupuestos |
| Nómina y RR. HH. (submódulo) | Nómina, asistencia, vacaciones y costos de personal | RF-036 a RF-038 | Periodos y recibos de nómina, asistencias, vacaciones |
| Reportería | Dashboards, catálogo de reportes parametrizables, ABC, rentabilidad por cliente y margen operativo | RF-039 a RF-043 | Sin datos propios de negocio; definiciones de reportes |
| Seguridad | Usuarios, roles, permisos, sesiones, autorizaciones y consulta de auditoría | RF-044 a RF-046.2 | Usuarios, roles, permisos, tokens de renovación, bitácora |

### 5.2 Componentes reutilizables

| Componente | Responsabilidad | Ubicación | Lo consumen (SRS, columna "Componentes") |
|---|---|---|---|
| Autenticación | Inicio de sesión, emisión y validación de tokens, renovación, bloqueo por intentos | `componentes/autenticacion` | Seguridad, y todos los módulos mediante el filtro JWT |
| Búsqueda avanzada | Filtros, ordenamiento y paginación estandarizados | `componentes/busqueda` | Maestra, Compras, Inventario, Ventas, Contabilidad, Nómina, Reportería, Seguridad |
| Generador de reportes | Catálogo de reportes, parámetros, exportación a PDF y CSV | `componentes/reporteria` | Reportería, Ventas, Compras, Contabilidad, Nómina |
| Auditoría | Registro de cambios con valores anteriores y nuevos, y de eventos de seguridad | `componentes/auditoria` | Todos los módulos |
| Notificaciones | Envío por correo, SMS simulado y en la aplicación, mediante adaptadores | `componentes/notificaciones` | Compras, Inventario, Ventas, Contabilidad, Seguridad |
| Validación | Reglas de negocio centralizadas y mensajes de error por campo | `componentes/validacion` | Todos los módulos |
| CRUD | Operaciones base de alta, consulta, modificación y baja lógica | `componentes/crud` | Gestión Maestra, Compras, Ventas, Contabilidad, Seguridad y otros |

Los siete componentes cumplen el mínimo de la rúbrica (≥ 7) y se usan en tres o más módulos cada uno [SRS 2.5, 10.2].

### 5.3 Estructura interna de un módulo

| Paquete | Capa | Contenido | Visible para otros módulos |
|---|---|---|---|
| `api` | Contrato público | Fachadas (interfaces) y tipos de intercambio | Sí |
| `rest` | 2. Servicios REST | Controladores, DTO, mapeadores | No |
| `negocio` | 3. Lógica de negocio | Servicios, reglas, fábricas, estrategias, escuchas de eventos, puertos | No |
| `datos` | 4. Acceso a datos | Repositorios, especificaciones | No |
| `dominio` | Modelo compartido por las capas 3 y 4 | Entidades y enumeraciones | No |

### 5.4 Dependencias entre módulos

Dependencias síncronas (el módulo de la fila usa la fachada pública del de la columna). El resto de la comunicación es por eventos.

| Módulo ↓ usa → | Gestión Maestra | Inventario | Contabilidad |
|---|---|---|---|
| Seguridad | Vínculo de usuario con empleado o cliente (RN-S10) | — | — |
| Inventario | Productos, almacenes, parámetros de reorden | — | — |
| Compras | Proveedores, productos, histórico de precios | — | Consulta de presupuesto |
| Ventas | Clientes, productos, rutas | Disponibilidad y existencias | — |
| Nómina y RR. HH. | Empleados activos y salario vigente | — | — |
| Reportería | Puertos de consulta | Puertos de consulta | Puertos de consulta |

Reportería también usa puertos de consulta de Compras, Ventas, Nómina y Seguridad (bitácora). Gestión Maestra y el núcleo contable no dependen de ningún otro módulo. El grafo es acíclico.

Las dependencias están ilustradas en `arquitectura/componentes.puml`.

### 5.5 Eventos de dominio

Los contratos de los eventos están en `comun.eventos` [AD-06]. La tabla amplía la de SRS 6.3 con el tipo de procesamiento [AD-05, AD-32].

| Evento | Productor | Consumidores y efecto | Procesamiento |
|---|---|---|---|
| StockBajoDetectado | Inventario | Compras: crea requisición. Notificaciones: alerta | Síncrono (requisición); asíncrono (alerta) |
| RequisicionAprobada | Compras | Compras: habilita la generación de la orden de compra | Síncrono |
| OrdenCompraEmitida | Compras | Contabilidad: presupuesto comprometido. Notificaciones: correo con PDF al proveedor | Síncrono; asíncrono |
| RecepcionConfirmada | Compras | Inventario: entrada y costo promedio. Contabilidad: asiento | Síncrono |
| DevolucionProveedorRegistrada | Compras | Inventario: salida. Contabilidad: contraasiento | Síncrono |
| OrdenConfirmada, OrdenCancelada | Ventas | Inventario: reserva y liberación | Síncrono |
| RemisionEmitida | Ventas | Inventario: salida. Contabilidad: asiento de costo. Ventas: genera la factura | Síncrono |
| FacturaEmitida | Ventas | Contabilidad: asiento de venta | Síncrono |
| PagoRegistrado | Ventas | Contabilidad: asiento de cobro | Síncrono |
| AjusteAutorizado | Inventario | Contabilidad: asiento de ajuste | Síncrono |
| NominaAprobada, NominaPagada | Nómina y RR. HH. | Contabilidad: asientos | Síncrono |
| PeriodoCerrado | Contabilidad | Todos: bloqueo de asientos en el periodo | Síncrono |
| Cambios de entidades | Todos | Auditoría: registro en la bitácora | Síncrono (misma transacción) |
| Avisos al usuario | Compras, Inventario, Ventas, Seguridad | Notificaciones: correo, SMS simulado o aviso en la aplicación | Asíncrono tras el commit |

Regla de diseño: la **consulta previa** de disponibilidad (RF-022) usa la fachada de Inventario; la **reserva** se hace con el evento `OrdenConfirmada`. Si la reserva falla por concurrencia, el escucha lanza una excepción que revierte la confirmación en la misma transacción (CA-014-4).

### 5.6 Fachadas públicas

| Módulo | Fachada | Quién la usa | Requisito |
|---|---|---|---|
| Gestión Maestra | Consulta de productos, proveedores, clientes, empleados y rutas | Compras, Inventario, Ventas, Nómina, Seguridad | RF-001 a RF-006 |
| Gestión Maestra | Registro de precios en el histórico del proveedor | Compras | RF-002 |
| Inventario | Consulta de disponibilidad y existencias | Ventas | RF-014.2, RF-022 |
| Contabilidad | Consulta de presupuesto disponible y comprometido | Compras | RF-033, RN-F10 |
| Cada módulo | Puertos de consulta para reportes (agregados ya calculados) | Reportería | RF-039, RF-040 |

### 5.7 Conceptos principales del dominio

Los conceptos se detallan en el diagrama de clases (sección 5.8) y en el modelo entidad-relación (sección 5.9). Esta tabla resume los principales por módulo [SRS 7.1, 7.4].

| Módulo | Conceptos principales |
|---|---|
| Gestión Maestra | Producto, Línea de producto, Proveedor, Histórico de precios, Cliente, Empleado, Almacén, Ruta y zona de entrega |
| Compras | Requisición, Orden de compra, Recepción, Devolución, Cuenta por pagar, Pago a proveedor |
| Inventario | Existencia (producto y almacén), Movimiento de inventario, Conteo, Alerta |
| Ventas | Cotización, Orden de venta, Remisión, Factura, Pago, Envío |
| Contabilidad | Cuenta contable, Periodo contable, Asiento y partidas, Presupuesto |
| Nómina y RR. HH. | Periodo de nómina, Recibo de nómina, Asistencia, Vacaciones |
| Seguridad | Usuario, Rol, Permiso, Token de renovación, Registro de auditoría |
| Núcleo compartido | Notificación, Parámetro de configuración, Secuencia de numeración |

Decisiones de modelado que afectan la arquitectura:
- Los asientos se modelan con encabezado y partidas para garantizar la partida doble [SRS 4.5.2, DA-26].
- Entre módulos las referencias son por identificador [AD-07].
- El asiento guarda su documento origen como tipo, número e identificador [RN-F04].

### 5.8 Diagrama de clases

La carpeta `diagrams/plantuml/clases/` contiene once diagramas, uno por archivo, cada uno pequeño y legible. Todos usan los mismos nombres de clase y se corresponden con las tablas del modelo ER (tabla de la sección 11.3 de `modelo-er.md`).

![Figura 5. Diagrama de clases: visión general de los agregados principales](../../diagrams/rendered/clases/general.png)

*Figura 5. Diagrama de clases: visión general de los agregados principales (`diagrams/plantuml/clases/general.puml`).*

| Archivo (en `diagrams/plantuml/clases/`) | Contenido |
|---|---|
| `general.puml` | Visión general: los agregados principales de cada módulo y sus relaciones |
| `gestion-maestra.puml` | Producto, línea de producto, proveedor, cliente, empleado, almacén, rutas y zonas |
| `compras.puml` | Requisición, orden de compra, recepción, devolución, cuenta por pagar y pago a proveedor |
| `inventario.puml` | Existencia, movimiento, ajuste, conteo y alerta |
| `ventas.puml` | Cotización, orden de venta, remisión, factura, pago, envío y comisión; el canal del portal se refleja en `canal` de la orden |
| `contabilidad.puml` | Plan de cuentas, periodo, asiento con partidas y presupuesto |
| `nomina.puml` | Periodo y recibo de nómina, asistencia y vacaciones (submódulo) |
| `seguridad-nucleo.puml` | Usuario, rol, permiso, tokens, autorización, bitácora, notificación, parámetro y secuencia |
| `patrones-negocio.puml` | Factory y Strategy (sección 10) |
| `patrones-integracion.puml` | Observer y Adapter (sección 10) |
| `patrones-capas.puml` | MVC, DAO/Repository, fachada y DTO, con un ejemplo de Compras (sección 10) |

Convenciones:
- Los atributos son las columnas de la tabla en `camelCase`. Las claves foráneas se expresan como asociaciones, no como atributos.
- Los valores derivados (saldo de una factura, existencia disponible, neto de un recibo) aparecen como operaciones, porque no se almacenan [modelo ER, sección 8.3].
- Las clases de otros módulos se muestran como recuadros con el nombre del módulo y las referencias por identificador se dibujan punteadas [AD-07].
- Los estados y tipos son enumeraciones con los valores del SRS.
- El diagrama es del **dominio**; los controladores, servicios y repositorios se muestran solo en los diagramas de patrones, para no mezclar niveles.

### 5.9 Modelo entidad-relación

`docs/database/modelo-er.md` define 59 tablas, 411 columnas y 104 claves foráneas, con el diagrama publicado en dbdiagram.io (código DBML en `docs/database/modelo-er.dbml`), el diccionario de datos, las restricciones, el análisis de normalización y los privilegios.

| Aspecto | Resumen |
|---|---|
| Origen de las tablas | 14 del esquema conceptual del enunciado, 36 agregadas en el SRS 7.1 y 9 agregadas por el modelo (SRS 7.4) |
| Normalización | Tercera forma normal. Las excepciones controladas son: resumen de existencias, totales y costos instantáneos, e identificadores polimórficos en asientos, autorizaciones y auditoría |
| Referencias entre módulos | Claves foráneas en la base y referencias por identificador en el código [AD-07] |
| Registros inmutables | Movimientos, asientos, partidas, facturas, pagos, bitácora y otros: solo inserción para el rol de aplicación [AD-12] |
| Concurrencia y numeración | Bloqueo de fila en existencias y secuencias [AD-13, AD-14] |
| Cifrado | Salario con pgcrypto [AD-20] |
| Atributos derivados | No se almacenan; se obtienen con consultas o vistas [modelo ER, sección 8.3] |

---

## 6. Vista de procesos

Los **diagramas de secuencia** muestran la colaboración entre capas y módulos, y los **diagramas de actividad** muestran el flujo de trabajo entre los responsables de cada proceso (carriles). Los participantes se llaman igual que los módulos y componentes de las demás vistas.

### 6.1 Flujo A: compra a pago

Diagramas: `diagrams/plantuml/secuencia/compras.puml` (colaboración) y `diagrams/plantuml/actividad/compras.puml` (flujo con responsables). Cubren RF-008 a RF-013 [SRS 3.2, 3.7].

| Fase | Qué ocurre | Decisión arquitectónica |
|---|---|---|
| 1. Stock bajo | Una salida deja la existencia en el umbral; Inventario publica `StockBajoDetectado` y Compras crea la requisición si no hay otra abierta | Evento síncrono; la requisición se crea en la misma transacción de la salida (CA-008-1) |
| 2. Aprobación | El gerente de compras aprueba o rechaza con motivo | Validación en la capa de negocio (RF-008.1) |
| 3. Orden de compra | Se genera desde la requisición con el proveedor principal y el último precio; al emitirla se consulta el presupuesto, se numera y se envía el PDF por correo | Fachadas de Gestión Maestra y Contabilidad; correo asíncrono tras el commit |
| 4. Recepción | Se validan cantidad, calidad y precio; una diferencia de precio exige que otro usuario la autorice | Segregación de funciones en la capa de negocio [AD-10] |
| 5. Confirmación | Una sola transacción registra la recepción, la entrada con costo promedio, el asiento, la cuenta por pagar y la bitácora | Eventos síncronos [AD-05]; si algo falla, todo se revierte (CA-029-5) |

### 6.2 Flujo B: pedido a cobro

Diagramas: `diagrams/plantuml/secuencia/ventas.puml` y `diagrams/plantuml/actividad/ventas.puml`. Cubren RF-020 a RF-027.4 [SRS 3.4, 3.7]. La secuencia usa el pedido del portal porque recorre todas las capas, incluida la seguridad del canal externo; la actividad cubre también el pedido interno y la cotización.

| Fase | Qué ocurre | Decisión arquitectónica |
|---|---|---|
| 1. Pedido | El portal envía el pedido; el servidor resuelve el cliente desde el token (no desde la petición), valida disponibilidad, calcula descuentos e impuestos, revisa el crédito, confirma y reserva | Estrategias de cálculo; reserva con bloqueo pesimista [AD-13] |
| 2. Remisión y factura | Una transacción registra la remisión, la salida, el asiento de costo, la factura y el asiento de venta | Fábrica de documentos; eventos síncronos |
| 3. Envío | Se da de alta el envío mediante `TransportistaGateway` (simulado) y una tarea programada avanza su estado | Adapter [DA-08] |
| 4. Pago | Se registra el pago, el asiento de cobro y se recalcula el crédito disponible | Evento síncrono `PagoRegistrado` |
| 5. Consulta | El cliente consulta solo sus datos | `/api/v1/portal`, DTO restringidos [AD-08] |

### 6.3 Contabilidad y Flujo C: nómina a contabilidad

Diagramas: `diagrams/plantuml/secuencia/contabilidad.puml` y los tres diagramas de actividad `diagrams/plantuml/actividad/contabilidad-automatica.puml` (asiento automático), `contabilidad-periodo.puml` (ciclo del periodo) y `contabilidad-nomina.puml` (nómina). Cubren RF-028 a RF-036 [SRS 3.5, 3.6, 3.7]. El Flujo C de nómina se integra aquí porque Nómina y RR. HH. es un submódulo de Contabilidad.

| Fase de la secuencia | Qué ocurre | Decisión arquitectónica |
|---|---|---|
| 1. Asiento automático | Un evento operativo llega a Contabilidad; la fábrica elige la regla contable, verifica periodo abierto y balance, numera, guarda y audita | Evento síncrono en la misma transacción; falla = se revierte la operación origen [AD-05] |
| 2. Asiento manual | Finanzas captura un asiento balanceado con descripción | Validación de rol y de partida doble |
| 3. Consultas | Mayor, balance de prueba, estados financieros y trazabilidad al documento origen | Agregación en SQL; exportación PDF y CSV |
| 4. Periodos | Cierre por Finanzas; reapertura solicitada por Finanzas y autorizada por Dirección | Segregación de funciones [AD-10] |
| 5. Nómina | Cálculo por RR. HH., aprobación por Finanzas, asientos de aprobación y de pago | Detalle en la tabla siguiente |

Detalle del Flujo C (RF-036 a RF-038):

| Fase | Qué ocurre | Decisión arquitectónica |
|---|---|---|
| 1. Asistencias | RR. HH. registra asistencias y faltas | Valida con la fachada de Gestión Maestra |
| 2. Cálculo | Percepciones, descuento por faltas, retención y neto | Estrategia de cálculo configurable |
| 3. Aprobación | Finanzas aprueba; el usuario que calculó no puede aprobar | Segregación de funciones [AD-10] |
| 4. Contabilización | `NominaAprobada` genera el asiento de nómina | Evento síncrono; el núcleo contable no depende de Nómina |
| 5. Pago | `NominaPagada` genera el asiento de pago | Evento síncrono |

### 6.4 Autenticación y autorización

Diagrama: `diagrams/plantuml/secuencia/autenticacion.puml`. Detalle en la sección 9.

### 6.5 Otros procesos relevantes

**Tareas programadas** [AD-34]:
- Evaluación diaria de productos obsoletos (RF-017, RN-I08).
- Vencimiento de cotizaciones (RF-020).
- Simulación del avance de estado de los envíos (RN-V14).
- Cálculo de estados vencidos de facturas, que también puede resolverse al consultar.

**Generación de documentos.** Orden de compra, remisión, factura, recibo de nómina y etiquetas pasan por `GeneradorPdf` con plantillas versionadas en el repositorio. Las facturas y los reportes fiscales llevan la leyenda de documento interno (RN-V09, RN-F12).

**Consulta de dashboards y reportes.**
1. El controlador de Reportería verifica el permiso del rol (RN-R01).
2. El servicio obtiene del caché los indicadores vigentes (≤ 60 s) o los calcula con los puertos de consulta de cada módulo.
3. Para reportes, el Generador de reportes valida parámetros y exporta a PDF o CSV (RN-R05).

**Concurrencia en inventario (CA-014-4).** Dos salidas simultáneas de 30 sobre una existencia de 50:
1. La primera transacción bloquea la fila de existencia, descuenta 30 y confirma.
2. La segunda espera el bloqueo, lee 20 y rechaza la operación por existencia insuficiente (RN-I02).
3. El rechazo revierte la transacción completa de la operación que la invocó.

**Errores.**
- Una excepción de validación o de negocio revierte la transacción y devuelve una respuesta uniforme con detalle por campo.
- Un fallo en un evento síncrono revierte la operación completa.
- Un fallo en un evento asíncrono no revierte la operación: se registra y puede reintentarse.

**Estados.** Los ciclos de vida de requisición, orden de compra, línea recibida, cotización, orden de venta, envío, factura y nómina son los de SRS 4.2.1, 4.4.1 y 4.6.1. Se validan en la capa de negocio [AD-33].

---

## 7. Vista de implementación

Diagramas: `diagrams/plantuml/arquitectura/componentes.puml` y `diagrams/plantuml/arquitectura/capas.puml`.

![Figura 6. Componentes del monolito modular](../../diagrams/rendered/arquitectura/componentes.png)

*Figura 6. Componentes del monolito modular (`diagrams/plantuml/arquitectura/componentes.puml`).*

### 7.1 Organización del repositorio

```text
techsupply-erp/
├── backend/            Aplicación Spring Boot (monolito modular)
├── database/           Migraciones y scripts de la base de datos
├── diagrams/
│   ├── plantuml/       Fuentes: un diagrama por archivo, agrupados por tipo
│   │   ├── casos-uso/      Ocho diagramas, uno por módulo
│   │   ├── clases/         Once diagramas de clases (visión general, siete módulos y tres de patrones)
│   │   ├── secuencia/      compras, ventas, contabilidad y autenticacion
│   │   ├── actividad/      compras, ventas y tres de contabilidad (automatica, periodo y nomina)
│   │   └── arquitectura/   capas, componentes y despliegue
│   └── rendered/       Imágenes generadas, con la misma estructura y nombres
├── docs/
│   ├── api/            Especificación OpenAPI
│   ├── architecture/   SAD.md
│   ├── database/       modelo-er.md y modelo-er.dbml
│   └── requirements/   SRS.md
├── frontend/           Aplicación Angular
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
    │   │   │   ├── eventos/                 Contratos de eventos de dominio
    │   │   │   ├── excepciones/             Excepciones y respuesta uniforme de error
    │   │   │   ├── configuracion/           Seguridad, caché, planificador, OpenAPI
    │   │   │   └── tipos/                   Tipos comunes (importes, estados, identificadores)
    │   │   ├── componentes/                 Componentes reutilizables
    │   │   │   ├── autenticacion/
    │   │   │   ├── busqueda/
    │   │   │   ├── reporteria/              Generador de reportes y puerto GeneradorPdf
    │   │   │   ├── auditoria/
    │   │   │   ├── notificaciones/          Notificador de correo, SMS y en la aplicación
    │   │   │   ├── validacion/
    │   │   │   └── crud/
    │   │   ├── maestra/                     Gestión Maestra
    │   │   ├── compras/
    │   │   ├── inventario/
    │   │   ├── ventas/
    │   │   │   └── integracion/             TransportistaGateway y su adaptador simulado
    │   │   ├── contabilidad/
    │   │   │   └── nomina/                  Submódulo Nómina y RR. HH.
    │   │   ├── reporteria/                  Módulo Reportería
    │   │   ├── seguridad/
    │   │   └── TechSupplyErpApplication.java
    │   └── resources/
    │       ├── application.yml              Configuración común
    │       ├── application-dev.yml
    │       ├── application-test.yml
    │       ├── application-prod.yml
    │       └── plantillas/                  Plantillas HTML de documentos PDF
    └── test/java/com/techsupply/erp/
        ├── arquitectura/                    Pruebas de ArchUnit
        └── …                                Pruebas unitarias e integración, por módulo
```

Cada módulo (`maestra`, `compras`, `inventario`, `ventas`, `contabilidad`, `reporteria`, `seguridad`) y `contabilidad/nomina` tienen la misma estructura interna [sección 5.3]:

```text
<módulo>/
├── api/        Fachada pública y tipos de intercambio
├── rest/       Controladores, DTO, mapeadores (ventas/rest/portal: canal del portal)
├── negocio/    Servicios, reglas, fábricas, estrategias, escuchas de eventos, puertos
├── datos/      Repositorios y especificaciones
└── dominio/    Entidades y enumeraciones
```

El paquete `comun` y los componentes no pertenecen a ningún módulo y no dependen de ellos. La dirección de las dependencias es: módulos → componentes → `comun`.

### 7.3 Reglas de arquitectura verificadas con ArchUnit

| ID | Regla |
|---|---|
| AR-01 | `rest` no accede a `datos` ni a `dominio` directamente (usa DTO y `negocio`) |
| AR-02 | `negocio` no depende de `rest` |
| AR-03 | `datos` no depende de `negocio` ni de `rest` |
| AR-04 | Un módulo solo accede al paquete `api` de otro módulo |
| AR-05 | Las dependencias entre módulos siguen la matriz de la sección 5.4 y no tienen ciclos |
| AR-06 | `contabilidad` (núcleo) no depende de `contabilidad.nomina` |
| AR-07 | `comun` y `componentes` no dependen de los módulos |
| AR-08 | Ninguna clase fuera de `datos` usa `EntityManager` ni repositorios |
| AR-09 | Los controladores del portal están solo en `ventas/rest/portal` |

### 7.4 Frontend

```text
frontend/
├── angular.json
├── package.json
└── src/app/
    ├── nucleo/            Autenticación, interceptores HTTP (token y errores), guards por rol, layout
    ├── compartido/        Componentes de interfaz reutilizables: tabla con búsqueda, formularios, avisos
    ├── funcionalidades/   Una carpeta por módulo: maestra, compras, inventario, ventas,
    │                      contabilidad, nomina, reporteria, seguridad (carga diferida)
    └── portal/            Portal de clientes (carga diferida, ruta /portal)
```

Responsabilidades:
- Cada funcionalidad se carga de forma diferida y se corresponde con un módulo del backend.
- Los *guards* ocultan opciones según el rol, pero la autoridad es el servidor.
- El interceptor agrega el token de acceso, renueva la sesión y traduce los errores de la API.
- El frontend no contiene reglas de negocio; solo validación de entrada para el usuario.

### 7.5 Base de datos

```text
database/
├── migrations/   Migraciones Flyway versionadas (V1__…, V2__…)
│                 con el esquema, el catálogo de cuentas, roles y parámetros iniciales
└── roles/        Creación de los roles de base de datos (migrador y aplicación)
```

Las migraciones son la única forma de modificar el esquema. El modelo de datos normalizado a 3FN está en `docs/database/modelo-er.md` y se implementará en estas migraciones.

### 7.6 Compilación, pruebas e integración continua

| Aspecto | Decisión |
|---|---|
| Construcción | Maven, un solo módulo [AD-18] |
| Pruebas unitarias | JUnit y Mockito sobre la capa de negocio y los componentes |
| Pruebas de integración | Spring Boot Test y MockMvc, con PostgreSQL real mediante Testcontainers |
| Pruebas de arquitectura | ArchUnit (reglas AR-01 a AR-09) |
| Cobertura | JaCoCo, con la compilación fallando por debajo de 80 % sobre servicios y dominio [SRS 10.2] |
| Integración continua | GitHub Actions: compilar, probar, medir cobertura, ejecutar ArchUnit |
| Documentación | Render de los `.puml` a `diagrams/rendered/` y conversión de los documentos a PDF en español |

---

## 8. Vista de despliegue

Diagrama: `diagrams/plantuml/arquitectura/despliegue.puml`.

### 8.1 Topología

El sistema se despliega con Docker Compose en un servidor. El usuario se conecta desde su estación de trabajo con un navegador. Un lector de códigos de barras USB conectado a esa estación se comporta como un teclado.

![Figura 7. Despliegue con Docker Compose](../../diagrams/rendered/arquitectura/despliegue.png)

*Figura 7. Despliegue con Docker Compose (`diagrams/plantuml/arquitectura/despliegue.puml`).*

### 8.2 Nodos

| Nodo | Tecnología | Función | Exposición | Datos |
|---|---|---|---|---|
| Estación de trabajo | Navegador (Chrome, Firefox o Edge) | Ejecuta la aplicación Angular | — | Token de acceso en memoria; cookie de renovación `HttpOnly` |
| Lector de códigos de barras | USB (HID), tipo teclado | Captura de SKU en el campo de entrada | — | — |
| `frontend` | Nginx con la aplicación Angular compilada | Sirve la aplicación y el portal, termina TLS y reenvía `/api` | HTTPS 443 (y 80 redirigido) | — |
| `backend` | JAR de Spring Boot | Monolito modular: API REST, Swagger UI, adaptadores simulados, tareas programadas | Solo red interna (8080) | Registros de la aplicación |
| `db` | PostgreSQL | Persistencia del ERP y de la bitácora | Solo red interna (5432) | Volumen de datos |
| `mailpit` | Servidor SMTP de pruebas | Recibe los correos de notificación | Red interna (1025); interfaz solo en desarrollo | — |

### 8.3 Conexiones

| Origen | Destino | Protocolo | Observaciones |
|---|---|---|---|
| Navegador | `frontend` | HTTPS | Único punto de entrada |
| Lector | Navegador | Teclado USB | Sin integración con el backend |
| `frontend` | `backend` | HTTP en la red interna de Docker | Ruta `/api/v1` |
| `backend` | `db` | JDBC, usuario de aplicación | Pool de conexiones [AD-31] |
| `backend` | `mailpit` | SMTP | Real contra el servidor de pruebas |
| Flyway (al arrancar) | `db` | JDBC, usuario migrador | Aplica las migraciones |

La comunicación interna no usa TLS porque ocurre dentro de una red privada de Docker; el TLS termina en Nginx. Es una decisión consciente de simplicidad [sección 9.6].

### 8.4 Elementos reales y elementos simulados

| Elemento | Naturaleza | Detalle | Fuente |
|---|---|---|---|
| Aplicación Angular y portal | Real | — | SRS 2.4 |
| Backend Spring Boot y PostgreSQL | Real | — | SRS 2.4 |
| Servidor SMTP | Real (de pruebas) | `mailpit` en desarrollo; configurable con otro servidor en producción | DA-08 |
| Transportista | **Simulado** | `TransportistaGateway` con adaptador simulado; el estado avanza por una tarea programada | DA-08, RN-V14 |
| Pasarela de SMS | **Simulada** | `NotificadorSms` con adaptador que registra el mensaje | DA-08 |
| SAT | **Sin conexión** | Los reportes de IVA y retenciones son documentos internos | DA-09 |
| Lector de códigos de barras | Real, sin integración | Se comporta como teclado; el sistema solo ofrece búsqueda por SKU y etiquetas Code128 | DA-08 |

### 8.5 Configuración y secretos

| Elemento | Tratamiento |
|---|---|
| Secretos (clave JWT, clave de cifrado, contraseñas de base de datos) | Variables de entorno o secretos de Docker; nunca en el repositorio |
| Perfiles de Spring | `dev`, `test` y `prod` [AD-35] |
| Volumen de datos | Persistente; respaldo diario de la base [RNF-012] |
| Reinicio | Política de reinicio automático de los contenedores y comprobaciones de salud [RNF-001, RNF-015] |

### 8.6 Despliegue en producción

Usa la misma topología con estas diferencias: certificado TLS válido, servidor SMTP real, secretos propios del entorno, interfaz de `mailpit` deshabilitada y Swagger UI restringido al rol Administrador [AD-30]. Los pasos exactos van en el manual técnico [SRS RD-007].

---

## 9. Seguridad

Diagrama: `diagrams/plantuml/secuencia/autenticacion.puml`. Requisitos: RNF-004, RNF-005, RNF-011, RF-044 a RF-046.2 y RN-S01 a RN-S11.

### 9.1 Principios

- **Deny by default**: toda ruta exige autenticación, salvo inicio de sesión, renovación y recuperación de contraseña.
- **El servidor es la autoridad**: la interfaz oculta opciones, pero cada petición se autoriza en el servidor [RN-S05].
- **Mínimo privilegio**: roles con los permisos estrictamente necesarios [SRS 4.8.1].
- **Defensa en profundidad**: HTTPS, filtro JWT, autorización por método, validación de datos, restricciones en la base y bitácora inmutable.

### 9.2 Autenticación

| Aspecto | Decisión | Requisito |
|---|---|---|
| Credenciales | Usuario y contraseña; política de al menos 10 caracteres con mayúscula, minúscula y número | RN-S01 |
| Almacenamiento | BCrypt con costo 12 o mayor | RN-S01 |
| Token de acceso | JWT de 15 minutos, firmado con HS256 y secreto de entorno; claims: usuario, tipo de usuario (interno o cliente), roles, permisos, emisión, vencimiento e identificador del token [AD-24] | RN-S02 |
| Token de renovación | Cadena aleatoria opaca de 7 días, guardada en la base solo como hash; rota en cada uso y se revoca al cerrar sesión; viaja en una cookie `HttpOnly`, `Secure`, `SameSite=Strict`, limitada a la ruta de autenticación | RN-S02 |
| Bloqueo | 5 intentos fallidos bloquean la cuenta 15 minutos | RN-S03 |
| Recuperación | Enlace temporal enviado por correo; vigencia de 1 hora [AD-25]; se guarda solo su hash | RF-046.2 |
| Cierre de sesión | Revoca el token de renovación | CA-046.1-5 |
| Almacenamiento en el cliente | El token de acceso vive solo en memoria de Angular; no se guarda en `localStorage` | Decisión de seguridad |

Los dos componentes que lo implementan son el componente reutilizable **Autenticación** (emisión, validación y renovación de tokens, bloqueo) y el módulo **Seguridad** (usuarios, roles y permisos).

![Figura 8. Autenticación, sesión y autorización con JWT](../../diagrams/rendered/secuencia/autenticacion.png)

*Figura 8. Autenticación, sesión y autorización con JWT (`diagrams/plantuml/secuencia/autenticacion.puml`).*

### 9.3 Autorización

- **Modelo.** Un usuario tiene uno o varios roles; un rol agrupa permisos con la forma `ÁREA:ACCIÓN` (por ejemplo, consulta, edición y autorización por área). La matriz de roles y áreas es la de SRS 4.8.1.
- **Dónde se verifica.** Con anotaciones de autorización en los métodos de la capa de negocio y en los controladores. El filtro JWT solo establece la identidad.
- **Segregación de funciones [AD-10].** Una política de autorización en la capa de negocio compara al usuario que capturó una operación con el que intenta autorizarla y lo impide si coinciden (tabla SRS 4.8.3). Aplica a requisiciones, diferencias de precio, ajustes, descuentos, crédito, presupuesto, periodos y nómina.
- **Permisos en el token.** Los roles y permisos viajan en el token de 15 minutos. Un cambio de rol surte efecto como máximo al renovar el token; para cambios urgentes se revocan los tokens de renovación del usuario.

### 9.4 Protección de endpoints

| Mecanismo | Detalle |
|---|---|
| Dos cadenas de seguridad | `/api/v1/portal/**` solo acepta usuarios de tipo cliente; `/api/v1/**` rechaza a los de tipo cliente. Así un cliente nunca llega a un endpoint interno |
| Identidad del cliente | El portal obtiene el cliente del token, nunca de un parámetro de la petición [RN-V13, CA-027-1] |
| Validación de entrada | Bean Validation en los controladores y el componente de Validación en la capa de negocio |
| Inyección SQL | Consultas parametrizadas de JPA y especificaciones; no se concatena SQL |
| Salida | Angular escapa el contenido; los DTO no exponen campos internos |
| Errores | Respuesta uniforme que no revela detalles internos ni diferencia entre usuario inexistente y contraseña incorrecta |
| CSRF | La API usa token en cabecera, por lo que no es vulnerable de forma directa; los endpoints que usan la cookie (renovación y cierre de sesión) se protegen con `SameSite=Strict`, ruta limitada y una cabecera personalizada obligatoria |
| CORS | Mismo origen mediante Nginx; no se habilita CORS abierto |
| Cabeceras | HSTS, `X-Content-Type-Options`, política de seguridad de contenido y protección contra incrustación |

### 9.5 Auditoría

| Aspecto | Decisión | Requisito |
|---|---|---|
| Qué se audita | Alta, modificación y baja lógica de registros; autorizaciones; inicios de sesión exitosos y fallidos; cambios de rol; cierre y reapertura de periodos | RN-S07 |
| Cómo | Escuchas de persistencia que registran, en la misma transacción, tabla, registro, usuario, acción, fecha, y valores anteriores y nuevos; registros explícitos para eventos de seguridad | RF-045, AD-11 |
| Inmutabilidad | La cuenta de la aplicación solo tiene permiso de inserción y lectura sobre la bitácora (y no puede modificar ni borrar movimientos, asientos ni facturas) [AD-12] | RN-S06, RN-I03, RN-F03, RN-V10 |
| Contenido prohibido | Nunca se guardan contraseñas ni tokens | RN-S08 |
| Consulta | Rol Auditor, con búsqueda por usuario, entidad y periodo; la implementa el módulo Seguridad sobre el componente Auditoría | CA-045-4 |

### 9.6 Comunicación segura y protección de datos

| Aspecto | Decisión | Requisito |
|---|---|---|
| En tránsito | TLS 1.2 o superior terminado en Nginx; el salto interno viaja por la red privada de Docker sin TLS (se acepta en el alcance del proyecto) | RNF-005, RN-S04 |
| En reposo | Volumen de la base cifrado a nivel de almacenamiento del servidor y cifrado de campos sensibles (salario) con pgcrypto [AD-20, AD-29] | RNF-005, RN-M06 |
| Visibilidad del salario | Solo RR. HH., Dirección y Auditor; el campo cifrado no es legible en la base | RN-M06, CA-004-1 |
| Secretos | Fuera del repositorio [sección 8.5] | — |
| Cuentas de base de datos | Migrador y aplicación separadas; la de aplicación sin permisos de esquema [AD-12] | RNF-005 |

---

## 10. Patrones de diseño

Cada patrón se usa porque resuelve un problema concreto del SRS. Los tres exigidos por la rúbrica (MVC, DAO/Repository y Factory) y los demás del SRS (Strategy, Observer y Adapter) se resumen aquí [SRS RT-009, DA-07]. Los diagramas de clases `clases/patrones-negocio.puml` (Factory y Strategy), `clases/patrones-integracion.puml` (Observer y Adapter) y `clases/patrones-capas.puml` (MVC, DAO/Repository, fachada y DTO) están en `diagrams/plantuml/`.

| Patrón | Ubicación | Módulos | Requisitos |
|---|---|---|---|
| MVC | Controladores (`rest`), modelo (`negocio` y `dominio`), vista (Angular) | Todos | RT-003, RT-009 |
| DAO / Repository | Capa 4, paquete `datos` | Todos | RT-009, OT-03 |
| Factory | `negocio` de Ventas y de Contabilidad | Ventas, Contabilidad | RF-023, RF-029 |
| Strategy | `negocio` de Ventas, Contabilidad y Nómina; Generador de reportes | Ventas, Contabilidad, Nómina, Reportería | RF-024, RF-029, RF-036, RF-040 |
| Observer | Eventos de dominio entre módulos | Todos | SRS 6.3, RNF-009 |
| Adapter | Puertos de integración y de PDF | Ventas, Notificaciones, Generador de reportes | RF-026, DA-08 |

### 10.1 MVC

- **Ubicación.** El **Controlador** es el paquete `rest` de cada módulo. El **Modelo** es la lógica de negocio y el dominio (`negocio` y `dominio`). La **Vista** es la representación JSON (DTO) y la aplicación Angular que la presenta.
- **Problema.** Evitar que la entrada HTTP, las reglas de negocio y la presentación se mezclen.
- **Motivo.** En una API REST la vista queda del lado del cliente; el controlador solo valida, convierte y delega.
- **Módulos.** Todos.
- **Beneficio.** Reglas probables sin HTTP, interfaz intercambiable y cumplimiento de la separación de responsabilidades.

![Figura 9. Patrones por capas: MVC, DAO/Repository, fachada y DTO (ejemplo de Compras)](../../diagrams/rendered/clases/patrones-capas.png)

*Figura 9. Patrones por capas: MVC, DAO/Repository, fachada y DTO (ejemplo de Compras) (`diagrams/plantuml/clases/patrones-capas.puml`).*

### 10.2 DAO / Repository

- **Ubicación.** Paquete `datos` (capa 4). Los repositorios son interfaces de Spring Data JPA; las consultas dinámicas se resuelven con especificaciones.
- **Problema.** La lógica de negocio no debe conocer SQL ni detalles de Hibernate.
- **Motivo.** Spring Data implementa el DAO; las consultas complejas (kardex, antigüedad de saldos) se aíslan en repositorios personalizados.
- **Módulos.** Todos los que tienen datos.
- **Beneficio.** Cambiar consultas sin tocar el negocio, y pruebas de integración focalizadas en la capa.
- **Nota.** En Spring, "DAO" y "Repository" se materializan en el mismo artefacto; se documenta así para que la correspondencia con el patrón DAO sea explícita.

### 10.3 Factory

- **Fábrica de documentos de venta** (`ventas/negocio`). Construye la remisión y la factura a partir de la orden: numeración consecutiva, fecha de vencimiento según el plazo del cliente y leyenda "Documento interno sin validez fiscal" (RN-V08, RN-V09, RN-V11).
- **Fábrica de asientos** (`contabilidad/negocio`). Construye el asiento balanceado de cada evento, con sus partidas, periodo y referencia al documento origen (RN-F01, RN-F04).
- **Problema.** La construcción de estos objetos tiene invariantes que no deben repetirse ni olvidarse: numeración, vencimiento, balance, referencia y periodo abierto.
- **Motivo.** Concentra las invariantes en un solo punto; si falta una, el objeto no se crea.
- **Beneficio.** Documentos y asientos siempre válidos y una sola ubicación para cambiar la regla.

### 10.4 Strategy

| Estrategia | Ubicación | Variabilidad que resuelve | Requisitos |
|---|---|---|---|
| Política de descuento | `ventas/negocio` | Límite por rol, con autorización sobre el límite; extensible a otras políticas | RN-V05 |
| Calculadora de impuestos | `ventas/negocio` | Tasa de IVA por producto, configurable | RN-V04, DA-25 |
| Calculadora de comisión | `ventas/negocio` | Porcentaje por vendedor | RN-V12, RF-024.1 |
| Regla contable por evento | `contabilidad/negocio` | Una regla por tipo de evento (cargos y abonos de SRS 4.5.2), elegida según el evento | RF-029 |
| Cálculo de nómina | `contabilidad/nomina/negocio` | Periodicidad y retención configurables | RN-H01, RN-H03, DA-27 |
| Exportador de reporte | Generador de reportes | Formatos PDF y CSV | RN-R05 |

- **Motivo.** El SRS declara estas reglas como configurables o extensibles. Una estrategia por regla permite cambiarlas sin tocar el flujo.
- **No se usa Strategy** para el análisis ABC ni para el costo promedio, porque tienen un único algoritmo definido.

### 10.5 Observer

- **Ubicación.** Eventos de dominio de Spring; los contratos están en `comun.eventos`, los publicadores en `negocio` de cada módulo y los escuchas en el `negocio` de los consumidores.
- **Problema.** Compras, Inventario, Ventas, Contabilidad y Nómina deben reaccionar a hechos de otros módulos sin depender entre sí [SRS 6.3].
- **Motivo.** Con eventos, agregar un consumidor no modifica al productor. Se usa en modo síncrono donde se exige atomicidad y asíncrono para las notificaciones [AD-05].
- **Módulos.** Todos; la tabla completa está en la sección 5.5.
- **Beneficio.** Desacoplamiento y cumplimiento de RNF-009 (agregar módulos sin afectar el núcleo).

### 10.6 Adapter

| Puerto | Adaptador | Naturaleza | Ubicación |
|---|---|---|---|
| `TransportistaGateway` | Adaptador simulado de transportista | Simulado | `ventas/integracion` |
| `NotificadorEmail` | Envío SMTP | Real (servidor de pruebas) | `componentes/notificaciones` |
| `NotificadorSms` | Adaptador que registra el mensaje | Simulado | `componentes/notificaciones` |
| `NotificadorApp` | Aviso interno en la aplicación | Real | `componentes/notificaciones` |
| `GeneradorPdf` | Conversión de plantillas HTML a PDF | Real | `componentes/reporteria` |

- **Problema.** Los sistemas externos no existen o son inestables en el alcance académico, y la lógica de negocio no debe depender de librerías ni de servicios concretos.
- **Motivo.** Cada puerto define lo que el negocio necesita; el adaptador decide cómo se cumple [SRS 8.4].
- **Beneficio.** Sustituir la simulación por una integración real, o una librería por otra, sin cambiar el negocio.

### 10.7 Patrones complementarios

| Patrón | Ubicación | Por qué |
|---|---|---|
| Fachada | Paquete `api` de cada módulo | Da a los demás módulos un único punto de acceso estable [AD-03] |
| DTO y mapeador | `rest` | Separa el contrato público de las entidades y protege datos internos (portal) |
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
| Transportista | Ventas | `TransportistaGateway`: crear envío, consultar estado, cancelar envío | Adaptador simulado; una tarea programada avanza el estado (PENDIENTE, EN_RUTA, ENTREGADO, INCIDENCIA) | Simulada | RF-026, RN-V14 |
| Correo | Notificaciones | `NotificadorEmail`: enviar mensaje con adjuntos | SMTP contra `mailpit` | Real (de pruebas) | RF-008, RF-009, RF-017, RF-046.2 |
| SMS | Notificaciones | `NotificadorSms`: enviar mensaje | Adaptador que registra el mensaje | Simulada | Componente Notificaciones |
| Avisos en la aplicación | Notificaciones | `NotificadorApp`: publicar aviso para un usuario o rol | Tabla de notificaciones consultada periódicamente [AD-27] | Real | RF-008, RF-017, RF-026 |
| Generación de PDF y códigos de barras | Generador de reportes | `GeneradorPdf` | Plantillas HTML a PDF; Code128 con ZXing [AD-26] | Real | RF-019, RF-023, RF-040 |
| SAT | Contabilidad | Ninguno | Sin conexión: reportes de IVA y retenciones como documentos internos en PDF y CSV | Sin integración | RF-035, DA-09 |
| Lector de códigos de barras | Inventario | Ninguno | Dispositivo USB que se comporta como teclado; el sistema ofrece búsqueda por SKU | Real, sin integración | RF-019 |

**Criterios para sustituir una simulación por una integración real.** Basta con implementar el puerto con un nuevo adaptador y seleccionarlo por configuración. Los módulos de negocio no cambian.

**Fuera de alcance.** Pasarela de pagos, timbrado de facturas y cualquier otro servicio externo no listado [SRS 1.2].

---

## 12. Portal de clientes

### 12.1 Posición arquitectónica

El portal de clientes **es un canal externo, no un módulo independiente**. Es una interfaz que usa las capacidades de Ventas mediante la API REST. No tiene lógica de negocio ni datos propios [SRS DA-02].

```text
Cliente ──► Portal (Angular, /portal) ──► /api/v1/portal ──► Ventas ──► Gestión Maestra, Inventario
```

Las capacidades de negocio que usa (disponibilidad, crédito, órdenes, facturas) son las mismas que usa la aplicación interna; solo cambian la puerta de entrada, los DTO y las restricciones de acceso.

### 12.2 Decisiones

| Aspecto | Decisión |
|---|---|
| Frontend | Módulo de carga diferida en la misma aplicación Angular, bajo `/portal` [AD-16] |
| API | Controladores en `ventas/rest/portal`, ruta `/api/v1/portal`, con DTO restringidos [AD-08] |
| Seguridad | Cadena de seguridad propia: solo usuarios de tipo cliente con rol `CLIENTE`; los endpoints internos los rechazan [sección 9.4] |
| Identidad | El cliente se obtiene del token, nunca de un parámetro [RN-V13] |
| Acceso | Los usuarios del portal los crean un ejecutivo de ventas o el administrador; no hay autorregistro [RF-027.1] |
| Lógica | El portal invoca los mismos servicios de Ventas; no duplica reglas de disponibilidad, crédito o precios |

### 12.3 Capacidades

| Capacidad | Requisito |
|---|---|
| Acceso con rol `CLIENTE` | RF-027.1 |
| Catálogo con precio e indicador de disponibilidad (disponible, bajo, agotado) | RF-027.2 |
| Crear pedido; se confirma si hay disponibilidad y crédito, o se rechaza con mensaje | RF-027.3 |
| Consultar pedidos propios, estado, facturas en PDF y saldo | RF-027.4 |

### 12.4 Lo que el portal no hace

Pagos en línea, autorregistro, devoluciones ni acceso a datos de otros clientes [SRS 1.2, DA-24]. Esos casos quedan fuera del alcance.

El flujo se muestra en las fases 1 y 5 de `secuencia/ventas.puml`.

---

## 13. Nómina y RR. HH.

### 13.1 Posición arquitectónica

**Nómina y RR. HH. es un submódulo, no un octavo módulo.** Se agrupa lógicamente bajo Contabilidad y se implementa como paquete propio (`contabilidad/nomina`) con sus cinco capas [SRS DA-01, AD-22]. Esto mantiene los siete módulos del SRS sin acoplar el código de nómina al núcleo contable.

![Figura 10. Casos de uso de Nómina y RR. HH. (submódulo)](../../diagrams/rendered/casos-uso/nomina-rrhh.png)

*Figura 10. Casos de uso de Nómina y RR. HH. (submódulo) (`diagrams/plantuml/casos-uso/nomina-rrhh.puml`).*

### 13.2 Relaciones

| Con | Relación | Mecanismo |
|---|---|---|
| Gestión Maestra | Los datos del empleado (puesto, departamento, salario, estado) viven en Gestión Maestra; Nómina los consulta | Fachada pública de Gestión Maestra |
| Contabilidad (núcleo) | Nómina produce asientos al aprobar y al pagar | Eventos `NominaAprobada` y `NominaPagada`, síncronos; el núcleo contable no conoce a Nómina |
| Seguridad | Roles RR. HH. (captura) y Finanzas (aprobación) | Autorización por permisos y política de segregación |
| Auditoría | Registra el cálculo, la aprobación y el pago | Componente reutilizable |
| Reportería | Costos de personal por departamento | Puerto de consulta de Nómina |

### 13.3 Decisiones

| Aspecto | Decisión |
|---|---|
| Dirección de la dependencia | Nómina → Gestión Maestra y Nómina → eventos de `comun`; nunca el núcleo contable → Nómina (regla AR-06) |
| Cálculo | Estrategia configurable de periodicidad y retención; no representa el cálculo fiscal real [RN-H01, RN-H03, DA-27] |
| Salario | Cifrado en reposo y visible solo para RR. HH., Dirección y Auditor [AD-20, RN-M06] |
| Segregación de funciones | Quien calcula la nómina no puede aprobarla [RN-H09] |
| Inmutabilidad | Una nómina aprobada no se modifica; los errores se corrigen en el periodo siguiente [RN-H05] |
| Estados | BORRADOR, APROBADA y PAGADA [SRS 4.6.1] |
| Prioridad en el plan | Sprint 4. RF-037 y RF-038 son *Could*; se recortan al final de esa categoría porque sostienen la cobertura por módulo [SRS 9.3, 10.6] |

---

## 14. Requisitos no funcionales y arquitectura

### 14.1 Cómo responde la arquitectura

| Atributo | Requisito | Estrategia arquitectónica | Mecanismo | Verificación |
|---|---|---|---|---|
| Disponibilidad | RNF-001 (99.5 % mensual), RNF-012, RNF-015 | Despliegue reproducible y recuperable; aplicación sin estado | Reinicio automático de contenedores; endpoints de salud; respaldo diario de la base; ventana de mantenimiento ≤ 1 h; las migraciones se aplican al arrancar | Simulación de la caída de un contenedor y restauración de un respaldo |
| Rendimiento: consultas | RNF-002 (p95 < 2 s) | Consultas acotadas y eficientes | Paginación obligatoria en listados; índices definidos con el modelo de datos; evitar consultas N+1 con proyecciones y grafos de carga; pool de conexiones [AD-31] | k6 con 200 usuarios |
| Rendimiento: reportes | RNF-003 (p95 < 5 s) | Agregación en la base y caché de indicadores | Los puertos de consulta devuelven agregados calculados en SQL; caché de dashboard de hasta 60 s [AD-15]; los PDF se generan después de confirmar la transacción, a partir de datos persistidos | k6, escenario de reportes |
| Seguridad | RNF-004, RNF-005, RNF-011, RNF-006 | Seguridad sin estado, servidor como autoridad, bitácora inmutable | Sección 9 completa | Pruebas de integración de CA-044 a CA-046 |
| Mantenibilidad | RNF-008 | Módulos con fachadas, capas verificadas y componentes reutilizables | Reglas ArchUnit AR-01 a AR-09; siete componentes reutilizables; cobertura ≥ 80 % | CI en cada pull request |
| Extensibilidad | RNF-009 | Eventos de dominio y fachadas | Un módulo nuevo se integra escuchando eventos y publicando su fachada, sin modificar los existentes | Demostración con un módulo de ejemplo |
| Concurrencia | RN-I02, RN-I10, RN-F05, CA-014-4 | Bloqueos explícitos en los puntos críticos | Bloqueo pesimista en existencias y secuencias; bloqueo optimista (`@Version`) en el resto; transacciones cortas | Prueba de integración con operaciones simultáneas |
| Escalabilidad dentro del alcance | RNF-007 (200 usuarios simultáneos) | Escalado vertical de una instancia; aplicación sin estado | Pool de conexiones y hilos calibrados con las pruebas de carga | k6 |
| Consistencia | RN-F02, CA-029-5 | Eventos síncronos en la transacción del documento | Un fallo en cualquier consumidor revierte todo | Prueba de integración de reversión |
| Control de errores humanos | RNF-010 | Validación en todas las capas y reglas automáticas | Tabla de controles de SRS 5.1 respaldada por Validación, reservas, asientos automáticos y trazabilidad | Revisión de la tabla con sus pruebas |
| Compatibilidad | RNF-013 | Estándares web | Angular compilado, sin dependencias de navegador específico | Prueba manual |
| Localización | RNF-014 | Configuración regional | Interfaz y documentos en español, moneda MXN, zona horaria America/Mexico_City, fechas con zona horaria | Revisión |

### 14.2 Alcance de la escalabilidad

La arquitectura escala **verticalmente** una sola instancia hasta el objetivo de 200 usuarios simultáneos. No contempla varias instancias del backend: las tareas programadas, la caché y las notificaciones en la aplicación asumen una sola instancia [AD-28, AD-34]. Si el alcance creciera, habría que añadir un bloqueo de tareas programadas y un caché compartido; los límites de módulo permiten además extraer un módulo si algún día hiciera falta.

### 14.3 Límites de rendimiento conocidos

- Los eventos síncronos alargan la transacción de las operaciones que contabilizan. Se mitigan con transacciones cortas y con la generación de PDF y correos fuera de la transacción.
- Los reportes que cruzan módulos dependen de los agregados de cada puerto de consulta; los índices se definen con el modelo de datos.

---

## 15. Trazabilidad arquitectónica

### 15.1 De requisitos clave a decisiones, secciones y diagramas

| Requisito | Decisión | Sección | Diagrama |
|---|---|---|---|
| RT-001 Modelo 4+1 | Cinco vistas descritas | 3.4 a 8 | Todos |
| RT-002, RT-011 Componentes reutilizables | Siete componentes en `componentes/` | 5.2, 7.2 | `arquitectura/componentes.puml` |
| RT-003 Separación de responsabilidades | AD-02, reglas AR-01 a AR-03 | 3.3, 7.3 | `arquitectura/capas.puml` |
| RT-005 Cinco capas | AD-02 | 3.3, 3.4 | `arquitectura/capas.puml` |
| RT-009 Patrones MVC, DAO, Factory | Sección 10 | 10 | `clases/patrones-*.puml` |
| RT-004 Base normalizada | Modelo ER en 3FN; persistencia y migraciones | 3.3, 5.9, 7.5 | `docs/database/modelo-er.md` |
| RT-007, RT-008 Git y OpenAPI | Estructura de repositorio y API | 7.1, 3.1 | — |
| OE-01 Integración operacional | AD-01, AD-04, AD-05 | 2.2, 5.5, 6 | `secuencia/compras.puml`, `secuencia/ventas.puml`, `secuencia/contabilidad.puml`, `actividad/*.puml` |
| OE-03, RN-001, RF-045 Trazabilidad | AD-11, AD-12 | 9.5 | `secuencia/compras.puml` |
| RN-005, RN-F02 Asientos automáticos atómicos | AD-05, AD-06 | 5.5, 6.1 | `secuencia/compras.puml`, `secuencia/ventas.puml` |
| RN-I02, RN-I10 Existencia no negativa y concurrencia | AD-13 | 6.5, 14.1 | `secuencia/ventas.puml` |
| RN-C03, RN-F05 Numeración consecutiva | AD-14 | 2.2 | — |
| RN-S11, RF-044.1 Segregación de funciones | AD-10 | 9.3 | `secuencia/compras.puml`, `secuencia/contabilidad.puml` |
| RF-027 Portal de clientes | AD-08, AD-16 | 12 | `secuencia/ventas.puml`, `casos-uso/ventas.puml` |
| RF-026, RN-V14 Transportista simulado | Adapter | 10.6, 11 | `arquitectura/despliegue.puml` |
| RF-036 Nómina | AD-22 | 13 | `secuencia/contabilidad.puml`, `actividad/contabilidad-*.puml` |
| RNF-004 Autenticación robusta | AD-09 | 9.2 | `secuencia/autenticacion.puml` |
| RNF-005 Cifrado | AD-20 | 9.6 | `arquitectura/despliegue.puml` |
| RNF-002, RNF-003, RNF-007 Rendimiento y carga | AD-13, AD-15 | 14.1 | — |
| RNF-008, RNF-009 Mantenibilidad y extensibilidad | AD-03, AD-04, AD-06, AD-18 | 3.2, 7.3 | `arquitectura/componentes.puml` |
| RN-R03 Caché de dashboard | AD-15 | 6.5 | — |
| DA-08, DA-09 Simulación e integración | Adapter | 8.4, 11 | `arquitectura/despliegue.puml` |

### 15.2 Cobertura de los módulos del SRS

| Módulo | Requisitos | Casos de uso | Dónde aparece |
|---|---|---|---|
| Gestión Maestra | RF-001 a RF-007 | CU-01 a CU-05 | 5.1, 5.6 |
| Compras | RF-008 a RF-013.1 | CU-06 a CU-11 | 6.1 |
| Inventario | RF-014 a RF-019 | CU-12 a CU-18 | 5.5, 6.5 |
| Ventas | RF-020 a RF-027.4 | CU-19 a CU-28 | 6.2, 12 |
| Contabilidad | RF-028 a RF-035 | CU-29 a CU-35 | 5.5, 6.1 a 6.3 |
| Nómina y RR. HH. | RF-036 a RF-038 | CU-36 a CU-38 | 6.3, 13 |
| Reportería | RF-039 a RF-043 | CU-39 y CU-40 | 6.5 |
| Seguridad | RF-044 a RF-046.2 | CU-41 a CU-44 | 9 |

---

## 16. Riesgos arquitectónicos

| ID | Riesgo | Efecto | Mitigación |
|---|---|---|---|
| RIE-01 | Los eventos síncronos alargan las transacciones y propagan un fallo contable a la operación origen | Latencia y reversiones amplias | Transacciones cortas; PDF y correos fuera de la transacción; pruebas de carga desde el sprint 2 |
| RIE-02 | Contención por bloqueos pesimistas en productos de alta rotación | Esperas en inventario | Transacciones breves; medir en las pruebas de carga |
| RIE-03 | Los reportes entre módulos no alcanzan los 5 s | Incumple RNF-003 | Agregados en SQL, índices, caché y ajuste de los puertos de consulta |
| RIE-04 | Los límites de módulo se erosionan bajo presión de tiempo | Acoplamiento | ArchUnit desde la semana de preparación, falla de CI |
| RIE-05 | Los sprints 3 y 4 están sobrecargados | Retraso del plan | Orden de recorte de SRS 9.3 |
| RIE-06 | El cifrado con pgcrypto impide ordenar o filtrar por salario y complica la gestión de la clave | Limita consultas sobre salario | Los reportes de personal agregan en la aplicación; la clave se gestiona como secreto de entorno (AD-29) |

---

## Anexo A. Índice de diagramas

Todos los archivos están en `diagrams/plantuml/`. Cada archivo contiene un diagrama y su imagen se genera en `diagrams/rendered/` con la misma ruta y el mismo nombre.

| Archivo | Vista 4+1 | Qué muestra | Sección |
|---|---|---|---|
| `casos-uso/gestion-maestra.puml` | Casos de uso | CU-01 a CU-05 | 4 |
| `casos-uso/compras.puml` | Casos de uso | CU-06 a CU-11 | 4 |
| `casos-uso/inventario.puml` | Casos de uso | CU-12 a CU-18 | 4 |
| `casos-uso/ventas.puml` | Casos de uso | CU-19 a CU-28, con el portal de clientes como canal externo | 4, 12 |
| `casos-uso/contabilidad.puml` | Casos de uso | CU-29 a CU-35 | 4 |
| `casos-uso/nomina-rrhh.puml` | Casos de uso | CU-36 a CU-38, submódulo | 4, 13 |
| `casos-uso/reporteria.puml` | Casos de uso | CU-39 y CU-40 | 4 |
| `casos-uso/seguridad.puml` | Casos de uso | CU-41 a CU-44 | 4 |
| `clases/general.puml` | Lógica | Visión general de los agregados principales | 5.8 |
| `clases/gestion-maestra.puml` | Lógica | Clases de Gestión Maestra | 5.8 |
| `clases/compras.puml` | Lógica | Clases de Compras | 5.8 |
| `clases/inventario.puml` | Lógica | Clases de Inventario | 5.8 |
| `clases/ventas.puml` | Lógica | Clases de Ventas y canal del portal | 5.8 |
| `clases/contabilidad.puml` | Lógica | Clases de Contabilidad | 5.8 |
| `clases/nomina.puml` | Lógica | Clases de Nómina y RR. HH. (submódulo) | 5.8 |
| `clases/seguridad-nucleo.puml` | Lógica | Clases de Seguridad y del núcleo compartido | 5.8 |
| `clases/patrones-negocio.puml` | Lógica | Patrones Factory y Strategy | 5.8, 10 |
| `clases/patrones-integracion.puml` | Lógica | Patrones Observer y Adapter | 5.8, 10 |
| `clases/patrones-capas.puml` | Lógica | Patrones MVC, DAO/Repository, fachada y DTO | 5.8, 10 |
| `secuencia/compras.puml` | Procesos | Flujo A: compra a pago | 6.1 |
| `secuencia/ventas.puml` | Procesos | Flujo B: pedido a cobro, con el portal | 6.2 |
| `secuencia/contabilidad.puml` | Procesos | Asientos automáticos, periodos y Flujo C de nómina | 6.3 |
| `secuencia/autenticacion.puml` | Procesos (seguridad) | Autenticación, sesión y autorización con JWT | 6.4, 9 |
| `actividad/compras.puml` | Procesos | Flujo de trabajo de Compras con responsables | 6.1 |
| `actividad/ventas.puml` | Procesos | Flujo de trabajo de Ventas con responsables | 6.2 |
| `actividad/contabilidad-automatica.puml` | Procesos | Asiento contable automático | 6.3 |
| `actividad/contabilidad-periodo.puml` | Procesos | Ciclo del periodo contable | 6.3 |
| `actividad/contabilidad-nomina.puml` | Procesos | De la asistencia al asiento de nómina | 6.3 |
| `arquitectura/componentes.puml` | Implementación | Módulos, componentes reutilizables, núcleo compartido, adaptadores y dependencias | 5, 7 |
| `arquitectura/capas.puml` | Implementación (estructura) | Las cinco capas con sus elementos; es obligatoria por SRS RT-005 | 3.3 |
| `arquitectura/despliegue.puml` | Despliegue | Contenedores, conexiones y elementos simulados | 8 |

El modelo entidad-relación está en `docs/database/modelo-er.md` y su código DBML en `docs/database/modelo-er.dbml` (sección 5.9).
