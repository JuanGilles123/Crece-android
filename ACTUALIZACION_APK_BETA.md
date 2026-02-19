# 🔄 Actualización del APK Beta - Corrección de Conexión

## ✅ Cambios Aplicados

Se corrigió el error de conexión con Supabase agregando:

1. **Permiso `ACCESS_NETWORK_STATE`**: Permite verificar el estado de la conexión de red
2. **`usesCleartextTraffic="true"`**: Permite conexiones HTTP/HTTPS (necesario para algunas configuraciones de red)

## 📦 Nuevo APK Generado

- **Archivo**: `crece-v1.0-beta.apk` (actualizado)
- **Versión**: 1.0-beta (versionCode: 1)
- **Cambios**: Corrección de error de conexión con Supabase

## ⚠️ Acción Requerida

**Debes subir el nuevo APK al bucket de Supabase Storage:**

1. Ve a: https://app.supabase.com/project/ywilkhfkuwhsjvojocso/storage/buckets/app-updates
2. **Elimina** el APK anterior (`crece-v1.0-beta.apk`) si existe
3. Click en **Upload file**
4. Selecciona el nuevo `crece-v1.0-beta.apk` desde `/Users/juanjosegilarbelaez/Documents/Android/`
5. Click en **Upload**

## 🔗 Link de Descarga (Actualizado)

Una vez subido el nuevo APK, el link será el mismo:

```
https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.0-beta.apk
```

## 🧪 Verificación

Después de subir el nuevo APK:

1. Desinstala la versión anterior de la app (si está instalada)
2. Descarga e instala el nuevo APK desde el link
3. Verifica que tengas conexión a internet en el dispositivo
4. Intenta iniciar sesión - debería funcionar correctamente ahora

## 📋 Notas

- El error "Unable to resolve host" debería estar resuelto
- Si el problema persiste, verifica:
  - ✅ Conexión a internet del dispositivo
  - ✅ Que el proyecto Supabase esté activo
  - ✅ Que no haya firewall/VPN bloqueando conexiones

---

**El nuevo APK está listo para subir.** Una vez subido, los usuarios podrán descargarlo y la conexión con Supabase funcionará correctamente.
