-- Parámetros de inventario configurables por la empresa.
INSERT INTO parametros_configuracion (ambito, clave, valor, descripcion) VALUES
    ('INVENTARIO', 'MONTO_AUTORIZACION_AJUSTE', '5000',
     'Ajustes cuyo valor supera este importe requieren autorización'),
    ('INVENTARIO', 'DIAS_OBSOLESCENCIA', '180',
     'Días sin salida por venta para clasificar un producto como obsoleto'),
    ('INVENTARIO', 'FRECUENCIA_CONTEO_A_DIAS', '30', 'Frecuencia sugerida para clase A'),
    ('INVENTARIO', 'FRECUENCIA_CONTEO_B_DIAS', '90', 'Frecuencia sugerida para clase B'),
    ('INVENTARIO', 'FRECUENCIA_CONTEO_C_DIAS', '180', 'Frecuencia sugerida para clase C')
ON CONFLICT (ambito, clave) DO NOTHING;
