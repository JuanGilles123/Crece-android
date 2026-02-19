# Configuración del Sistema de Actualizaciones OTA

Este documento explica cómo configurar el servidor para las actualizaciones automáticas de la app Crece+.

## Opción 1: Usar Supabase Storage (Recomendado)

Ya que estás usando Supabase, esta es la opción más sencilla.

### Paso 1: Crear bucket en Supabase Storage

1. Ve a tu proyecto en Supabase Dashboard
2. Navega a **Storage** → **Buckets**
3. Crea un nuevo bucket llamado `app-updates` (público)
4. Configura las políticas RLS si es necesario

### Paso 2: Subir el APK

1. En el bucket `app-updates`, sube tu archivo APK
2. El nombre del archivo puede ser: `crece-v1.1.apk` o similar
3. Copia la URL pública del archivo (ejemplo: `https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.1.apk`)

### Paso 3: Crear tabla para información de versiones

Ejecuta este SQL en el SQL Editor de Supabase:

```sql
-- Crear tabla para versiones de la app
CREATE TABLE IF NOT EXISTS app_versions (
  id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
  version_code INTEGER NOT NULL UNIQUE,
  version_name TEXT NOT NULL,
  download_url TEXT NOT NULL,
  release_notes TEXT,
  file_size BIGINT,
  min_required_version INTEGER,
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Insertar versión inicial (ejemplo)
INSERT INTO app_versions (version_code, version_name, download_url, release_notes, file_size, is_active)
VALUES (
  2,
  '1.1',
  'https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.1.apk',
  'Nuevas características y correcciones de errores',
  15728640,
  true
);

-- Crear función para obtener la última versión activa
CREATE OR REPLACE FUNCTION get_latest_app_version()
RETURNS TABLE (
  version_code INTEGER,
  version_name TEXT,
  download_url TEXT,
  release_notes TEXT,
  file_size BIGINT,
  min_required_version INTEGER
) AS $$
BEGIN
  RETURN QUERY
  SELECT 
    av.version_code,
    av.version_name,
    av.download_url,
    av.release_notes,
    av.file_size,
    av.min_required_version
  FROM app_versions av
  WHERE av.is_active = true
  ORDER BY av.version_code DESC
  LIMIT 1;
END;
$$ LANGUAGE plpgsql;

-- Permitir acceso público (o ajusta según tus políticas RLS)
ALTER TABLE app_versions ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow public read access" ON app_versions
  FOR SELECT USING (true);
```

### Paso 4: Crear endpoint REST en Supabase

1. Ve a **Database** → **Functions**
2. Crea una nueva función Edge Function llamada `check-update`
3. O simplemente usa la URL REST de Supabase directamente

### Paso 5: Configurar la URL en la app

Actualiza `UpdateManager.kt` con la URL de tu función o endpoint:

```kotlin
// Opción A: Usar función Edge de Supabase
private const val UPDATE_CHECK_URL = "https://ywilkhfkuwhsjvojocso.supabase.co/functions/v1/check-update"

// Opción B: Usar REST API directamente (más simple)
private const val UPDATE_CHECK_URL = "https://ywilkhfkuwhsjvojocso.supabase.co/rest/v1/rpc/get_latest_app_version"
```

---

## Opción 2: Servidor Node.js Simple

Si prefieres un servidor propio, aquí tienes un ejemplo básico:

### Crear servidor (server.js)

```javascript
const express = require('express');
const cors = require('cors');
const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// Información de la última versión
const latestVersion = {
  versionCode: 2,
  versionName: "1.1",
  downloadUrl: "https://tu-dominio.com/apk/crece-v1.1.apk",
  releaseNotes: "Nuevas características y correcciones de errores",
  fileSize: 15728640, // bytes
  minRequiredVersion: null
};

// Endpoint para verificar actualizaciones
app.get('/api/update/check', (req, res) => {
  res.json(latestVersion);
});

// Servir archivos APK estáticos
app.use('/apk', express.static('apk'));

app.listen(PORT, () => {
  console.log(`Servidor de actualizaciones corriendo en puerto ${PORT}`);
});
```

