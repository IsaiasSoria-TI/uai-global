# UAI Global

Portal web de movilidad académica de la Universidad Autónoma de Ica (sedes Chincha, Ica y Huacho).

| Carpeta     | Contenido                                                        |
|-------------|------------------------------------------------------------------|
| `backend/`  | API REST: Java 26, Spring Boot 4.2, JWT                          |
| `frontend/` | Angular 21, PrimeNG 21, Tailwind CSS 4                           |
| `database/` | Scripts para PostgreSQL (Supabase)                               |

## Qué hace

**Estudiante**
- Catálogo de convocatorias con filtros por alcance, estado, nivel, modalidad, carrera, país y presupuesto; comparador y avisos de novedades y cierres de su carrera.
- Detalle con requisitos, idioma, condiciones de viaje, convalidación y doble titulación.
- Calculadora de presupuesto por destino: pasaje, visa, seguro, alojamiento, alimentación y transporte.
- Postulación en línea y expediente digital: documentos en PDF, formatos para descargar y seguimiento del estado.

**Administrador**
- Convocatorias (crear, publicar, cerrar, duplicar), convenios con los costos del destino, y carreras.
- Revisión de postulaciones, formatos descargables y reportes.

Los datos de prueba son ficticios y sus montos, referenciales. Las decisiones de diseño están en [docs/decisiones.md](docs/decisiones.md).

## Requisitos

- JDK 26 (Maven no es necesario: se usa el Maven Wrapper incluido)
- Node.js 24 LTS y pnpm (`npm install -g pnpm`)
- PostgreSQL: un proyecto en Supabase o una base local

## 1. Base de datos

En Supabase, abra **SQL Editor** y ejecute, en este orden:

| Desarrollo | Producción |
|---|---|
| `01_tablas.sql` | `01_tablas.sql` |
| `02_datos_prueba.sql` | `03_diseno_portal.sql` |
| `03_diseno_portal.sql` | `05_datos_base.sql` |
| `04_datos_prueba_diseno.sql` | `06_imagenes.sql` |
| `06_imagenes.sql` | |

`05_datos_base.sql` crea solo los roles y las sedes. No crea cuentas: en producción hay que cargar el primer administrador aparte.

## 2. Variables de entorno

En la raíz del repositorio:

```powershell
Copy-Item .env.example .env
```

Complete `.env`:

| Variable      | Valor                                                                                   |
|---------------|-----------------------------------------------------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://HOST_DEL_POOLER:5432/postgres?sslmode=require`                       |
| `DB_USERNAME` | `postgres.REFERENCIA_DEL_PROYECTO`                                                      |
| `DB_PASSWORD` | Contraseña de la base de datos                                                          |
| `JWT_SECRET`  | Cadena aleatoria de 32 caracteres o más                                                 |
| `SUPABASE_URL` | Dirección del proyecto, para guardar los documentos en Supabase Storage (opcional)     |
| `SUPABASE_SERVICE_KEY` | Clave de servicio. Es secreta: nunca en el frontend ni en Git (opcional)      |
| `SUPABASE_BUCKET` | Bucket privado; vacío = `documentos`, el que crea `03_diseno_portal.sql` (opcional) |

Sin las variables de Supabase Storage, los archivos se guardan en `almacen-local/`: solo sirve para desarrollo.

El host y el usuario aparecen en Supabase, botón **Connect**, opción **Session pooler**. El archivo se lee como `.properties`: no use comillas y escriba doble cada barra invertida.

Para generar `JWT_SECRET`:

```powershell
$b = New-Object byte[] 48
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
[Convert]::ToBase64String($b)
```

## 3. Ejecutar

Terminal 1, backend (puerto 8080). Debe ejecutarse **desde `backend/`** para encontrar `../.env`:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Terminal 2, frontend (puerto 4200):

```powershell
cd frontend
pnpm install
pnpm start
```

Abra <http://localhost:4200>. Las peticiones a `/api` se envían al backend mediante `proxy.conf.json`.

Usuarios de prueba (contraseña `Prueba2026!`):

| Correo                | Rol        |
|-----------------------|------------|
| `estudiante@uai.test` | ESTUDIANTE |
| `admin@uai.test`      | ADMIN      |

En el proyecto de Supabase de prueba el administrador es `admin@ejemplo.edu.pe`, con la misma contraseña.

Con `pnpm start`, el login muestra estas cuentas con un botón para completarlas. `pnpm build` las excluye; para mostrarlas en una demostración publicada, cambie `MOSTRAR_CUENTAS_PRUEBA` a `"true"` en la configuración `production` de `frontend/angular.json`.

## Compilar y probar

```powershell
cd backend;  .\mvnw.cmd verify   # compila, prueba y empaqueta
cd frontend; pnpm build          # genera frontend/dist
```

Las pruebas del backend simulan los repositorios, así que no necesitan base de datos.

## Publicar

Guía para Supabase y Vercel, con las variables necesarias: [docs/despliegue.md](docs/despliegue.md).

## API

Todas las rutas, salvo el inicio de sesión y las imágenes de los destinos, exigen el token (`Authorization: Bearer …`). Los errores responden con `{ fecha, estado, mensaje, errores }`.

