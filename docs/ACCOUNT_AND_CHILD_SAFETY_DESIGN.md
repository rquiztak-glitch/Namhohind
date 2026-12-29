# Namhohind Account & Child-Safety Implementation Design
Date: 30 December 2026
Repository: rquiztak-glitch/Namhohind
Status: Design proposal — not yet implemented

## 1. Product decision
Namhohind's educational resources remain open to learners of every age. Do not add a minimum age gate to public learning content. Account creation and personal-data processing are separate from access to public educational material.

For a learner under 18, account creation and any processing of the learner's personal data must be held until the applicable verifiable parent/lawful-guardian consent requirements have been satisfied. Do not treat a simple unchecked/checked "I have permission" box, or an unverified parent email typed by the child, as sufficient verification.

This is a technical design proposal, not a legal opinion. Before release, confirm the exact verification method, exemptions, notices and recordkeeping against the DPDP Act, Rules and current official guidance with qualified Indian privacy counsel.

## 2. Current verified state
The current website's account flow is inconsistent with the published policy:
- Signup form requires DOB and Indian mobile number.
- Signup JavaScript rejects missing DOB/mobile and rejects users under 12.
- The DOB input is dynamically limited to 12+.
- `loadAccount()` treats missing DOB or phone as an incomplete profile.
- Database constraint `profiles_minimum_age_12` rejects DOBs under 12.
- The profile table permits phone and DOB to be NULL, so the UI/JavaScript are stricter than the schema.
- Google OAuth currently creates/authenticates the user before the profile-completion step; therefore a guardian-consent gate must be designed before allowing a minor's personal data to be created/processed, not added as a checkbox after signup.
- The Android native callback also loads the account immediately after Google OAuth. Any new gate must cover website and Android, not just the web form.
- The published Privacy Policy and Terms say educational access has no minimum age, while also disclosing that guardian consent is not currently verified.

## 3. Target user journeys

### A. Public learner (any age)
1. Open Namhohind and browse public educational material without an account.
2. No DOB, phone, address or other personal details are required for public reading.
3. Clearly label account-only features (saved progress, personalized history, leaderboard identity) so learners know when sign-in is needed.

### B. Adult account holder (18+)
1. Start account creation through Google OAuth.
2. Complete a minimal profile. Name may be sourced from Google; DOB and phone should not be mandatory unless a specific feature has a documented need.
3. Show a concise privacy notice and obtain any consent required for the relevant processing.
4. Allow access to account features after server-side validation.

### C. Learner under 18
1. Keep public learning access available without signup.
2. Start an account request through a parent/lawful guardian flow.
3. Present a clear notice to the parent/guardian describing the child's data, purposes, processors, retention, rights and how to withdraw consent.
4. Verify the parent/lawful guardian using a method that satisfies the applicable statutory rules. Do not assume email OTP alone is sufficient without legal verification.
5. Only after successful verification, create/link the child's account and record the consent evidence.
6. Provide a way for the parent/guardian to review/withdraw consent and request account/data deletion.
7. If verification fails, expires or is withdrawn, do not activate or continue the child account's personal-data features. Preserve public learning access.

## 4. Proposed backend model (design only)
Use a dedicated, access-restricted consent workflow. Do not expose consent evidence or parent contact details through public REST policies.

Suggested entities (final names and columns to be decided after reviewing current migrations):
- `guardian_consent_requests`: opaque request ID, status, expiry, purpose/notice version, child account request reference, created/updated timestamps.
- `guardian_consent_evidence`: consent request reference, verification method/provider reference, verification result, verified timestamp, notice version and minimal audit evidence. Avoid storing identity documents or full identity numbers unless legally required and explicitly approved.
- `guardian_relationships`: child user ID, guardian reference, active/withdrawn state, consent scope and timestamps. Store the minimum necessary information.
- `privacy_notice_versions`: version, effective date, notice text/hash and locale.
- Optional append-only audit events for creation, verification, withdrawal and deletion requests.

