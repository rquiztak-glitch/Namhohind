# Namhohind Local Schema Inventory — Read-only Baseline

Date: 2026-12-30
Repository: https://github.com/rquiztak-glitch/Namhohind
Production Supabase project: qrgbwqujgbkknhhvohvs

## Scope and safety

This inventory was produced from read-only repository inspection and read-only Supabase metadata/catalog queries. No production DDL, DML, Auth configuration, RLS policy, Storage policy, Edge Function, or user data was changed. No production user records or personal data were exported.

## Repository baseline

- Default branch: main.
- The recursive main-branch tree contains no `supabase/` directory, no checked-in migration files, and no Supabase CLI configuration.
- Android source exists at `android/app/src/main/java/in/namhohind/app/MainActivity.java`.
- The web application is a large single-file `index.html`.

## Live database baseline

- 18 public base tables were found: `profiles`, `exam_states`, `exam_categories`, `examinations`, `exam_subjects`, `exam_chapters`, `exam_topics`, `learning_notes`, `learning_questions`, `learning_assessments`, `assessment_questions`, `question_attempts`, `topic_progress`, `question_bookmarks`, `note_bookmarks`, `assessment_attempts`, `assessment_answers`, and `brain_arena_scores`.
- RLS is enabled on all 18 public tables returned by the metadata inspection.
- 10 applied migrations are recorded in the hosted migration history:
  - 20261219175208 student_auth_and_admin_profiles
  - 20261219182802 add_student_date_of_birth
  - 20261219185943 validate_profile_dob_and_indian_mobile
  - 20261219191052 expand_student_profiles_and_avatar_storage
  - 20261219191417 profile_photo_storage_bucket_and_policies
  - 20261219192017 add_profile_location_fields
  - 20261219203909 create_exam_learning_engine
  - 20261219211031 publish_bihar_police_constable_workspace
  - 20261222230517 brain_arena_global_leaderboards
  - 20261227094425 security_fix_role_leaderboard_and_fk_indexes

## Confirmed implementation mismatches and risks

1. `profiles.date_of_birth` currently has a database check that rejects dates younger than 12 years. The website also sets the DOB maximum to 12 years ago and rejects users under 12 in `saveRegistration()`.
2. `loadAccount()` treats missing phone or DOB as an incomplete profile and blocks normal account view. `saveRegistration()` requires both a valid Indian mobile number and DOB. This conflicts with the product requirement that DOB and mobile be optional and that children must not be excluded from public learning.
3. The current profile schema allows nullable phone and DOB, but the DOB check constraint still enforces a minimum age. UI and database behavior must be changed together in a reviewed implementation.
4. Supabase security checks report the Auth leaked-password protection setting as disabled.
5. Supabase security checks report two callable SECURITY DEFINER functions: `get_brain_arena_leaderboard(text)` and `record_brain_arena_correct(text, integer)`. The latter accepts client-supplied points (currently range-limited to 1–10) and increments the user's score. This is a score-integrity risk. Do not revoke or replace it in isolation; first implement and test a compatible server-authoritative scoring flow.
6. `get_brain_arena_leaderboard` is also SECURITY DEFINER and returns player identifiers, display names and scores. Review its intended public visibility and least-privilege execution grants before changing it.

## Existing server functions

- `delete-my-account`: ACTIVE, version 7, JWT verification enabled.
- `verify-turnstile`: ACTIVE, version 7, JWT verification enabled.

## Local baseline plan (not yet performed)

1. Obtain a schema-only export or reviewed schema dump from the existing project, without exporting production user data.
2. Reconstruct the initial local migration from that exact baseline; do not invent table definitions from partial snippets and do not create an empty placeholder migration.
3. Recreate the schema in a local Supabase stack only, then run a clean local reset and verification.
4. Add synthetic test identities and test data only. Never copy production profiles, emails, phone numbers, DOBs, or learning history into local seed data.
5. Only after local reproducibility is proven, prepare separate code and migration changes for review. Do not push or apply them to production without explicit approval.

## Verification limitations

This is a static/read-only inventory. It does not prove runtime behavior, Android device behavior, legal compliance, or successful local-stack startup. No local Supabase stack or Docker runtime was started in this phase.
