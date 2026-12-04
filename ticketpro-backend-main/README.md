# Backend TicketPro

| MS | Carpeta | Puerto | Base de datos | Ruta base |
|---|---|---|---|---|
| Eventos | `evento/` | **8080** | `ticketpro_eventos_db` | `/api/eventos` |
| Carrito | `carrito/` | **8081** | `ticketpro_carrito_db` | `/api/carrito` |
| Usuarios | `usuarios/` | **8084** | `ticketpro_usuarios` | `/api/ticketpro/usuarios` |
| Seguridad (JWT) | `seguridad/` | **8085** | `ticketpro_seguridad` | `/api/ticketpro/auth` |

## Arranque local con Laragon
1. Abrir Laragon e iniciar **MySQL** (por defecto: puerto 3306, usuario `root`, sin contraseña).
   Las bases de datos se crean solas la primera vez (`createDatabaseIfNotExist=true`).
2. Necesita **JDK 17 o superior** (`java -version`).
3. Arrancar **primero usuarios** y luego seguridad, cada uno en su terminal:
   ```
   cd usuarios
   mvnw.cmd spring-boot:run        (Windows)   |   ./mvnw spring-boot:run   (Linux/Mac)

   cd seguridad
   mvnw.cmd spring-boot:run
   ```
4. Si en Laragon el MySQL tiene contraseña u otro puerto, defina antes de arrancar:
   `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Variables de entorno (todas opcionales en local)
| Variable | MS | Por defecto | Para qué |
|---|---|---|---|
| `PORT` | ambos | 8084 / 8085 | Puerto del servidor |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | ambos | MySQL local, `root`, vacío | Conexión a la BD |
| `DDL_AUTO` | ambos | `update` | En producción usar `validate` |
| `CORS_ORIGINS` | ambos | `http://localhost:5173` | Orígenes del frontend (separados por coma) |
| `USUARIOS_URL` | seguridad | `http://localhost:8084` | Dónde está el MS de usuarios |
| `JWT_SECRET` | seguridad | clave de desarrollo | **Obligatorio cambiar en AWS** (mín. 32 caracteres) |
| `JWT_ACCESS_MINUTES` | seguridad | 15 | Duración del access token |
| `JWT_REFRESH_DAYS` | seguridad | 7 | Duración del refresh token |

## Pruebas rápidas (PowerShell)
```powershell
# Crear usuario
Invoke-RestMethod -Method Post -Uri http://localhost:8084/api/ticketpro/usuarios -ContentType 'application/json' `
  -Body '{"nombre":"juan perez","correo":"juan@gmail.com","contrasena":"clave1234","fechaNacimiento":"2000-05-20"}'

# Login (devuelve accessToken y refreshToken)
$r = Invoke-RestMethod -Method Post -Uri http://localhost:8085/api/ticketpro/auth/login -ContentType 'application/json' `
  -Body '{"correo":"juan@gmail.com","contrasena":"clave1234"}'

# Validar token
Invoke-RestMethod -Uri http://localhost:8085/api/ticketpro/auth/validar -Headers @{ Authorization = "Bearer $($r.accessToken)" }

# Renovar sesión
Invoke-RestMethod -Method Post -Uri http://localhost:8085/api/ticketpro/auth/refresh -ContentType 'application/json' `
  -Body (@{ refreshToken = $r.refreshToken } | ConvertTo-Json)
```

## Antes de subir a AWS
- Definir `JWT_SECRET` propio y guardarlo en Secrets Manager / Parameter Store.
- `DDL_AUTO=validate` y BD en RDS dentro de una subred privada.
- Agregar el dominio del frontend a `CORS_ORIGINS`.
- Poner Nginx (ver `despliegue/nginx-ejemplo.conf`) con HTTPS y **bloquear** `/verificar-credenciales`.
- Dejar abiertos al público solo los puertos 443 (y 22 desde su IP); los puertos 8084 y 8085 deben quedar cerrados.
