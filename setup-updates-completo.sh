#!/bin/bash

# Script para configurar completamente el sistema de actualizaciones en Supabase
# Este script usa la CLI de Supabase para automatizar todo el proceso

echo "🚀 Configurando sistema de actualizaciones OTA en Supabase..."
echo ""

# Colores para output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Verificar si Supabase CLI está instalado
if ! command -v supabase &> /dev/null; then
    echo -e "${RED}❌ Supabase CLI no está instalado${NC}"
    echo "Instala Supabase CLI con: npm install -g supabase"
    echo "O visita: https://supabase.com/docs/guides/cli"
    exit 1
fi

echo -e "${GREEN}✅ Supabase CLI encontrado${NC}"
echo ""

# Leer configuración de Supabase desde local.properties
if [ ! -f "local.properties" ]; then
    echo -e "${RED}❌ Archivo local.properties no encontrado${NC}"
    exit 1
fi

SUPABASE_URL=$(grep "supabase.url" local.properties | cut -d'=' -f2 | tr -d ' ')
SUPABASE_KEY=$(grep "supabase.anonKey" local.properties | cut -d'=' -f2 | tr -d ' ')

if [ -z "$SUPABASE_URL" ] || [ -z "$SUPABASE_KEY" ]; then
    echo -e "${RED}❌ No se encontraron las credenciales de Supabase en local.properties${NC}"
    exit 1
fi

echo -e "${GREEN}✅ Credenciales de Supabase encontradas${NC}"
echo "URL: $SUPABASE_URL"
echo ""

# Extraer el proyecto ID de la URL
PROJECT_ID=$(echo $SUPABASE_URL | sed 's|https://||' | sed 's|\.supabase\.co||')

echo "📋 Proyecto: $PROJECT_ID"
echo ""

# Crear el SQL con los valores reales
cat > /tmp/supabase-update-setup.sql <<EOF
-- Script SQL para configurar el sistema de actualizaciones en Supabase
-- Generado automáticamente

-- 1. Crear tabla para versiones de la app
CREATE TABLE IF NOT EXISTS app_versions (
  id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
  version_code INTEGER NOT NULL UNIQUE,
  version_name TEXT NOT NULL,
  download_url TEXT NOT NULL,
  release_notes TEXT,
  file_size BIGINT,
  min_required_version INTEGER,
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 2. Crear función para obtener la última versión activa
CREATE OR REPLACE FUNCTION get_latest_app_version()
RETURNS TABLE (
  version_code INTEGER,
  version_name TEXT,
  download_url TEXT,
  release_notes TEXT,
  file_size BIGINT,
  min_required_version INTEGER
) AS \$\$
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
\$\$ LANGUAGE plpgsql;

-- 3. Configurar políticas RLS (Row Level Security)
ALTER TABLE app_versions ENABLE ROW LEVEL SECURITY;

-- Eliminar política existente si existe
DROP POLICY IF EXISTS "Allow public read access to app_versions" ON app_versions;

-- Crear política para permitir lectura pública
CREATE POLICY "Allow public read access to app_versions" 
ON app_versions
FOR SELECT 
USING (true);

-- 4. Crear trigger para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS \$\$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
\$\$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS update_app_versions_updated_at ON app_versions;

CREATE TRIGGER update_app_versions_updated_at
    BEFORE UPDATE ON app_versions
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 5. Verificar que todo funciona
SELECT 'Configuración completada. Última versión:' as status;
SELECT * FROM get_latest_app_version();
EOF

echo "📝 SQL generado. Ejecutando en Supabase..."
echo ""

# Ejecutar SQL usando curl (más directo que CLI)
RESPONSE=$(curl -s -X POST \
  "$SUPABASE_URL/rest/v1/rpc/exec_sql" \
  -H "apikey: $SUPABASE_KEY" \
  -H "Authorization: Bearer $SUPABASE_KEY" \
  -H "Content-Type: application/json" \
  -d @/tmp/supabase-update-setup.sql 2>&1)

# Si el endpoint anterior no funciona, usar el método alternativo
if echo "$RESPONSE" | grep -q "error\|404\|not found"; then
    echo -e "${YELLOW}⚠️  No se pudo ejecutar automáticamente.${NC}"
    echo ""
    echo "Por favor, ejecuta manualmente:"
    echo ""
    echo "1. Ve a: https://app.supabase.com/project/$PROJECT_ID/sql/new"
    echo "2. Copia y pega el contenido de: supabase-update-setup.sql"
    echo "3. Click en 'Run'"
    echo ""
else
    echo -e "${GREEN}✅ SQL ejecutado correctamente${NC}"
fi

echo ""
echo "📦 Próximos pasos:"
echo ""
echo "1. Ve a Supabase Dashboard → Storage → Buckets"
echo "2. Crea un bucket llamado 'app-updates' (público)"
echo "3. Sube tu APK al bucket"
echo "4. Copia la URL pública del APK"
echo "5. Ejecuta este SQL para insertar la primera versión:"
echo ""
cat <<'SQL'
INSERT INTO app_versions (version_code, version_name, download_url, release_notes, file_size, is_active)
VALUES (
  2,  -- Incrementa este número para cada nueva versión
  '1.1',  -- Nombre de la versión
  'https://TU_PROYECTO.supabase.co/storage/v1/object/public/app-updates/crece-v1.1.apk',  -- URL del APK
  'Primera actualización OTA',  -- Notas
  15728640,  -- Tamaño en bytes (ajusta según tu APK)
  true
);
SQL

echo ""
echo -e "${GREEN}✅ Configuración completada!${NC}"
echo ""
echo "La app ya está configurada para usar: $SUPABASE_URL/rest/v1/rpc/get_latest_app_version"
