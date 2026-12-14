-- Datos de prueba SOLO PARA DESARROLLO. Ejecutar después de 01_tablas.sql.
-- Ambos usuarios usan la contraseña Prueba2026! (aquí solo se guarda su hash BCrypt).
-- Las fechas son relativas al día de ejecución.

begin;

insert into rol (nombre) values ('ESTUDIANTE'), ('ADMIN');

insert into sede (nombre) values ('Chincha'), ('Ica'), ('Huacho');

insert into carrera (nombre) values
    ('Ingeniería de Sistemas'),
    ('Administración de Empresas'),
    ('Derecho'),
    ('Enfermería'),
    ('Psicología');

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
     null, null);

-- Universidades ficticias
insert into universidad (nombre, pais, ciudad) values
    ('Universidad Demo de los Andes', 'Colombia', 'Bogotá'),
    ('Universidad Demo del Pacífico Sur', 'Chile', 'Valparaíso'),
    ('Universidad Demo del Centro', 'México', 'Guadalajara');

insert into convenio (universidad_id, codigo, fecha_inicio, fecha_fin)
select id,
       'CONV-DEMO-' || lpad((row_number() over (order by id))::text, 3, '0'),
       current_date - 365,
       current_date + 1095
from universidad;

insert into convocatoria (convenio_id, titulo, descripcion, periodo, vacantes,
                          fecha_inicio_postulacion, fecha_cierre_postulacion, estado)
values
    ((select id from convenio where codigo = 'CONV-DEMO-001'),
     'Intercambio semestral en Bogotá', 'Un semestre de cursos de pregrado.', '2027-I', 5,
     current_date - 10, current_date + 45, 'PUBLICADA'),
    ((select id from convenio where codigo = 'CONV-DEMO-002'),
     'Estancia académica en Valparaíso', 'Estancia corta con cursos y prácticas.', '2027-I', 3,
     current_date - 5, current_date + 30, 'PUBLICADA'),
    ((select id from convenio where codigo = 'CONV-DEMO-003'),
     'Programa de movilidad en Guadalajara', 'Aún no publicada: no debe aparecer en el listado.', '2027-II', 4,
     current_date + 30, current_date + 90, 'BORRADOR');

insert into convocatoria_carrera (convocatoria_id, carrera_id)
select c.id, ca.id
from convocatoria c
join carrera ca on
       (c.titulo like '%Bogotá%' and ca.nombre in ('Ingeniería de Sistemas', 'Administración de Empresas'))
    or (c.titulo like '%Valparaíso%' and ca.nombre in ('Enfermería', 'Psicología'))
    or (c.titulo like '%Guadalajara%' and ca.nombre = 'Derecho');

insert into costo_destino (universidad_id, concepto, monto_mensual)
select u.id, v.concepto, v.monto
from universidad u
cross join (values ('Alojamiento', 1200.00), ('Alimentación', 800.00), ('Transporte', 200.00)) as v (concepto, monto);

commit;
