# Instrucciones para Subir el APK Beta a Supabase Storage

## APK Generado
- **Archivo**: `crece-v1.0-beta.apk`
- **Versión**: 1.0-beta (versionCode: 1)
- **Tamaño**: ~18 MB

## Pasos para Subir el APK:

### Opción 1: Desde el Dashboard de Supabase (Recomendado)

1. Ve a [Supabase Dashboard - Storage](https://app.supabase.com/project/ywilkhfkuwhsjvojocso/storage/buckets/app-updates)
2. Click en el bucket **app-updates**
3. Click en **Upload file**
4. Selecciona el archivo `crece-v1.0-beta.apk` desde `/Users/juanjosegilarbelaez/Documents/Android/`
5. Click en **Upload**
6. Una vez subido, click derecho en el archivo → **Copy public URL**
7. La URL será: `https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.0-beta.apk`

### Opción 2: Usando el Cliente de Supabase (Programático)

Si tienes acceso desde código, puedes usar:

```kotlin
import com.example.crece.data.SupabaseClient
import java.io.File

suspend fun uploadApk() {
    val apkFile = File("/Users/juanjosegilarbelaez/Documents/Android/crece-v1.0-beta.apk")
    val bucket = SupabaseClient.client.storage.from("app-updates")
    
    bucket.upload("crece-v1.0-beta.apk", apkFile.readBytes()) {
        upsert = true
    }
    
    val publicUrl = bucket.publicUrl("crece-v1.0-beta.apk")
    println("URL: $publicUrl")
}
```

## Verificar que Funciona

Una vez subido el APK, la versión ya está registrada en la base de datos con:
- **versionCode**: 1
- **versionName**: "1.0-beta"
- **download_url**: (se actualizará automáticamente cuando subas el APK)
- **is_active**: true

La app verificará automáticamente al iniciar y mostrará el diálogo de actualización si hay una versión más nueva disponible.

## Próximos Pasos para la Versión 1.0 Oficial

Cuando estés listo para lanzar la versión oficial:

1. Actualiza `build.gradle.kts`:
   ```kotlin
   versionCode = 2
   versionName = "1.0"
   ```

2. Genera el nuevo APK:
   ```bash
   ./gradlew assembleRelease
   ```

3. Sube el APK como `crece-v1.0.apk` al bucket

4. Inserta la nueva versión en la BD:
   ```sql
   INSERT INTO app_versions (
     version_code, 
     version_name, 
     download_url, 
     release_notes, 
     file_size, 
     is_active
   ) VALUES (
     2,
     '1.0',
     'https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.0.apk',
     'Versión oficial 1.0 de Crece+',
     [TAMAÑO_DEL_APK_EN_BYTES],
     true
   );
   ```

5. Opcionalmente, desactiva la versión beta:
   ```sql
   UPDATE app_versions SET is_active = false WHERE version_code = 1;
   ```
