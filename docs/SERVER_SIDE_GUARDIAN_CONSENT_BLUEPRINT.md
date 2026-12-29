# Server-Side Guardian Consent Architecture — Implementation Blueprint

Date: 2026-12-30
Repository: rquiztak-glitch/Namhohind
Related PR: #10
Status: design blueprint only; not production implementation

## 1. Purpose and non-negotiable boundaries

This blueprint defines the server-side shape of a guardian-consent gate for account features. It does not select a verification vendor, decide legal sufficiency, or authorize production changes.

- Public learning pages and resources remain accessible to all ages without an account.
- Do not create an authenticated child account or enable account-linked personal-data processing until the legally reviewed verification and consent path is complete, where required.
- A browser checkbox, client-side age field, local-storage flag, or Android preference is never proof of guardian consent.
- The server is the sole authority for verification and consent state.
- Collect the minimum data needed; do not retain identity documents or raw verification material unless a reviewed legal/security requirement specifically requires it.
- Do not make DOB, phone, address, or profile photo mandatory for general learning.

## 2. Proposed lifecycle

1. Visitor chooses an account-only feature. Public learning remains available as an alternative.
2. A server endpoint creates a short-lived onboarding intent with an unpredictable identifier and expiry. It stores no child profile and does not create a Supabase Auth user.
3. The selected, legally reviewed verification provider performs the required age/guardian verification and consent ceremony. Provider selection and the exact evidence model are release blockers.
4. Provider sends a signed server-to-server webhook. The Edge Function verifies signature, timestamp, event identity, replay protection, and provider transaction binding.
5. Server records only the minimum outcome and audit metadata. It must not trust a browser-supplied success flag.
6. If the approved policy says guardian consent is required, the server marks the intent eligible only after verification and consent are both confirmed. If not, the adult path must also rely on a legally reviewed age-assurance method rather than a self-declared client value.
7. Only then may the account-creation continuation be issued. The continuation is short-lived, single-use, bound to the intent and OAuth transaction, and exchanged server-side.
8. On every protected account operation, server-side authorization checks the current consent/eligibility state. Pending, failed, expired, withdrawn, or revoked states deny account-only processing.
9. Consent withdrawal disables protected account processing and starts the approved deletion/retention workflow. Public learning remains available.

Important: the existing Google OAuth flow creates an authenticated session before profile completion. It must be redesigned so the precondition is satisfied before the child account is created. Merely adding a consent form after OAuth is not an acceptable implementation.

## 3. State model

Suggested states for an onboarding intent:

- `created`: short-lived intent exists; no Auth user or child profile.
- `verification_pending`: provider transaction started.
- `verified_adult`: adult route accepted by the approved age-assurance policy.
- `guardian_consent_pending`: child route; guardian verification/consent not complete.
- `consent_confirmed`: provider-backed guardian verification and consent completed.
- `denied`: verification or consent failed.
- `expired`: intent or verification window expired.
- `withdrawn`: consent withdrawn; protected account access disabled.

Only server functions may transition states. Transitions must be monotonic where practical, audited, and idempotent. A replayed webhook or continuation token must not create another account or reactivate a withdrawn consent.

## 4. Minimal data model (proposal only)

Keep these records in a non-exposed schema, for example `private`, not in a public Data API schema.

### onboarding_intents
- id (random UUID)
- token_hash (hash only; never store bearer token in plaintext)
- created_at, expires_at
- state
- provider_key (configured provider identifier, not a secret)
- provider_transaction_id (unique, nullable until created)
- policy_version
- oauth_transaction_hash (bind to OAuth state/nonce; never store raw secrets)
- consumed_at

### consent_records
- id
- onboarding_intent_id
- subject_user_id (nullable until account creation)
- state
- purpose_code and notice_version
- provider_key and provider_reference
- guardian relationship category only if required by reviewed policy
- verified_at, consented_at, withdrawn_at, expires_at
- created_at, updated_at

### consent_audit_events
- id
- consent_record_id / onboarding_intent_id
- event_type
- event_time
- source (server/provider/admin)
- provider_event_id (unique for replay protection)
- minimal outcome code
- no raw ID documents, full payment data, or unnecessary personal information

Avoid storing guardian identity documents, full DOB, or guardian contact data by default. Any exception needs documented necessity, access controls, retention period, deletion behavior, and legal/privacy approval.

## 5. Server API contract (illustrative; not deployed)

- `POST /functions/v1/onboarding-intent`: creates a short-lived intent; rate-limited and abuse-protected.
- `POST /functions/v1/guardian-verification-start`: server starts the configured provider transaction; returns only provider-approved redirect/session data.
- `POST /functions/v1/guardian-provider-webhook`: verifies provider signature and idempotently updates state.
- `POST /functions/v1/onboarding-continue`: validates a single-use intent and issues a short-lived continuation bound to OAuth state.
- `GET /functions/v1/account-eligibility`: returns a minimal eligibility result for the signed-in user; never exposes provider evidence.
- `POST /functions/v1/consent-withdrawal`: authenticated, verified flow to withdraw consent and disable protected processing.

These are conceptual route names, not existing deployed functions. Use current Supabase Edge Function conventions and documentation when implementation begins.

## 6. Authorization and database safeguards

