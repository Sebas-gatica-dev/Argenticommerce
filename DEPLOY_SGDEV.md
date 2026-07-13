# Deploy SGDEV

Publicacion esperada:

```text
https://sgdev.com.ar/argenticommerce/
```

Usar estos archivos:

- `compose.sgdev.yml`: stack compatible con la infra SGDEV.
- `.env.sgdev.example`: variables runtime para la VPS.
- `deploy/nginx.sgdev.conf`: Nginx interno que enruta `/argenticommerce/api/*`
  al backend Spring y el resto al frontend Next.

## Requisitos de infra

- `sgdev-proxy`: red publica interna del gateway Nginx.
- `sgdev-data`: red interna para `sgdev-postgres:5432`.
- `sgdev-services`: red interna para APIs compartidas como
  `http://mercadolibre-api:8080`.
- Base compartida `argenticommerce` creada por el servicio
  `services/shared-db` de `Sgdev-infra`.
- Microservicio MercadoLibre levantado si `MERCADOLIBRE_API_ENABLED=true`.

## Variables principales

```bash
DB_URL=jdbc:postgresql://sgdev-postgres:5432/argenticommerce
DB_HOST=sgdev-postgres
DB_PORT=5432
DB_NAME=argenticommerce
DB_USER=argenticommerce
DB_PASSWORD=<password de /etc/sgdev-infra/shared-db.env>

NEXT_PUBLIC_BASE_PATH=/argenticommerce
NEXT_PUBLIC_API_URL=/argenticommerce
API_INTERNAL_URL=http://api:8080
ARGENTICOMMERCE_PUBLIC_URL=https://sgdev.com.ar/argenticommerce

MERCADOLIBRE_API_ENABLED=true
MERCADOLIBRE_API_BASE_URL=http://mercadolibre-api:8080
MERCADOLIBRE_SERVICE_TOKEN=<mismo SERVICE_TOKEN del microservicio>
MERCADOPAGO_NOTIFICATION_URL=https://sgdev.com.ar/argenticommerce/api/payments/webhooks/mercadopago

CATALOG_SEED_ENABLED=true
CATALOG_SEED_TENANT_SLUGS=mateando
CATALOG_SEED_PRODUCTS_PER_TENANT=120
```

El seed de catalogo corre al iniciar el backend, es idempotente y completa cada
tenant hasta la cantidad configurada sin duplicar productos por nombre. Para
desactivarlo en produccion, cambiar `CATALOG_SEED_ENABLED=false`.

## Registro en SGDEV infra

En `/etc/sgdev-infra/apps/argenticommerce.env`:

```bash
APP_SLUG=argenticommerce
APP_PATH=/argenticommerce
APP_UPSTREAM=http://argenticommerce-nginx:80
REPO_DIR=/opt/apps/argenticommerce/repo
COMPOSE_FILES=compose.sgdev.yml
ENV_FILE=.env.sgdev
STRIP_PREFIX=false
```

`STRIP_PREFIX=false` es importante: Next.js se construye con
`basePath=/argenticommerce`, por lo que el Nginx interno debe recibir el path
completo.

## GitHub Actions

- `.github/workflows/ci.yml`: corre tests/build en cada push a `main`.
- `.github/workflows/deploy-vps.yml`: deploy manual desde GitHub Actions.

Secrets requeridos para el deploy manual:

```bash
VPS_HOST=143.95.217.87
VPS_PORT=22022
VPS_USER=root
VPS_SSH_KEY=<private key con acceso a la VPS>
```
