# ArgentiCommerce Mobile (Android)

## Flujo recomendado para correr todo local (Docker + app)

1. Levantar stack backend en la raiz del proyecto:

```powershell
cd C:\Users\CFOTech\Documents\dev\ArgentiCommerce
docker compose up -d --build
```

2. Verificar servicios:

```powershell
docker compose ps
Invoke-WebRequest http://localhost:8080/actuator/health -UseBasicParsing
Invoke-WebRequest http://localhost:3000 -UseBasicParsing
```

3. Abrir `apps/android` en Android Studio y sincronizar Gradle.
4. Ejecutar en emulador (recomendado para local Docker).

## URLs que usa la app mobile

- Default emulador:
  - API: `http://10.0.2.2:8080`
  - WEB: `http://10.0.2.2:3000`

`10.0.2.2` es el alias del emulador para llegar al `localhost` de tu PC.

## Cambiar URLs sin tocar código

Agregar en `apps/android/gradle.properties`:

```properties
mobileApiBaseUrl=http://10.0.2.2:8080
mobileWebBaseUrl=http://10.0.2.2:3000
```

Para celular físico, usar IP LAN de tu PC o `adb reverse`.

## Prueba rápida de login (API)

- Usuario: `seller@mateando.local`
- Password: `password`

Si esto funciona, la app debería poder loguear y consumir catálogo/panel.

## Troubleshooting Android Studio

1. Si no inicia y queda en splash:
   - `Build > Clean Project`
   - `Build > Rebuild Project`
   - `Run > Uninstall app`
   - volver a `Run`
2. Si sigue apuntando a paquete viejo (`com.example...`):
   - borrar configuración de Run y crear una nueva `Android App` apuntando al módulo `app`.
3. Si falla sincronización Gradle:
   - `File > Sync Project with Gradle Files`
   - confirmar JDK 21 en `Settings > Build, Execution, Deployment > Build Tools > Gradle`.

## Nota de arquitectura

La app **no** debe conectarse directo a PostgreSQL.  
El flujo correcto es:

`Android -> API Spring Boot -> PostgreSQL (Docker)`
