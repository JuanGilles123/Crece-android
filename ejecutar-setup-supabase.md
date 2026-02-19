# 🚀 Ejecutar Setup de Actualizaciones en Supabase

## Opción 1: Usando el Dashboard de Supabase (Más Fácil)

### Paso 1: Ejecutar SQL
1. Ve a: https://app.supabase.com/project/ywilkhfkuwhsjvojocso/sql/new
2. Abre el archivo `supabase-update-setup.sql` de este proyecto
3. Copia TODO el contenido
4. Pégalo en el editor SQL de Supabase
5. Click en **Run** (o presiona Cmd/Ctrl + Enter)

### Paso 2: Crear Bucket de Storage
1. Ve a: https://app.supabase.com/project/ywilkhfkuwhsjvojocso/storage/buckets
2. Click en **New bucket**
3. Nombre: `app-updates`
4. Marca **Public bucket** ✅
5. Click **Create bucket**

### Paso 3: Subir APK (cuando tengas uno)
1. En el bucket `app-updates`, click **Upload file**
2. Selecciona tu APK
3. Renómbralo: `crece-v1.1.apk`
4. Click **Upload**
5. Click en el archivo y copia la **Public URL**

### Paso 4: Insertar Primera Versión
Ejecuta este SQL en Supabase (reemplaza la URL con la que copiaste):

```sql
INSERT INTO app_versions (version_code, version_name, download_url, release_notes, file_size, is_active)
VALUES (
  2,
  '1.1',
  'https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.1.apk',
  'Primera actualización OTA',
  15728640,  -- Ajusta según el tamaño real de tu APK
  true
);
```

### Paso 5: Verificar
Ejecuta este SQL para verificar:

```sql
SELECT * FROM get_latest_app_version();
```

Debería devolver la versión que acabas de insertar.

---

## Opción 2: Usando Script Automático (Requiere Supabase CLI)

Si tienes Supabase CLI instalado:

```bash
chmod +x setup-updates-completo.sh
./setup-updates-completo.sh
```

---

## ✅ Verificar que Funciona

### Desde la terminal:
```bash
curl "https://ywilkhfkuwhsjvojocso.supabase.co/rest/v1/rpc/get_latest_app_version" \
  -H "apikey: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inl3aWxraGZrdXdoc2p2b2pvY3NvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTgwNjk5ODEsImV4cCI6MjA3MzY0NTk4MX0.QoFH7xBN9vYDZXAu_uOdUr8gHhCoFoW6Fz1SFSK5XuI" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inl3aWxraGZrdXdoc2p2b2pvY3NvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTgwNjk5ODEsImV4cCI6MjA3MzY0NTk4MX0.QoFH7xBN9vYDZXAu_uOdUr8gHhCoFoW6Fz1SFSK5XuI"
```

### Desde el navegador:
Abre esta URL (reemplaza con tu API key si es necesario):
```
https://ywilkhfkuwhsjvojocso.supabase.co/rest/v1/rpc/get_latest_app_version?apikey=TU_API_KEY
```

---

## 📝 Notas Importantes

1. **El código ya está configurado** - No necesitas cambiar nada en `UpdateManager.kt`
2. **La URL se genera automáticamente** desde `BuildConfig.SUPABASE_URL`
3. **Solo necesitas** ejecutar el SQL y crear el bucket
4. **Cuando tengas una nueva versión**, solo inserta un nuevo registro en `app_versions`

---

## 🔄 Proceso para Nueva Versión

1. Genera tu APK firmado
2. Súbelo a `app-updates` bucket
3. Ejecuta:
```sql
INSERT INTO app_versions (version_code, version_name, download_url, release_notes, file_size, is_active)
VALUES (3, '1.2', 'URL_DEL_NUEVO_APK', 'Notas de la versión', TAMAÑO_EN_BYTES, true);
```
4. Actualiza `versionCode` en `build.gradle.kts`

¡Listo! La app verificará automáticamente.
