# Brain Arena server-authoritative scoring — staged implementation

## Status

This is an isolated GitHub staging branch. No Edge Function was deployed and no new schema was applied to the hosted database. The only hosted change so far is the separately approved revocation of direct execution on `public.record_brain_arena_correct(text, integer)`; leaderboard reads remain enabled.

## What is staged here

- `supabase/migrations/20261230120000_brain_arena_server_authoritative_scoring.sql`
  - Creates a non-exposed `brain_arena_private.challenge_sessions` table.
  - Enables RLS and denies access to `anon` and `authenticated`.
  - Adds service-role-only RPCs to issue one-time, expiring challenges and atomically award points after validation.
  - Enforces one-minute issuance throttling, expiry, minimum duration, one-time completion, per-user ownership and server-stored point values.
  - Stores expected answers only in the private schema.
- `brain-arena-secure.js` plus the loader update in `index.html`
  - Replaces the legacy browser-generated questions with server-issued challenges for the ten game IDs and submits structured answers.
  - Keeps the existing leaderboard read flow and uses the public publishable key only.
- `supabase/functions/brain-arena-score/index.ts`
  - Requires a valid Supabase user access token and derives the user ID from Auth rather than trusting a user ID supplied by the browser.
  - Issues server-generated challenge payloads and accepts answer submissions through service-role-only database RPCs.
  - Does not return the expected answer to the browser.
  - Includes challenge generation for all ten current game IDs.

## Important: not yet production-ready

The legacy `brain-arena.js` remains as the UI bootstrap, but the staged `index.html` loader now loads `brain-arena-secure.js` after it; the secure script overrides the game entry points and uses server-issued challenges. This integration is staged in Git only and has not been run against a real disposable Supabase database. Do not merge or deploy until the end-to-end verification gates below pass.

The staged browser integration maps the current games as follows:
- sequence, pattern, logic, math and spatial: render server-issued prompts/options and submit the selected/typed answer;
- memory: submit the completed matched-index pairs;
- sudoku: submit the completed 81-cell grid;
- reaction: obtain server timing challenges and submit after the server-enforced delay;
- chess: submit one server-approved destination;
- words: submit the selected cell paths for each found word.

The chess validator accepts only a destination included in the server-held allowed-destination list. The words and memory validators compare the submitted path/pair structures with server-held expected structures.

## Staging and verification constraints

- A separate Supabase staging database is not currently available. Supabase database branching can incur charges, so it is deliberately not used under the user's ₹0 budget.
- Docker/Supabase CLI are not available in the connected execution environment, so local Supabase integration tests cannot be run here.
- This branch can be reviewed without changing the live site. Before any production migration or Edge Function deployment, the full browser integration must be completed and tested against a disposable local database or a separately approved no-cost staging environment.
- Do not merge/deploy this staged implementation as a completed scoring system until all verification gates pass.
- Never place a service-role key in browser code, Git, or chat.

## API contract

POST `/functions/v1/brain-arena-score`

Issue:
```json
{ "action": "issue", "game_id": "sequence", "level": 1 }
```

Response:
```json
{ "session_id": "<opaque-uuid>", "game_id": "sequence", "challenge": { "values": [1, 2, 3, 4, null], "options": [5, 6, 7, 8] } }
```

Submit:
```json
{ "action": "submit", "session_id": "<opaque-uuid>", "answer": { "value": 5 } }
```

The response contains only acceptance and the resulting score. The service-role credential is read only from the Edge Function environment.

## Verification still required

1. Apply the migration only to an isolated disposable database.
2. Test unauthenticated calls, expired/foreign/replayed session IDs, incorrect answers, too-fast reaction submissions, invalid game IDs and challenge rate limits.
3. Test each of the ten game answer formats end-to-end.
4. Verify the browser bundle contains no service-role or secret key.
5. Run Supabase Security Advisor and confirm that only the Edge Function's server-side role can execute the challenge RPCs.
6. Only after those checks, request approval for the production migration and deployment.
