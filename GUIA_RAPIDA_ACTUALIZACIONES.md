# Guía Rápida: Configurar Actualizaciones OTA

## 🚀 Configuración en 5 minutos con Supabase

### Paso 1: Crear bucket en Supabase Storage
1. Ve a tu proyecto en [Supabase Dashboard](https://app.supabase.com)
2. Click en **Storage** → **Buckets**
3. Click en **New bucket**
4. Nombre: `app-updates`
5. Marca **Public bucket**
6. Click **Create bucket**

### Paso 2: Subir tu APK
1. En el bucket `app-updates`, click **Upload file**
2. Selecciona tu archivo APK (ej: `app-release.apk`)
3. Renómbralo a algo descriptivo: `crece-v1.1.apk`
4. Click **Upload**
5. Click en el archivo y copia la **Public URL**

### Paso 3: Ejecutar SQL en Supabase
1. Ve a **SQL Editor** en Supabase
2. Abre el archivo `supabase-update-setup.sql` de este proyecto
3. **IMPORTANTE**: Reemplaza `TU_PROYECTO` con tu proyecto real (ej: `ywilkhfkuwhsjvojocso`)
4. Reemplaza la URL del APK con la que copiaste en el paso anterior
5. Ejecuta el script completo

### Paso 4: Configurar la app Android
1. Abre `app/src/main/java/com/example/crece/util/UpdateManager.kt`
2. Busca la línea con `UPDATE_CHECK_URL`
3. Reemplázala con:
   ```kotlin
   private const val UPDATE_CHECK_URL = "https://TU_PROYECTO.supabase.co/rest/v1/rpc/get_latest_app_version"
   ```
4. Reemplaza `TU_PROYECTO` con tu proyecto (ej: `ywilkhfkuwhsjvojocso`)

### Paso 5: Probar
1. Compila la app con `versionCode = 1` en `build.gradle.kts`
2. Instala la app en tu dispositivo
3. En Supabase, inserta una versión con `versionCode = 2`:
   ```sql
   INSERT INTO app_versions (version_code, version_name, download_url, release_notes, file_size, is_active)
   VALUES (2, '1.1', 'TU_URL_DEL_APK', 'Primera actualización', 15728640, true);
   ```
4. Abre la app → Debería aparecer el diálogo de actualización

---

## 📝 Cuando tengas una nueva versión

### 1. Generar APK firmado
```bash
./gradlew assembleRelease
# O desde Android Studio: Build → Generate Signed Bundle / APK
```

### 2. Subir APK a Supabase Storage
- Ve a Storage → app-updates
- Sube el nuevo APK con nombre: `crece-v1.2.apk` (o la versión que corresponda)

### 3. Actualizar la base de datos
```sql
-- Desactivar versión anterior (opcional)
UPDATE app_versions SET is_active = false WHERE version_code = 2;

-- Insertar nueva versión
INSERT INTO app_versions (version_code, version_name, download_url, release_notes, file_size, is_active)
VALUES (
  3,  -- Incrementa el número
  '1.2',  -- Nueva versión
  'https://TU_PROYECTO.supabase.co/storage/v1/object/public/app-updates/crece-v1.2.apk',
  'Nuevas características: ...',
  15728640,  -- Tamaño real del APK en bytes
  true
);
```

### 4. Actualizar build.gradle.kts
```kotlin
versionCode = 3  // Debe coincidir con la base de datos
versionName = "1.2"
```

---

## 🔍 Verificar que funciona

### Probar manualmente la API:
```bash
curl "https://TU_PROYECTO.supabase.co/rest/v1/rpc/get_latest_app_version" \
  -H "apikey: TU_ANON_KEY" \
  -H "Authorization: Bearer TU_ANON_KEY"
```

Debería devolver:
```json
[
  {
    "version_code": 2,
    "version_name": "1.1",
    "download_url": "https://...",
    "release_notes": "...",
    "file_size": 15728640,
    "min_required_version": null
  }
]
```

---

## ⚠️ Troubleshooting

### El diálogo no aparece
- Verifica que `versionCode` en la BD sea mayor que el de la app
- Revisa los logs: `adb logcat | grep UpdateManager`
- Verifica que la URL esté correcta

### Error al descargar
- Verifica que el bucket sea público
- Verifica que la URL del APK sea accesible
- Revisa permisos de almacenamiento

### Error al instalar
- En Android 8.0+, el usuario debe permitir "Instalar apps desconocidas"
- Verifica que el APK esté firmado correctamente
- Verifica que FileProvider esté configurado correctamente

---

## 📚 Más información

Ver `CONFIGURACION_ACTUALIZACIONES.md` para opciones alternativas y configuración avanzada.
