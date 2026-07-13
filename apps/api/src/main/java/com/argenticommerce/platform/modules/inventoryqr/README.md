# inventory-qr module

Modulo opcional para operaciones de inventario por QR.

## MVP
- Uso condicionado por feature flag `inventory.qr` por tenant.
- Endpoint para alta de item con QR interno.
- Endpoint de scan para actualizar estado (`AVAILABLE`, `SOLD`, `DECOMMISSIONED`).

## Roadmap
- Integrar generacion PNG/SVG real con ZXing.
- Integrar scanner web usando `@zxing/browser` en frontend/PWA.