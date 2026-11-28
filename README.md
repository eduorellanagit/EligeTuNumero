# EligeTuNumero

🇪🇸 [Español](#español) · 🇬🇧 [English](#english)

---

## Español

**EligeTuNumero** es una plataforma web para crear y gestionar rifas digitales. Quien organiza publica su rifa y comparte un link único; cada persona elige su número, reserva subiendo un comprobante de transferencia y el organizador valida cada pago desde su panel. El dinero va directo del comprador al organizador: la plataforma no cobra comisión por venta, solo cobra por publicar (créditos comprados con Mercado Pago).

> Proyecto de portafolio. No está en uso ni tiene usuarios. Los textos legales, correos y datos de contacto son marcadores de ejemplo.

### El problema

Organizar una rifa entre conocidos suele terminar en planillas, capturas de WhatsApp, números repetidos y comprobantes perdidos. Este proyecto centraliza el proceso: grilla de números en tiempo real (disponible / reservado / pagado), reservas con comprobante, validación por el organizador y reglas claras para el comprador.

### Funcionalidades

- Login con Google (OAuth2) y sesión con JWT.
- Panel del creador: crear rifas (3 a 9 premios con imagen, reglas y condiciones, plazo y precio), ver y aceptar o rechazar reservas, cerrar la rifa.
- Página pública de cada rifa con grilla de números, límite de compra, reglas y descarga de imagen para compartir.
- Compra de créditos con **Mercado Pago Checkout Pro** (Orders API) y webhook con validación de firma.
- Subida de imágenes y comprobantes a **Cloudflare R2**, validando tipo y contenido real del archivo.
- Cuenta y privacidad: descarga de datos, devolución de créditos, soporte y desactivación de cuenta.
- Panel de control para el equipo de soporte (solicitudes recibidas / resueltas).

### Stack

| Capa | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Web, Spring Data JPA / Hibernate, Bean Validation, MapStruct, Lombok, JJWT |
| Base de datos | PostgreSQL 16 |
| Integraciones | Google OAuth2, Mercado Pago (Checkout Pro / Orders API + webhooks), Cloudflare R2 (API S3) |
| Frontend | HTML, CSS y JavaScript puro (sin frameworks ni build), Cloudflare Workers (assets estáticos) |
| Infraestructura | Docker, Docker Compose, Caddy (HTTPS automático) |

### Arquitectura

```
.
├── backend/    API REST (Spring Boot). Un módulo por dominio:
│   └── src/main/java/com/eligetunumero/web/
│       ├── user/  raffle/  reservation/  creditpurchase/  requests/
│       │     └── application · domain · infrastructure   (capas por módulo)
│       └── common/   configuración, excepciones, utilidades
├── frontend/   Sitio estático (páginas HTML + módulos JS/CSS)
└── deploy/     Docker Compose (local y producción), Caddyfile, .env.example
```

Cada módulo separa **domain** (entidades y reglas), **application** (casos de uso) e **infrastructure** (controladores REST, repositorios, clientes externos). Las excepciones propias devuelven un cuerpo de error uniforme que el frontend muestra en un modal.

### Cómo correrlo en local

Requisitos: Docker y Docker Compose.

```bash
cd deploy
cp .env.example .env     # completá JWT_SECRET, Google, R2 y Mercado Pago
docker compose up --build
```

- API: http://localhost:8080
- Base de datos: `localhost:5432`
- Frontend: servilo con cualquier servidor estático (por ejemplo `python3 -m http.server 5500` dentro de `frontend/`). La URL de la API se configura en `frontend/js/config.js` y `FRONTEND_URL` en el `.env`.

Para el despliegue en un servidor con HTTPS ver [`deploy/README-DOCKER.md`](deploy/README-DOCKER.md).

### Configuración

Todas las claves se leen de variables de entorno (ver `deploy/.env.example`). **Nunca subas tu `.env`.** Para generar el secreto JWT: `openssl rand -base64 32`.

### Licencia

MIT. Ver [`LICENSE`](LICENSE).

---

## English

**EligeTuNumero** ("pick your number") is a web platform to create and manage digital raffles. The organizer publishes a raffle and shares a single link; each person picks a number, reserves it by uploading a bank-transfer receipt, and the organizer approves or rejects every payment from a dashboard. Money goes straight from the buyer to the organizer: there is no per-sale commission, the platform only charges to publish (credits bought through Mercado Pago).

> Portfolio project. It is not live and has no users. Legal texts, emails and contact details are example placeholders.

### The problem

Running a raffle among friends usually ends in spreadsheets, WhatsApp screenshots, duplicated numbers and lost receipts. This project centralizes the process: a real-time number grid (available / reserved / paid), reservations with proof of payment, organizer validation and clear rules for buyers.

### Features

- Google sign-in (OAuth2) with JWT sessions.
- Creator dashboard: create raffles (3 to 9 prizes with images, rules and conditions, deadline and price), review and accept or reject reservations, close the raffle.
- Public raffle page with number grid, purchase limit, rules, and a shareable image download.
- Credit purchases with **Mercado Pago Checkout Pro** (Orders API) and signed webhooks.
- Image and receipt uploads to **Cloudflare R2**, checking both declared type and actual file content.
- Account and privacy: data export, credit refunds, support requests and account deactivation.
- Support control panel (received / resolved requests).

### Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Web, Spring Data JPA / Hibernate, Bean Validation, MapStruct, Lombok, JJWT |
| Database | PostgreSQL 16 |
| Integrations | Google OAuth2, Mercado Pago (Checkout Pro / Orders API + webhooks), Cloudflare R2 (S3 API) |
| Frontend | Plain HTML, CSS and JavaScript (no framework, no build step), Cloudflare Workers (static assets) |
| Infrastructure | Docker, Docker Compose, Caddy (automatic HTTPS) |

### Architecture

```
.
├── backend/    REST API (Spring Boot), one module per domain:
│   └── src/main/java/com/eligetunumero/web/
│       ├── user/  raffle/  reservation/  creditpurchase/  requests/
│       │     └── application · domain · infrastructure   (layers per module)
│       └── common/   configuration, exceptions, utilities
├── frontend/   Static site (HTML pages + JS/CSS modules)
└── deploy/     Docker Compose (local and production), Caddyfile, .env.example
```

Each module separates **domain** (entities and rules), **application** (use cases) and **infrastructure** (REST controllers, repositories, external clients). Custom exceptions return a uniform error body that the frontend shows in a modal.

### Running locally

Requirements: Docker and Docker Compose.

```bash
cd deploy
cp .env.example .env     # fill in JWT_SECRET, Google, R2 and Mercado Pago values
docker compose up --build
```

- API: http://localhost:8080
- Database: `localhost:5432`
- Frontend: serve it with any static server (e.g. `python3 -m http.server 5500` inside `frontend/`). The API URL is set in `frontend/js/config.js`, and `FRONTEND_URL` in `.env`.

For deployment on a server with HTTPS see [`deploy/README-DOCKER.md`](deploy/README-DOCKER.md) (Spanish).

### Configuration

All secrets are read from environment variables (see `deploy/.env.example`). **Never commit your `.env`.** To generate the JWT secret: `openssl rand -base64 32`.

### License

MIT. See [`LICENSE`](LICENSE).
