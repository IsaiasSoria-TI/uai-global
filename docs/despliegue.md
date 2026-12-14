# Despliegue: Supabase + Vercel

Un solo proyecto de Vercel publica las dos partes con el mismo dominio (`vercel.json`): Angular como archivos estáticos y la API de Spring Boot en un contenedor (`backend/Dockerfile`). `/api/...` va a la API y el resto a Angular, así que no hace falta CORS.

La base de datos ya se probó con un proyecto real de Supabase (conexión, tablas, inicio de sesión y consultas). En Vercel ya se corrigieron los primeros fallos de instalación y arranque; falta completar allí la lista de comprobación del paso 2. Supabase Storage todavía no se probó.

## 1. Supabase

1. El proyecto está en **us-east-1 (Virginia)**, junto a la región `iad1` de `vercel.json`. Si usa otra región, cambie también esa línea para que la API quede cerca de la base.
2. En **SQL Editor** ejecute los scripts de producción, en orden: `01_tablas.sql`, `03_diseno_portal.sql`, `05_datos_base.sql`, `06_imagenes.sql`. No ejecute los `*_datos_prueba*`.
3. En **Storage** confirme que existe el bucket `documentos` y que es **privado**.
4. Botón **Connect** → **Session pooler** (puerto 5432): de ahí salen `DB_URL` y `DB_USERNAME`. La conexión directa (`db.….supabase.co`) solo funciona con IPv6. No use el puerto 6543 (Transaction pooler): da errores con Hibernate.
5. **Project Settings → API Keys**: cree una clave secreta (`sb_secret_…`). También sirve la antigua `service_role`.
6. Cargue el primer administrador (pendiente de definir con la universidad).

### Probar la conexión antes de publicar

Complete `.env` en su equipo y arranque el backend desde `backend/`. Si arranca, las tablas coinciden con el código. Después inicie sesión y adjunte un PDF: debe aparecer en el bucket.

## 2. Vercel

1. **Add New → Project** e importe el repositorio de GitHub. Deje la raíz del repositorio como **Root Directory**: la configuración está en `vercel.json`.
2. En **Settings → Environment Variables** agregue, para *Production*:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://HOST_DEL_POOLER:5432/postgres?sslmode=require` |
| `DB_USERNAME` | `postgres.REFERENCIA_DEL_PROYECTO` |
| `DB_PASSWORD` | Contraseña de la base (marcar como *Sensitive*) |
| `DB_POOL_MAX` | `3` |
| `JWT_SECRET` | Aleatorio, 32 caracteres o más, distinto del de desarrollo (*Sensitive*) |
| `SUPABASE_URL` | `https://REFERENCIA_DEL_PROYECTO.supabase.co` |
| `SUPABASE_SERVICE_KEY` | Clave secreta (*Sensitive*) |
| `SUPABASE_BUCKET` | `documentos` |
| `PORT` | `8080`. Obligatoria: sin ella Vercel busca la API en el puerto 80 |

No agregue `ENABLE_EXPERIMENTAL_COREPACK`: busca `package.json` en la raíz, no lo encuentra y la instalación falla con `ERR_PNPM_BROKEN_LOCKFILE`. Vercel ya detecta la versión de pnpm de `frontend/package.json`.

En **Settings → Build and Deployment**, *Framework Preset* debe ser **Services** y *Root Directory*, la raíz del repositorio. Con `frontend` como raíz se ignora `vercel.json`.

3. Publique y compruebe:
   - `/login` carga, e iniciar sesión funciona.
   - Recargar `/estudiante/convocatorias` no da 404.
   - Adjuntar y descargar un PDF funciona.
   - Los registros de la API no muestran errores.

Las *Preview* no arrancan la API sin variables. Si las necesita, use otra base de datos, no la de producción.

## Límites que conviene conocer

- Los servicios con contenedor están en **beta** en Vercel.
- El plan Hobby es para uso personal y no comercial: confirme con la universidad qué plan corresponde.
- Tras unos 5 minutos sin uso la API se apaga y la siguiente visita espera el arranque. En local tarda unos 8 s; en Vercel puede tardar más. No se usa el caché de arranque de Java (AOT) porque en Vercel impide iniciar la API (`Unexpected exception when loading aot-linked classes`).
- Vercel corta las peticiones y respuestas de más de 4,5 MB. Por eso los PDF se limitan a 4 MB.
- El plan gratuito de Supabase permite unas 15 conexiones por el Session pooler. Cada instancia usa hasta `DB_POOL_MAX`.
- El bloqueo por intentos de inicio de sesión está en memoria: se reinicia cuando la API se apaga y no se comparte entre instancias.
- No está confirmado que `regions` se aplique a los contenedores: revise la región de la función tras publicar.

## Otra plataforma

Si Vercel no conviene para la API, el mismo `backend/Dockerfile` sirve en cualquier servicio de contenedores. En `vercel.json` se quita el servicio `backend` y `/api/(.*)` pasa a apuntar a la dirección de la API.
