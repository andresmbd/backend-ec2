# Login API para EC2

API REST de autenticación con arquitectura de puertos y adaptadores. El adaptador de usuarios en memoria permite probar el flujo ahora; se podrá reemplazar por uno de AWS/RDS implementando `UserRepositoryPort`.

## Ejecutar con Docker

```bash
docker compose up --build -d
```

La API escucha en `http://localhost:8080`. Para personalizar credenciales, crea un `.env` junto al compose (no lo subas al repositorio):

```dotenv
AUTH_DEFAULT_USERNAME=demo
AUTH_DEFAULT_PASSWORD=ChangeMe123!
JWT_SECRET=pon-aqui-un-secreto-aleatorio-de-al-menos-32-bytes
```

El compose usa valores de desarrollo si no se define `.env`. Configura secretos propios antes de exponerlo públicamente.

## Probar

Estado de la aplicación:

```bash
curl http://localhost:8080/health
```

Inicio de sesión:

```bash
TOKEN=$(curl -fsS -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"demo","password":"ChangeMe123!"}' \
  | python3 -c 'import json,sys; print(json.load(sys.stdin)["accessToken"])')
```

Usa el token guardado para llamar al endpoint protegido:

```bash
curl -i http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer ${TOKEN}"
```

## Despliegue en EC2

Construye la imagen en una máquina con Docker, publícala en un registry accesible por EC2 (por ejemplo ECR), configura las variables de entorno y ejecuta el contenedor con el puerto 8080 publicado. En el Security Group permite TCP/8080 solo desde los clientes previstos; para producción se recomienda terminar TLS en un proxy o balanceador. La aplicación no necesita conectarse a la base de datos en esta fase.

## Endpoints

- `GET /health`: comprobación de disponibilidad.
- `POST /api/auth/login`: recibe `username` y `password`, devuelve un JWT HS256 de una hora por defecto.
- `GET /api/auth/me`: valida el bearer token y devuelve el usuario.

El usuario `demo` se crea al arrancar y su contraseña se almacena en memoria como hash BCrypt. Los datos se reinician al recrear la aplicación.