- Put authoritative consent state in a private schema or otherwise inaccessible table; do not expose it directly through the browser Data API.
- Revoke broad `PUBLIC`, `anon`, and `authenticated` privileges on internal tables. Grant only the narrowly required server role.
- Avoid `SECURITY DEFINER` unless unavoidable. If used, isolate it in a non-exposed schema, pin `search_path`, validate caller identity and arguments, and restrict EXECUTE explicitly.
- Do not authorize from `raw_user_meta_data` or client-editable profile columns.
- Protected Edge Functions must derive the signed-in user from a verified JWT and check server-side consent state on each sensitive action.
- If app metadata claims are used as a cache, treat them as stale until refreshed; the database state remains authoritative.
- RLS on any exposed consent-related table must deny anonymous reads and prevent users from reading or changing another user's records.
- Do not allow clients to INSERT, UPDATE, or DELETE consent state directly.
- Add unique constraints for provider event IDs and provider transaction IDs; use transactions/locking for single-use continuation consumption.

## 7. Account deletion, withdrawal, and retention

Before implementation, define with counsel:
- what records must be deleted immediately;
- what minimal proof/audit record may be retained and for how long;
- how guardian withdrawal affects an existing child account;
- whether a child can later re-enter through a new consent ceremony;
- how account deletion handles consent records without breaking audit integrity.

Update the existing account-deletion Edge Function in the same reviewed release as any new tables. Test deletion idempotency, partial failures, and removal of linked learning data. Do not add consent tables without matching deletion/retention behavior.

## 8. Required abuse and security tests

- No Auth user or child profile exists after creating an onboarding intent.
- Expired, denied, pending, or withdrawn intent cannot continue OAuth or create an account.
- Forged webhook signature is rejected.
- Duplicate/replayed webhook is idempotent and cannot change a terminal state incorrectly.
- Continuation token is single-use, short-lived, hash-stored, and bound to the expected OAuth transaction.
- One user's session cannot inspect or mutate another user's consent state.
- Client changes to DOB, metadata, local storage, or API payload cannot grant eligibility.
- Provider outage or timeout fails closed for account-only child processing but leaves public learning available.
- Consent withdrawal disables protected operations promptly.
- Account deletion removes or retains each consent record exactly according to the approved policy.
- Web and Android have identical server-authoritative outcomes, including cold-start, callback replay, logout, and account switching.

## 9. Decisions required before coding

1. Identify the non-production Supabase project/branch. Do not create a paid branch or project until the organization ID and exact cost are reviewed and separately approved.
2. Select a guardian/age verification provider or method only after reviewing India availability, legal sufficiency, security, privacy terms, data residency, evidence minimization, retention, and webhook guarantees.
3. Obtain qualified India DPDP/legal and privacy review of age assurance, guardian relationship, notice, consent, withdrawal, and retention.
4. Confirm whether the product needs child accounts at all. Public learning without login may satisfy the educational goal while avoiding unnecessary child account data.
5. Approve the exact data model, threat model, and account deletion policy.

## 10. Explicit non-actions

No provider was selected or contacted. No credentials, secrets, or verification evidence were created. No Supabase schema, RLS, Auth setting, Storage policy, Edge Function, user data, website runtime, or Android runtime was changed. No legal-compliance claim is made. This is a design blueprint only.


## 11. India legal timing and verification-method clarification (reviewed 30 Dec 2026)

The official commencement notification G.S.R. 843(E), dated 13 November 2025, schedules DPDP Act sections 3–5, sections 6(1)–(8) and (10), sections 7–10, and related provisions to commence eighteen months after publication. On that notified schedule, section 9 is due to commence on 13 May 2027. The DPDP Rules, 2025 notification G.S.R. 846(E) separately schedules Rules 3, 5–16, 22 and 23 to commence eighteen months after publication; Rule 10 is therefore also scheduled for 13 May 2027. This date is calculated from the Gazette's commencement clauses and is not a statement that those provisions are already in force on 30 December 2026. Re-check for later amendments, corrigenda, or commencement notifications before launch.

Rule 10's text identifies two routes for checking that the person presenting as parent is an adult: reliable identity/age details already available to the Data Fiduciary, or identity/age details voluntarily provided by the person or through a virtual token mapped to those details and issued by an authorised entity. Its definition includes a Digital Locker service provider as specified in the Rule. This does not mean every KYC, OTP, Aadhaar, PAN, or commercial identity-verification vendor automatically qualifies. Do not treat a provider as legally sufficient merely because it can perform age checks.

### Provider/method screening position

- **Digital Locker / DigiLocker route:** a plausible route to investigate because Rule 10 expressly refers to verified details or tokens made available by a Digital Locker service provider. Before adoption, confirm the exact provider's notified/authorised status, supported parent flow, token semantics, permitted purpose, integration terms, data minimisation, and legal interpretation with counsel.
- **Other authorised-entity / virtual-token route:** potentially viable only if the issuer meets the Rule's definition and can provide verifiable adult identity/age evidence and a suitable consent flow. Obtain documentary proof of authority and legal review.
- **Commercial KYC / OTP / document-upload vendor:** do not assume it is sufficient. It may be usable only if the exact legal route, issuer authority, evidence, consent capture, and contractual obligations are established.
- **Self-declaration, checkbox, email link, SMS OTP alone, or a parent-entered date of birth:** not accepted as the verification solution in this design unless counsel confirms a specific compliant evidence basis; an OTP by itself establishes control of a channel, not necessarily adult status or parent relationship.

The Act's Section 9 and Rule 10 commencement schedule is not a reason to rush an unverified vendor into production. Build and test the technical architecture in a non-production environment, and obtain a written India-specific legal/privacy review before enabling child account creation or processing.
