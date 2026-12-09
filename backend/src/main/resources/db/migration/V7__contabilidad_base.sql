-- Completa el catálogo base de cuentas contables (RF-028 / sección 4.5.1 del SRS)
-- y habilita los periodos contables abiertos de diciembre 2026 y ejercicio 2027.

INSERT INTO cuentas_contables
    (codigo, nombre, tipo, naturaleza, nivel, acepta_movimientos, activa)
VALUES
    ('2103', 'Retenciones e impuestos por pagar', 'PASIVO', 'ACREEDORA', 1, true, true),
    ('2104', 'Sueldos y salarios por pagar', 'PASIVO', 'ACREEDORA', 1, true, true),
    ('3102', 'Resultados de ejercicios anteriores', 'CAPITAL', 'ACREEDORA', 1, true, true),
    ('3103', 'Resultado del ejercicio', 'CAPITAL', 'ACREEDORA', 1, true, true),
    ('5102', 'Mermas y ajustes de inventario', 'COSTOS', 'DEUDORA', 1, true, true),
    ('6101', 'Sueldos y prestaciones', 'GASTOS', 'DEUDORA', 1, true, true)
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO periodos_contables (anio, mes, estado)
VALUES
    (2026, 12, 'ABIERTO'),
    (2027, 1, 'ABIERTO'),
    (2027, 2, 'ABIERTO'),
    (2027, 3, 'ABIERTO'),
    (2027, 4, 'ABIERTO'),
    (2027, 5, 'ABIERTO'),
    (2027, 6, 'ABIERTO'),
    (2027, 7, 'ABIERTO'),
    (2027, 8, 'ABIERTO'),
    (2027, 9, 'ABIERTO'),
    (2027, 10, 'ABIERTO'),
    (2027, 11, 'ABIERTO'),
    (2027, 12, 'ABIERTO')
ON CONFLICT (anio, mes) DO NOTHING;
