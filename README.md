# ArgentiCommerce MVP

Plataforma SaaS de ecommerce multi-tenant con:

- `apps/api`: Spring Boot + Spring Security + JPA + Flyway + OpenAPI
- `apps/web`: Next.js App Router + TypeScript + zod
- `infra/terraform`: skeleton para Google Cloud Run + Cloud SQL + Secret Manager + Artifact Registry
- `docker-compose.yml`: stack local (postgres + api + web)
- `.gitlab-ci.yml`: pipeline skeleton (test, build, push, deploy)

## MVP incluido

- Multi-tenant en shared schema con `tenant_id` en tablas tenant-owned.
- Resolucion tenant por usuario autenticado y por storefront `/api/public/t/{tenantSlug}`.
- Defensa en profundidad via `TenantContextFilter` + `TenantGuard` (anti cross-tenant).
- RBAC con roles `Comprador`, `Vendedor`, `Admin`, `Colaborador` y permisos atomicos.
- Method security (`@PreAuthorize`) en operaciones sensibles.
- Plantillas A/B/C y modo diseno (layout JSON de secciones).
- Catalogo CRUD + acciones masivas (ajuste por inflacion y visibilidad masiva).
- Checkout Pro redirect (mock client) + webhook idempotente.
- Suscripciones de vendedor (plan + suscripcion tenant).
- Break-glass seguro: one-time token + impersonation auditada.
- Feature flags por tenant (incluye modulos opcionales).
- Modulo opcional `inventory-qr`.
- Modulo opcional `arca-invoicing` con mock provider.
- Marketplace OAuth skeleton.

## Credenciales demo

Todos usan password `password`.

- Admin plataforma: `admin@argenti.local`
- Colaborador plataforma: `collab@argenti.local`
- Vendedor tenant demo: `seller@mateando.local`
- Comprador demo: `buyer@mateando.local`

Tenant demo: `mateando`

## Levantar en local

1. Copiar variables:

```bash
cp .env.example .env
```

2. Levantar stack:

```bash
docker compose up --build
```

3. URLs:

- Web marketing/panel: [http://localhost:3000](http://localhost:3000)
- Storefront demo: [http://localhost:3000/t/mateando](http://localhost:3000/t/mateando)
- API: [http://localhost:8080](http://localhost:8080)
- OpenAPI (Swagger UI): [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Health API: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

## Simular webhook (placeholder)

```bash
curl -X POST "http://localhost:8080/api/payments/webhooks/mercadopago?id=evt-local-1" \
  -H "Content-Type: application/json" \
  -d '{"external_reference":"ord_123","status":"approved"}'
```

Si configuras `MP_WEBHOOK_SECRET`, envia `x-signature` con HMAC SHA-256 hexadecimal del body.

## Pruebas locales

Backend:

```bash
cd apps/api
./mvnw test
```

Frontend:

```bash
cd apps/web
npm ci
npm run build
```

## OpenAPI y errores

- OpenAPI autogenerado en `/v3/api-docs`.
- Manejo de errores consistente con `ProblemDetail` (`application/problem+json`).

## Seeds y migraciones

- Flyway migraciones: `apps/api/src/main/resources/db/migration`.
- `V1__init_schema.sql`: esquema y constraints.
- `V2__seed_demo_data.sql`: tenant demo + roles/permisos + usuarios + productos + layout + flags.

## Modulos opcionales y feature flags

Feature flags por tenant (ejemplos):

- `inventory.qr`
- `arca.invoicing`
- `marketplace.oauth`
- `ab_testing.sections`
- `seo.automation`
- `cart.recovery`
- `whatsapp.notifications`
- `cohort.analytics`

## Estructura

```text
.
+- apps/
¦  +- api/
¦  +- web/
+- infra/
¦  +- terraform/
+- docker-compose.yml
+- .env.example
+- .gitlab-ci.yml
```

## Notas ARCA

El modulo `arca-invoicing` incluye contrato y mock:

- `apps/api/src/main/java/com/argenticommerce/platform/modules/arcainvoicing/ArcaInvoicingProvider.java`
- `apps/api/src/main/java/com/argenticommerce/platform/modules/arcainvoicing/MockArcaInvoicingProvider.java`

Para produccion integrar WSAA + WSFEv1 con certificados en Secret Manager.

## Infra (Terraform skeleton)

El skeleton aprovisiona recursos base para:

- Artifact Registry
- Cloud SQL for PostgreSQL
- Secret Manager
- Cloud Run (api + web)

Ver `infra/terraform/README.md`.