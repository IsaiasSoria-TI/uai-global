# UAI Global

Portal web de movilidad académica de la Universidad Autónoma de Ica (sedes Chincha, Ica y Huacho).

| Carpeta     | Contenido                                                        |
|-------------|------------------------------------------------------------------|
| `backend/`  | API REST: Java 26, Spring Boot 4.2, JWT                          |
| `frontend/` | Angular 21, PrimeNG 21, Tailwind CSS 4                           |
| `database/` | Scripts para PostgreSQL (Supabase)                               |

## Estado

Funcionan el **inicio de sesión** y el **listado de convocatorias**. Detalle, calculadora, expediente y las pantallas de administración solo tienen la estructura.

## Requisitos

- JDK 26 (Maven no es necesario: se usa el Maven Wrapper incluido)
- Node.js 24 LTS y pnpm (`npm install -g pnpm`)
- Un proyecto en Supabase

## 1. Base de datos

En Supabase, abra **SQL Editor** y ejecute, en este orden:

| Desarrollo | Producción |
|---|---|
| `01_tablas.sql` | `01_tablas.sql` |
| `02_datos_prueba.sql` | `03_diseno_portal.sql` |
| `03_diseno_portal.sql` | `05_datos_base.sql` |
| `04_datos_prueba_diseno.sql` | |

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

## Compilar y probar

```powershell
cd backend;  .\mvnw.cmd verify   # compila, prueba y empaqueta
cd frontend; pnpm build          # genera frontend/dist
```

Las pruebas del backend simulan los repositorios, así que no necesitan base de datos.

## API disponible

| Método y ruta              | Acceso        |
|----------------------------|---------------|
| `POST /api/auth/login`     | Público       |
| `GET /api/convocatorias`   | Con token     |

El backend reserva `/api/admin/**` para ADMIN y `/api/estudiante/**` para ESTUDIANTE. Los guards de Angular solo ordenan la navegación.

## Antes de producción

- No ejecutar `02_datos_prueba.sql` ni `04_datos_prueba_diseno.sql`, ni conservar sus usuarios.
- Limitar los intentos de inicio de sesión (todavía no hay límite).
- Servir el frontend y la API bajo HTTPS y en el mismo origen, o configurar CORS.
- Revisar la versión de Java: la 26 no es LTS.

## Problemas frecuentes

- **`Schema validation` al arrancar:** falta ejecutar `01_tablas.sql` o `03_diseno_portal.sql`.
- **Maven no puede borrar `target` o `pnpm` falla con archivos bloqueados:** ocurre con el proyecto dentro de OneDrive. Pause la sincronización o mueva la carpeta, por ejemplo a `C:\dev\uai-global`.
- **`node` o `pnpm` no se reconocen:** cierre y vuelva a abrir el editor para actualizar el `PATH`.
