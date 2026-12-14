-- Cambios para el diseño del portal. Ejecutar después de 01_tablas.sql.
-- Solo agrega; no borra datos. Se puede ejecutar más de una vez.

begin;

-- Cuentas
alter table usuario add column if not exists nivel varchar(10) check (nivel in ('PREGRADO', 'POSGRADO'));
alter table usuario add column if not exists ciclo integer check (ciclo between 1 and 14);
alter table usuario add column if not exists clave_temporal boolean not null default false;

commit;
