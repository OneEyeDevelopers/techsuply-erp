-- El seed de V2 creó ajustes AJT-000001..AJT-000012 sin avanzar el
-- consecutivo. Sincroniza las secuencias con los folios existentes para
-- evitar colisiones al generar el siguiente documento.
UPDATE secuencias s
SET ultimo_numero = GREATEST(
        s.ultimo_numero,
        COALESCE((
            SELECT MAX(CAST(SUBSTRING(a.numero FROM '[0-9]+$') AS BIGINT))
            FROM ajustes_inventario a
            WHERE a.numero LIKE s.prefijo || '-%'
        ), 0)
    )
WHERE s.tipo_documento = 'AJUSTE';

UPDATE secuencias s
SET ultimo_numero = GREATEST(
        s.ultimo_numero,
        COALESCE((
            SELECT MAX(CAST(SUBSTRING(c.numero FROM '[0-9]+$') AS BIGINT))
            FROM conteos c
            WHERE c.numero LIKE s.prefijo || '-%'
        ), 0)
    )
WHERE s.tipo_documento = 'CONTEO';
