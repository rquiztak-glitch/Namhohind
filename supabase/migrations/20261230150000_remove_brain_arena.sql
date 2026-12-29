-- Remove Brain Arena database objects.
-- Destructive data impact: deletes all rows in public.brain_arena_scores.
-- Audit before preparation found 8 score rows and 0 challenge session rows.
-- Take and verify a database backup before applying this migration.
-- This migration is intentionally prepared in source control only; it has not been applied.

begin;

drop function if exists public.get_brain_arena_leaderboard(text);
drop function if exists public.record_brain_arena_correct(text, integer);
drop function if exists public.brain_arena_issue_challenge(uuid, text, jsonb, jsonb, integer, integer);
drop function if exists public.brain_arena_complete_challenge(uuid, uuid, jsonb);

drop table if exists public.brain_arena_scores;
drop table if exists brain_arena_private.challenge_sessions;
drop schema if exists brain_arena_private;

commit;
