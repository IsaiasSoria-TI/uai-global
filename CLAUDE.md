# UAI Global

Portal de movilidad académica de la Universidad Autónoma de Ica (sedes Chincha, Ica y Huacho).

## Stack
- `backend/`: Java 26, Spring Boot 4.2, JPA, JWT. Paquete `pe.edu.uai.global`, un paquete por módulo.
- `frontend/`: Angular 21 (standalone, signals, `inject()`, `loadComponent`), PrimeNG 21 (Aura), Tailwind CSS 4, PrimeIcons, pnpm.
- `database/`: scripts PostgreSQL (Supabase), ejecutados en orden numérico.

## Comandos
```powershell
cd backend;  .\mvnw.cmd verify         # compila y prueba (no necesita base de datos)
cd backend;  .\mvnw.cmd spring-boot:run
cd frontend; pnpm build
cd frontend; pnpm start                # http://localhost:4200
```

## Reglas
- El frontend solo consume `/api/...`; nunca Supabase directamente.
- No modificar `database/01_tablas.sql`: los cambios van en scripts nuevos y no borran datos.
- No agregar dependencias sin preguntar. PrimeNG y utilidades Tailwind antes que CSS propio.
- Cada pantalla tiene carga, error con «Reintentar» y vacío; en celular, tarjetas en vez de tablas.
- Los permisos se validan en el backend; cada estudiante solo ve y modifica lo suyo.
- No leer ni mostrar `.env`.
- El portal solo inicia sesión: no crear registro, perfil ni gestión de contraseñas. Las cuentas son de la universidad.

## Identidad visual
- Primario `#1d4ed8` (paleta `blue` con `definePreset`), azul oscuro `#0f294a`, acento `#0d9488`.
- Fondo `#f1f5f9`, texto `#1e293b`, fuente `'Segoe UI', system-ui, sans-serif`.
- Cabecera: degradado `#0f294a` → `#173f73`. Hero: `#0f294a` → `#1e40af`. Menú lateral: `#0b192c` → `#132a4a`.
- Tarjetas con radio 1rem que suben 5px al pasar el cursor.
- Etiquetas: Nacional `#0f766e`, Internacional `#1d4ed8`; Abierta verde, Próxima ámbar, Cerrada rojo.
