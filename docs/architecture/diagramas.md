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

Este documento reúne los 31 diagramas de TechSupply ERP, organizados según las vistas del modelo 4+1 y en el mismo orden que el anexo del Documento de Arquitectura de Software (`SAD.md`). Cada diagrama incluye una breve descripción y su figura numerada.

Cómo leerlo: la vista de casos de uso presenta el sistema desde la perspectiva de los actores; la vista lógica describe las clases y los patrones; la vista de procesos muestra el comportamiento en el tiempo; la vista de desarrollo muestra la organización del software; y la vista física muestra los nodos de ejecución. Los identificadores (CU, RF, RN) remiten al SRS.

<div style="page-break-after: always;"></div>

## 2. Vista de casos de uso

Muestra qué hace cada actor con cada módulo del sistema. Hay un diagrama por módulo; cuando un caso de uso depende de otro módulo, este aparece en un recuadro de referencia.

### 2.1 Casos de uso de Gestión Maestra

Cubre la administración de los catálogos: productos y su clasificación, proveedores, clientes, empleados, almacenes y rutas de entrega (CU-01 a CU-05).

<img src="../../diagrams/rendered/casos-uso/gestion-maestra.svg" alt="Casos de uso de Gestión Maestra">

<p class="figura">Figura 1. Casos de uso de Gestión Maestra.</p>

<div style="page-break-after: always;"></div>

### 2.2 Casos de uso de Compras

Cubre la revisión de requisiciones, las órdenes de compra, la recepción de mercancía, las devoluciones al proveedor, la evaluación de proveedores y las cuentas por pagar (CU-06 a CU-11). Referencia los casos de Inventario y Contabilidad.

<img src="../../diagrams/rendered/casos-uso/compras.svg" alt="Casos de uso de Compras">

<p class="figura">Figura 2. Casos de uso de Compras.</p>

<div style="page-break-after: always;"></div>

### 2.3 Casos de uso de Inventario

Cubre la consulta de existencias y kardex, los movimientos, ajustes, conteos cíclicos, alertas, rotación y clasificación ABC, y la captura con código de barras (CU-12 a CU-18).

<img src="../../diagrams/rendered/casos-uso/inventario.svg" alt="Casos de uso de Inventario">

<p class="figura">Figura 3. Casos de uso de Inventario.</p>

<div style="page-break-after: always;"></div>

### 2.4 Casos de uso de Ventas y portal de clientes

Cubre cotizaciones, órdenes de venta, remisión y factura, crédito, pagos, comisiones y seguimiento de envíos, además de las capacidades del portal de clientes como canal externo (CU-19 a CU-28).

<img src="../../diagrams/rendered/casos-uso/ventas.svg" alt="Casos de uso de Ventas y portal de clientes">

<p class="figura">Figura 4. Casos de uso de Ventas y portal de clientes.</p>

<div style="page-break-after: always;"></div>

### 2.5 Casos de uso de Contabilidad

Cubre el plan de cuentas y los periodos, la contabilización de operaciones, los asientos manuales, el mayor y balance de prueba, los estados financieros, el presupuesto y los reportes fiscales internos (CU-29 a CU-35).

<img src="../../diagrams/rendered/casos-uso/contabilidad.svg" alt="Casos de uso de Contabilidad">

<p class="figura">Figura 5. Casos de uso de Contabilidad.</p>

<div style="page-break-after: always;"></div>

### 2.6 Casos de uso de Nómina y RR. HH. (submódulo)

Cubre el cálculo y pago de nómina, el registro de asistencia y vacaciones, y la consulta de costos de personal (CU-36 a CU-38).

<img src="../../diagrams/rendered/casos-uso/nomina-rrhh.svg" alt="Casos de uso de Nómina y RR. HH. (submódulo)">

<p class="figura">Figura 6. Casos de uso de Nómina y RR. HH. (submódulo).</p>

<div style="page-break-after: always;"></div>

### 2.7 Casos de uso de Reportería

Cubre la consulta de dashboards por rol y la generación de reportes parametrizables exportables (CU-39 y CU-40). Ambos casos son comunes a los usuarios internos.

<img src="../../diagrams/rendered/casos-uso/reporteria.svg" alt="Casos de uso de Reportería">

<p class="figura">Figura 7. Casos de uso de Reportería.</p>

<div style="page-break-after: always;"></div>

### 2.8 Casos de uso de Seguridad

Cubre la administración de usuarios y roles, la autorización de operaciones, el inicio de sesión con gestión de contraseña y la consulta de auditoría (CU-41 a CU-44).

<img src="../../diagrams/rendered/casos-uso/seguridad.svg" alt="Casos de uso de Seguridad">

<p class="figura">Figura 8. Casos de uso de Seguridad.</p>

<div style="page-break-after: always;"></div>

## 3. Vista lógica

Describe las clases del dominio de cada módulo y los patrones de diseño que organizan la lógica. Los atributos corresponden a las columnas del modelo entidad-relación y los estados son enumeraciones.

### 3.1 Visión general de los agregados principales

Presenta las clases principales de cada módulo y sus relaciones más importantes. Sirve como mapa para los diagramas de detalle siguientes.

