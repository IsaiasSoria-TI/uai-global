-- Datos de prueba SOLO PARA DESARROLLO. Ejecutar después de 01_tablas.sql.
-- Ambos usuarios usan la contraseña Prueba2026! (aquí solo se guarda su hash BCrypt).
-- Las fechas son relativas al día de ejecución.
-- Solo agrega lo que falte: se puede repetir y también ejecutar después de 03, 04 o 05.

begin;

insert into rol (nombre) values ('ESTUDIANTE'), ('ADMIN')
on conflict (nombre) do nothing;

insert into sede (nombre) values ('Chincha'), ('Ica'), ('Huacho')
on conflict (nombre) do nothing;

insert into carrera (nombre) values
    ('Ingeniería de Sistemas'),
    ('Administración de Empresas'),
    ('Derecho'),
    ('Enfermería'),
    ('Psicología')
on conflict (nombre) do nothing;

insert into usuario (nombres, apellidos, email, password_hash, rol_id, sede_id, carrera_id)
values
    ('Estudiante', 'De Prueba', 'estudiante@uai.test',
     '$2a$10$iWDjX83SFr0WBOrNKXFTRuUAV0XgwAbTProiMXytNlSzbROYcJpse',
     (select id from rol where nombre = 'ESTUDIANTE'),
     (select id from sede where nombre = 'Chincha'),
     (select id from carrera where nombre = 'Ingeniería de Sistemas')),
    ('Administrador', 'De Prueba', 'admin@uai.test',
     '$2a$10$KJNBtatVnCWrf5.dVM0ULOLgy1LvVQMNpKYPab5.BuORp.J65gUre',
     (select id from rol where nombre = 'ADMIN'),
     null, null)
on conflict (email) do nothing;

-- Universidades ficticias
insert into universidad (nombre, pais, ciudad) values
    ('Universidad Demo de los Andes', 'Colombia', 'Bogotá'),
    ('Universidad Demo del Pacífico Sur', 'Chile', 'Valparaíso'),
    ('Universidad Demo del Centro', 'México', 'Guadalajara')
on conflict (nombre, pais) do nothing;

insert into convenio (universidad_id, codigo, fecha_inicio, fecha_fin)
select u.id, v.codigo, current_date - 365, current_date + 1095
from (values
    ('Universidad Demo de los Andes', 'CONV-DEMO-001'),
    ('Universidad Demo del Pacífico Sur', 'CONV-DEMO-002'),
    ('Universidad Demo del Centro', 'CONV-DEMO-003')
) as v (nombre, codigo)
join universidad u on u.nombre = v.nombre
on conflict (codigo) do nothing;

insert into convocatoria (convenio_id, titulo, descripcion, periodo, vacantes,
                          fecha_inicio_postulacion, fecha_cierre_postulacion, estado)
select c.id, v.titulo, v.descripcion, v.periodo, v.vacantes,
       current_date + v.desde, current_date + v.hasta, v.estado
from (values
    ('CONV-DEMO-001',
     'Intercambio semestral en Bogotá', 'Un semestre de cursos de pregrado.', '2027-I', 5,
     -10, 45, 'PUBLICADA'),
    ('CONV-DEMO-002',
     'Estancia académica en Valparaíso', 'Estancia corta con cursos y prácticas.', '2027-I', 3,
     -5, 30, 'PUBLICADA'),
    ('CONV-DEMO-003',
     'Programa de movilidad en Guadalajara', 'Aún no publicada: no debe aparecer en el listado.', '2027-II', 4,
     30, 90, 'BORRADOR')
) as v (codigo, titulo, descripcion, periodo, vacantes, desde, hasta, estado)
join convenio c on c.codigo = v.codigo
where not exists (select 1 from convocatoria x where x.titulo = v.titulo);

insert into convocatoria_carrera (convocatoria_id, carrera_id)
select c.id, ca.id
from convocatoria c
join carrera ca on
       (c.titulo like '%Bogotá%' and ca.nombre in ('Ingeniería de Sistemas', 'Administración de Empresas'))
    or (c.titulo like '%Valparaíso%' and ca.nombre in ('Enfermería', 'Psicología'))
    or (c.titulo like '%Guadalajara%' and ca.nombre = 'Derecho')
on conflict do nothing;

insert into costo_destino (universidad_id, concepto, monto_mensual)
select u.id, v.concepto, v.monto
from universidad u
cross join (values ('Alojamiento', 1200.00), ('Alimentación', 800.00), ('Transporte', 200.00)) as v (concepto, monto)
where u.nombre in ('Universidad Demo de los Andes', 'Universidad Demo del Pacífico Sur', 'Universidad Demo del Centro')
on conflict (universidad_id, concepto) do nothing;

commit;
