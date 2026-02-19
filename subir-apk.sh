#!/bin/bash
# Script para subir el APK a Supabase Storage usando curl

SUPABASE_URL="https://ywilkhfkuwhsjvojocso.supabase.co"
SUPABASE_KEY="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inl3aWxraGZrdXdoc2p2b2pvY3NvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTgwNjk5ODEsImV4cCI6MjA3MzY0NTk4MX0.QoFH7xBN9vYDZXAu_uOdUr8gHhCoFoW6Fz1SFSK5XuI"
BUCKET_NAME="app-updates"
FILE_NAME="crece-v1.0.apk"

echo "Subiendo $FILE_NAME a Supabase Storage..."

curl -X POST \
  "${SUPABASE_URL}/storage/v1/object/${BUCKET_NAME}/${FILE_NAME}" \
  -H "Authorization: Bearer ${SUPABASE_KEY}" \
  -H "Content-Type: application/vnd.android.package-archive" \
  --data-binary "@${FILE_NAME}"

echo ""
echo "✅ APK subido exitosamente!"
echo "URL pública: ${SUPABASE_URL}/storage/v1/object/public/${BUCKET_NAME}/${FILE_NAME}"
