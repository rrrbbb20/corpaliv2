-- Datos iniciales de ms-contenidos.
-- Idempotente: cada fila se inserta solo si su id todavía no existe,
-- así el script puede ejecutarse en cada arranque sin duplicar.

INSERT INTO categoria (id, nombre, descripcion, tipo)
SELECT 1, 'Educación', 'Programas de formación y refuerzo escolar', 'PROGRAMA' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categoria WHERE id = 1);

INSERT INTO categoria (id, nombre, descripcion, tipo)
SELECT 2, 'Salud', 'Acompañamiento y prevención en salud comunitaria', 'PROGRAMA' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categoria WHERE id = 2);

INSERT INTO categoria (id, nombre, descripcion, tipo)
SELECT 3, 'Desarrollo Comunitario', 'Liderazgo, empleabilidad y tejido social', 'PROGRAMA' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categoria WHERE id = 3);

INSERT INTO categoria (id, nombre, descripcion, tipo)
SELECT 4, 'Acompañamiento', 'Servicios de apoyo directo a personas y familias', 'PRODUCTO' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categoria WHERE id = 4);

INSERT INTO categoria (id, nombre, descripcion, tipo)
SELECT 5, 'Capacitación', 'Talleres y formación para organizaciones', 'PRODUCTO' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM categoria WHERE id = 5);

INSERT INTO programa (id, nombre, resumen, descripcion, imagen_url, categoria_id,
                      estado_publicacion, fecha_creacion, fecha_actualizacion)
SELECT 1, 'Refuerzo Escolar Alba',
       'Apoyo pedagógico para niños y niñas de enseñanza básica.',
       'Programa de reforzamiento en lenguaje y matemática, con tutores voluntarios y seguimiento mensual del avance de cada estudiante.',
       'https://images.corpaliv.cl/refuerzo-escolar.jpg', 1,
       'PUBLICADO', NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM programa WHERE id = 1);

INSERT INTO programa (id, nombre, resumen, descripcion, imagen_url, categoria_id,
                      estado_publicacion, fecha_creacion, fecha_actualizacion)
SELECT 2, 'Salud en tu Barrio',
       'Operativos de prevención y educación en salud.',
       'Jornadas de toma de presión, glicemia y consejería nutricional en sedes vecinales.',
       'https://images.corpaliv.cl/salud-barrio.jpg', 2,
       'PUBLICADO', NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM programa WHERE id = 2);

INSERT INTO programa (id, nombre, resumen, descripcion, imagen_url, categoria_id,
                      estado_publicacion, fecha_creacion, fecha_actualizacion)
SELECT 3, 'Liderazgo Comunitario',
       'Formación de dirigentes y gestores territoriales.',
       'Escuela de liderazgo con módulos de gestión de proyectos, comunicación y trabajo en red.',
       'https://images.corpaliv.cl/liderazgo.jpg', 3,
       'PUBLICADO', NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM programa WHERE id = 3);

INSERT INTO programa (id, nombre, resumen, descripcion, imagen_url, categoria_id,
                      estado_publicacion, fecha_creacion, fecha_actualizacion)
SELECT 4, 'Empleabilidad Joven',
       'Preparación laboral para jóvenes de 18 a 24 años.',
       'Talleres de currículum, entrevista y habilidades blandas. Aún en diseño.',
       'https://images.corpaliv.cl/empleabilidad.jpg', 3,
       'BORRADOR', NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM programa WHERE id = 4);

INSERT INTO historia_impacto (id, titulo, resumen, contenido, imagen_url,
                              autorizada, anonimizada, estado_publicacion, fecha_publicacion)
SELECT 1, 'Volver a estudiar después de los 40',
       'María retomó sus estudios y hoy es técnico en enfermería.',
       'María dejó el colegio a los 16 años para trabajar. A los 43 ingresó al programa de nivelación de estudios de CORPALIV y completó su enseñanza media. Hoy trabaja como técnico en enfermería en el CESFAM de su comuna.',
       'https://images.corpaliv.cl/historia-maria.jpg',
       TRUE, FALSE, 'PUBLICADO', NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM historia_impacto WHERE id = 1);

INSERT INTO historia_impacto (id, titulo, resumen, contenido, imagen_url,
                              autorizada, anonimizada, estado_publicacion, fecha_publicacion)
