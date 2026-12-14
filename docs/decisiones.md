# Decisiones

## Datos
- Por ahora los datos son locales. Los cambios de esquema quedan en `database/` para aplicarlos después.

## Cuentas
- El portal solo inicia sesión: no hay registro, perfil ni cambio o recuperación de contraseñas. Las cuentas y los datos del estudiante (sede, carrera, nivel, ciclo) vendrán de la base de datos de la universidad.
- Mientras no exista esa conexión, el login valida contra la tabla `usuario` local.
- Bloqueo de 15 minutos tras 5 intentos fallidos, por correo y en memoria. Se cuenta igual si la cuenta no existe. Con varias instancias habría que guardarlo en la base de datos.
- Una cuenta desactivada no puede iniciar sesión ni seguir usando un token ya emitido.

## Pendiente de definir
- Cómo se conectará el portal con la universidad (base de datos directa, API o inicio de sesión único).