### package.json

```json
{
  "name": "crece-update-server",
  "version": "1.0.0",
  "scripts": {
    "start": "node server.js"
  },
  "dependencies": {
    "express": "^4.18.2",
    "cors": "^2.8.5"
  }
}
```

### Desplegar

- **Heroku**: `git push heroku main`
- **Railway**: Conecta tu repo y despliega
- **Render**: Conecta tu repo y despliega
- **Vercel**: `vercel deploy`

---

## Opción 3: Usar GitHub Releases (Gratis)

1. Crea un repositorio privado o público
2. Sube tu APK como release en GitHub
3. Usa la API de GitHub para obtener la última versión

### Configurar UpdateManager para GitHub

```kotlin
suspend fun checkForUpdate(context: Context): UpdateInfo? = withContext(Dispatchers.IO) {
    try {
        // URL de la API de GitHub Releases
        val url = URL("https://api.github.com/repos/TU_USUARIO/TU_REPO/releases/latest")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
        connection.connectTimeout = 10000
        connection.readTimeout = 10000

        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val inputStream = connection.inputStream
            val reader = BufferedReader(InputStreamReader(inputStream))
            val response = reader.readText()
            reader.close()
            inputStream.close()

            // Parsear respuesta de GitHub
            val json = Json.parseToJsonElement(response)
            val tagName = json.jsonObject["tag_name"]?.jsonPrimitive?.content ?: ""
            val versionCode = tagName.replace("v", "").split(".").let { 
                it[0].toInt() * 100 + it.getOrNull(1)?.toIntOrNull() ?: 0 
            }
            val downloadUrl = json.jsonObject["assets"]?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("browser_download_url")?.jsonPrimitive?.content ?: ""
            val releaseNotes = json.jsonObject["body"]?.jsonPrimitive?.content

            val updateInfo = UpdateInfo(
                versionCode = versionCode,
                versionName = tagName,
                downloadUrl = downloadUrl,
                releaseNotes = releaseNotes
            )

            val currentVersion = getCurrentVersionCode(context)
            if (updateInfo.versionCode > currentVersion) {
                return@withContext updateInfo
            }
        }
        return@withContext null
    } catch (e: Exception) {
        android.util.Log.e(TAG, "Error checking for update", e)
        return@withContext null
    }
}
```

---

## Opción 4: Firebase Storage + Cloud Functions

Si usas Firebase:

1. Sube el APK a Firebase Storage
2. Crea una Cloud Function que devuelva la información de versión
3. Configura la URL en UpdateManager

---

## Recomendación

**Usa Supabase Storage** porque:
- ✅ Ya lo tienes configurado
- ✅ Gratis hasta cierto límite
- ✅ Fácil de configurar
- ✅ No necesitas servidor adicional
- ✅ Escalable

---

## Pasos rápidos con Supabase:

1. **Crear bucket**: Storage → Buckets → New bucket → `app-updates` (público)
2. **Subir APK**: Sube tu archivo `.apk` al bucket
3. **Crear tabla**: Ejecuta el SQL proporcionado arriba
4. **Insertar versión**: Inserta la información de tu nueva versión
5. **Configurar URL**: En `UpdateManager.kt`, usa:
   ```kotlin
   private const val UPDATE_CHECK_URL = "https://TU_PROYECTO.supabase.co/rest/v1/rpc/get_latest_app_version"
   ```
6. **Headers**: Agregar headers de autenticación si es necesario (ver código actualizado)

---

## Actualizar versión

Cuando tengas una nueva versión:

1. Incrementa `versionCode` en `app/build.gradle.kts`
2. Actualiza `versionName` en `app/build.gradle.kts`
3. Genera el APK firmado
4. Súbelo a Supabase Storage
5. Inserta un nuevo registro en la tabla `app_versions` con la nueva información

¡Listo! La app verificará automáticamente y mostrará la actualización.
