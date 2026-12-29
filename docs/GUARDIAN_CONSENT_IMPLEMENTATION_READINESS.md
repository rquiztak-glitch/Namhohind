# Guardian Consent Implementation Readiness

Date: 30 December 2026
Repository: rquiztak-glitch/Namhohind
Branch: improvement/guardian-consent-readiness

## Purpose
Prepare the next implementation phase without changing production behavior. The account and child-safety design and Android integration audit are separate open pull requests. This note identifies prerequisites and safe implementation order.

## Current verified environment position
- The connected Supabase project is the production project: `qrgbwqujgbkknhhvohvs`.
- No Supabase development branches currently exist.
- A Supabase development branch can incur hourly compute and other usage charges. Do not create one without cost review and approval.
- The public website and Android app share the website account lifecycle. Both must consume the same server-authoritative consent state.
- No guardian verification provider or method has been selected or validated for applicable Indian legal requirements.
- Existing account and child-safety changes remain design-only; no production signup, schema, RLS, Auth, storage, Edge Function, or user-data changes are included here.

## Release-blocking prerequisites
1. **Non-production database:** provision or identify a separate development/staging Supabase environment. Never test schema or consent mutations against production.
2. **Verification method:** select a guardian-verification method after legal/privacy review. Document what is verified, evidence retained, retention period, withdrawal path, and failure/retry handling. A checkbox, self-declared age, or client-side flag is not verifiable consent.
3. **Consent policy:** approve age-band handling, guardian relationship representation, notice language, purpose-specific consent, withdrawal, and deletion behavior. Keep public educational content available without login.
4. **Data minimization:** DOB, mobile, address, and profile photo must not become mandatory merely to access learning. Collect only information strictly required for the approved account/consent workflow.
5. **Server authority:** consent status, verification outcome, expiry, and withdrawal must be written and enforced server-side. Client, browser storage, and Android local preferences must never be authoritative.
6. **Account lifecycle:** map OAuth callback, profile creation, pending consent, approved access, rejected/expired/withdrawn states, logout, account deletion, and re-consent.
7. **Android parity:** ensure WebView receives the same account/consent state as the website; test cold/warm OAuth callback, replay/expiry, account switching, and untrusted-origin bridge isolation.

## Proposed implementation sequence
### Phase A — environment and verification design
- Confirm the non-production project and its access controls.
- Review the chosen verification provider's current capabilities, security, privacy terms, India availability, and evidence model.
- Approve consent notices and lifecycle states with qualified legal/privacy review.
- Define a threat model and data-retention schedule.

### Phase B — server-side consent foundation
- Add minimal consent/guardian records and server-side state transitions in staging only.
- Add restrictive RLS and narrowly scoped server functions.
- Ensure no account-only personal-data processing is enabled while required consent is pending, rejected, expired, or withdrawn.
- Add audit events without storing unnecessary identity documents or sensitive evidence.

### Phase C — web account integration
- Wire OAuth and profile creation to the server-authoritative consent state.
- Make optional fields genuinely optional across UI, validation, and schema.
- Keep public learning routes usable without account creation.
- Add regression tests for adult, minor, missing DOB, and consent lifecycle cases.

### Phase D — Android integration
- Consume the same server state in WebView.
- Harden bridge exposure to first-party origin only.
- Validate OAuth state/nonce and one-time callback handling.
- Run emulator and physical-device tests before release.

### Phase E — controlled release
- Run RLS, deletion, access-control, privacy, and abuse tests in staging.
- Review migrations and Edge Functions.
- Deploy only after a separate production change review and explicit release approval.

## Minimum acceptance criteria
- Public learning works without login for all ages.
- No under-18 account personal-data processing is enabled until required guardian verification and consent are confirmed by the server.
- Client-side checkbox or local preference cannot grant access.
- Consent withdrawal and account deletion are enforced server-side and reflected in both web and Android.
- DOB, phone, and address remain optional unless a documented, legally reviewed purpose makes a specific field necessary.
- No child personal data or verification evidence is exposed by RLS, logs, analytics, or public storage.
- Brain Arena score hardening and profile-photo storage cleanup remain separate reviewed work items.
- Staging regression tests pass before any production migration or deployment.

## Explicit non-actions
This PR does not create a paid Supabase branch or project; select or contract a guardian-verification provider; alter production database schema, RLS, Auth settings, Storage, Edge Functions, or user records; change website or Android runtime behavior; or claim legal compliance.

## Decision needed before implementation
Implementation can begin only after a non-production Supabase environment is confirmed and the guardian-verification method and consent policy are approved. Until then, production changes risk either blocking legitimate learners or processing child personal data without required safeguards.