<img src="../../diagrams/rendered/clases/general.svg" alt="Visión general de los agregados principales">

<p class="figura">Figura 9. Visión general de los agregados principales.</p>

<div style="page-break-after: always;"></div>

### 3.2 Clases de Gestión Maestra

Muestra producto, línea de producto, proveedor y su histórico de precios, cliente, departamento, empleado con su historial, almacén, ruta y zona de entrega.

<img src="../../diagrams/rendered/clases/gestion-maestra.svg" alt="Clases de Gestión Maestra">

<p class="figura">Figura 10. Clases de Gestión Maestra.</p>

<div style="page-break-after: always;"></div>

### 3.3 Clases de Compras

Muestra requisición, orden de compra, recepción con sus líneas y estados de calidad, devolución, cuenta por pagar y pago a proveedor, con sus enumeraciones de estado.

<img src="../../diagrams/rendered/clases/compras.svg" alt="Clases de Compras">

<p class="figura">Figura 11. Clases de Compras.</p>

<div style="page-break-after: always;"></div>

### 3.4 Clases de Inventario

Muestra la existencia por producto y almacén, el movimiento inmutable con su origen, el ajuste, el conteo con sus líneas y la alerta.

<img src="../../diagrams/rendered/clases/inventario.svg" alt="Clases de Inventario">

<p class="figura">Figura 12. Clases de Inventario.</p>

<div style="page-break-after: always;"></div>

### 3.5 Clases de Ventas

Muestra cotización, orden de venta con su canal, remisión, factura, pago, envío con su historial de estados y comisión de vendedor.

<img src="../../diagrams/rendered/clases/ventas.svg" alt="Clases de Ventas">

<p class="figura">Figura 13. Clases de Ventas.</p>

<div style="page-break-after: always;"></div>

### 3.6 Clases de Contabilidad

Muestra el plan de cuentas jerárquico, el periodo contable, el asiento con sus partidas y el presupuesto, así como los orígenes posibles de un asiento.

<img src="../../diagrams/rendered/clases/contabilidad.svg" alt="Clases de Contabilidad">

<p class="figura">Figura 14. Clases de Contabilidad.</p>

<div style="page-break-after: always;"></div>

### 3.7 Clases de Nómina y RR. HH.

Muestra el periodo y los recibos de nómina, la asistencia, las vacaciones y la tabla de días por antigüedad.

<img src="../../diagrams/rendered/clases/nomina.svg" alt="Clases de Nómina y RR. HH.">

<p class="figura">Figura 15. Clases de Nómina y RR. HH..</p>

<div style="page-break-after: always;"></div>

### 3.8 Clases de Seguridad y núcleo compartido

Muestra usuario, rol, permiso, tokens de sesión y recuperación, autorización, bitácora de auditoría, notificación, parámetro de configuración y secuencia de numeración.

<img src="../../diagrams/rendered/clases/seguridad-nucleo.svg" alt="Clases de Seguridad y núcleo compartido">

<p class="figura">Figura 16. Clases de Seguridad y núcleo compartido.</p>

<div style="page-break-after: always;"></div>

### 3.9 Patrones Factory y Strategy

Muestra las fábricas de documentos de venta y de asientos, y las estrategias de descuento, impuestos, comisión, reglas contables, cálculo de nómina y exportación de reportes.

<img src="../../diagrams/rendered/clases/patrones-negocio.svg" alt="Patrones Factory y Strategy">

<p class="figura">Figura 17. Patrones Factory y Strategy.</p>

<div style="page-break-after: always;"></div>

### 3.10 Patrones Observer y Adapter

Muestra los eventos de dominio con sus escuchas, y los puertos con sus adaptadores para transportista, notificaciones y generación de PDF.

<img src="../../diagrams/rendered/clases/patrones-integracion.svg" alt="Patrones Observer y Adapter">

<p class="figura">Figura 18. Patrones Observer y Adapter.</p>

<div style="page-break-after: always;"></div>

### 3.11 Patrones MVC, DAO/Repository, Fachada y DTO

Ilustra con el módulo de Compras la separación entre controlador, servicio, repositorio y modelo de dominio, y el contrato público del módulo.

<img src="../../diagrams/rendered/clases/patrones-capas.svg" alt="Patrones MVC, DAO/Repository, Fachada y DTO">

<p class="figura">Figura 19. Patrones MVC, DAO/Repository, Fachada y DTO.</p>

<div style="page-break-after: always;"></div>

### 3.12 Modelo entidad-relación

