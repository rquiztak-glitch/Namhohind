# Security Hardening — Stage 1 Findings and Safe Remediation Plan

Date: 2026-12-30
Repository: Namhohind
Scope: review of the connected production Supabase project using read-only inspection, plus a proposed remediation plan.

## Safety boundary

This document is a plan only. No production database, Auth settings, RLS policies, Storage policies, Edge Functions, user records, or live website/Android code were changed. A Supabase development branch could not be created because the connected plan reports that branching requires Pro or above. No plan upgrade was made.

## Confirmed observations

1. Supabase's security checks reported leaked-password protection disabled.
2. Supabase's security checks reported two callable SECURITY DEFINER functions for authenticated users:
   - public.get_brain_arena_leaderboard(text)
   - public.record_brain_arena_correct(text, integer)
3. The current record_brain_arena_correct implementation accepts p_points from the client, checks only that it is between 1 and 10, and adds it to the caller's score. A modified client can repeatedly submit the maximum allowed points. This is a score-integrity issue; it is not evidence of a child-data leak.
4. public.profiles has RLS enabled. The observed policies permit authenticated users to read and update their own profile; an admin policy permits the admin role to read all profiles. Policy definitions and admin helper implementation still require a complete review before any changes.
5. The profile-photos Storage bucket has a public SELECT policy. The bucket currently contains zero objects. Even with zero objects, public access should be removed or the bucket retired only after checking website/Android upload, display, and account-deletion dependencies.
6. public.profiles currently has a database check requiring date_of_birth to be at least 12 years before the current date. This conflicts with the stated product goal of learning access for all ages. It must not be removed until the signup flow and legally reviewed guardian-consent model are ready together.
7. RLS is enabled on the public tables inspected. This is positive but does not prove that every policy is least-privilege or that all data paths are protected.

## Priority remediation plan

### P0 — Protect personal profile data

- Keep public learning content accessible without an account wherever possible.
- Minimize personal data collection. DOB, phone, address, pincode, city, district, state, father/guardian name and profile photo must not be required merely to use public learning.
- Review all profile read/write paths, including admin access, exports, logs, analytics, and Edge Functions.
- Remove public profile-photo reads or retire the unused bucket only after checking client and deletion-function dependencies.
- Add automated policy tests proving user A cannot read/update user B's profile and anonymous users cannot read profiles.

### P0 — Make minor account onboarding safe

- Do not treat a checkbox or a post-login form as verifiable parental consent.
- Design a server-authoritative guardian verification flow before enabling accounts for children where required by applicable law.
- Keep public learning available to children without collecting account data.
- Review the implementation against applicable Indian DPDP requirements and rules with qualified legal counsel before launch. This document is not a legal compliance certification.

### P1 — Fix Brain Arena score integrity

- Replace client-submitted points with server-calculated scoring.
- Use server-issued, short-lived, single-use game challenges or equivalent replay-resistant proof.
- Ensure the RPC derives the user from auth.uid(), validates game/challenge state, and cannot be used to inflate scores.
- Keep the current RPC in place until the new flow is implemented and regression-tested; do not revoke it alone, as that may break the game.

### P1 — Auth hardening

- Enable leaked-password protection in Supabase Auth after confirming the setting and testing the sign-in/password-reset flows.
- Review OAuth redirect allowlists, email verification, rate limits, CAPTCHA/Turnstile behavior, and recovery flows.
- Verify Android WebView OAuth callback and native bridge trust boundaries separately.

## Required acceptance tests before production changes

- Anonymous visitor can access public learning without being asked for DOB, phone, address, or photo.
- A user cannot read or change another user's profile, bookmarks, progress, or attempts.
- Admin access is limited to the intended verified admin identity and minimum necessary fields.
- Public requests cannot list or fetch private profile data or profile-photo objects.
- Child account cannot become active until the guardian verification process is completed, where required.
- Replayed or forged Brain Arena requests cannot increase score.
- Account deletion removes the account's associated data, including any new guardian-consent records, according to the approved retention policy.
- Website and Android login, logout, account recovery, learning, tests, and Brain Arena pass regression tests.

## Next safe steps

1. Inspect website and Android code paths and the complete RLS/Storage/function dependencies.
2. Build changes on a free local/test setup and keep them in a GitHub pull request for review.
3. Do not apply database migrations, alter Auth settings, deploy Edge Functions, or change live Storage policies until the test plan passes and the owner explicitly approves the specific production change.

## Current stage result

Read-only security inspection completed. This file records confirmed findings and the safe implementation order. No production remediation has been applied yet.
