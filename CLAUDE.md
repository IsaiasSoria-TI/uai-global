# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Portal de movilidad académica de la Universidad Autónoma de Ica. El código, los mensajes y los commits van en español.

## Stack
- `backend/`: Java 26, Spring Boot 4.2, JPA, Lombok, JWT. Paquete `pe.edu.uai.global`, un paquete por módulo.
- `frontend/`: Angular 21 (standalone, signals, `inject()`, `loadComponent`), PrimeNG 21 (Aura), Tailwind CSS 4, pnpm.
- `database/`: scripts PostgreSQL (Supabase).

## Comandos
```powershell
cd backend
.\mvnw.cmd verify                                   # compila, prueba y empaqueta (sin base de datos)
.\mvnw.cmd test -Dtest=CatalogoTest                 # una clase de prueba
.\mvnw.cmd test "-Dtest=CatalogoTest#unBorradorNoSePuedeConsultar"   # una prueba
.\mvnw.cmd spring-boot:run                          # :8080; desde backend/ para leer ../.env

cd frontend
pnpm start                                          # :4200, con proxy de /api a :8080
pnpm build                                          # única comprobación de tipos y plantillas
pnpm exec prettier --write src                      # formato (printWidth 100, comillas simples)
```
No hay linter ni pruebas de frontend configurados.

- Scripts SQL en orden: `01_tablas` → `02_datos_prueba` → `03_diseno_portal` → `04_datos_prueba_diseno` → `06_imagenes`. Los `*_datos_prueba*` son solo para desarrollo; 02 a 06 se pueden repetir. Producción: 01, 03, `05_datos_base` (roles y sedes) y 06.
- Sin Supabase, el backend funciona contra cualquier PostgreSQL local pasando `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `JWT_SECRET` como variables de entorno. Usuarios de prueba: ver `README.md`.
- Hibernate usa `ddl-auto=validate`: una columna nueva en una entidad exige su script, o el backend no arranca.

## Arquitectura

**Seguridad** (`security/`): JWT sin sesión. `SecurityConfig` autoriza por prefijo (`/api/admin/**` ADMIN, `/api/estudiante/**` ESTUDIANTE, resto autenticado) y en cada petición comprueba que la cuenta siga activa. El usuario se identifica por el correo (`jwt.getSubject()`), nunca por un id recibido del cliente. `LoginIntentos` bloquea tras 5 fallos (en memoria). Los guards de Angular solo ordenan la navegación.

**Errores**: los servicios lanzan las excepciones de `common/error` y `GlobalExceptionHandler` las convierte en `ApiError`. El frontend muestra ese mensaje con `core/api/errores.ts`.

**Catálogo** (`convocatoria/`, `costo/`, `convenio/`): el destino es `universidad` (costos únicos, clima, imagen) + `costo_destino` (mensuales, solo PEN); `convenio` aporta el beneficio y `convocatoria` las fechas y requisitos.
- El estado visible (Abierta, Próxima, Cerrada) y el alcance (Nacional si el país es Perú) se calculan al consultar; no se guardan.
- La imagen de la universidad es un enlace o un JPEG subido (`imagen_universidad`). `ConvenioService` la enlaza en `imagen_url` como `/api/imagenes/…?v=`; esa ruta es pública porque `<img>` no envía el token.
- Las consultas del estudiante filtran `BORRADOR` en el repositorio.
- El total del presupuesto sale de `DesgloseCostos.calcular`. La calculadora de Angular (`totalPresupuesto`) repite la fórmula más «otros» para recalcular al editar: cambiar ambas a la vez. COIL tiene costo cero.

**Postulaciones** (`postulacion/`, `formato/`, `almacen/`): `PostulacionService` es del estudiante (siempre sobre lo propio; lo ajeno responde 404) y `RevisionService` del administrador. Los archivos pasan por `AlmacenArchivos` (Supabase Storage o carpeta local) y se descargan con `DescargaService` para que viaje el token.

**Alertas** (`alerta/`): se calculan al pedirlas (sin tabla ni correos); el frontend las consulta cada minuto y las muestra como avisos en el inicio.

**Despliegue**: `vercel.json` (Angular y API en un proyecto) y `backend/Dockerfile`; guía en `docs/despliegue.md`. Vercel limita cada petición a 4,5 MB: los PDF, a 4 MB (`ArchivoPdf`, `application.properties` y `MAXIMO_PDF` deben coincidir). Los recursos externos nuevos deben permitirse en la CSP de `vercel.json`.

**Pruebas del backend**: no usan base de datos; los repositorios se simulan. `LoginYConvocatoriasTest` es un `@WebMvcTest` con una lista `@Import` explícita: un servicio con dependencias nuevas obliga a importarlas o simularlas ahí.

**Frontend** (`src/app`):
- `core/api/carga.ts` (`crearCarga`) + `shared/components/estado` son el patrón de toda pantalla: carga, error con «Reintentar» y vacío.
- `core/interceptor` añade el token y, ante un 401, lleva al login con `returnUrl` y el aviso de sesión vencida.
- En el catálogo los filtros viven solo en la URL (`queryParams`) y se aplican en el navegador (`filtros.ts`).
- `shared/components/layout` tiene el menú lateral de ambos roles (plegado, se abre al pasar el cursor; bajo 1024 px, panel con botón ☰).
- El tema está en `core/theme/uai-preset.ts` e importa solo los componentes de PrimeNG en uso: uno nuevo hay que agregarlo ahí o sale sin estilos; en `styles.css` las capas dejan las utilidades de Tailwind por encima de PrimeNG.

## Estado del trabajo
`docs/plan.md` tiene las fases y `docs/decisiones.md` las decisiones tomadas: leerlos antes de continuar y actualizarlos. Se trabaja en `feature/diseno-portal-convenio`, un commit por fase, sin push. `referencia/` (fuera de Git) es el prototipo PHP: solo referencia de diseño y funciones.

Las fases del plan están completas. Lo pendiente para producción está en `README.md`.

## Reglas
- El frontend solo consume `/api/...`; nunca Supabase directamente.
- No modificar `database/01_tablas.sql`: los cambios van en otros scripts y no borran datos.
- No agregar dependencias sin preguntar. PrimeNG y utilidades Tailwind antes que CSS propio.
- En celular, tarjetas en vez de tablas. El portal se adapta desde 320 px: toda cuadrícula empieza con `grid-cols-1` (o `2`).
- El portal solo inicia sesión: no crear registro, perfil ni gestión de contraseñas. Las cuentas vendrán de la universidad.
- Sin campana de notificaciones; la cabecera lleva solo el logo (sin el texto «UAI Global»).
- Los datos de prueba usan universidades ficticias y montos marcados como referenciales.
- No leer ni mostrar `.env`.

## Identidad visual
- Primario `#1d4ed8`, azul oscuro `#0f294a`, acento `#0d9488`; fondo `#f1f5f9`, texto `#1e293b`; fuente `'Segoe UI', system-ui`.
- Solo colores sólidos, sin degradados: cabecera `#0f294a`, banners `#1e40af`, menú lateral `#0b192c`.
- Tarjetas con radio 1rem que suben 5px al pasar el cursor.
- Etiquetas: Nacional `#0f766e`, Internacional `#1d4ed8`; Abierta verde, Próxima ámbar, Cerrada rojo.
- Logo en `frontend/public/img/marca/`: `logo.png` (fondo claro) y `logo-claro.png` (fondo oscuro).
