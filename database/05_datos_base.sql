-- Datos mínimos para que el portal funcione: roles y sedes. Sin datos ficticios.
-- Producción: 01_tablas.sql, 03_diseno_portal.sql y este script.
-- Desarrollo: no hace falta (02_datos_prueba.sql ya los incluye); si se usa, va después de 02.
-- Solo agrega lo que falte; se puede ejecutar más de una vez.
-- No crea cuentas ni carreras: las carreras se registran en el portal (Administración > Carreras).

begin;

insert into rol (nombre) values ('ESTUDIANTE'), ('ADMIN')
on conflict (nombre) do nothing;

insert into sede (nombre) values ('Chincha'), ('Ica'), ('Huacho')
on conflict (nombre) do nothing;

commit;
