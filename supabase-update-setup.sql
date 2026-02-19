-- Script SQL para configurar el sistema de actualizaciones en Supabase
-- Ejecuta este script en el SQL Editor de Supabase Dashboard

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

-- 3. Configurar políticas RLS (Row Level Security)
ALTER TABLE app_versions ENABLE ROW LEVEL SECURITY;

-- Política para permitir lectura pública (ajusta según tus necesidades)
CREATE POLICY "Allow public read access to app_versions" 
ON app_versions
FOR SELECT 
USING (true);

-- 4. Insertar versión de ejemplo (OPCIONAL - puedes hacerlo después cuando tengas el APK)
-- IMPORTANTE: Descomenta y actualiza estos valores cuando tengas tu APK listo
-- INSERT INTO app_versions (
--   version_code, 
--   version_name, 
--   download_url, 
--   release_notes, 
--   file_size, 
--   is_active
-- ) VALUES (
--   2,  -- Incrementa este número para cada nueva versión
--   '1.1',  -- Nombre de la versión
--   'https://ywilkhfkuwhsjvojocso.supabase.co/storage/v1/object/public/app-updates/crece-v1.1.apk',  -- URL del APK en Supabase Storage
--   'Nuevas características y correcciones de errores',  -- Notas de la versión
--   15728640,  -- Tamaño del archivo en bytes (calcula el tamaño real de tu APK)
--   true  -- Activar esta versión
-- ) ON CONFLICT (version_code) DO NOTHING;

-- 5. Crear trigger para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_app_versions_updated_at
    BEFORE UPDATE ON app_versions
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 6. Verificar que todo funciona
SELECT * FROM get_latest_app_version();
