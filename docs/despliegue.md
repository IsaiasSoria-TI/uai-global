# Despliegue: Supabase + Vercel

Un solo proyecto de Vercel publica las dos partes con el mismo dominio (`vercel.json`): Angular como archivos estáticos y la API de Spring Boot en un contenedor (`backend/Dockerfile`). `/api/...` va a la API y el resto a Angular, así que no hace falta CORS.

Nada de esto se probó todavía contra un proyecto real de Supabase o de Vercel. En local se comprobaron el esquema de `vercel.json`, sus reglas, los pasos del contenedor y el portal compilado.

## 1. Supabase

1. Cree el proyecto en la región **South America (São Paulo)**, la misma que usa `vercel.json` (`gru1`).
2. En **SQL Editor** ejecute los scripts de producción, en orden: `01_tablas.sql`, `03_diseno_portal.sql`, `05_datos_base.sql`. No ejecute los `*_datos_prueba*`.
3. En **Storage** confirme que existe el bucket `documentos` y que es **privado**.
4. Botón **Connect** → **Session pooler** (puerto 5432): de ahí salen `DB_URL` y `DB_USERNAME`. No use el puerto 6543 (Transaction pooler): da errores con Hibernate.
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
| `ENABLE_EXPERIMENTAL_COREPACK` | `1`, para usar la versión de pnpm de `package.json` |

3. Publique y compruebe:
   - `/login` carga, e iniciar sesión funciona.
   - Recargar `/estudiante/convocatorias` no da 404.
   - Adjuntar y descargar un PDF funciona.
   - Los registros de la API no muestran errores.

Las *Preview* no arrancan la API sin variables. Si las necesita, use otra base de datos, no la de producción.

## Límites que conviene conocer

- Los servicios con contenedor están en **beta** en Vercel.
- El plan Hobby es para uso personal y no comercial: confirme con la universidad qué plan corresponde.
- Tras unos 5 minutos sin uso la API se apaga y la siguiente visita espera el arranque. En local tarda unos 3 s con el caché del contenedor y 8 s sin él; en Vercel puede tardar más.
- Vercel corta las peticiones y respuestas de más de 4,5 MB. Por eso los PDF se limitan a 4 MB.
- El plan gratuito de Supabase permite unas 15 conexiones por el Session pooler. Cada instancia usa hasta `DB_POOL_MAX`.
- El bloqueo por intentos de inicio de sesión está en memoria: se reinicia cuando la API se apaga y no se comparte entre instancias.
- No está confirmado que `regions` se aplique a los contenedores: revise la región de la función tras publicar.

## Otra plataforma

Si Vercel no conviene para la API, el mismo `backend/Dockerfile` sirve en cualquier servicio de contenedores. En `vercel.json` se quita el servicio `backend` y `/api/(.*)` pasa a apuntar a la dirección de la API.
