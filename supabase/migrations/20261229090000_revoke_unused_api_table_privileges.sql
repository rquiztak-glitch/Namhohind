-- Reduce unused table privileges exposed to API roles.
-- RLS does not apply to TRUNCATE, and API roles do not need REFERENCES or
-- TRIGGER privileges. Keep existing data-operation grants; row access remains
-- governed by each table's RLS policies.

revoke truncate, references, trigger
on all tables in schema public
from public, anon, authenticated;