SELECT 2, 'Una red de vecinos que no se rindió',
       'La junta de vecinos El Roble recuperó su sede.',
       'Después de años de abandono, la comunidad se organizó con apoyo de CORPALIV para recuperar la sede social. Hoy funciona como centro de talleres y espacio de encuentro para más de 80 familias.',
       'https://images.corpaliv.cl/historia-sede.jpg',
       TRUE, FALSE, 'PUBLICADO', NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM historia_impacto WHERE id = 2);

INSERT INTO historia_impacto (id, titulo, resumen, contenido, imagen_url,
                              autorizada, anonimizada, estado_publicacion, fecha_publicacion)
SELECT 3, 'Historia en revisión',
       'Caso recibido, pendiente de autorización.',
       'Relato recibido por el equipo territorial. No puede publicarse hasta contar con la autorización firmada del participante.',
       NULL, FALSE, TRUE, 'BORRADOR', NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM historia_impacto WHERE id = 3);

INSERT INTO indicador_impacto (id, nombre, descripcion, valor, unidad, periodo,
                               fuente, fecha_actualizacion, publicado)
SELECT 1, 'Personas atendidas', 'Total de personas beneficiadas en el año.',
       2480, 'personas', '2026', 'Registro interno CORPALIV', NOW(), TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM indicador_impacto WHERE id = 1);

INSERT INTO indicador_impacto (id, nombre, descripcion, valor, unidad, periodo,
                               fuente, fecha_actualizacion, publicado)
SELECT 2, 'Tasa de aprobación escolar', 'Estudiantes que aprobaron el año escolar.',
       92.50, '%', '2025', 'Reporte de tutores', NOW(), TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM indicador_impacto WHERE id = 2);

INSERT INTO indicador_impacto (id, nombre, descripcion, valor, unidad, periodo,
                               fuente, fecha_actualizacion, publicado)
SELECT 3, 'Talleres realizados', 'Talleres ejecutados en el periodo.',
       134, 'talleres', '2026', 'Registro interno CORPALIV', NOW(), TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM indicador_impacto WHERE id = 3);

INSERT INTO indicador_impacto (id, nombre, descripcion, valor, unidad, periodo,
                               fuente, fecha_actualizacion, publicado)
SELECT 4, 'Horas de voluntariado', 'Horas aportadas por voluntarios.',
       3120, 'horas', '2025', 'Planilla de voluntariado', NOW(), FALSE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM indicador_impacto WHERE id = 4);

INSERT INTO producto_servicio (id, nombre, descripcion, imagen_url, modalidad_consulta,
                               disponible, publicado, categoria_id)
SELECT 1, 'Consejería Familiar',
       'Acompañamiento psicosocial breve para familias derivadas.',
       'https://images.corpaliv.cl/consejeria.jpg', 'Presencial y remota',
       TRUE, TRUE, 4 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM producto_servicio WHERE id = 1);

INSERT INTO producto_servicio (id, nombre, descripcion, imagen_url, modalidad_consulta,
                               disponible, publicado, categoria_id)
SELECT 2, 'Taller de Habilidades para el Trabajo',
       'Taller de 8 sesiones para mejorar la empleabilidad.',
       'https://images.corpaliv.cl/taller-empleo.jpg', 'Presencial',
       TRUE, TRUE, 5 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM producto_servicio WHERE id = 2);

INSERT INTO producto_servicio (id, nombre, descripcion, imagen_url, modalidad_consulta,
                               disponible, publicado, categoria_id)
SELECT 3, 'Asesoría a Organizaciones',
       'Diagnóstico y plan de fortalecimiento para organizaciones sociales.',
       'https://images.corpaliv.cl/asesoria.jpg', 'Presencial',
       FALSE, TRUE, 5 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM producto_servicio WHERE id = 3);

INSERT INTO producto_servicio (id, nombre, descripcion, imagen_url, modalidad_consulta,
                               disponible, publicado, categoria_id)
SELECT 4, 'Programa Piloto de Salud Digital',
       'Atención remota en fase de diseño.',
       NULL, 'Remota', FALSE, FALSE, 4 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM producto_servicio WHERE id = 4);
