# TechSupply Solutions - Sistema ERP 

Sistema de Gestión Empresarial (ERP) desarrollado para integrar y automatizar las operaciones de compras, ventas, inventario, contabilidad y recursos humanos de la distribuidora TechSupply Solutions.

##  Estado del Proyecto
**Fase 1:** Análisis y Diseño Arquitectónico (Completada).

##  Estructura del Repositorio

Este repositorio está organizado mediante el modelo arquitectónico de 4+1 vistas:

*   **`/docs/requirements/`**: Contiene el documento de Especificación de Requisitos de Software (SRS).
*   **`/docs/architecture/`**: Contiene el Documento de Arquitectura de Software (SAD).
*   **`/docs/database/`**: Modelo Entidad-Relación y diseño de la base de datos relacional (DBML).
*   **`/diagrams/`**: Código fuente de los diagramas UML en formato PlantUML (`.puml`) y sus respectivas exportaciones renderizadas (`.png`, `.svg`) divididos por vistas:
    *   `/actividad` & `/secuencia` (Vista de Procesos)
    *   `/arquitectura` (Vista de Implementación y Despliegue)
    *   `/casos-uso` (Vista de Escenarios)
    *   `/clases` (Vista Lógica)
*   **`/backend/`, `/frontend/`, `/database/`, `/docs/api/`**: Directorios base preparados para el desarrollo incremental de los siguientes sprints (Fase 3).

##  Tecnologías y Visualización

Para visualizar correctamente la documentación fuente y los diagramas en un entorno local, se recomienda utilizar:
*   Visual Studio Code.
*   Extensión **Markdown Preview Enhanced** (con soporte Puppeteer/Chromium para exportación a PDF).
*   Extensión **PlantUML** para la lectura y modificación de los diagramas `.puml`.

> **Nota:** Todos los documentos principales (SRS, SAD, ER) cuentan con su versión pre-compilada en formato `.pdf` dentro de sus respectivos directorios para facilitar su lectura directa.

## Inicio con Docker

```bash
cp .env.example .env
docker compose up --build
```

Servicios disponibles:

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- PostgreSQL: puerto `5432`
- Mailpit SMTP: puerto `1025`
- Mailpit UI: `http://localhost:8025`

##  Equipo de Desarrollo

*   Alejandro Serrano
*   Víctor Eduardo Córdoba Bravo
*   Andrés Marcelino Escobar
*   Verónica Hernández Francisco