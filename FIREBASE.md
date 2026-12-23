# Configuración Firebase y pasos externos

## 1. Crear proyecto Firebase

1. Ir a https://console.firebase.google.com y crear proyecto llamado **CulturApp**
2. Habilitar servicios:
   - **Firestore Database** (modo producción)
   - **Authentication** → habilitar proveedor **Google**
   - **Storage**

## 2. Registrar la app Android

1. En Firebase Console → Configuración del proyecto → Agregar app Android
2. Nombre del paquete: `com.culturapp`
3. Descargar `google-services.json` y colocarlo en `app/app/google-services.json`
   (reemplazar el placeholder que está ahí actualmente)

## 3. Registrar SHA-1 para Google Sign-In

```bash
cd app
./gradlew signingReport
```

Copiar la huella **SHA-1** del keystore debug en Firebase Console →
Configuración del proyecto → Huellas digitales de certificado SHA.

## 4. Google Maps API Key

1. En https://console.cloud.google.com habilitar **Maps SDK for Android**
2. Crear una API Key restringida al paquete `com.culturapp`
3. Agregar a `app/local.properties`:
   ```
   MAPS_API_KEY=TU_CLAVE_REAL_AQUI
   ```

## 5. Web Client ID para Google Sign-In

Después de registrar el SHA-1, Firebase genera un Web Client ID.
Actualizar la constante en `AuthController.kt`:

```kotlin
const val WEB_CLIENT_ID = "TU_WEB_CLIENT_ID.apps.googleusercontent.com"
```

## 6. Reglas de Firestore

Aplicar en Firebase Console → Firestore → Reglas:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    match /categorias/{id} {
      allow read: if true;
      allow write: if false;
    }

    match /eventos/{eventoId} {
      allow read: if resource.data.estado == 'aprobado'
                  || (request.auth != null && resource.data.uidGestor == request.auth.uid);
      allow create: if request.auth != null
                    && esGestorRegistrado(request.auth.uid)
                    && request.resource.data.uidGestor == request.auth.uid
                    && request.resource.data.estado == 'pendiente';
      // toda edición vuelve a revisión: aprobar solo se hace desde la consola
      allow update: if request.auth != null
                    && resource.data.uidGestor == request.auth.uid
                    && request.resource.data.uidGestor == request.auth.uid
                    && request.resource.data.estado == 'pendiente'
                    && esGestorRegistrado(request.auth.uid);
      allow delete: if request.auth != null
                    && resource.data.uidGestor == request.auth.uid;
    }

    match /gestores/{uid} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.uid == uid;
    }

    function esGestorRegistrado(uid) {
      return exists(/databases/$(database)/documents/gestores/$(uid));
    }
  }
}
```

## 7. Reglas de Firebase Storage

Aplicar en Firebase Console → Storage → Reglas:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /perfiles/{uid}/{archivo} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.uid == uid;
    }
    match /eventos/{eventoId}/{archivo} {
      allow read: if true;
      allow write: if esDuenoDelEvento(eventoId);
    }

    // el evento debe existir en Firestore y ser de quien escribe o borra
    function esDuenoDelEvento(eventoId) {
      return request.auth != null
             && firestore.get(/databases/(default)/documents/eventos/$(eventoId)).data.uidGestor == request.auth.uid;
    }
  }
}
```

## 8. Categorías en Firestore

Crear la colección `categorias` con documentos que tengan campo `nombre`:

```
categorias/
  teatro       → { "nombre": "Teatro" }
  musica       → { "nombre": "Música" }
  danza        → { "nombre": "Danza" }
  artes_visuales → { "nombre": "Artes Visuales" }
  literatura   → { "nombre": "Literatura" }
  cine         → { "nombre": "Cine" }
  folclore     → { "nombre": "Folclore" }
```

## 9. App Links (RF13) — assetlinks.json

Alojar en el servidor `https://culturapp.mx/.well-known/assetlinks.json`:

```json
[{
  "relation": ["delegate_permission/common.handle_all_urls"],
  "target": {
    "namespace": "android_app",
    "package_name": "com.culturapp",
    "sha256_cert_fingerprints": ["<SHA256 del keystore de release>"]
  }
}]
```

Obtener SHA256 con:
```bash
./gradlew signingReport
```

## 10. Nota sobre minSdk

El ERS especifica Android 5.0 (API 21), pero Firebase Auth 23.x requiere API 23 mínimo.
La app se configuró con `minSdk = 23` (Android 6.0, Marshmallow). El impacto es mínimo
dado que en 2026 los dispositivos Android 5/5.1 representan <0.5% del mercado.

## 11. Verificación final

```bash
# Compilar APK de debug
./gradlew assembleDebug

# Verificar App Link
adb shell am start -W -a android.intent.action.VIEW \
  -d "https://culturapp.mx/evento/TEST_ID" com.culturapp
```
