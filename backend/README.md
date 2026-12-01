# Backend mínimo FerreMax (Ktor)

Servicio REST en memoria que implementa `GET` y `POST /api/despachos`, según la hoja del examen.

## Cómo se ejecuta

```bash
./gradlew installDist
build/install/ferremax-backend/bin/ferremax-backend
```

Escucha en `0.0.0.0:8080`. Desde el emulador Android, la app usa `http://10.0.2.2:8080`.

## Qué hace cada parte

- **`build.gradle.kts`**: declara Kotlin, el plugin de serialización, Ktor (servidor, Netty, ContentNegotiation y kotlinx.serialization) y la clase principal.
- **`Despacho`**: el objeto que se devuelve. Los nombres de las propiedades coinciden con el JSON (`fecha_despacho`), así que no hace falta renombrar nada en el servidor.
- **`NuevoDespacho`**: lo que la app envía en el POST. No incluye `id`, porque lo asigna el servidor.
- **`ListaDespachos`**: el envoltorio de la respuesta del GET (`contenido`, `pagina`, `total`).
- **`ErrorCampo`**: el cuerpo del 400 (`campo` y `mensaje`).
- **`despachos` y `siguienteId`**: la lista en memoria y el contador de ids. Se pierden al reiniciar el servidor.
- **`GET /api/despachos?fecha=`**: filtra la lista por fecha. Si falta el parámetro, usa la fecha de hoy.
- **`POST /api/despachos`**: valida que `cantidad` esté entre 1 y 500 (RN-01). Si no, responde 400 con el campo y el mensaje. Si es válido, asigna un id, guarda el despacho y responde 201.

## Pruebas con curl

```bash
curl "http://localhost:8080/api/despachos?fecha=2026-12-02"

curl -H "Content-Type: application/json" \
  -d '{"producto":"Clavos","cantidad":600,"almacen":"CENTRAL","fecha_despacho":"2026-12-02","destinatario":"Obra"}' \
  http://localhost:8080/api/despachos
```

## Pendiente (no implementado aún)

- `PUT /api/despachos/{id}` (200, 404 o 409).
- `DELETE /api/despachos/{id}` (204, 404 o 409). Un despacho `EN_RUTA` no se puede eliminar (RN-03).
- Validación de almacén (RN-02) y de la lista de estados.
