-- Imágenes de las universidades de los convenios, subidas desde el portal.
-- Ejecutar después de 03_diseno_portal.sql. Solo agrega; no borra datos. Se puede ejecutar más de una vez.

begin;

create table if not exists imagen_universidad (
    universidad_id bigint primary key references universidad (id) on delete cascade,
    contenido      bytea not null check (octet_length(contenido) <= 2097152)
);

-- Igual que el resto de tablas: solo entra la API de Spring Boot.
alter table imagen_universidad enable row level security;

commit;
