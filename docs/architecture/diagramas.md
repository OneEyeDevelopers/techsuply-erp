---
puppeteer:
  format: "A4"
  landscape: true
  printBackground: true
  margin:
    top: "1.2cm"
    bottom: "1.2cm"
    left: "1.2cm"
    right: "1.2cm"
---

<style>
img { display: block; margin: 0 auto; max-width: 100%; max-height: 15cm; }
p.figura, .figura { text-align: center; font-style: italic; }
</style>

# Diagramas de TechSupply ERP

## Índice

- [1. Introducción](#1-introducción)
- [2. Vista de casos de uso](#2-vista-de-casos-de-uso)
- [3. Vista lógica](#3-vista-lógica)
- [4. Vista de procesos](#4-vista-de-procesos)
- [5. Vista de desarrollo](#5-vista-de-desarrollo)
- [6. Vista física](#6-vista-física)

<div style="page-break-after: always;"></div>

## 1. Introducción

Este documento reúne los 32 diagramas de TechSupply ERP, organizados según las vistas del modelo 4+1 y en el mismo orden que el anexo del Documento de Arquitectura de Software (`SAD.md`). Cada diagrama incluye una breve descripción y su figura numerada.

Cómo leerlo: la vista de casos de uso presenta el sistema desde la perspectiva de los actores; la vista lógica describe las clases y los patrones; la vista de procesos muestra el comportamiento en el tiempo; la vista de desarrollo muestra la organización del software; y la vista física muestra los nodos de ejecución. Los identificadores (CU, RF, RN) remiten al SRS.

<div style="page-break-after: always;"></div>

## 2. Vista de casos de uso

Muestra qué hace cada actor con cada módulo del sistema. Hay un diagrama por módulo; los actores corresponden a los roles del sistema y, cuando un caso de uso depende de otro módulo, este aparece en un recuadro de referencia.

### 2.1 Casos de uso de Gestión Maestra

Cubre la administración de los catálogos: productos y su clasificación, proveedores, clientes y almacenes (CU-01, CU-02, CU-03 y CU-05).

<img src="../../diagrams/rendered/casos-uso/gestion-maestra.svg" alt="Casos de uso de Gestión Maestra">

<p class="figura">Figura 1. Casos de uso de Gestión Maestra.</p>

<div style="page-break-after: always;"></div>

### 2.2 Casos de uso de Compras

Cubre la revisión de requisiciones, las órdenes de compra, la recepción de mercancía, las devoluciones al proveedor y la consulta de cuentas por pagar (CU-06 a CU-09 y CU-11). Referencia los casos de Inventario y Contabilidad.

<img src="../../diagrams/rendered/casos-uso/compras.svg" alt="Casos de uso de Compras">

<p class="figura">Figura 2. Casos de uso de Compras.</p>

<div style="page-break-after: always;"></div>

### 2.3 Casos de uso de Inventario

Cubre la consulta de existencias y kardex, los movimientos, ajustes, conteos cíclicos, alertas, rotación y clasificación ABC, y la captura con código de barras e impresión de etiquetas (CU-12 a CU-18).

<img src="../../diagrams/rendered/casos-uso/inventario.svg" alt="Casos de uso de Inventario">

<p class="figura">Figura 3. Casos de uso de Inventario.</p>

<div style="page-break-after: always;"></div>

### 2.4 Casos de uso de Ventas

Cubre cotizaciones, órdenes de venta, remisión y factura, control de crédito y pagos de clientes (CU-19 a CU-23).

<img src="../../diagrams/rendered/casos-uso/ventas.svg" alt="Casos de uso de Ventas">

<p class="figura">Figura 4. Casos de uso de Ventas.</p>

<div style="page-break-after: always;"></div>

### 2.5 Casos de uso de Contabilidad

Cubre el plan de cuentas y los periodos, la contabilización de operaciones, los asientos manuales, el mayor y balance de prueba, y los estados financieros (CU-29 a CU-33).

<img src="../../diagrams/rendered/casos-uso/contabilidad.svg" alt="Casos de uso de Contabilidad">

<p class="figura">Figura 5. Casos de uso de Contabilidad.</p>

<div style="page-break-after: always;"></div>

### 2.6 Casos de uso de Reportería

Cubre la consulta de dashboards por rol y la generación de reportes exportables (CU-39 y CU-40). Ambos casos son comunes a los usuarios internos.

<img src="../../diagrams/rendered/casos-uso/reporteria.svg" alt="Casos de uso de Reportería">

<p class="figura">Figura 6. Casos de uso de Reportería.</p>

<div style="page-break-after: always;"></div>

### 2.7 Casos de uso de Seguridad

Cubre la autorización de operaciones, el inicio de sesión y la consulta de auditoría (CU-42 a CU-44).

<img src="../../diagrams/rendered/casos-uso/seguridad.svg" alt="Casos de uso de Seguridad">

<p class="figura">Figura 7. Casos de uso de Seguridad.</p>

<div style="page-break-after: always;"></div>

## 3. Vista lógica

Describe las clases del dominio de cada módulo y los patrones de diseño que organizan la lógica. Los atributos corresponden a las columnas del modelo entidad-relación y los estados son enumeraciones.

### 3.1 Visión general de los agregados principales

Presenta las clases principales de cada módulo y sus relaciones más importantes. Sirve como mapa para los diagramas de detalle siguientes.

<img src="../../diagrams/rendered/clases/general.svg" alt="Visión general de los agregados principales">

<p class="figura">Figura 8. Visión general de los agregados principales.</p>

<div style="page-break-after: always;"></div>

### 3.2 Clases de Gestión Maestra

Muestra producto, línea de producto, proveedor y su histórico de precios, cliente, departamento, empleado con su historial, almacén, ruta y zona de entrega.

<img src="../../diagrams/rendered/clases/gestion-maestra.svg" alt="Clases de Gestión Maestra">

<p class="figura">Figura 9. Clases de Gestión Maestra.</p>

<div style="page-break-after: always;"></div>

### 3.3 Clases de Compras

Muestra requisición, orden de compra, recepción con sus líneas y estados de calidad, devolución, cuenta por pagar y pago a proveedor, con sus enumeraciones de estado.

<img src="../../diagrams/rendered/clases/compras.svg" alt="Clases de Compras">

<p class="figura">Figura 10. Clases de Compras.</p>

<div style="page-break-after: always;"></div>

### 3.4 Clases de Inventario

Muestra la existencia por producto y almacén, el movimiento inmutable con su origen, el ajuste, el conteo con sus líneas y la alerta.

<img src="../../diagrams/rendered/clases/inventario.svg" alt="Clases de Inventario">

<p class="figura">Figura 11. Clases de Inventario.</p>

<div style="page-break-after: always;"></div>

### 3.5 Clases de Ventas

Muestra cotización, orden de venta con su canal, remisión, factura, pago, envío con su historial de estados y comisión de vendedor.

<img src="../../diagrams/rendered/clases/ventas.svg" alt="Clases de Ventas">

<p class="figura">Figura 12. Clases de Ventas.</p>

<div style="page-break-after: always;"></div>

### 3.6 Clases de Contabilidad

Muestra el plan de cuentas jerárquico, el periodo contable, el asiento con sus partidas y el presupuesto, así como los orígenes posibles de un asiento.

<img src="../../diagrams/rendered/clases/contabilidad.svg" alt="Clases de Contabilidad">

<p class="figura">Figura 13. Clases de Contabilidad.</p>

<div style="page-break-after: always;"></div>

### 3.7 Clases de Nómina y RR. HH.

Muestra el periodo y los recibos de nómina, la asistencia, las vacaciones y la tabla de días por antigüedad.

<img src="../../diagrams/rendered/clases/nomina.svg" alt="Clases de Nómina y RR. HH.">

<p class="figura">Figura 14. Clases de Nómina y RR. HH.</p>

<div style="page-break-after: always;"></div>

### 3.8 Clases de Seguridad y núcleo compartido

Muestra usuario, rol, permiso, tokens de sesión y recuperación, autorización, bitácora de auditoría, notificación, parámetro de configuración y secuencia de numeración.

<img src="../../diagrams/rendered/clases/seguridad-nucleo.svg" alt="Clases de Seguridad y núcleo compartido">

<p class="figura">Figura 15. Clases de Seguridad y núcleo compartido.</p>

<div style="page-break-after: always;"></div>

### 3.9 Patrones Factory y Strategy

Muestra las fábricas de documentos de venta y de asientos; las estrategias de descuento, impuestos, comisión, reglas contables, cálculo de nómina y exportación de reportes; y la numeración consecutiva con la tabla de secuencias.

<img src="../../diagrams/rendered/clases/patrones-negocio.svg" alt="Patrones Factory y Strategy">

<p class="figura">Figura 16. Patrones Factory y Strategy.</p>

<div style="page-break-after: always;"></div>

### 3.10 Patrón Observer

Muestra el publicador de eventos, los eventos de dominio y sus escuchas: los síncronos, que se ejecutan en la misma transacción, y los que se ejecutan tras el commit.

<img src="../../diagrams/rendered/clases/patrones-integracion.svg" alt="Patrón Observer">

<p class="figura">Figura 17. Patrón Observer.</p>

<div style="page-break-after: always;"></div>

### 3.11 Patrón Adapter

Muestra los puertos y sus adaptadores: notificaciones por correo, SMS y en la aplicación; auditoría y sesiones; generación de PDF; y transportista.

<img src="../../diagrams/rendered/clases/patrones-adaptadores.svg" alt="Patrón Adapter">

<p class="figura">Figura 18. Patrón Adapter.</p>

<div style="page-break-after: always;"></div>

### 3.12 Patrones MVC, DAO/Repository, Fachada y DTO

Ilustra con el módulo de Compras la separación entre controlador, servicio, repositorio y modelo de dominio, y el contrato público del módulo.

<img src="../../diagrams/rendered/clases/patrones-capas.svg" alt="Patrones MVC, DAO/Repository, Fachada y DTO">

<p class="figura">Figura 19. Patrones MVC, DAO/Repository, Fachada y DTO.</p>

<div style="page-break-after: always;"></div>

### 3.13 Modelo entidad-relación

El modelo de datos se documenta aparte: diccionario de datos en [`modelo-er.md`](../database/modelo-er.md), código DBML en [`modelo-er.dbml`](../database/modelo-er.dbml) y diagrama publicado en [dbdiagram.io](https://dbdiagram.io/d/modelo-er-6ac68d5da5ab280419137958).

<div style="page-break-after: always;"></div>

## 4. Vista de procesos

Describe cómo colaboran módulos y capas en tiempo de ejecución (secuencia) y cómo fluye el trabajo entre responsables (actividad).

### 4.1 Secuencia de requisiciones

Muestra la requisición manual y la automática por stock bajo, su aprobación o rechazo y su conversión en orden de compra.

<img src="../../diagrams/rendered/secuencia/requisiciones.svg" alt="Secuencia de requisiciones">

<p class="figura">Figura 20. Secuencia de requisiciones.</p>

<div style="page-break-after: always;"></div>

### 4.2 Secuencia de Compras

Muestra la creación y emisión de una orden de compra, el registro de la recepción, la autorización de una diferencia de precio y la consulta de recepciones.

<img src="../../diagrams/rendered/secuencia/compras.svg" alt="Secuencia de Compras">

<p class="figura">Figura 21. Secuencia de Compras.</p>

<div style="page-break-after: always;"></div>

### 4.3 Secuencia de devoluciones

Muestra la devolución a proveedor de mercancía de una recepción confirmada: validaciones, salida de inventario y asiento contable.

<img src="../../diagrams/rendered/secuencia/devoluciones.svg" alt="Secuencia de devoluciones">

<p class="figura">Figura 22. Secuencia de devoluciones.</p>

<div style="page-break-after: always;"></div>

### 4.4 Secuencia de Ventas (Flujo B)

Muestra el recorrido de la cotización al cobro: conversión en orden de venta, confirmación con validación de crédito y reserva, remisión con factura automática y registro del pago.

<img src="../../diagrams/rendered/secuencia/ventas.svg" alt="Secuencia de Ventas (Flujo B)">

<p class="figura">Figura 23. Secuencia de Ventas (Flujo B).</p>

<div style="page-break-after: always;"></div>

### 4.5 Secuencia de Contabilidad

Muestra la generación de asientos automáticos desde los eventos, los asientos manuales y contraasientos, las consultas contables, y el cierre y la reapertura de periodos.

<img src="../../diagrams/rendered/secuencia/contabilidad.svg" alt="Secuencia de Contabilidad">

<p class="figura">Figura 24. Secuencia de Contabilidad.</p>

<div style="page-break-after: always;"></div>

### 4.6 Secuencia de autenticación y autorización

Muestra el inicio de sesión, la validación del token en cada petición, la renovación con rotación y el cierre de sesión.

<img src="../../diagrams/rendered/secuencia/autenticacion.svg" alt="Secuencia de autenticación y autorización">

<p class="figura">Figura 25. Secuencia de autenticación y autorización.</p>

<div style="page-break-after: always;"></div>

### 4.7 Actividad de Compras

Muestra el flujo de trabajo de la requisición a la recepción entre Almacén, Compras y el sistema, con sus validaciones.

<img src="../../diagrams/rendered/actividad/compras.svg" alt="Actividad de Compras">

<p class="figura">Figura 26. Actividad de Compras.</p>

<div style="page-break-after: always;"></div>

### 4.8 Actividad de Ventas (Flujo B)

Muestra el flujo de la cotización al cobro entre Ventas, Almacén, Finanzas y el sistema, con las validaciones de crédito y disponibilidad.

<img src="../../diagrams/rendered/actividad/ventas.svg" alt="Actividad de Ventas (Flujo B)">

<p class="figura">Figura 27. Actividad de Ventas (Flujo B).</p>

<div style="page-break-after: always;"></div>

### 4.9 Actividad del asiento contable automático

Muestra cómo un evento operativo produce un asiento: consulta del documento origen, validación de periodo, cuentas y balance, numeración y registro.

<img src="../../diagrams/rendered/actividad/contabilidad-automatica.svg" alt="Actividad del asiento contable automático">

<p class="figura">Figura 28. Actividad del asiento contable automático.</p>

<div style="page-break-after: always;"></div>

### 4.10 Actividad del ciclo del periodo contable

Muestra la revisión de saldos, la emisión de los estados financieros, el cierre del periodo y su reapertura por Dirección con motivo.

<img src="../../diagrams/rendered/actividad/contabilidad-periodo.svg" alt="Actividad del ciclo del periodo contable">

<p class="figura">Figura 29. Actividad del ciclo del periodo contable.</p>

<div style="page-break-after: always;"></div>

## 5. Vista de desarrollo

Describe la organización del software en módulos, componentes y capas.

### 5.1 Componentes del monolito modular

Muestra los módulos de negocio con sus fachadas, los componentes reutilizables, el núcleo compartido, los escuchas de integración y sus dependencias.

<img src="../../diagrams/rendered/arquitectura/componentes.svg" alt="Componentes del monolito modular">

<p class="figura">Figura 30. Componentes del monolito modular.</p>

<div style="page-break-after: always;"></div>

### 5.2 Arquitectura de cinco capas

Muestra las cinco capas (presentación, servicios REST, lógica de negocio, acceso a datos y persistencia) con sus elementos y el sentido de las dependencias.

<img src="../../diagrams/rendered/arquitectura/capas.svg" alt="Arquitectura de cinco capas">

<p class="figura">Figura 31. Arquitectura de cinco capas.</p>

<div style="page-break-after: always;"></div>

## 6. Vista física

Describe los nodos en los que se ejecuta el sistema y sus conexiones.

### 6.1 Despliegue

Muestra los nodos de ejecución, sus conexiones y los adaptadores simulados.

<img src="../../diagrams/rendered/arquitectura/despliegue.svg" alt="Despliegue">

<p class="figura">Figura 32. Despliegue.</p>

<div style="page-break-after: always;"></div>
