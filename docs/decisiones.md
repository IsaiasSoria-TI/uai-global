# Decisiones

## Datos
- Por ahora los datos son locales. Los cambios de esquema quedan en `database/` para aplicarlos después en Supabase.

## Cuentas (Fase 1B)
- Registro solo con correos `@autonomadeica.edu.pe`; se cambia con la variable `REGISTRO_DOMINIO`.
- No hay verificación por correo (no se envían correos): queda pendiente para producción.
- Si el correo ya existe, el registro responde con un mensaje genérico. Sin verificación por correo no se puede ocultar del todo que la cuenta existe.
- Bloqueo de 15 minutos tras 5 intentos fallidos, por correo y en memoria. Se cuenta igual si la cuenta no existe. Con varias instancias habría que guardarlo en la base de datos.
- Una cuenta desactivada no puede iniciar sesión ni seguir usando un token ya emitido.
- El estudiante puede actualizar su nivel y ciclo en «Mi perfil», porque cambian cada semestre.
- La contraseña temporal la asigna un ADMIN, se muestra una sola vez y la aplicación pide cambiarla.
- Asignar una clave temporal no cierra las sesiones ya abiertas; caducan solas (2 horas).
- Las listas se paginan en el navegador: los volúmenes esperados son pequeños.
