# Docker – EligeTuNumero (backend)

Los comandos se ejecutan dentro de esta carpeta (`deploy/`). El `Dockerfile` está en `backend/` y el compose lo usa como contexto de compilación.
El archivo `.env` nunca se sube a Git (ya está en `.gitignore`).

## 1) Probar en tu PC
```bash
cp .env.example .env        # completá los valores (JWT_SECRET, Google, R2, Mercado Pago...)
docker compose up --build
```
- API: http://localhost:8080
- Base de datos para DBeaver: `localhost:5432` (usuario, clave y nombre del `.env`)
- Con la base **vacía** dejá `JPA_DDL_AUTO=update`; después cambiá a `validate`.
- Con `.env` nuevo o cambios: `docker compose up -d --force-recreate api`.
- Logs: `docker compose logs -f api`.
- Apagar: `docker compose down` (la base se conserva). Borrar la base también: `docker compose down -v`.

## 2) En el servidor Linux
1. Instalá Docker y Docker Compose (v2.24 o más nuevo).
2. Abrí los puertos 80 y 443 en la Security List (o firewall) del proveedor **y** en el firewall de la máquina.
3. En tu DNS (Cloudflare): registro `A` → `api` → IP reservada del servidor. Dejalo en **"solo DNS"** (nube gris) mientras Caddy saca el certificado.
4. Copiá el repositorio y el `.env` (con los datos de **producción**) al servidor y ejecutá:
```bash
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```
5. En producción: `FRONTEND_URL=https://eligetunumero.com`, `GOOGLE_REDIRECT_URI=https://api.eligetunumero.com/api/v1/usuarios/callback` (y el mismo en Google Cloud Console), webhook de Mercado Pago `https://api.eligetunumero.com/api/v1/creditos/webhook`, y en el frontend `API_BASE_URL` = `https://api.eligetunumero.com/api/v1`.

## Backup de la base (en el servidor)
```bash
docker compose exec db pg_dump -U $DB_USERNAME $DB_NAME > backup-$(date +%F).sql
```

## Chequeo de salud (opcional)
En `pom.xml`:
```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```
En `application.properties`:
```
management.endpoints.web.exposure.include=health
management.endpoint.health.probes.enabled=true
```
Si usás Spring Security, dejá `/actuator/health` público. Después descomentá el `healthcheck` de `docker-compose.yml`.
(No expongas otros endpoints de actuator.)
