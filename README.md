# FerreMax — Recuperación Unidad 2 (versión C)

Dos piezas del examen:

- `backend/`: servicio REST en Ktor (GET, POST, PUT y DELETE de despachos), en memoria. Corre en el puerto 8080.
- `app/`: aplicación Android en KMP (`shared` + `androidApp`). Consume el servicio desde el emulador en `http://10.0.2.2:8080`. Incluye base local SQLDelight para funcionar sin conexión.

## Ejecutar

```bash
# Backend
cd backend && ./gradlew installDist && build/install/ferremax-backend/bin/ferremax-backend

# App (requiere Android SDK y un emulador)
cd app && ./gradlew :androidApp:assembleDebug
```

Pendiente: validación del almacén (RN-02), porque el nombre del segundo almacén no figura en la hoja.
