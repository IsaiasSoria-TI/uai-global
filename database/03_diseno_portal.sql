-- Cambios para el diseño del portal. Ejecutar después de 01_tablas.sql.
-- Solo agrega; no borra datos. Se puede ejecutar más de una vez.

begin;

-- Cuentas
alter table usuario add column if not exists nivel varchar(10) check (nivel in ('PREGRADO', 'POSGRADO'));
alter table usuario add column if not exists ciclo integer check (ciclo between 1 and 14);

-- Destino
alter table universidad add column if not exists imagen_url varchar(500);
alter table universidad add column if not exists clima varchar(120);
alter table universidad add column if not exists costo_pasaje numeric(10, 2) not null default 0 check (costo_pasaje >= 0);
alter table universidad add column if not exists costo_visa numeric(10, 2) not null default 0 check (costo_visa >= 0);
alter table universidad add column if not exists costo_seguro numeric(10, 2) not null default 0 check (costo_seguro >= 0);

-- Convenio
alter table convenio add column if not exists categoria_beneficio varchar(60) not null default 'Sin beneficio especificado';
alter table convenio add column if not exists descripcion_beneficio varchar(500);
alter table convenio add column if not exists condiciones_viaje varchar(2000);

-- Convocatoria
alter table convocatoria add column if not exists requisitos_academicos varchar(2000);
alter table convocatoria add column if not exists duracion_meses integer not null default 5 check (duracion_meses between 1 and 24);
alter table convocatoria add column if not exists nivel varchar(10) not null default 'PREGRADO' check (nivel in ('PREGRADO', 'POSGRADO'));
alter table convocatoria add column if not exists modalidad varchar(12) not null default 'PRESENCIAL' check (modalidad in ('PRESENCIAL', 'COIL'));
alter table convocatoria add column if not exists doble_titulacion boolean not null default false;
alter table convocatoria add column if not exists ciclo_minimo integer check (ciclo_minimo between 1 and 14);
alter table convocatoria add column if not exists idioma_requerido varchar(120);
alter table convocatoria add column if not exists ruta_convalidacion varchar(2000);
alter table convocatoria add column if not exists publicado_en timestamptz;
update convocatoria set publicado_en = creado_en where publicado_en is null and estado <> 'BORRADOR';

-- Postulación: fecha del último cambio, para las alertas
alter table postulacion add column if not exists actualizado_en timestamptz not null default now();

commit;
