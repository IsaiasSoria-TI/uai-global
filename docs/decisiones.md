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

## Catálogo y costos (Fases 2 y 3)
- Montos en soles (PEN); solo se suman costos mensuales en PEN.
- Las convocatorias COIL son en línea: su presupuesto de viaje es cero.
- El estado (Abierta, Próxima, Cerrada) se calcula al consultar. Un convenio inactivo se muestra como Cerrada.
- El listado incluye las cerradas. Los filtros se aplican en el navegador y se reflejan en la URL.
- El menú va en una barra lateral. En el catálogo, los filtros van arriba en horizontal y el filtro rápido de alcance a la izquierda (en celular: menú y filtro rápido arriba, filtros en un panel desplegable).
- No hay campana de notificaciones: las alertas se muestran como avisos en el inicio del estudiante.
- Colores sólidos, sin degradados (reemplaza lo indicado en el prompt original).
- Alertas: novedades de los últimos 14 días y cierres en 7 días, de la carrera y nivel del estudiante, y cambios de sus postulaciones. Sin correos.
