-- ==============================================================================
-- V4 — Usuarios de demostración por rol (SRS 2.3)
-- Dirección General y Recursos Humanos; el resto de perfiles ya está en V2.
-- Contraseña de todos los usuarios de demo: password123
-- ==============================================================================

INSERT INTO empleados (numero_empleado, nombre, apellidos, fecha_ingreso, activo) VALUES
('EMP-007', 'Gloria', 'Dirección', CURRENT_DATE, true),
('EMP-008', 'Roberto', 'Personal', CURRENT_DATE, true)
ON CONFLICT (numero_empleado) DO NOTHING;

INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos)
SELECT 'direccion_gerencia', 'direccion@techsupply.com',
       '$2a$10$lvlUpbg.TbInqdnWWxUoceFWPbi9ttFqIfYXy8K447EbTybqcyPiO',
       'INTERNO', id, true, 0
FROM empleados WHERE numero_empleado = 'EMP-007'
ON CONFLICT (username) DO NOTHING;

INSERT INTO usuarios (username, correo, password_hash, tipo, empleado_id, activo, intentos_fallidos)
SELECT 'rrhh_personal', 'rrhh@techsupply.com',
       '$2a$10$lvlUpbg.TbInqdnWWxUoceFWPbi9ttFqIfYXy8K447EbTybqcyPiO',
       'INTERNO', id, true, 0
FROM empleados WHERE numero_empleado = 'EMP-008'
ON CONFLICT (username) DO NOTHING;

INSERT INTO usuarios_roles (usuario_id, rol_id)
SELECT u.id, r.id FROM usuarios u CROSS JOIN roles r
WHERE (u.username = 'direccion_gerencia' AND r.codigo = 'DIRECCION')
   OR (u.username = 'rrhh_personal' AND r.codigo = 'RRHH')
ON CONFLICT (usuario_id, rol_id) DO NOTHING;
