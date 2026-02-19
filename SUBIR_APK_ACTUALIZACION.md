# Subir APK para probar actualizaciones

## Corrección aplicada (importante)

Se corrigió un error en el sistema de actualizaciones:
- **Problema**: La API de Supabase devuelve los campos en `snake_case` (`version_code`, `download_url`, etc.) pero la app esperaba `camelCase`, por lo que fallaba el parsing y nunca se mostraba el diálogo de actualización.
- **Solución**: Se añadieron `@SerialName` en `UpdateInfo` y se cambió la llamada a RPC a POST.

## Estado actual
- **App instalada en dispositivo**: versionCode 1 (1.0-beta)
- **APK generado para subir**: versionCode 2 (1.0.1)
- **Archivo**: `app/build/outputs/apk/debug/app-debug.apk` (~26 MB)

## Pasos para probar actualizaciones

### 1. Subir el APK a Supabase Storage

1. Ve a [Supabase Dashboard → Storage](https://app.supabase.com/project/ywilkhfkuwhsjvojocso/storage/buckets)
2. Si no existe el bucket `app-updates`, créalo como **público**
3. Entra al bucket `app-updates` → **Upload file**
4. Sube el archivo:  
   `app/build/outputs/apk/debug/app-debug.apk`  
   (puedes renombrarlo a `crece-v1.0.1.apk` al subir)
5. Copia la **URL pública** del archivo. Ejemplo:  
   `https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.0.1.apk`

### 2. Registrar la versión en la base de datos

En Supabase → **SQL Editor**, ejecuta:

```sql
-- Desactivar versión anterior (opcional)
UPDATE app_versions SET is_active = false WHERE version_code = 1;

-- Insertar nueva versión
INSERT INTO app_versions (
  version_code,
  version_name,
  download_url,
  release_notes,
  file_size,
  is_active
) VALUES (
  2,
  '1.0.1',
  'https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/app-debug.apk',
  'Correcciones: Plan Gratuito, registro por pasos, pantalla empleados, corrección de errores visuales.',
  27647061,
  true
);
```

Sustituye `PEGA_AQUI_LA_URL_DEL_APK` por la URL que copiaste en el paso 1.

### 3. Probar en el dispositivo

1. La app instalada (v1) verificará actualizaciones al iniciar
2. Si todo está configurado bien, debería aparecer el diálogo "Actualización disponible"
3. Pulsa "Actualizar ahora" para descargar e instalar la v1.0.1

## Verificar la API

Puedes probar la función antes de abrir la app:

```bash
curl "https://ywilkhfkuwhsjvojocso.supabase.co/rest/v1/rpc/get_latest_app_version" \
  -H "apikey: TU_ANON_KEY" \
  -H "Authorization: Bearer TU_ANON_KEY"
```

Debe devolver un JSON con `version_code: 2` y la `download_url`.