| Ruta                                   | Métodos                | Acceso     | Uso |
|----------------------------------------|------------------------|------------|-----|
| `/api/auth/login`                      | POST                   | Público    | Iniciar sesión |
| `/api/convocatorias`, `/{id}`, `/catalogos` | GET               | Con token  | Catálogo, detalle y opciones de filtros |
| `/api/convocatorias/{id}/formatos`, `/{formatoId}/archivo` | GET  | Con token  | Formatos descargables |
| `/api/costos/destinos`                 | GET                    | Con token  | Costos para la calculadora |
| `/api/estudiante/alertas`              | GET                    | ESTUDIANTE | Avisos |
| `/api/estudiante/convocatorias/{id}/elegibilidad` | GET         | ESTUDIANTE | Si puede postular y por qué |
| `/api/estudiante/postulaciones`        | GET, POST              | ESTUDIANTE | Expediente y postulación |
| `/api/estudiante/postulaciones/{id}/enviar` | POST              | ESTUDIANTE | Enviar a revisión |
| `/api/estudiante/postulaciones/{id}/documentos`, `/{documentoId}`, `/{documentoId}/archivo` | POST, DELETE, GET | ESTUDIANTE | Documentos en PDF |
| `/api/admin/convocatorias`, `/{id}`    | GET, POST, PUT, DELETE | ADMIN      | Administrar convocatorias |
| `/api/admin/convocatorias/{id}/publicar`, `/cerrar`, `/duplicar` | POST | ADMIN | Acciones |
| `/api/admin/convocatorias/{id}/formatos`, `/api/admin/formatos/{id}` | POST, DELETE | ADMIN | Formatos |
| `/api/admin/convenios`, `/{id}`        | GET, POST, PUT         | ADMIN      | Convenios, universidad y costos |
| `/api/admin/convenios/{id}/imagen`     | POST                   | ADMIN      | Subir la imagen del destino |
| `/api/imagenes/universidades/{id}`     | GET                    | Público    | Ver la imagen subida |
| `/api/admin/carreras`, `/{id}`         | GET, POST, DELETE      | ADMIN      | Carreras |
| `/api/admin/postulaciones`, `/{id}/estado`, `/{id}/documentos/{documentoId}/archivo` | GET, PUT, GET | ADMIN | Revisión |
| `/api/admin/reportes`, `/indicadores`  | GET                    | ADMIN      | Reportes y panel |

Los permisos los valida el backend. Los guards de Angular solo ordenan la navegación.

## Requisitos del reto

Para probar, use los usuarios de prueba.

| Requisito | Dónde está | Cómo probarlo |
|---|---|---|
| Convocatorias y cronogramas | Estudiante: Convocatorias. Administrador: Convocatorias | Filtre por país o carrera y abra un detalle |
| Alertas de fechas, vacantes y requisitos por carrera | Avisos en el inicio del estudiante | Como administrador, publique una convocatoria de Ingeniería de Sistemas que cierre en 7 días o menos |
| Presupuesto por país (alojamiento, pasajes, visas, seguros) | Calculadora, detalle y comparador | Elija país y destino, y cambie los montos |
| Expediente digital: formatos y postulación directa | Detalle y Mi expediente | Postule, adjunte un PDF y envíe; revise como administrador |
| Pregrado y posgrado | Filtro Nivel y detalle | Filtre por Posgrado |
| Convalidación y doble grado | Detalle, filtro Doble titulación | Abra «Doble titulación en Salamanca» |
| Presencial o COIL | Filtro Modalidad y detalle | Filtre por COIL: el presupuesto de viaje es cero |
| Dudas sobre el inglés | Detalle, sección Idioma | Muestra el nivel exigido y remite a la oficina de convenios |
| Uso desde el celular | Todas las pantallas | Abra el portal con 390 px de ancho |

## Pendiente para producción

**Por definir con la universidad**
- Cómo se conectarán las cuentas: base de datos directa, API o inicio de sesión único. Hoy el login valida contra la tabla `usuario`.
- Cómo se carga el primer administrador.
- Montos, convenios, imágenes y requisitos reales.

**Configuración**
- Base de datos con los scripts de producción. No ejecutar `02_datos_prueba.sql` ni `04_datos_prueba_diseno.sql`.
- Supabase Storage con un bucket privado. Ya se probó subir y descargar un PDF con el proyecto de prueba.
- Publicación en Vercel: complete las comprobaciones de `docs/despliegue.md`.
- Copias de seguridad de la base y del bucket, y un plazo de conservación de los documentos personales.

**Límites conocidos**
- El bloqueo por intentos de inicio de sesión se guarda en memoria: con varias instancias hay que llevarlo a la base de datos.
- Cerrar sesión borra el token del navegador, pero sigue siendo válido hasta que vence (2 horas).
- Los avisos se ven al entrar al portal; no se envían correos.
- Los PDF se validan por su contenido, pero no se analizan con un antivirus.
- Los listados se paginan en el navegador. Con miles de registros conviene paginar en la API.
- Java 26 no es LTS.
- El frontend no tiene pruebas automáticas.

## Problemas frecuentes

- **`Schema validation` al arrancar:** falta ejecutar `01_tablas.sql`, `03_diseno_portal.sql` o `06_imagenes.sql`.
- **Maven no puede borrar `target` o `pnpm` falla con archivos bloqueados:** ocurre con el proyecto dentro de OneDrive. Pause la sincronización o mueva la carpeta, por ejemplo a `C:\dev\uai-global`.
- **`node` o `pnpm` no se reconocen:** cierre y vuelva a abrir el editor para actualizar el `PATH`.
