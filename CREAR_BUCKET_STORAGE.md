# Crear Bucket de Storage en Supabase

## Pasos para crear el bucket `app-updates`:

1. Ve a tu proyecto en [Supabase Dashboard](https://app.supabase.com/project/ywilkhfkuwhsjvojocso)
2. Click en **Storage** en el menú lateral
3. Click en **Buckets**
4. Click en **New bucket**
5. Configuración:
   - **Name**: `app-updates`
   - **Public bucket**: ✅ Marca esta casilla (IMPORTANTE)
   - **File size limit**: Puedes dejarlo en blanco o poner un límite (ej: 100 MB)
   - **Allowed MIME types**: Puedes dejarlo en blanco o agregar `application/vnd.android.package-archive`
6. Click en **Create bucket**

## Una vez creado el bucket:

Cuando tengas un APK listo para distribuir:

1. Ve a **Storage** → **Buckets** → **app-updates**
2. Click en **Upload file**
3. Selecciona tu archivo APK
4. Opcional: Renómbralo a algo descriptivo como `crece-v1.1.apk`
5. Click en **Upload**
6. Una vez subido, click en el archivo
7. Copia la **Public URL** (ejemplo: `https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.1.apk`)

## Insertar versión en la base de datos:

Una vez que tengas la URL del APK, ejecuta este SQL (puedo hacerlo por ti si me das la información):

```sql
INSERT INTO app_versions (
  version_code, 
  version_name, 
  download_url, 
  release_notes, 
  file_size, 
  is_active
) VALUES (
  2,  -- Incrementa este número para cada nueva versión
  '1.1',  -- Nombre de la versión
  'TU_URL_DEL_APK_AQUI',  -- URL que copiaste del paso anterior
  'Nuevas características y correcciones de errores',  -- Notas de la versión
  15728640,  -- Tamaño del archivo en bytes (reemplaza con el tamaño real)
  true  -- Activar esta versión
);
```

## Verificar que funciona:

Puedes probar la API directamente:

```bash
curl "https://ywilkhfkuwhsjvojocso.supabase.co/rest/v1/rpc/get_latest_app_version" \
  -H "apikey: TU_ANON_KEY" \
  -H "Authorization: Bearer TU_ANON_KEY"
```

O simplemente espera a que la app verifique automáticamente al iniciar.
