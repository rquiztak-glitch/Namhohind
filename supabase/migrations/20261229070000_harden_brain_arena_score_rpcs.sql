-- Brain Arena RPC hardening.
create schema if not exists private;
-- SECURITY DEFINER is intentional here: students must submit scores without
-- receiving direct INSERT/UPDATE access to the leaderboard tables. Both RPCs
-- are restricted to authenticated callers and use an empty search_path.

create table if not exists private.brain_arena_daily_limits (
  user_id uuid not null references auth.users(id) on delete cascade,
  game_id text not null check (game_id in (
    'sequence','memory','sudoku','pattern','logic',
    'math','reaction','chess','words','spatial'
  )),
  score_date date not null default (timezone('utc', now())::date),
  points_awarded integer not null default 0 check (points_awarded >= 0),
  last_awarded_at timestamptz,
  primary key (user_id, game_id, score_date)
);

alter table private.brain_arena_daily_limits enable row level security;
revoke all on table private.brain_arena_daily_limits from public, anon, authenticated;

create or replace function public.record_brain_arena_correct(
  p_game_id text,
  p_points integer default 1
)
returns bigint
language plpgsql
security definer
set search_path = ''
as $function$
declare
  v_user_id uuid := auth.uid();
  v_new_score bigint;
  v_limit_points integer;
begin
  if v_user_id is null then
    raise exception 'Please sign in to save leaderboard points'
      using errcode = '42501';
  end if;

  if p_game_id is null or p_game_id not in (
    'sequence','memory','sudoku','pattern','logic',
    'math','reaction','chess','words','spatial'
  ) then
    raise exception 'Invalid game' using errcode = '22023';
  end if;

  -- Only the point values used by the current game client are accepted.
  if p_points not in (1, 5) then
    raise exception 'Invalid points' using errcode = '22023';
  end if;

  -- Server-enforced per-user/per-game daily ceiling and a short minimum interval
  -- between accepted score events (kept below the Memory Match reveal delay). A client cannot choose another user_id.
  insert into private.brain_arena_daily_limits
    (user_id, game_id, score_date, points_awarded, last_awarded_at)
  values
    (v_user_id, p_game_id, (timezone('utc', now())::date), p_points, now())
  on conflict (user_id, game_id, score_date) do update
    set points_awarded = private.brain_arena_daily_limits.points_awarded + excluded.points_awarded,
        last_awarded_at = now()
    where private.brain_arena_daily_limits.points_awarded + excluded.points_awarded <= 100
      and (
        private.brain_arena_daily_limits.last_awarded_at is null
        or private.brain_arena_daily_limits.last_awarded_at <= now() - interval '350 milliseconds'
      )
  returning points_awarded into v_limit_points;

  if v_limit_points is null then
    raise exception 'Score limit reached. Please continue playing later.'
      using errcode = '22023';
  end if;

  insert into public.brain_arena_scores (user_id, game_id, score, updated_at)
  values (v_user_id, p_game_id, p_points, now())
  on conflict (user_id, game_id) do update
    set score = public.brain_arena_scores.score + excluded.score,
        updated_at = now()
  returning score into v_new_score;

  return v_new_score;
end;
$function$;

-- The leaderboard only needs a display name and score. Do not return internal
-- user UUIDs to every authenticated leaderboard viewer.
drop function if exists public.get_brain_arena_leaderboard(text);

create function public.get_brain_arena_leaderboard(p_game_id text)
returns table (
  rank bigint,
  player_name text,
  score bigint,
  is_me boolean
)
language sql
stable
security definer
set search_path = ''
as $function$
  with ranked as (
    select
      s.user_id,
      coalesce(nullif(trim(p.full_name), ''), 'Namhohind Player') as player_name,
      s.score,
      row_number() over (order by s.score desc, s.updated_at asc, s.user_id) as pos
    from public.brain_arena_scores as s
    left join public.profiles as p on p.id = s.user_id
    where s.game_id = p_game_id
  )
  select r.pos, r.player_name, r.score, (r.user_id = auth.uid())
  from ranked as r
  where r.pos <= 100
  order by r.pos;
$function$;

revoke all on function public.record_brain_arena_correct(text, integer) from public, anon;
grant execute on function public.record_brain_arena_correct(text, integer) to authenticated;

revoke all on function public.get_brain_arena_leaderboard(text) from public, anon;
grant execute on function public.get_brain_arena_leaderboard(text) to authenticated;
