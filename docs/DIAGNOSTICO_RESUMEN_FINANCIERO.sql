-- ============================================================
-- DIAGNÓSTICO: Resumen Financiero sin datos en la app Android
-- Ejecuta esto en Supabase → SQL Editor (como el mismo usuario/org que en la app)
-- ============================================================

-- 1) Tu usuario y organización (reemplaza TU_EMAIL por el email con el que inicias sesión en la app)
-- Si usas auth.users, el id lo puedes ver en Authentication → Users
SELECT 
  u.id AS user_id,
  u.email,
  p.organization_id AS profile_org_id,
  p.full_name,
  o.name AS org_name,
  o.owner_id
FROM auth.users u
LEFT JOIN public.user_profiles p ON p.user_id = u.id
LEFT JOIN public.organizations o ON o.id = p.organization_id
WHERE u.email = 'TU_EMAIL';  -- <-- Cambia por tu email

-- 2) ¿Estás en team_members? (necesario para que RLS permita leer organizations y ventas por org)
SELECT tm.organization_id, tm.role, tm.status
FROM public.team_members tm
JOIN auth.users u ON u.id = tm.user_id
WHERE u.email = 'TU_EMAIL';  -- <-- Cambia por tu email

-- 3) Cuántas ventas tiene tu organización (usa el organization_id del paso 1)
SELECT 
  COUNT(*) AS total_ventas,
  SUM(total) AS suma_total,
  MIN(created_at) AS primera_venta,
  MAX(created_at) AS ultima_venta
FROM public.ventas
WHERE organization_id = 'PEGA_AQUI_ORGANIZATION_ID';  -- <-- Pegar UUID de profile_org_id

-- 4) Ventas de los últimos 30 días (misma lógica que la app)
SELECT id, total, created_at, user_id
FROM public.ventas
WHERE organization_id = 'PEGA_AQUI_ORGANIZATION_ID'
  AND created_at >= (NOW() - INTERVAL '30 days')
ORDER BY created_at DESC
LIMIT 20;

-- 5) Egresos: órdenes facturadas y gastos del mes
SELECT 'ordenes_facturadas_hoy' AS tipo, COUNT(*), COALESCE(SUM(total),0)
FROM public.ordenes_compra
WHERE organization_id = 'PEGA_AQUI_ORGANIZATION_ID'
  AND estado = 'facturada'
  AND (updated_at::date = CURRENT_DATE OR created_at::date = CURRENT_DATE)
UNION ALL
SELECT 'gastos_variables_mes', COUNT(*), COALESCE(SUM(monto),0)
FROM public.gastos_variables
WHERE organization_id = 'PEGA_AQUI_ORGANIZATION_ID'
  AND fecha >= date_trunc('month', CURRENT_DATE)::date
  AND fecha <= (date_trunc('month', CURRENT_DATE) + INTERVAL '1 month - 1 day')::date
UNION ALL
SELECT 'gastos_fijos_activos', COUNT(*), COALESCE(SUM(monto),0)
FROM public.gastos_fijos
WHERE organization_id = 'PEGA_AQUI_ORGANIZATION_ID'
  AND activo = true;
