# Brain Arena server-authoritative scoring — production deployment

## Status

Deployed to the Namhohind Supabase project and published on the `main` website branch on 30 December 2026.

- Edge Function: `brain-arena-score`, ACTIVE, JWT verification enabled.
- Migration: `brain_arena_server_authoritative_scoring`, applied.
- Browser integration: `brain-arena-secure.js` is loaded by the Android Brain Arena loader in `index.html`.
- Direct client execution of `public.record_brain_arena_correct(text, integer)` remains revoked.
- Existing score rows were not deleted or rewritten.
- No paid branch, project or service was created.

## Architecture

- `supabase/migrations/20261230120000_brain_arena_server_authoritative_scoring.sql`
  - Creates `brain_arena_private.challenge_sessions`.
  - Enables RLS and denies direct access to `anon` and `authenticated`.
  - Adds service-role-only RPCs to issue one-time, expiring challenges and atomically award points after validation.
  - Enforces one-minute issuance throttling, expiry, minimum duration, one-time completion, per-user ownership and server-stored point values.
  - Stores expected answers only in the private schema.
- `brain-arena-secure.js`
  - Requests server-generated challenges and submits structured answers for the ten current game IDs.
  - Uses the public publishable key and the signed-in user's access token only.
- `supabase/functions/brain-arena-score/index.ts`
  - Requires a valid Supabase user access token and derives the user ID from Auth.
  - Issues server-generated challenge payloads and submits answers through service-role-only database RPCs.
  - Does not return expected answers to the browser.

## Verification completed

- Migration is present in the hosted migration history.
- Private challenge table exists with RLS enabled.
- `brain_arena_issue_challenge` and `brain_arena_complete_challenge` are executable by `service_role` only; neither `anon` nor `authenticated` can execute them.
- `record_brain_arena_correct` remains non-executable by `anon` and `authenticated`.
- `get_brain_arena_leaderboard` remains executable by signed-in users.
- Transactional SQL smoke tests passed for correct scoring, replay rejection, incorrect-answer rejection, foreign-user isolation and minimum-duration enforcement. Test writes were rolled back.
- The browser bundle was checked for service-role or secret-key material; none was found.
- Supabase Security Advisor was run. It reports the pre-existing signed-in SECURITY DEFINER leaderboard function and disabled leaked-password protection; no new issue was reported for the challenge RPCs.

## Limitations

- A separate Supabase staging database was not available, and local Docker/Supabase CLI were unavailable. Full interactive end-to-end testing of all ten games was therefore not performed.
- Reaction mode enforces a server-side minimum wait before accepting a tap, but it cannot prove millisecond-accurate human reaction latency from a browser client. Treat this as a timed completion challenge, not an anti-bot reaction-time benchmark.
- The existing leaderboard RPC is a SECURITY DEFINER function by design and remains a Security Advisor warning. It returns rank, player name, score and whether the row belongs to the signed-in user.
- A failed client request does not award points. Old scores remain intact.

## API contract

POST `/functions/v1/brain-arena-score`

Issue:
```json
{ "action": "issue", "game_id": "sequence", "level": 1 }
```

Submit:
```json
{ "action": "submit", "session_id": "<opaque-uuid>", "answer": { "value": 5 } }
```

The service-role credential is read only from the Edge Function environment. Never place it in browser code, Git, or chat.
