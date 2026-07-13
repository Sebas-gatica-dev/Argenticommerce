# arca-invoicing module

Este modulo encapsula integracion de facturacion argentina con ARCA.

## MVP
- `ArcaInvoicingProvider` define el contrato.
- `MockArcaInvoicingProvider` responde con datos simulados para testing/local.

## Produccion (roadmap)
1. Implementar cliente WSAA (ticket de acceso con certificado X.509).
2. Implementar cliente WSFEv1 para autorizacion de comprobantes.
3. Persistir CAE/CAEA y reintentos de forma idempotente por orden.
4. Almacenar certificados y secretos en Secret Manager.