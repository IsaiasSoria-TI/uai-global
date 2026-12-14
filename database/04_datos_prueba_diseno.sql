-- Datos de prueba SOLO PARA DESARROLLO. Ejecutar después de 02 y 03. Se puede repetir.
-- Las universidades son ficticias y los montos (en soles) son referenciales.

begin;

update usuario set nivel = 'PREGRADO', ciclo = 7 where email = 'estudiante@uai.test' and nivel is null;

insert into universidad (nombre, pais, ciudad) values
    ('Universidad Demo de los Andes', 'Colombia', 'Bogotá'),
    ('Universidad Demo del Pacífico Sur', 'Chile', 'Valparaíso'),
    ('Universidad Demo del Centro', 'México', 'Guadalajara'),
    ('Universidad Demo del Lempa', 'El Salvador', 'San Salvador'),
    ('Universidad Demo de la Mitad', 'Ecuador', 'Quito'),
    ('Universidad Demo del Guaraní', 'Paraguay', 'Asunción'),
    ('Universidad Demo Paulista', 'Brasil', 'Campinas'),
    ('Universidad Demo Castellana', 'España', 'Salamanca'),
    ('Universidad Demo del Sur Andino', 'Perú', 'Cusco'),
    ('Universidad Demo del Norte', 'Perú', 'Trujillo')
on conflict (nombre, pais) do nothing;

update universidad u set clima = v.clima, costo_pasaje = v.pasaje, costo_visa = v.visa, costo_seguro = v.seguro
from (values
    ('Colombia',    'Templado, 14 °C promedio',      1900.00,   0.00, 350.00),
    ('Chile',       'Mediterráneo, 16 °C promedio',  1400.00,   0.00, 380.00),
    ('México',      'Cálido templado, 21 °C',        2600.00,   0.00, 420.00),
    ('El Salvador', 'Tropical, 24 °C promedio',      2400.00,   0.00, 360.00),
    ('Ecuador',     'Templado de altura, 15 °C',     1100.00,   0.00, 300.00),
    ('Paraguay',    'Subtropical, 23 °C promedio',   2100.00,   0.00, 330.00),
    ('Brasil',      'Tropical de altura, 21 °C',     2300.00,   0.00, 390.00),
    ('España',      'Continental, 12 °C promedio',   4800.00, 420.00, 700.00),
    ('Perú',        'Variable según la ciudad',       250.00,   0.00, 120.00)
) as v (pais, clima, pasaje, visa, seguro)
where u.pais = v.pais and u.nombre like 'Universidad Demo%' and u.costo_pasaje = 0;

insert into costo_destino (universidad_id, concepto, monto_mensual)
select u.id, v.concepto, case when u.pais = 'Perú' then round(v.monto * 0.6, 2)
                              when u.pais = 'España' then round(v.monto * 2, 2) else v.monto end
from universidad u
cross join (values ('Alojamiento', 1200.00), ('Alimentación', 800.00), ('Transporte', 200.00)) as v (concepto, monto)
where u.nombre like 'Universidad Demo%'
on conflict (universidad_id, concepto) do nothing;

insert into convenio (universidad_id, codigo, fecha_inicio, fecha_fin)
select u.id, v.codigo, current_date - 365, current_date + 1095
from (values
    ('El Salvador', 'CONV-DEMO-004'), ('Ecuador', 'CONV-DEMO-005'), ('Paraguay', 'CONV-DEMO-006'),
    ('Brasil', 'CONV-DEMO-007'), ('España', 'CONV-DEMO-008')
) as v (pais, codigo)
join universidad u on u.pais = v.pais and u.nombre like 'Universidad Demo%'
union all
select u.id, v.codigo, current_date - 365, current_date + 1095
from (values ('Cusco', 'CONV-DEMO-009'), ('Trujillo', 'CONV-DEMO-010')) as v (ciudad, codigo)
join universidad u on u.ciudad = v.ciudad and u.nombre like 'Universidad Demo%'
on conflict (codigo) do nothing;

update convenio set
    categoria_beneficio = case when codigo in ('CONV-DEMO-001', 'CONV-DEMO-004', 'CONV-DEMO-009') then 'Exoneración de pensión'
                               when codigo in ('CONV-DEMO-002', 'CONV-DEMO-007') then 'Beca parcial'
                               when codigo in ('CONV-DEMO-003', 'CONV-DEMO-008') then 'Beca de alojamiento'
                               else 'Descuento en pensión' end,
    descripcion_beneficio = 'Beneficio referencial de prueba. Confirme las condiciones con la oficina de convenios.',
    condiciones_viaje = 'Documento de identidad o pasaporte vigente, seguro médico durante toda la estancia y carta de aceptación. Condiciones referenciales.'