Security requirements:
- Enable RLS and deny public/anonymous access to consent tables.
- Use server-side Edge Functions for state transitions; never accept a client-supplied `verified=true`.
- Validate request expiry, one-time tokens, replay attempts and rate limits server-side.
- Keep service-role credentials server-side only.
- Ensure guardian consent cannot be attached to a different child account or reused for another purpose.
- Log only the minimum operational evidence and protect logs from public access.
- Design withdrawal and deletion as first-class flows.

## 5. Signup and profile changes
After the consent workflow is approved and implemented:
- Remove the 12-year minimum-age check from the product logic only when the verified guardian pathway is live and tested.
- Replace the current age-only check with an age/consent state machine.
- Keep DOB optional unless the final, reviewed age-assurance process requires it. If DOB is required for age assurance, explain why and restrict access to it.
- Make phone optional in the signup and account completion flow. Keep format validation only when a phone number is supplied.
- Do not make profile address, PIN code, father name or education details compulsory.
- Update `loadAccount()` so a missing optional field never forces a user back into signup.
- Update the Android app's OAuth callback and account-state handling to use the same server-authoritative consent state.
- Ensure all account-only APIs reject a minor account without active verified consent, even if the front-end is bypassed.

## 6. Brain Arena scoring hardening (separate security workstream)
Current RPC `record_brain_arena_correct(p_game_id, p_points)` accepts a client-supplied point value and adds it to the user's score. A signed-in user can call the RPC directly and repeatedly submit valid values without proving a correct answer.

Target design:
- Server issues a short-lived, single-use game session/challenge.
- Client submits the answer and opaque session identifier, not a points value.
- Server validates the answer, game ID, session owner, expiry and replay status.
- Server computes points internally and writes the score.
- Add rate limits and abuse monitoring.
- Keep leaderboard output minimal and avoid exposing private profile fields.
- Test direct RPC abuse, replay, invalid game IDs, cross-user session use and score inflation before deployment.

Do not simply revoke the current RPC or change it to SECURITY INVOKER without first updating the game client and testing the full scoring flow; that could break Brain Arena.

## 7. Profile photo storage decision
Current Supabase bucket `profile-photos` is public and has a public SELECT policy. Audit found zero objects in the bucket and zero profile avatar URLs, and the current website UI says profile photos are not collected.

Recommended decision: remove the unused photo feature and bucket only after checking the Android source and account-deletion Edge Function for references. If any dependency remains, make the bucket private and use owner-scoped access. Never delete the bucket as an isolated production action before dependency review.

## 8. Test plan (release blocker)
Test in a non-production environment:
- Public learning pages remain usable without signup at every age.
- Adult account creation and login work on web and Android.
- Minor account cannot be activated without verified guardian consent.
- Consent cannot be forged by editing browser requests or calling REST endpoints directly.
- Expired, replayed, mismatched and withdrawn consent is rejected.
- Optional DOB/phone/address fields can remain blank without blocking account access where permitted.
- Existing adult accounts and learning history are preserved.
- Existing Android deep-link callback and session refresh continue to work.
- Account deletion removes all linked child/guardian relationship and learning data according to the approved retention policy.
- Screen-reader, keyboard and mobile usability for guardian flow.
- RLS tests prove that one learner cannot view another learner's consent/profile/learning data.

## 9. Rollout sequence
1. Confirm the consent verification method and notices with qualified counsel.
2. Inspect Android source, current migrations, OAuth provider settings, SMTP/email delivery and deletion function dependencies.
3. Build the consent workflow in a separate development environment and add database/RLS tests.
4. Implement web and Android account-state changes together.
5. Conduct security and regression testing.
6. Update Privacy Policy and Terms to describe the actual live process (not a planned feature).
7. Release gradually, monitor failed verification and support requests, and keep public learning access unaffected.

## 10. Explicit non-actions in this phase
This document does not modify production signup, OAuth, database constraints, RLS, storage buckets, Auth settings, Edge Functions, user records or the live website. Those changes must follow the above design and test gates.
