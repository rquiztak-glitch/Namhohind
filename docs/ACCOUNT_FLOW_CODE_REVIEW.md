# Account Flow Code Review — Child Privacy and Android Parity

Date: 2026-12-30
Reviewed ref: main
Related PR: #10 (security/child-data-protection)

## Scope and safety

Static source review only. No production website, Android app, Supabase Auth, database, RLS, Storage, or Edge Function was changed. No live test account or child data was accessed. This review does not certify legal compliance.

## Confirmed website account-flow findings

### 1. Google OAuth creates the authentication session before profile completion

The website redirects to Supabase Google OAuth in signInWithGoogle(). The callback handler stores access and refresh tokens, derives the authenticated user from the access token, and then calls loadAccount(). Therefore, the current profile form is post-authentication. Adding a guardian checkbox to that form would not be a pre-account-creation consent gate.

### 2. Profile completion currently blocks on DOB and mobile number

loadAccount() treats missing full_name, phone, or date_of_birth as an incomplete profile and opens the completion form. saveRegistration() requires a valid Indian mobile number and DOB, and rejects users younger than 12. setDobLimit() also caps the date picker at a DOB corresponding to age 12.

The HTML marks DOB and phone inputs required. This is inconsistent with the product direction that DOB and mobile should be optional and that learning should be open to all ages.

### 3. Removing the frontend age check alone is unsafe

The connected production database has a DOB minimum-age constraint. Removing only the JavaScript check would produce inconsistent behavior and could fail at database write time. More importantly, making DOB optional or allowing under-12 DOBs does not implement verifiable guardian consent.

### 4. Admin dashboard displays student mobile numbers

loadStudents() queries full_name, phone, role, and created_at for all profiles and displays the mobile number in the admin student table. This is broader personal-data visibility than is necessary for a basic account roster. Any change must preserve the legitimate support workflow and admin authorization.

## Confirmed Android integration findings

- MainActivity loads the website in a WebView and receives the Google OAuth callback through the custom namhohind://auth/callback URI.
- The website's native callback handler stores the session and invokes loadAccount(), so the Android flow inherits the same post-OAuth profile gate and age/DOB/mobile requirements.
- MainActivity injects NamhohindDeviceLock and NamhohindExternal JavaScript interfaces into the WebView. Android's addJavascriptInterface API exposes an interface to page JavaScript broadly; it is not a per-origin permission boundary. The current WebView navigation policy keeps most external websites outside the WebView, but trusted origins include Google and Supabase subdomains. This bridge boundary needs a deliberate redesign and testing before treating the wrapper as isolated.
- The native app-lock bridge currently disables/clears local app-lock setup rather than verifying guardian consent. It must not be represented as parental verification.

## Safe implementation order

1. Design a pre-authentication age/guardian pathway that does not create an Auth user or persist child personal data before the required verifiable guardian consent is complete.
2. Keep public learning, tests and other non-account learning resources available without login wherever possible.
3. Choose and legally review a verifiable guardian method. Do not invent a checkbox-only or self-attested email flow and call it verified.
4. Implement server-authoritative consent state, audit timestamps, minimal guardian data, revocation/deletion handling, and RLS/Edge Function authorization. Add these records to account deletion only after the data model and retention rules are approved.
5. Align database constraints, website validation, profile form requirements, and Android callback behavior in one coordinated migration.
6. Remove DOB and mobile from required profile completion only after the above server-side gate and migration are ready. Keep address, pincode, city, district, state and photo optional.
7. Reduce admin profile listing to the minimum necessary fields; expose phone only in a separately authorized support workflow if justified.
8. Replace or isolate WebView JavaScript bridges with a design that does not expose privileged native methods to untrusted frames. Test OAuth redirects and deep-link validation on physical Android devices.

## Why no runtime code was changed in this stage

A safe guardian verification provider/method and legal review are not yet selected. The current OAuth flow creates an authenticated account before profile completion. A frontend-only patch could allow an underage account to be created without consent, or could strand existing users due to the database constraint. A partial Android bridge edit could also break OAuth or external links without device testing.

Accordingly, this commit records the verified code findings and blocks unsafe partial changes. Runtime changes should follow only after a complete pre-auth guardian design and testable server implementation are available.