El modelo de datos se documenta aparte: diccionario de datos en [`modelo-er.md`](../database/modelo-er.md), código DBML en [`modelo-er.dbml`](../database/modelo-er.dbml) y diagrama publicado en [dbdiagram.io](https://dbdiagram.io/d/modelo-er-6ac68d5da5ab280419137958).

<div style="page-break-after: always;"></div>

## 4. Vista de procesos

Describe cómo colaboran módulos y capas en tiempo de ejecución (secuencia) y cómo fluye el trabajo entre responsables (actividad).

### 4.1 Secuencia de Compras

Muestra la colaboración entre la capa de servicios, la lógica de negocio y los datos al crear y emitir una orden de compra, y al registrar y consultar sus recepciones.

<img src="../../diagrams/rendered/secuencia/compras.svg" alt="Secuencia de Compras">

<p class="figura">Figura 20. Secuencia de Compras.</p>

<div style="page-break-after: always;"></div>

### 4.2 Secuencia de Ventas (Flujo B)

Muestra el recorrido de un pedido desde el portal: validación de disponibilidad y crédito, confirmación y reserva, remisión y factura, envío y pago.

<img src="../../diagrams/rendered/secuencia/ventas.svg" alt="Secuencia de Ventas (Flujo B)">

<p class="figura">Figura 21. Secuencia de Ventas (Flujo B).</p>

<div style="page-break-after: always;"></div>

### 4.3 Secuencia de Contabilidad y nómina

Muestra la generación de asientos automáticos y manuales, las consultas contables, el cierre y reapertura de periodos, y el paso de la nómina a contabilidad.

<img src="../../diagrams/rendered/secuencia/contabilidad.svg" alt="Secuencia de Contabilidad y nómina">

<p class="figura">Figura 22. Secuencia de Contabilidad y nómina.</p>

<div style="page-break-after: always;"></div>

### 4.4 Secuencia de autenticación y autorización

Muestra el inicio de sesión, la validación del token en cada petición, la renovación con rotación y el cierre de sesión.

<img src="../../diagrams/rendered/secuencia/autenticacion.svg" alt="Secuencia de autenticación y autorización">

<p class="figura">Figura 23. Secuencia de autenticación y autorización.</p>

<div style="page-break-after: always;"></div>

### 4.5 Actividad de Compras

Muestra el flujo de trabajo de la orden de compra y su recepción entre el usuario y el sistema, con sus validaciones.

<img src="../../diagrams/rendered/actividad/compras.svg" alt="Actividad de Compras">

<p class="figura">Figura 24. Actividad de Compras.</p>

<div style="page-break-after: always;"></div>

### 4.6 Actividad de Ventas (Flujo B)

Muestra el flujo del pedido al cobro entre cliente o ejecutivo, sistema, almacenista y finanzas, incluidas las autorizaciones por descuento y crédito.

<img src="../../diagrams/rendered/actividad/ventas.svg" alt="Actividad de Ventas (Flujo B)">

<p class="figura">Figura 25. Actividad de Ventas (Flujo B).</p>

<div style="page-break-after: always;"></div>

### 4.7 Actividad del asiento contable automático

Muestra cómo un evento operativo produce un asiento: elección de regla, validación de balance y periodo, numeración y registro.

<img src="../../diagrams/rendered/actividad/contabilidad-automatica.svg" alt="Actividad del asiento contable automático">

<p class="figura">Figura 26. Actividad del asiento contable automático.</p>

<div style="page-break-after: always;"></div>

### 4.8 Actividad del ciclo del periodo contable

Muestra la consulta y revisión de saldos, la emisión de estados e informes, el cierre del periodo y su eventual reapertura con autorización.

<img src="../../diagrams/rendered/actividad/contabilidad-periodo.svg" alt="Actividad del ciclo del periodo contable">

<p class="figura">Figura 27. Actividad del ciclo del periodo contable.</p>

<div style="page-break-after: always;"></div>

### 4.9 Actividad de Nómina y RR. HH.

Muestra el flujo desde el registro de asistencias hasta los asientos de aprobación y pago de la nómina entre RR. HH., sistema y finanzas.

<img src="../../diagrams/rendered/actividad/contabilidad-nomina.svg" alt="Actividad de Nómina y RR. HH.">

<p class="figura">Figura 28. Actividad de Nómina y RR. HH..</p>

<div style="page-break-after: always;"></div>

## 5. Vista de desarrollo

Describe la organización del software en módulos, componentes y capas.

### 5.1 Componentes del monolito modular

Muestra los módulos de negocio, los componentes reutilizables, el núcleo compartido, los puertos y adaptadores, y sus dependencias.

<img src="../../diagrams/rendered/arquitectura/componentes.svg" alt="Componentes del monolito modular">

<p class="figura">Figura 29. Componentes del monolito modular.</p>

<div style="page-break-after: always;"></div>

### 5.2 Arquitectura de cinco capas

Muestra las cinco capas (presentación, servicios REST, lógica de negocio, acceso a datos y persistencia) con sus elementos y el sentido de las dependencias.

<img src="../../diagrams/rendered/arquitectura/capas.svg" alt="Arquitectura de cinco capas">

<p class="figura">Figura 30. Arquitectura de cinco capas.</p>

<div style="page-break-after: always;"></div>

## 6. Vista física

Describe los nodos en los que se ejecuta el sistema y sus conexiones.

### 6.1 Despliegue

Muestra los nodos de ejecución, sus conexiones y los adaptadores simulados.

<img src="../../diagrams/rendered/arquitectura/despliegue.svg" alt="Despliegue">

<p class="figura">Figura 31. Despliegue.</p>

<div style="page-break-after: always;"></div>
