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
- El menú va en una barra lateral. En el catálogo, los filtros van arriba en horizontal y el filtro rápido de alcance a la izquierda (en celular y tableta, el menú se abre con el botón ☰ y los filtros van en un panel desplegable).
- No hay campana de notificaciones: las alertas se muestran como avisos en el inicio del estudiante.
- Colores sólidos, sin degradados (reemplaza lo indicado en el prompt original).
- Alertas: novedades de los últimos 14 días y cierres en 7 días, de la carrera y nivel del estudiante, y cambios de sus postulaciones. Sin correos.

## Postulación y expediente (Fase 6)
- Estados: Borrador → Enviada → En revisión → Aceptada o Rechazada. El borrador solo lo ve el estudiante.
- Se postula solo a una convocatoria abierta, de su carrera y nivel, con el ciclo mínimo, y una vez.
- Los documentos se agregan o quitan en Borrador o Enviada; hasta 10 por postulación, PDF de 4 MB (límite de Vercel) como máximo (se valida el contenido).
- Rechazar exige observación. No se aceptan más postulantes que vacantes.
- Archivos: bucket privado de Supabase Storage si hay `SUPABASE_URL` y `SUPABASE_SERVICE_KEY`; si no, carpeta `almacen-local/` (solo desarrollo, fuera de Git). La subida y la descarga ya se probaron con el proyecto de Supabase.
- Los formatos (PDF o enlace) se administran por ahora en la pantalla de Postulaciones.
- Los avisos del inicio muestran primero los cambios de la postulación, luego los cierres y al final las novedades.

## Administración (Fase 5)
- Una convocatoria se crea como borrador. Para publicarla necesita al menos una carrera, un cierre vigente y un convenio activo. Una cerrada se puede volver a publicar.
- Solo se eliminan borradores sin postulaciones. La copia nace como borrador, sin postulaciones ni formatos.
- No se pueden bajar las vacantes por debajo de las postulaciones ya aceptadas.
- El convenio se edita junto con su universidad, su imagen y los costos del destino. Si la universidad ya existe (mismo nombre y país) se reutiliza y sus datos cambian para todos sus convenios. Los convenios no se eliminan: se marcan como inactivos.
- Una carrera usada por un estudiante o una convocatoria no se puede eliminar.
- Reportes: solo cuentan las postulaciones enviadas. La tasa es el porcentaje de estudiantes activos con al menos una.

## Imágenes de los destinos
- El administrador sube la foto desde el formulario del convenio o pega un enlace. Es de la universidad: la comparten todos sus convenios.
- Se guarda en la base (`imagen_universidad`, hasta 2 MB) y no en Storage: no necesita la clave de servicio y funciona igual en local y en Vercel. Va en su propia tabla para que los listados no la carguen.
- El navegador la reduce a 1280 px y la convierte a JPEG antes de enviarla; así pesa poco y pierde los metadatos (por ejemplo, la ubicación). El backend solo acepta JPEG y lo comprueba por su contenido.
- Se ve sin iniciar sesión, porque la etiqueta `<img>` no puede enviar el token. Solo el administrador la sube.

## Inicio de sesión
- Una sola columna centrada sobre fondo blanco: logo grande, título y formulario, sin tarjeta ni panel lateral.
- «Olvidé mi contraseña» se ve junto a la etiqueta, pero con el teclado se llega después del campo.

## Acabado (Fase 7)
- PrimeNG 21 pone `autofocus` a los campos que no lo piden y la página se abría desplazada. Se corrige en `core/theme/autofocus.ts`, que importan el login y el menú.
- Los textos de PrimeNG que leen los lectores de pantalla están en español (`app.config.ts`). Los diálogos necesitan `closeAriaLabel`.
- Al enviar un formulario con errores, el foco va al primer campo inválido y cada mensaje queda asociado a su campo.
- El color del texto de los avisos se oscureció para cumplir el contraste mínimo.
- La «X» de las confirmaciones se nombra desde `layout.ts`, porque PrimeNG no ofrece otra opción.
- Toda validación del backend lleva su propio mensaje en español (hay una prueba que lo exige).
- Los requisitos del reto y lo pendiente para producción están en `README.md`.

## Rendimiento y despliegue
- Un solo proyecto de Vercel con dos servicios (Angular estático y API en contenedor), para tener el mismo origen y no abrir CORS. La guía está en `despliegue.md`.
- El tema importa solo los componentes de PrimeNG en uso (`uai-preset.ts`); los avisos y la confirmación viven en `layout.ts`, no en `app.ts`. La carga inicial bajó de 162 kB a 118 kB comprimidos; el presupuesto de `angular.json` avisa si vuelve a crecer.
- Tras iniciar sesión se precargan solo las pantallas del rol.
- Sin renderizado en servidor: todo exige sesión y pediría otra dependencia (`@angular/ssr`).
- Los listados del administrador cuentan las postulaciones en una sola consulta.
- El contenedor no arranca sin Supabase Storage, para no guardar documentos en un disco que se borra.
- Las claves `sb_secret_…` de Supabase van solo en `apikey`; la `service_role`, también en `Authorization`.
- El login muestra las cuentas de prueba solo en desarrollo (`MOSTRAR_CUENTAS_PRUEBA` en `angular.json`); la versión publicada no las contiene.

## Diseño adaptable
- El menú lateral fijo aparece desde 1024 px (`lg`); por debajo es un panel que se abre con ☰ y muestra el nombre del usuario.
- Toda cuadrícula empieza con `grid-cols-1` o `grid-cols-2`: sin columnas explícitas, un texto largo ensancha la página.
- Los nombres de archivo y los correos largos bajan de línea (`wrap-anywhere`) en vez de cortarse.
- En pantallas táctiles los campos usan letra de 16 px para que iOS no amplíe la página al enfocarlos.
