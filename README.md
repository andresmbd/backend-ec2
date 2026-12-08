# Login API para EC2

API REST de autenticaciÃ³n con arquitectura de puertos y adaptadores. Los usuarios se persisten en PostgreSQL mediante Spring Data JPA. Docker Compose inicia la base de datos y la API en la misma red.

## Ejecutar con Docker

```bash
docker compose up --build -d
```

La API escucha en `http://localhost:8080`. Puedes configurar estas variables en un archivo `.env` junto al compose:

```dotenv
AUTH_DEFAULT_USERNAME=demo
AUTH_DEFAULT_PASSWORD=ChangeMe123!
JWT_SECRET=pon-aqui-un-secreto-aleatorio-de-al-menos-32-bytes
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/appdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
```

## Probar

Estado de la aplicaciÃ³n:

```bash
curl http://localhost:8080/health
```

Registro de usuario (la respuesta no incluye la contraseña):

```bash
curl -i -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"username":"ana","password":"UnaClaveSegura123!"}'
```

Inicio de sesion:

```bash
TOKEN=$(curl -fsS -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"demo","password":"ChangeMe123!"}' \
  | python3 -c 'import json,sys; print(json.load(sys.stdin)["accessToken"])')
```

Usa el token guardado para:
1. llamar al endpoint de perfil

```bash
curl -i http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer ${TOKEN}"
```
2. Listar los usuarios con el role de ADMIN
```bash
curl -fsS -X GET http://localhost:8080/api/users -H "Authorization: Bearer ${TOKEN}"
```

## Despliegue en EC2 y RDS

Configura `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` con los datos de PostgreSQL. En AWS, permite el acceso al puerto 5432 desde el grupo de seguridad de la aplicación y evita exponer la base públicamente.

## Endpoints

- `GET /health`: comprobaciÃ³n de disponibilidad.
- `POST /api/users`: registra un usuario, almacena la contraseÃ±a con BCrypt y devuelve su nombre y rol.
- `POST /api/auth/login`: recibe `username` y `password`, devuelve un JWT.
- `GET /api/users`: lista usuarios y roles; requiere un JWT válido de un usuario con rol `ADMIN`.
- `GET /api/auth/me`: valida el bearer token y devuelve el usuario.

El usuario configurado por `AUTH_DEFAULT_USERNAME` se crea al arrancar si no existe. La base local conserva los datos en el volumen Docker `backend-ec2-volume`.