where codigo like 'CONV-DEMO-%' and categoria_beneficio = 'Sin beneficio especificado';

insert into convocatoria (convenio_id, titulo, descripcion, periodo, vacantes,
                          fecha_inicio_postulacion, fecha_cierre_postulacion, estado, nivel, modalidad,
                          doble_titulacion, duracion_meses, publicado_en)
select c.id, v.titulo, v.descripcion, v.periodo, v.vacantes,
       current_date + v.desde, current_date + v.hasta, v.estado, v.nivel, v.modalidad, v.doble, v.meses, now()
from (values
    ('CONV-DEMO-004', 'Semestre académico en San Salvador', 'Cursos de pregrado con créditos convalidables.', '2027-I', 4, -3, 5, 'PUBLICADA', 'PREGRADO', 'PRESENCIAL', false, 5),
    ('CONV-DEMO-005', 'Aula compartida COIL con Quito', 'Proyecto colaborativo en línea, sin viaje.', '2027-I', 25, -2, 60, 'PUBLICADA', 'PREGRADO', 'COIL', false, 3),
    ('CONV-DEMO-006', 'Movilidad a Asunción', 'Convocatoria cerrada de ejemplo.', '2026-II', 2, -90, -20, 'CERRADA', 'PREGRADO', 'PRESENCIAL', false, 5),
    ('CONV-DEMO-007', 'Maestría con doble titulación en Campinas', 'Programa de posgrado con opción a doble grado.', '2027-II', 3, -5, 75, 'PUBLICADA', 'POSGRADO', 'PRESENCIAL', true, 12),
    ('CONV-DEMO-008', 'Doble titulación en Salamanca', 'Próximamente: doble grado en España.', '2027-II', 2, 40, 100, 'PUBLICADA', 'PREGRADO', 'PRESENCIAL', true, 10),
    ('CONV-DEMO-009', 'Intercambio nacional en Cusco', 'Un semestre en una universidad peruana.', '2027-I', 8, -8, 25, 'PUBLICADA', 'PREGRADO', 'PRESENCIAL', false, 4),
    ('CONV-DEMO-010', 'Estancia de investigación en Trujillo', 'Estancia corta para posgrado.', '2027-I', 6, -1, 50, 'PUBLICADA', 'POSGRADO', 'PRESENCIAL', false, 2)
) as v (codigo, titulo, descripcion, periodo, vacantes, desde, hasta, estado, nivel, modalidad, doble, meses)
join convenio c on c.codigo = v.codigo
where not exists (select 1 from convocatoria x where x.titulo = v.titulo);

update convocatoria set
    requisitos_academicos = 'Matrícula vigente, promedio ponderado mínimo de 14 y carta de motivación. Requisitos referenciales.',
    ciclo_minimo = case when nivel = 'PREGRADO' then 6 end,
    idioma_requerido = case when titulo like '%Campinas%' then 'Portugués intermedio' when titulo like '%Salamanca%' then 'Inglés B1' end,
    ruta_convalidacion = E'Elija los cursos equivalentes con su escuela.\nFirme el plan de convalidación antes de viajar.\nAl volver, presente el certificado de notas.\nLa escuela reconoce los créditos aprobados.'
where requisitos_academicos is null;

insert into convocatoria_carrera (convocatoria_id, carrera_id)
select c.id, ca.id
from convocatoria c
join carrera ca on
       (c.titulo like '%San Salvador%' and ca.nombre in ('Derecho', 'Ingeniería de Sistemas'))
    or (c.titulo like '%COIL%' and ca.nombre in ('Ingeniería de Sistemas', 'Administración de Empresas', 'Psicología'))
    or (c.titulo like '%Asunción%' and ca.nombre = 'Administración de Empresas')
    or (c.titulo like '%Campinas%' and ca.nombre in ('Ingeniería de Sistemas', 'Enfermería'))
    or (c.titulo like '%Salamanca%' and ca.nombre in ('Derecho', 'Administración de Empresas'))
    or (c.titulo like '%Cusco%' and ca.nombre in ('Ingeniería de Sistemas', 'Enfermería', 'Psicología'))
    or (c.titulo like '%Trujillo%' and ca.nombre in ('Psicología', 'Derecho'))
on conflict do nothing;

commit;
