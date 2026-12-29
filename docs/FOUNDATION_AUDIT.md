# Namhohind Foundation Audit
Date: 30 December 2026
Repository: rquiztak-glitch/Namhohind
Audit branch: improvement/foundation-audit

## Scope
Read-only review of the current website source and the connected Supabase project's schema, RLS policies, storage metadata, edge functions, migrations, and Supabase security/performance/health findings. No production database settings, data, or users were changed during this audit.

## Executive summary
The platform has a useful starting foundation: the public learning content is structured, the Supabase project is healthy, all inspected public tables have RLS enabled, and student-owned learning records use owner-scoped policies. The next work should focus on making the actual account flow match the published privacy promises, tightening security-sensitive endpoints, and replacing demo learning experiences with real, verifiable learning features.

## Priority 0 — resolve before broadening account access

### 1. Signup conflicts with the published policy
- `index.html` currently marks date of birth and mobile number as required.
- The registration function rejects missing DOB/mobile and rejects DOBs indicating age below 12.
- The database has a `profiles_minimum_age_12` check constraint.
- `loadAccount()` treats missing DOB or phone as an incomplete profile.
- The Privacy Policy and Terms now describe DOB/mobile/address as optional and educational access as open to all ages.
- The current signup flow does not verify parental/guardian consent.

**Recommendation:** keep educational resources open without requiring an account. Before enabling accounts for under-18 users, design and test a real verifiable parent/guardian consent workflow, with server-side enforcement. Do not simply remove the age checks or replace consent with an unchecked checkbox. After that workflow is ready, update the front end and database constraint together so DOB/mobile remain optional as promised.

### 2. Profile-photo storage is still publicly exposed
- Supabase has a `profile-photos` bucket marked public.
- A public SELECT policy exists on its storage objects.
- Current website UI does not collect profile photos.
- Audit count: 0 objects in the bucket and 0 profile rows with an avatar URL.

**Recommendation:** confirm the product decision to not support profile photos, then remove the unused bucket and related policies, or make storage private if the feature is retained. Since no objects currently exist, this can be cleaned up with low migration risk, but it must be coordinated with the account deletion edge function and any Android code before removal.

## Priority 1 — security hardening

### 3. Supabase Auth leaked-password protection is disabled
Supabase's security checks report `auth_leaked_password_protection` as a warning. Enable it if the project's plan supports the feature; otherwise document the plan limitation and use strong password/MFA controls where applicable. Google OAuth is currently the visible website sign-in method, so verify which Auth providers are enabled before changing settings.

### 4. Brain Arena score endpoint trusts client-supplied points
- `record_brain_arena_correct(p_game_id, p_points)` is SECURITY DEFINER and callable by authenticated users.
- The function checks that points are between 1 and 10, but does not independently verify the game answer or award amount.
- A signed-in user can call the RPC directly and submit repeated arbitrary point values, bypassing the intended game UI.
- `get_brain_arena_leaderboard` intentionally returns top player names/scores to signed-in users and also uses SECURITY DEFINER.

**Recommendation:** redesign score submission so the server validates an answer/session and calculates points. Do not accept the score amount as trusted client input. Review leaderboard fields and public display names. Keep SECURITY DEFINER only where justified, with a fixed empty search_path, fully schema-qualified references, and narrowly scoped EXECUTE grants.

### 5. Multiple permissive SELECT policies
Supabase reports 11 instances of multiple permissive authenticated SELECT policies on exam-content tables and profiles. This is primarily a policy-maintenance/performance warning, not proof of a data leak. Review overlapping admin/read policies and consolidate only after regression tests.

## Priority 2 — product quality and growth

### 6. Tests page contains demo-only behavior
- `tests.html` has test definitions with demo-sized question sets.
- Results explicitly say they are demo results and are not saved to real student performance.
- Several test cards advertise tests as available even though the content is a limited demo.

**Recommendation:** label demo tests honestly, then connect real assessment tables and server-side scoring before presenting tests as production test series. Ensure answer keys are not exposed to clients before submission.

### 7. Courses page is largely a coming-soon catalogue
`courses.html` describes lessons and mock tests as being prepared and marks the course catalogue as coming soon.

**Recommendation:** publish a small number of complete, quality-controlled courses first rather than expanding empty catalogue cards. Each course should have syllabus/source verification, real lessons/notes, and linked assessments.

### 8. Content verification and trust
The database includes verification/content status fields for examinations. Use a consistent editorial process: source official notifications/syllabi, record the source and verification date, and distinguish official facts from preparation material.

### 9. Duplicate test HTML files
The repository contains `tests.html`, `tests (1).html`, and `tests (2).html`. Their purpose and inbound links should be checked before deleting or redirecting either duplicate.

## Positive findings
- Supabase project status is ACTIVE_HEALTHY.
- All inspected tables in the public schema have RLS enabled.
- Profile SELECT policies are owner/admin scoped.
- Student learning progress, bookmarks, question attempts, and assessment attempts use user ownership policies.
- The public education content policies expose only published records (with admin access separately).
- Health checks returned no warnings at the time of audit.

## Recommended implementation order
1. Map account lifecycle and confirm all age/data processing paths (web and Android).
2. Design a verifiable guardian-consent process and server-side enforcement before enabling child accounts.
3. Reconcile signup UI, database constraints, Privacy Policy, and Terms; keep DOB/mobile/address optional.
4. Remove or privatize unused profile-photo storage after confirming no dependencies.
5. Harden Brain Arena score submission and review SECURITY DEFINER functions.
6. Review RLS overlaps and run access-control regression tests.
7. Replace demo test results with real persisted assessment attempts and safe answer-key handling.
8. Launch a few complete courses and build a repeatable content-verification workflow.
9. Run mobile, accessibility, performance, SEO, and Android regression tests.

## Important deployment note
This branch is an audit artifact only. No production Supabase schema, policies, Auth settings, edge functions, user data, or live website files have been modified by this audit. Implement changes in small reviewed pull requests and verify them before merging to `main`.
