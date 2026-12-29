-- Brain Arena: server-authoritative challenge sessions.
-- This migration is intentionally staged in Git only. Do not apply to production
-- until the Edge Function and browser client integration have been tested together.

create schema if not exists brain_arena_private;

revoke all on schema brain_arena_private from public, anon, authenticated;
grant usage on schema brain_arena_private to service_role;

create table if not exists brain_arena_private.challenge_sessions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  game_id text not null check (game_id in (
    'sequence','memory','sudoku','pattern','logic',
    'math','reaction','chess','words','spatial'
  )),
  challenge jsonb not null,
  expected_answer jsonb not null,
  points integer not null check (points between 1 and 5),
  min_duration_ms integer not null default 0 check (min_duration_ms between 0 and 300000),
  issued_at timestamptz not null default now(),
  expires_at timestamptz not null,
  completed_at timestamptz,
  constraint challenge_expiry_after_issue check (expires_at > issued_at)
);

create index if not exists brain_arena_challenge_user_issued_idx on brain_arena_private.challenge_sessions(user_id, issued_at desc);
create index if not exists brain_arena_challenge_expiry_idx on brain_arena_private.challenge_sessions(expires_at);

alter table brain_arena_private.challenge_sessions enable row level security;
revoke all on brain_arena_private.challenge_sessions from public, anon, authenticated;
grant select, insert, update on brain_arena_private.challenge_sessions to service_role;

create or replace function public.brain_arena_issue_challenge(
  p_user_id uuid,
  p_game_id text,
  p_challenge jsonb,
  p_expected_answer jsonb,
  p_points integer default 1,
  p_min_duration_ms integer default 0
)
returns uuid
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_id uuid;
  v_recent integer;
begin
  if p_user_id is null then raise exception 'Authentication required'; end if;
  if p_game_id is null or p_game_id not in ('sequence','memory','sudoku','pattern','logic','math','reaction','chess','words','spatial') then
    raise exception 'Invalid game';
  end if;
  if jsonb_typeof(p_challenge) <> 'object' or jsonb_typeof(p_expected_answer) is null then
    raise exception 'Invalid challenge payload';
  end if;
  if p_points < 1 or p_points > 5 then raise exception 'Invalid points'; end if;
  if p_min_duration_ms < 0 or p_min_duration_ms > 300000 then raise exception 'Invalid duration'; end if;

  perform pg_advisory_xact_lock(hashtextextended(p_user_id::text, 0));
  delete from brain_arena_private.challenge_sessions where expires_at < now() - interval '1 day';

  select count(*) into v_recent
  from brain_arena_private.challenge_sessions
  where user_id = p_user_id and issued_at > now() - interval '1 minute';
  if v_recent >= 30 then raise exception 'Too many challenges; try again shortly'; end if;

  insert into brain_arena_private.challenge_sessions
    (user_id, game_id, challenge, expected_answer, points, min_duration_ms, expires_at)
  values
    (p_user_id, p_game_id, p_challenge, p_expected_answer, p_points, p_min_duration_ms, now() + interval '5 minutes')
  returning id into v_id;
  return v_id;
end;
$$;

create or replace function public.brain_arena_complete_challenge(
  p_session_id uuid,
  p_user_id uuid,
  p_answer jsonb
)
returns bigint
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_session brain_arena_private.challenge_sessions%rowtype;
  v_score bigint;
  v_answer_ok boolean;
begin
  if p_user_id is null then raise exception 'Authentication required'; end if;

  select * into v_session
  from brain_arena_private.challenge_sessions
  where id = p_session_id and user_id = p_user_id
  for update;

  if not found then raise exception 'Challenge not found'; end if;
  if v_session.completed_at is not null then raise exception 'Challenge already completed'; end if;
  if now() > v_session.expires_at then raise exception 'Challenge expired'; end if;
  if extract(epoch from (now() - v_session.issued_at)) * 1000 < v_session.min_duration_ms then
    raise exception 'Challenge completed too quickly';
  end if;

  if v_session.game_id = 'chess' then
    v_answer_ok := (p_answer ? 'destination')
      and exists (
        select 1
        from jsonb_array_elements_text(v_session.expected_answer->'allowedDestinations') as allowed(value)
        where allowed.value = p_answer->>'destination'
      );
  else
    v_answer_ok := p_answer is not distinct from v_session.expected_answer;
  end if;
  if not coalesce(v_answer_ok, false) then raise exception 'Incorrect answer'; end if;

  update brain_arena_private.challenge_sessions
  set completed_at = now()
  where id = p_session_id;

  insert into public.brain_arena_scores(user_id, game_id, score, updated_at)
  values (p_user_id, v_session.game_id, v_session.points, now())
  on conflict (user_id, game_id) do update
    set score = public.brain_arena_scores.score + excluded.score,
        updated_at = now()
  returning score into v_score;

  return v_score;
end;
$$;

revoke all on function public.brain_arena_issue_challenge(uuid,text,jsonb,jsonb,integer,integer) from public, anon, authenticated;
revoke all on function public.brain_arena_complete_challenge(uuid,uuid,jsonb) from public, anon, authenticated;
grant execute on function public.brain_arena_issue_challenge(uuid,text,jsonb,jsonb,integer,integer) to service_role;
grant execute on function public.brain_arena_complete_challenge(uuid,uuid,jsonb) to service_role;
