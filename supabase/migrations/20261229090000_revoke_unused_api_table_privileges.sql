-- Reduce unused table privileges exposed to API roles.
-- RLS does not apply to TRUNCATE, and API roles do not need REFERENCES or
-- TRIGGER privileges. Keep existing data-operation grants; row access remains
-- governed by each table's RLS policies.

revoke truncate, references, trigger
on all tables in schema public
from public, anon, authenticated;

-- Internal helpers are not API endpoints. Keep the admin predicate available
-- to authenticated RLS policy evaluation, but do not expose it to anonymous
-- callers. Trigger functions are invoked by PostgreSQL, not by API clients.
revoke all on function public.is_namhohind_admin() from public, anon;
grant execute on function public.is_namhohind_admin() to authenticated;
revoke all on function public.prevent_role_change() from public, anon, authenticated;
