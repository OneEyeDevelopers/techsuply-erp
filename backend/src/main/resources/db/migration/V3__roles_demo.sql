-- ==============================================================================
-- V3 — Asignación de rol COMPRAS a vero_logistica para la demo de Fase 3
-- (El SRS asigna a Verónica los módulos de Compras e Inventario.)
-- ==============================================================================

INSERT INTO usuarios_roles (usuario_id, rol_id)
SELECT u.id, r.id
FROM usuarios u CROSS JOIN roles r
WHERE u.username = 'vero_logistica' AND r.codigo = 'COMPRAS'
ON CONFLICT (usuario_id, rol_id) DO NOTHING;
