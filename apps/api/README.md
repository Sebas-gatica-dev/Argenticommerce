# API (Spring Boot)

## Comandos

```bash
./mvnw test
./mvnw package -DskipTests
```

## Endpoints clave

- `POST /api/auth/login`
- `GET /api/auth/me`
- `GET/POST/PUT/DELETE /api/tenant/products`
- `POST /api/tenant/products/bulk/price-adjust`
- `GET/PUT /api/tenant/layout/home`
- `POST /api/public/t/{tenantSlug}/checkout`
- `POST /api/payments/webhooks/mercadopago`
- `POST /api/platform/break-glass/token`
- `POST /api/break-glass/consume`
- `POST /api/platform/impersonate`

Swagger:

- `/swagger-ui/index.html`
- `/v3/api-docs`